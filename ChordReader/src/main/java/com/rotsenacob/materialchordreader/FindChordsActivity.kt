package com.rotsenacob.materialchordreader

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
import android.view.inputmethod.InputMethodManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.rotsenacob.materialchordreader.chords.Chord
import com.rotsenacob.materialchordreader.chords.NoteNaming
import com.rotsenacob.materialchordreader.chords.regex.ChordInText
import com.rotsenacob.materialchordreader.chords.regex.ChordParser
import com.rotsenacob.materialchordreader.data.ColorScheme
import com.rotsenacob.materialchordreader.data.SearchEngine
import com.rotsenacob.materialchordreader.db.ChordReaderDBHelper
import com.rotsenacob.materialchordreader.helper.ChordDictionary
import com.rotsenacob.materialchordreader.helper.PreferenceHelper
import com.rotsenacob.materialchordreader.helper.SaveFileHelper
import com.rotsenacob.materialchordreader.helper.ThemeHelper
import com.rotsenacob.materialchordreader.helper.TransposeHelper
import com.rotsenacob.materialchordreader.helper.WebPageExtractionHelper
import com.rotsenacob.materialchordreader.ui.main.ChordDisplay
import com.rotsenacob.materialchordreader.ui.main.chartTitleFromFilename
import com.rotsenacob.materialchordreader.ui.main.FindChordsCallbacks
import com.rotsenacob.materialchordreader.ui.main.FindChordsScreen
import com.rotsenacob.materialchordreader.ui.main.FindChordsUiState
import com.rotsenacob.materialchordreader.ui.main.MainDialog
import com.rotsenacob.materialchordreader.ui.main.SnackbarEvent
import com.rotsenacob.materialchordreader.ui.main.MainMode
import com.rotsenacob.materialchordreader.ui.main.ProgressState
import com.rotsenacob.materialchordreader.ui.theme.ChordReaderTheme
import com.rotsenacob.materialchordreader.util.UtilLogger
import org.json.JSONException
import org.json.JSONTokener
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.TimeUnit

private enum class PendingLeave { Search, OpenFilePicker }

class FindChordsActivity : ComponentActivity(), FindChordsCallbacks {

    private val uiState = FindChordsUiState()
    private lateinit var webView: WebView
    private var webViewClient: CustomWebViewClient? = null
    private lateinit var wakeLock: PowerManager.WakeLock
    private val handler = Handler(Looper.getMainLooper())
    private val htmlRequestCounter = AtomicInteger(0)
    private val snackbarCounter = AtomicInteger(0)
    private val searchFocusRequester = FocusRequester()

    private var chordWebpage: ChordWebpage? = null

    @Volatile
    private var html: String? = null
    private var url: String? = null

    private var filename: String?
        get() = uiState.filename
        set(value) {
            uiState.filename = value
        }

    @Volatile
    private var chordText: String? = null
    private var chordsInText: List<ChordInText>? = null
    private var capoFret = 0
    private var transposeHalfSteps = 0
    private var savedTextBaseline: String? = null
    private var pendingLeaveAction: PendingLeave? = null

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        PreferenceHelper.clearCache()
        applyPreferences()
        val noteNamingChanged = result.data
            ?.getBooleanExtra(SettingsActivity.EXTRA_NOTE_NAMING_CHANGED, false) == true
        val currentFilename = filename
        if (noteNamingChanged && uiState.mode == MainMode.Viewing && currentFilename != null) {
            openFile(currentFilename)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ThemeHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val powerManager = getSystemService(PowerManager::class.java)
        wakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, packageName)

        setUpWebView()
        loadQuerySuggestions()
        initializeChordDictionary()
        applyPreferences()
        if (savedInstanceState != null) {
            restoreState(savedInstanceState)
        } else {
            showInitialMessage()
        }

        setContent {
            ChordReaderTheme {
                FindChordsScreen(uiState, webView, searchFocusRequester, this)
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            when {
                uiState.mode == MainMode.Searching && webView.canGoBack() -> webView.goBack()
                uiState.mode == MainMode.Viewing -> requestSearchingMode()
                else -> {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }

    // Shortcuts must run before a focused text field consumes the key.
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.isCtrlPressed &&
            !event.isAltPressed && !event.isShiftPressed
        ) {
            val handled = when (event.keyCode) {
                KeyEvent.KEYCODE_F -> {
                    if (uiState.mode == MainMode.Searching) {
                        searchFocusRequester.requestFocus()
                        true
                    } else {
                        false
                    }
                }

                KeyEvent.KEYCODE_S -> {
                    if (uiState.mode == MainMode.Viewing && uiState.dialog == null) {
                        onMenuSave()
                        true
                    } else {
                        false
                    }
                }

                KeyEvent.KEYCODE_O -> {
                    if (uiState.dialog == null) {
                        onMenuOpenFile()
                        true
                    } else {
                        false
                    }
                }

                KeyEvent.KEYCODE_R -> {
                    if (uiState.mode == MainMode.Searching && uiState.webVisible && !uiState.loading) {
                        onMenuRefresh()
                        true
                    } else {
                        false
                    }
                }

                else -> false
            }
            if (handled) {
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onProvideKeyboardShortcuts(
        data: MutableList<KeyboardShortcutGroup>,
        menu: Menu?,
        category: Int,
    ) {
        super.onProvideKeyboardShortcuts(data, menu, category)
        if (category == 0) {
            val group = KeyboardShortcutGroup(getString(R.string.app_name))
            group.addItem(
                KeyboardShortcutInfo(
                    getString(R.string.search_for_chords),
                    KeyEvent.KEYCODE_F,
                    KeyEvent.META_CTRL_ON,
                )
            )
            group.addItem(
                KeyboardShortcutInfo(
                    getString(R.string.save_chords),
                    KeyEvent.KEYCODE_S,
                    KeyEvent.META_CTRL_ON,
                )
            )
            group.addItem(
                KeyboardShortcutInfo(
                    getString(R.string.open_file),
                    KeyEvent.KEYCODE_O,
                    KeyEvent.META_CTRL_ON,
                )
            )
            group.addItem(
                KeyboardShortcutInfo(
                    getString(R.string.refresh),
                    KeyEvent.KEYCODE_R,
                    KeyEvent.META_CTRL_ON,
                )
            )
            data.add(group)
        }
    }

    override fun onResume() {
        super.onResume()
        val previousScheme = uiState.colorScheme
        applyPreferences()
        if (previousScheme != null && previousScheme != uiState.colorScheme) {
            recreate()
            return
        }
        if (uiState.mode == MainMode.Viewing && !wakeLock.isHeld) {
            acquireWakeLock()
        }
        refreshRecentCharts()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_MODE, uiState.mode.name)
        outState.putString(KEY_SEARCH_TEXT, uiState.searchText)
        outState.putString(KEY_CHORD_TEXT, chordText)
        outState.putString(KEY_FILENAME, filename)
        outState.putString(KEY_VIEWING_TITLE, uiState.viewingTitle)
        outState.putBoolean(KEY_CHART_DIRTY, uiState.chartDirty)
        outState.putString(KEY_SAVED_TEXT, savedTextBaseline)
        outState.putInt(KEY_CAPO, capoFret)
        outState.putInt(KEY_TRANSPOSE, transposeHalfSteps)
        outState.putString(KEY_WEB_URL, webView.url)
        outState.putBoolean(KEY_WEB_VISIBLE, uiState.webVisible)
        outState.putBoolean(KEY_INFO_VISIBLE, uiState.infoVisible)
        outState.putInt(KEY_MESSAGE_RES, uiState.messageRes)
        outState.putBoolean(KEY_MESSAGE_CLICKABLE, uiState.messageClickable)
        outState.putBoolean(KEY_LOAD_FAILED, uiState.loadFailed)
        outState.putInt(KEY_CHART_SCROLL_Y, uiState.chartScrollY)
        outState.putInt(KEY_CHART_SCROLL_X, uiState.chartScrollX)
        outState.putBoolean(KEY_INTRO_VISIBLE, uiState.dialog is MainDialog.Intro)
    }

    private fun restoreState(savedInstanceState: Bundle) {
        uiState.searchText = savedInstanceState.getString(KEY_SEARCH_TEXT).orEmpty()
        savedTextBaseline = savedInstanceState.getString(KEY_SAVED_TEXT)
        uiState.chartDirty = savedInstanceState.getBoolean(KEY_CHART_DIRTY, false)
        uiState.messageRes =
            savedInstanceState.getInt(KEY_MESSAGE_RES, R.string.find_chords_intro_message)
        uiState.messageClickable = savedInstanceState.getBoolean(KEY_MESSAGE_CLICKABLE, false)
        uiState.loadFailed = savedInstanceState.getBoolean(KEY_LOAD_FAILED, false)
        if (uiState.loadFailed) {
            uiState.loading = false
            uiState.messageClickable = false
        }
        uiState.infoVisible = savedInstanceState.getBoolean(KEY_INFO_VISIBLE, true)
        uiState.chartScrollY = savedInstanceState.getInt(KEY_CHART_SCROLL_Y, 0).coerceAtLeast(0)
        uiState.chartScrollX = savedInstanceState.getInt(KEY_CHART_SCROLL_X, 0).coerceAtLeast(0)
        val savedMode = savedInstanceState.getString(KEY_MODE)
        val savedChordText = savedInstanceState.getString(KEY_CHORD_TEXT)
        if (savedMode == MainMode.Viewing.name && savedChordText != null) {
            filename = savedInstanceState.getString(KEY_FILENAME)
            val restoredTitle = savedInstanceState.getString(KEY_VIEWING_TITLE)
            uiState.viewingTitle = restoredTitle?.takeIf { it.isNotBlank() }
                ?: filename?.let(::chartTitleFromFilename)
                ?: derivedTitle(savedChordText, savedInstanceState.getString(KEY_SEARCH_TEXT).orEmpty())
            chordText = savedChordText
            if (savedTextBaseline == null && filename != null && !uiState.chartDirty) {
                savedTextBaseline = savedChordText
            }
            capoFret = savedInstanceState.getInt(KEY_CAPO, 0)
            transposeHalfSteps = savedInstanceState.getInt(KEY_TRANSPOSE, 0)
            uiState.mode = MainMode.Viewing
            uiState.webVisible = false
            uiState.dialog = null
            analyzeChordsAndShowChordView()
        } else {
            uiState.mode = MainMode.Searching
            uiState.webVisible = savedInstanceState.getBoolean(KEY_WEB_VISIBLE, false)
            val savedUrl = savedInstanceState.getString(KEY_WEB_URL)
            if (uiState.webVisible && savedUrl != null) {
                loadUrl(savedUrl)
            }
        }
        if (savedInstanceState.getBoolean(KEY_INTRO_VISIBLE, false)) {
            uiState.dialog = MainDialog.Intro(introMessage())
        }
    }

    override fun onPause() {
        super.onPause()
        if (wakeLock.isHeld) {
            wakeLock.release()
        }
    }

    private fun acquireWakeLock() {
        @Suppress("DEPRECATION")
        wakeLock.acquire()
    }

    @Suppress("DEPRECATION")
    private fun setUpWebView() {
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.allowFileAccessFromFileURLs = false
            settings.allowUniversalAccessFromFileURLs = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = CustomWebViewClient().also { webViewClient = it }
        }
    }

    private fun loadQuerySuggestions() {
        Thread {
            var dbHelper: ChordReaderDBHelper? = null
            try {
                dbHelper = ChordReaderDBHelper(this)
                val queryLimit = System.currentTimeMillis() - HISTORY_WINDOW
                val queries = dbHelper.findAllQueries(queryLimit, "")
                runOnUiThread { uiState.suggestions = queries }
            } finally {
                dbHelper?.close()
            }
        }.start()
    }

    private fun refreshRecentCharts() {
        Thread {
            val recent = SaveFileHelper.getSavedFilenames(this).take(3)
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    uiState.recentCharts = recent
                }
            }
        }.start()
    }

    private fun initializeChordDictionary() {
        Thread { ChordDictionary.initialize(this) }.start()
    }

    private fun applyPreferences() {
        PreferenceHelper.clearCache()
        uiState.colorScheme = PreferenceHelper.getColorScheme(this)
        uiState.textSizeSp = PreferenceHelper.getTextSizePreference(this)
        uiState.textSizeIndex = PreferenceHelper.getTextSizeIndex(this)
        uiState.noteNaming = PreferenceHelper.getNoteNaming(this)
        uiState.searchEngine = PreferenceHelper.getSearchEngine(this)
    }

    private fun noteNaming(): NoteNaming = PreferenceHelper.getNoteNaming(this)

    private fun showInitialMessage() {
        if (PreferenceHelper.getFirstRunPreference(this)) {
            uiState.dialog = MainDialog.Intro(introMessage())
        }
    }

    private fun introMessage(): AnnotatedString {
        val text = getString(R.string.first_run_message).lines().joinToString("\n") { line ->
            val marker = line.indexOf('*')
            val indentation = line.take(marker.coerceAtLeast(0))
            if (marker >= 0 && line.getOrNull(marker + 1) == ' ' &&
                indentation.all { it == ' ' || it == '\u00A0' || it == '\t' }
            ) {
                line.substring(0, marker) + "• " + line.substring(marker + 2)
            } else {
                line
            }
        }
        return buildAnnotatedString { appendMarkdown(text) }
    }

    private fun AnnotatedString.Builder.appendMarkdown(text: String) {
        var index = 0
        while (index < text.length) {
            if (text.startsWith("**", index)) {
                val end = text.indexOf("**", index + 2)
                if (end > index) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(index + 2, end))
                    }
                    index = end + 2
                    continue
                }
            }
            if (text[index] == '[') {
                val labelEnd = text.indexOf(']', index)
                val urlStart = if (labelEnd >= 0) text.indexOf('(', labelEnd) else -1
                val urlEnd = if (urlStart >= 0) text.indexOf(')', urlStart) else -1
                if (labelEnd > index && urlStart == labelEnd + 1 && urlEnd > urlStart) {
                    withLink(LinkAnnotation.Url(text.substring(urlStart + 1, urlEnd))) {
                        append(text.substring(index + 1, labelEnd))
                    }
                    index = urlEnd + 1
                    continue
                }
            }
            append(text[index])
            index++
        }
    }

    // HTML extraction

    private fun getHtmlFromWebView() {
        val requestId = htmlRequestCounter.incrementAndGet()
        val script =
            "(function(){" +
                "var h=document.getElementsByTagName('html')[0];" +
                "return h?'<head>'+h.innerHTML+'</head>':'';" +
                "})();"
        webView.evaluateJavascript(script) { result ->
            if (requestId != htmlRequestCounter.get()) {
                return@evaluateJavascript
            }
            html = decodeJavascriptString(result)
            urlAndHtmlLoaded()
        }
    }

    private fun decodeJavascriptString(result: String?): String {
        if (result.isNullOrEmpty() || result == "null") {
            return ""
        }
        return try {
            JSONTokener(result).nextValue() as? String ?: ""
        } catch (e: JSONException) {
            log.e(e, "couldn't decode javascript result")
            ""
        }
    }

    private fun urlLoading(url: String) {
        uiState.loading = true
        uiState.loadFailed = false
        uiState.infoVisible = false
        uiState.messageRes = R.string.loading
        uiState.messageClickable = false
    }

    private fun urlLoadFailed() {
        if (!uiState.loading) {
            return
        }
        htmlRequestCounter.incrementAndGet()
        webViewClient?.invalidatePendingLoads()
        uiState.loading = false
        uiState.loadFailed = true
        uiState.infoVisible = true
        uiState.messageRes = R.string.load_failed
        uiState.messageClickable = false
    }

    private fun urlLoaded(url: String) {
        this.url = url
        chordWebpage = findKnownWebpage(url)
        handler.post { getHtmlFromWebView() }
    }

    private fun urlAndHtmlLoaded() {
        if (uiState.loadFailed) {
            return
        }
        uiState.loading = false
        uiState.loadFailed = false
        uiState.infoVisible = true
        uiState.webVisible = true

        val requestId = htmlRequestCounter.get()
        val page = chordWebpage
        val pageUrl = url
        val pageHtml = html.orEmpty()
        val naming = noteNaming()
        Thread {
            val found = if (page != null) {
                checkHtmlOfKnownWebpage(page, pageHtml, naming)
            } else {
                checkHtmlOfUnknownWebpage(pageUrl, pageHtml, naming)
            }
            runOnUiThread {
                if (requestId != htmlRequestCounter.get()) {
                    return@runOnUiThread
                }
                uiState.messageRes =
                    if (found) R.string.chords_found else R.string.find_chords_second_message
                uiState.messageClickable = true
            }
        }.start()
    }

    private fun checkHtmlOfUnknownWebpage(
        pageUrl: String?,
        pageHtml: String,
        naming: NoteNaming,
    ): Boolean {
        if (SearchEngine.isSearchResultsUrl(pageUrl)) {
            return false
        }
        val text = WebPageExtractionHelper.convertHtmlToText(pageHtml)
        return ChordParser.containsLineWithChords(text, naming)
    }

    private fun checkHtmlOfKnownWebpage(
        page: ChordWebpage,
        pageHtml: String,
        naming: NoteNaming,
    ): Boolean {
        val chordChart = WebPageExtractionHelper.extractChordChart(page, pageHtml, naming)
            ?: return false
        return ChordParser.containsLineWithChords(chordChart, naming)
    }

    private fun findKnownWebpage(url: String): ChordWebpage? =
        if (url.contains("chordie.com")) ChordWebpage.Chordie else null

    private fun loadUrl(url: String) {
        if (isAllowedUrl(url)) {
            webView.loadUrl(url)
        } else {
            log.w("blocked unsupported URL scheme: %s", url)
        }
    }

    private fun isAllowedUrl(url: String): Boolean {
        val scheme = Uri.parse(url).scheme?.lowercase() ?: return false
        return scheme == "http" || scheme == "https"
    }

    private fun performSearch() {
        hideKeyboard()
        val searchText = uiState.searchText.trim()
        if (searchText.isEmpty()) {
            return
        }
        saveQuery(searchText)
        val encoded = URLEncoder.encode("$searchText ${getString(R.string.chords_keyword)}", "UTF-8")
        loadUrl(uiState.searchEngine.buildUrl(encoded))
    }

    private fun hideKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        imm.hideSoftInputFromWindow(window.decorView.windowToken, 0)
    }

    private fun saveQuery(searchText: String) {
        var dbHelper: ChordReaderDBHelper? = null
        try {
            dbHelper = ChordReaderDBHelper(this)
            if (dbHelper.saveQuery(searchText)) {
                uiState.suggestions = listOf(searchText) + uiState.suggestions
            }
        } finally {
            dbHelper?.close()
        }
    }

    private fun analyzeHtml() {
        val page = chordWebpage
        val pageHtml = html.orEmpty()
        val naming = noteNaming()
        Thread {
            val extracted = if (page != null) {
                WebPageExtractionHelper.extractChordChart(page, pageHtml, naming)
            } else {
                WebPageExtractionHelper.extractLikelyChordChart(pageHtml, naming)
                    ?: WebPageExtractionHelper.convertHtmlToText(pageHtml)
            }
            runOnUiThread {
                if (uiState.mode != MainMode.Searching) {
                    return@runOnUiThread
                }
                chordText = extracted
                showConfirmChordchartDialog(false)
            }
        }.start()
    }

    private fun showConfirmChordchartDialog(editMode: Boolean) {
        uiState.dialog = MainDialog.ConfirmChart(editMode, chordText ?: "")
    }

    private fun derivedTitle(text: String?, searchText: String): String? {
        val candidate = text?.lineSequence()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.take(8)
            ?.firstOrNull { line ->
                line.length <= 80 &&
                    line.any { it.isLetter() } &&
                    !isChartMetadataLine(line) &&
                    !isChordOnlyLine(line)
            }
        return candidate ?: searchText.trim().takeIf { it.isNotEmpty() }
    }

    private fun isChartMetadataLine(line: String): Boolean {
        return METADATA_PREFIXES.any { prefix -> line.startsWith(prefix, ignoreCase = true) } ||
            SECTION_HEADER.matches(line)
    }

    private fun isChordOnlyLine(line: String): Boolean {
        val tokens = line.split(Regex("\\s+")).filter { it.isNotEmpty() }
        return tokens.isNotEmpty() && tokens.all { token ->
            token == "|" || token == "-" || CHORD_TOKEN.matches(token)
        }
    }

    private fun switchToViewingMode() {
        if (!wakeLock.isHeld) {
            acquireWakeLock()
        }
        val currentFilename = filename
        if (currentFilename != null) {
            uiState.viewingTitle = chartTitleFromFilename(currentFilename)
        } else if (uiState.viewingTitle.isNullOrBlank()) {
            uiState.viewingTitle = derivedTitle(chordText, uiState.searchText)
        }
        resetDataExceptChordTextAndFilename()
        uiState.mode = MainMode.Viewing
        uiState.dialog = null
        analyzeChordsAndShowChordView()
    }

    private fun switchToSearchingMode() {
        if (wakeLock.isHeld) {
            wakeLock.release()
        }
        pendingLeaveAction = null
        resetData()
        uiState.loadFailed = false
        uiState.mode = MainMode.Searching
        uiState.dialog = null
    }

    private fun resetData() {
        chordText = null
        filename = null
        savedTextBaseline = null
        uiState.chartDirty = false
        uiState.viewingTitle = null
        uiState.chartScrollX = 0
        uiState.chartScrollY = 0
        resetDataExceptChordTextAndFilename()
        uiState.chordDisplay = null
    }

    private fun resetDataExceptChordTextAndFilename() {
        chordsInText = null
        val currentFilename = filename
        if (currentFilename != null) {
            var dbHelper: ChordReaderDBHelper? = null
            try {
                dbHelper = ChordReaderDBHelper(this)
                val transposition = dbHelper.findTranspositionByFilename(currentFilename)
                if (transposition != null) {
                    capoFret = transposition.capo
                    transposeHalfSteps = transposition.transpose
                } else {
                    capoFret = 0
                    transposeHalfSteps = 0
                }
            } finally {
                dbHelper?.close()
            }
        } else {
            capoFret = 0
            transposeHalfSteps = 0
        }
    }

    private fun analyzeChordsAndShowChordView() {
        val text = chordText ?: return
        chordsInText = ChordParser.findChordsInText(text, noteNaming())
        showChordView()
    }

    private fun showChordView() {
        runWithProgress(R.string.loading_title, R.string.please_wait) {
            if (capoFret != 0 || transposeHalfSteps != 0) {
                updateChordsInTextForTransposition(-transposeHalfSteps, -capoFret)
            }
            buildUpChordDisplay()
        }
    }

    private fun runWithProgress(titleRes: Int, messageRes: Int, work: () -> ChordDisplay?) {
        uiState.progress = ProgressState(titleRes, messageRes)
        val start = SystemClock.uptimeMillis()
        Thread {
            val result = work()
            val elapsed = SystemClock.uptimeMillis() - start
            if (elapsed < PROGRESS_DIALOG_MIN_TIME) {
                try {
                    Thread.sleep(PROGRESS_DIALOG_MIN_TIME - elapsed)
                } catch (_: InterruptedException) {
                }
            }
            runOnUiThread {
                uiState.chordDisplay = result
                uiState.progress = null
            }
        }.start()
    }

    private fun updateChordsInTextForTransposition(transposeDiff: Int, capoDiff: Int) {
        chordsInText?.forEach { chordInText ->
            chordInText.chord = TransposeHelper.transposeChord(
                chordInText.chord,
                capoDiff,
                transposeDiff,
            )
        }
    }

    private fun buildUpChordDisplay(): ChordDisplay? {
        val text = chordText ?: return null
        val chords = chordsInText ?: return null
        val naming = noteNaming()

        var lastEndIndex = 0
        val builder = StringBuilder()
        val ranges = ArrayList<IntRange>(chords.size)
        val displayedChords = ArrayList<Chord>(chords.size)

        for (chordInText in chords) {
            builder.append(text.substring(lastEndIndex, chordInText.startIndex))
            val chordAsString = chordInText.chord.toPrintableString(naming)
            builder.append(chordAsString)
            ranges.add(IntRange(builder.length - chordAsString.length, builder.length - 1))
            displayedChords.add(chordInText.chord)
            lastEndIndex = chordInText.endIndex
        }
        builder.append(text.substring(lastEndIndex))

        return ChordDisplay(builder.toString(), ranges, displayedChords)
    }

    private fun openFile(filenameToOpen: String) {
        val openedText = SaveFileHelper.openFile(this, filenameToOpen)
        filename = filenameToOpen
        chordText = openedText
        savedTextBaseline = openedText
        uiState.chartDirty = false
        uiState.chartScrollX = 0
        uiState.chartScrollY = 0
        switchToViewingMode()
    }

    private fun showSaveChordchartDialog(): Boolean {
        if (!checkSdCard()) {
            return false
        }
        val suggestedName = when {
            filename != null -> filename!!
            uiState.searchText.isNotBlank() ->
                uiState.searchText.trim().replace(' ', '_') + ".txt"
            else -> "filename.txt"
        }
        uiState.dialog = MainDialog.SaveFile(suggestedName)
        return true
    }

    private fun isInvalidFilename(filename: String?): Boolean {
        if (filename.isNullOrEmpty()) {
            return true
        }
        return filename.contains("/") ||
            filename.contains(":") ||
            filename.contains(" ") ||
            !filename.endsWith(".txt")
    }

    private fun saveFile(filename: String, filetext: String?) {
        val text = filetext ?: return
        val transpose = transposeHalfSteps
        val capo = capoFret
        Thread {
            var dbHelper: ChordReaderDBHelper? = null
            try {
                dbHelper = ChordReaderDBHelper(this)
                dbHelper.saveTransposition(filename, transpose, capo)
            } finally {
                dbHelper?.close()
            }
            val saved = SaveFileHelper.saveFile(this, text, filename)
            runOnUiThread {
                if (saved) {
                    this.filename = filename
                    uiState.viewingTitle = chartTitleFromFilename(filename)
                    savedTextBaseline = text
                    uiState.chartDirty = chordText != text
                    refreshRecentCharts()
                }
                showSnackbar(if (saved) R.string.file_saved else R.string.unable_to_save_file)
                val pending = pendingLeaveAction
                if (saved && pending != null) {
                    pendingLeaveAction = null
                    performPendingLeave(pending)
                } else if (!saved) {
                    pendingLeaveAction = null
                }
            }
        }.start()
    }

    private fun startDeleteSavedFilesDialog() {
        if (!checkSdCard()) {
            return
        }
        val filenames = SaveFileHelper.getSavedFilenames(this)
        uiState.dialog = MainDialog.DeleteFiles(filenames, BooleanArray(filenames.size))
    }

    private fun showOpenFileDialog(sortedByDate: Boolean, preferredFilename: String? = null) {
        if (!checkSdCard()) {
            return
        }
        val filenames = ArrayList(SaveFileHelper.getSavedFilenames(this))
        if (!sortedByDate) {
            filenames.sortBy { it.lowercase() }
        }
        val preferredIndex = filenames.indexOf(preferredFilename ?: filename.orEmpty())
        val selected = if (preferredIndex >= 0) preferredIndex else 0
        uiState.dialog = MainDialog.OpenFile(filenames, selected, sortedByDate)
    }

    private fun checkSdCard(): Boolean {
        val exists = SaveFileHelper.checkStorageExists(this)
        if (!exists) {
            showSnackbar(R.string.chart_storage_unavailable)
        }
        return exists
    }

    private fun showSnackbar(
        resId: Int,
        arg: String? = null,
        actionLabelRes: Int? = null,
        deletedFiles: List<Pair<String, String>>? = null,
    ) {
        val id = snackbarCounter.incrementAndGet().toLong()
        if (deletedFiles != null) {
            uiState.pendingDeletedFiles = uiState.pendingDeletedFiles + (id to deletedFiles)
        }
        uiState.snackbarEvent = SnackbarEvent(
            id = id,
            messageRes = resId,
            messageArg = arg,
            actionLabelRes = actionLabelRes,
        )
    }

    private fun refreshWebView() {
        webView.reload()
    }

    private fun stopWebView() {
        showSnackbar(R.string.stopping)
        webView.stopLoading()
    }

    // FindChordsCallbacks

    override fun onSearchTextChange(text: String) {
        uiState.searchText = text
    }

    override fun onSearchEngineChange(engine: SearchEngine) {
        uiState.searchEngine = engine
        PreferenceHelper.setSearchEngine(this, engine)
    }

    override fun onSearch() = performSearch()

    override fun onMessageClick() {
        if (uiState.messageClickable) {
            analyzeHtml()
        }
    }

    override fun onMessageStop() = stopWebView()

    override fun onMessageRetry() = refreshWebView()

    override fun onMenuSearch() {
        if (uiState.mode == MainMode.Viewing) {
            requestSearchingMode()
        } else {
            switchToSearchingMode()
        }
    }

    override fun onMenuTranspose() {
        uiState.dialog = MainDialog.Transpose(capoFret, transposeHalfSteps)
    }

    override fun onMenuSave() {
        showSaveChordchartDialog()
    }

    override fun onMenuRefresh() = refreshWebView()

    override fun onMenuStop() = stopWebView()

    override fun onMenuOpenFile() {
        if (uiState.mode == MainMode.Viewing && uiState.chartDirty) {
            pendingLeaveAction = PendingLeave.OpenFilePicker
            uiState.dialog = MainDialog.UnsavedChanges
        } else {
            showOpenFileDialog(true)
        }
    }

    override fun onOpenRecentFile(filename: String) = openFile(filename)

    override fun onMenuEditFile() {
        if (chordText != null) {
            showConfirmChordchartDialog(true)
        }
    }

    override fun onMenuManageFiles() = startDeleteSavedFilesDialog()

    override fun onDecreaseTextSize() = stepTextSize(-1)

    override fun onIncreaseTextSize() = stepTextSize(1)

    private fun stepTextSize(delta: Int) {
        val next = (uiState.textSizeIndex + delta).coerceIn(0, 4)
        if (next == uiState.textSizeIndex) {
            return
        }
        PreferenceHelper.setTextSizePreference(this, next)
        uiState.textSizeIndex = next
        uiState.textSizeSp = PreferenceHelper.getTextSizePreference(this)
    }

    override fun onMenuSettings() {
        settingsLauncher.launch(Intent(this, SettingsActivity::class.java))
    }

    override fun onMenuAbout() {
        startActivity(Intent(this, AboutActivity::class.java))
    }

    override fun onDialogDismiss() {
        pendingLeaveAction = null
        uiState.dialog = null
    }

    override fun onUnsavedSave() {
        if (pendingLeaveAction == null) {
            uiState.dialog = null
            return
        }
        uiState.dialog = null
        if (!showSaveChordchartDialog()) {
            pendingLeaveAction = null
        }
    }

    override fun onUnsavedDiscard() {
        val action = pendingLeaveAction ?: return
        pendingLeaveAction = null
        uiState.dialog = null
        performPendingLeave(action)
    }

    private fun requestSearchingMode() {
        if (uiState.mode == MainMode.Viewing && uiState.chartDirty) {
            pendingLeaveAction = PendingLeave.Search
            uiState.dialog = MainDialog.UnsavedChanges
        } else {
            switchToSearchingMode()
        }
    }

    private fun performPendingLeave(action: PendingLeave) {
        when (action) {
            PendingLeave.Search -> switchToSearchingMode()
            PendingLeave.OpenFilePicker -> showOpenFileDialog(true)
        }
    }

    override fun onIntroConfirmed() {
        PreferenceHelper.setFirstRunPreference(this, false)
        uiState.dialog = null
    }

    override fun onConfirmChart(text: String) {
        chordText = text
        uiState.chartDirty = filename == null || text != savedTextBaseline
        uiState.chartScrollX = 0
        uiState.chartScrollY = 0
        switchToViewingMode()
    }

    override fun onSaveFile(filename: String) {
        if (isInvalidFilename(filename)) {
            uiState.dialog = MainDialog.SaveFile(filename, invalid = true)
            return
        }
        uiState.dialog = null
        if (SaveFileHelper.fileExists(this, filename)) {
            uiState.dialog = MainDialog.OverwriteFile(filename)
        } else {
            saveFile(filename, chordText)
        }
    }

    override fun onOverwriteFile(filename: String) {
        uiState.dialog = null
        saveFile(filename, chordText)
    }

    override fun onOpenFile(filename: String) {
        uiState.dialog = null
        openFile(filename)
    }

    override fun onSelectOpenFile(index: Int) {
        val current = uiState.dialog as? MainDialog.OpenFile ?: return
        if (index in current.filenames.indices) {
            uiState.dialog = current.copy(selected = index)
        }
    }

    override fun onToggleOpenFileSort() {
        val current = uiState.dialog as? MainDialog.OpenFile ?: return
        val preferred = current.filenames.getOrNull(current.selected)
        uiState.dialog = null
        showOpenFileDialog(!current.sortedByDate, preferred)
    }

    override fun onDeleteFiles(checked: BooleanArray) {
        val current = uiState.dialog as? MainDialog.DeleteFiles ?: return
        if (checked.none { it }) {
            return
        }
        uiState.dialog = MainDialog.ConfirmDelete(current.filenames, checked)
    }

    override fun onDeleteAllFiles() {
        val current = uiState.dialog as? MainDialog.DeleteFiles ?: return
        uiState.dialog = MainDialog.ConfirmDelete(current.filenames, BooleanArray(current.filenames.size) { true })
    }

    override fun onConfirmDelete(checked: BooleanArray) {
        val current = uiState.dialog as? MainDialog.ConfirmDelete ?: return
        val deletedFiles = mutableListOf<Pair<String, String>>()
        var deleteFailed = false
        checked.forEachIndexed { index, isChecked ->
            if (isChecked) {
                val filename = current.filenames.getOrNull(index) ?: return@forEachIndexed
                val contents = SaveFileHelper.readFileContents(this, filename)
                if (contents == null) {
                    deleteFailed = true
                    return@forEachIndexed
                }
                SaveFileHelper.deleteFile(this, filename)
                if (SaveFileHelper.fileExists(this, filename)) {
                    deleteFailed = true
                } else {
                    deletedFiles.add(filename to contents)
                }
            }
        }
        uiState.dialog = null
        if (deletedFiles.isNotEmpty()) {
            refreshRecentCharts()
        }
        when {
            deletedFiles.isNotEmpty() -> showSnackbar(
                resId = if (deleteFailed) R.string.files_deleted_with_errors else R.string.files_deleted,
                arg = deletedFiles.size.toString(),
                actionLabelRes = R.string.undo,
                deletedFiles = deletedFiles,
            )
            deleteFailed -> showSnackbar(R.string.files_delete_failed)
        }
    }

    override fun onSnackbarResult(id: Long, actionPerformed: Boolean) {
        val deletedFiles = uiState.pendingDeletedFiles[id] ?: return
        uiState.pendingDeletedFiles = uiState.pendingDeletedFiles - id
        if (!actionPerformed) return

        var restoredCount = 0
        deletedFiles.forEach { (filename, contents) ->
            if (!SaveFileHelper.fileExists(this, filename) &&
                SaveFileHelper.saveFile(this, contents, filename)
            ) {
                restoredCount++
            }
        }
        if (restoredCount > 0) {
            refreshRecentCharts()
        }
        if (restoredCount == deletedFiles.size) {
            showSnackbar(R.string.files_restored, restoredCount.toString())
        } else {
            showSnackbar(R.string.files_restore_failed)
        }
    }

    override fun onTranspose(capo: Int, transpose: Int) {
        uiState.dialog = null
        val currentFilename = filename
        if (currentFilename != null) {
            var dbHelper: ChordReaderDBHelper? = null
            try {
                dbHelper = ChordReaderDBHelper(this)
                dbHelper.saveTransposition(currentFilename, transpose, capo)
            } finally {
                dbHelper?.close()
            }
        } else {
            uiState.chartDirty = true
        }
        runWithProgress(R.string.transposing, R.string.please_wait) {
            val transposeDiff = transposeHalfSteps - transpose
            val capoDiff = capoFret - capo
            capoFret = capo
            transposeHalfSteps = transpose
            updateChordsInTextForTransposition(transposeDiff, capoDiff)
            buildUpChordDisplay()
        }
    }

    private inner class CustomWebViewClient : WebViewClient() {
        private val taskCounter = AtomicInteger(0)

        @Suppress("DEPRECATION")
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            handler.post { loadUrl(url) }
            return true
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            if (!request.isForMainFrame) {
                return false
            }
            handler.post { loadUrl(request.url.toString()) }
            return true
        }

        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            taskCounter.incrementAndGet()
            urlLoading(url)
        }

        fun invalidatePendingLoads() {
            taskCounter.incrementAndGet()
        }

        override fun onReceivedError(
            view: WebView,
            request: WebResourceRequest,
            error: WebResourceError,
        ) {
            super.onReceivedError(view, request, error)
            if (request.isForMainFrame) {
                log.w(
                    "web load failed: %s (%s)",
                    error.description,
                    request.url,
                )
                handler.post { urlLoadFailed() }
            }
        }

        override fun onReceivedHttpError(
            view: WebView,
            request: WebResourceRequest,
            errorResponse: WebResourceResponse,
        ) {
            super.onReceivedHttpError(view, request, errorResponse)
            if (request.isForMainFrame && errorResponse.statusCode >= 400) {
                log.w(
                    "web load failed: HTTP %d %s",
                    errorResponse.statusCode,
                    request.url,
                )
                handler.post { urlLoadFailed() }
            }
        }

        override fun onPageFinished(view: WebView, url: String) {
            super.onPageFinished(view, url)
            if (uiState.loadFailed) {
                return
            }
            if (url.contains("www.google.com")) {
                urlLoaded(url)
            } else {
                val id = taskCounter.incrementAndGet()
                handler.postDelayed({
                    if (id == taskCounter.get() && !uiState.loadFailed) {
                        urlLoaded(url)
                    }
                }, PAGE_WAIT_TIME)
            }
        }
    }

    companion object {
        private val log = UtilLogger(FindChordsActivity::class.java)
        private const val PROGRESS_DIALOG_MIN_TIME = 600L
        private val HISTORY_WINDOW = TimeUnit.SECONDS.toMillis(60L * 60 * 24 * 360)
        private const val PAGE_WAIT_TIME = 3000L
        private const val KEY_MODE = "mode"
        private const val KEY_SEARCH_TEXT = "search_text"
        private const val KEY_CHORD_TEXT = "chord_text"
        private const val KEY_FILENAME = "filename"
        private const val KEY_VIEWING_TITLE = "viewing_title"
        private const val KEY_CHART_DIRTY = "chart_dirty"
        private const val KEY_SAVED_TEXT = "saved_text"
        private const val KEY_CAPO = "capo"
        private const val KEY_TRANSPOSE = "transpose"
        private const val KEY_WEB_URL = "web_url"
        private const val KEY_WEB_VISIBLE = "web_visible"
        private const val KEY_INFO_VISIBLE = "info_visible"
        private const val KEY_MESSAGE_RES = "message_res"
        private const val KEY_MESSAGE_CLICKABLE = "message_clickable"
        private const val KEY_LOAD_FAILED = "load_failed"
        private const val KEY_CHART_SCROLL_Y = "chart_scroll_y"
        private const val KEY_CHART_SCROLL_X = "chart_scroll_x"
        private const val KEY_INTRO_VISIBLE = "intro_visible"
        private val METADATA_PREFIXES = listOf(
            "capo",
            "tuning",
            "standard tuning",
            "tempo",
            "bpm",
            "difficulty",
            "artist:",
            "album:",
            "key:",
            "tabbed by",
            "submitted by",
            "chords by",
            "chords:",
        )
        private val SECTION_HEADER = Regex(
            """^\[?(?:intro|verse|chorus|bridge|solo|outro|instrumental)(?:\s*\d+)?\]?$""",
            RegexOption.IGNORE_CASE,
        )
        private val CHORD_TOKEN = Regex(
            """^[A-G][#b]?(?:m|maj|min|dim|aug|sus|add)?\d*(?:/[A-G][#b]?)?$"""
        )
    }
}
