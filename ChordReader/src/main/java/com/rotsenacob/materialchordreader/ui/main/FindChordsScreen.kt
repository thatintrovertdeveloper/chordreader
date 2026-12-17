package com.rotsenacob.materialchordreader.ui.main

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.rotsenacob.materialchordreader.ui.WindowWidthClass
import com.rotsenacob.materialchordreader.ui.common.TooltipIconButton
import com.rotsenacob.materialchordreader.ui.rememberWindowWidthClass
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.rotsenacob.materialchordreader.R
import com.rotsenacob.materialchordreader.chords.Chord
import com.rotsenacob.materialchordreader.chords.NoteNaming
import com.rotsenacob.materialchordreader.data.SearchEngine
import com.rotsenacob.materialchordreader.helper.DialogHelper
import com.rotsenacob.materialchordreader.ui.theme.ChordReaderTheme
import kotlin.math.roundToInt

interface FindChordsCallbacks {
    fun onSearchTextChange(text: String)
    fun onSearchEngineChange(engine: SearchEngine)
    fun onSearch()
    fun onMessageClick()
    fun onMessageStop()
    fun onMessageRetry()
    fun onMenuSearch()
    fun onMenuTranspose()
    fun onMenuSave()
    fun onMenuRefresh()
    fun onMenuStop()
    fun onOpenRecentFile(filename: String)
    fun onMenuOpenFile()
    fun onMenuEditFile()
    fun onMenuManageFiles()
    fun onMenuSettings()
    fun onMenuAbout()
    fun onDialogDismiss()
    fun onIntroConfirmed()
    fun onConfirmChart(text: String)
    fun onSaveFile(filename: String)
    fun onOverwriteFile(filename: String)
    fun onOpenFile(filename: String)
    fun onSelectOpenFile(index: Int)
    fun onToggleOpenFileSort()
    fun onDeleteFiles(checked: BooleanArray)
    fun onDeleteAllFiles()
    fun onConfirmDelete(checked: BooleanArray)
    fun onSnackbarResult(id: Long, actionPerformed: Boolean)
    fun onTranspose(capo: Int, transpose: Int)
    fun onUnsavedSave()
    fun onUnsavedDiscard()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindChordsScreen(
    state: FindChordsUiState,
    webView: WebView,
    searchFocusRequester: FocusRequester,
    callbacks: FindChordsCallbacks,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val searchLabel = stringResource(R.string.search_for_chords)
    val moreOptionsLabel = stringResource(R.string.more_options)
    val widthClass = rememberWindowWidthClass()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarResources = LocalResources.current
    val compactTopBar = widthClass == WindowWidthClass.Compact
    val density = LocalDensity.current
    val windowHeightPx = LocalWindowInfo.current.containerSize.height
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val compactImeLayout = state.mode == MainMode.Searching &&
        imeBottomPx > 0 &&
        windowHeightPx > 0 &&
        windowHeightPx - imeBottomPx < with(density) { 260.dp.roundToPx() }
    LaunchedEffect(state.snackbarEvent) {
        val event = state.snackbarEvent ?: return@LaunchedEffect
        val message = if (event.messageArg != null) {
            snackbarResources.getString(event.messageRes, event.messageArg.toIntOrNull() ?: 0)
        } else {
            snackbarResources.getString(event.messageRes)
        }
        val actionLabel = event.actionLabelRes?.let { snackbarResources.getString(it) }
        var actionPerformed = false
        try {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                withDismissAction = actionLabel != null,
                duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            actionPerformed = result == SnackbarResult.ActionPerformed
        } finally {
            callbacks.onSnackbarResult(event.id, actionPerformed)
            if (state.snackbarEvent?.id == event.id) {
                state.snackbarEvent = null
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!compactImeLayout) {
                TopAppBar(
                title = {
                    if (state.mode == MainMode.Viewing) {
                        val title = state.viewingTitle?.takeIf { it.isNotBlank() }
                            ?: state.filename?.let(::chartTitleFromFilename)
                            ?: stringResource(R.string.unsaved_chart)
                        Column {
                            Text(
                                title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(
                                    if (state.chartDirty) R.string.chart_status_unsaved
                                    else R.string.chart_status_saved
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    } else {
                        Text(
                            stringResource(R.string.app_name),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (state.mode == MainMode.Viewing) {
                        val transposeLabel = stringResource(R.string.transpose)
                        val saveLabel = stringResource(R.string.save_chords)
                        TooltipIconButton(label = searchLabel, onClick = callbacks::onMenuSearch) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        }
                        TextButton(onClick = callbacks::onMenuTranspose) {
                            Text(transposeLabel, maxLines = 1)
                        }
                        if (!compactTopBar) {
                            TextButton(onClick = callbacks::onMenuSave) {
                                Text(saveLabel, maxLines = 1)
                            }
                        }
                    }
                    Box {
                        TooltipIconButton(
                            label = moreOptionsLabel,
                            onClick = { menuExpanded = true },
                        ) {
                            Icon(Icons.Filled.MoreVert, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            if (state.mode == MainMode.Viewing) {
                                if (compactTopBar) {
                                    MenuItem(R.string.save_chords) {
                                        menuExpanded = false
                                        callbacks.onMenuSave()
                                    }
                                }
                                MenuItem(R.string.edit) {
                                    menuExpanded = false
                                    callbacks.onMenuEditFile()
                                }
                                HorizontalDivider()
                            }
                            if (state.mode == MainMode.Searching && state.webVisible && !state.loading) {
                                MenuItem(R.string.refresh) {
                                    menuExpanded = false
                                    callbacks.onMenuRefresh()
                                }
                                HorizontalDivider()
                            }
                            MenuItem(R.string.open_file) {
                                menuExpanded = false
                                callbacks.onMenuOpenFile()
                            }
                            MenuItem(R.string.settings) {
                                menuExpanded = false
                                callbacks.onMenuSettings()
                            }
                            MenuItem(R.string.about) {
                                menuExpanded = false
                                callbacks.onMenuAbout()
                            }
                        }
                    }
                },
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            if (state.mode == MainMode.Searching) {
                if (state.webVisible) {
                    Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                            if (!compactImeLayout) {
                                MessageCard(state, callbacks)
                            }
                            SearchRow(state, callbacks, searchFocusRequester, compact = compactImeLayout)
                        }
                    }
                    AndroidView(
                        factory = { webView },
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                } else {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = when {
                            compactImeLayout -> Alignment.BottomCenter
                            widthClass == WindowWidthClass.Expanded -> Alignment.Center
                            else -> Alignment.TopCenter
                        },
                    ) {
                        Column(
                            Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(
                                    top = if (widthClass == WindowWidthClass.Expanded) 0.dp else 16.dp
                                )
                        ) {
                            if (!compactImeLayout) {
                                MessageCard(state, callbacks)
                            }
                            SearchRow(state, callbacks, searchFocusRequester, compact = compactImeLayout)
                        }
                    }
                }
            } else {
                ChordView(state, widthClass)
            }
        }
    }

    FindChordsDialogs(state, callbacks)
}

@Composable
private fun MenuItem(titleRes: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(titleRes)) },
        onClick = onClick,
    )
}

@Composable
private fun MessageCard(state: FindChordsUiState, callbacks: FindChordsCallbacks) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(enabled = state.messageClickable, onClick = callbacks::onMessageClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).heightIn(min = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (state.loading) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                } else if (state.infoVisible) {
                    Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(state.messageRes),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            if (state.loading) {
                TextButton(onClick = callbacks::onMessageStop) {
                    Text(stringResource(R.string.stop))
                }
            } else if (state.loadFailed) {
                TextButton(onClick = callbacks::onMessageRetry) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

@Composable
private fun AnchoredPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    width: Dp,
    itemCount: Int,
    compact: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded || anchorBounds.width <= 0f || width <= 0.dp || itemCount <= 0) return
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navigationBottomPx = WindowInsets.navigationBars.getBottom(density)
    val topBoundPx = WindowInsets.statusBars.getTop(density)
    val bottomBoundPx = (windowSize.height - maxOf(imeBottomPx, navigationBottomPx))
        .coerceAtLeast(topBoundPx)
    val gapPx = with(density) { if (compact) 2.dp.roundToPx() else 8.dp.roundToPx() }
    val itemHeightPx = with(density) { 48.dp.roundToPx() }
    val menuPaddingPx = with(density) { 4.dp.roundToPx() }
    val desiredHeightPx = itemCount * itemHeightPx + menuPaddingPx
    val anchorTop = anchorBounds.top.roundToInt()
    val anchorBottom = anchorBounds.bottom.roundToInt()
    val spaceBelow = (bottomBoundPx - anchorBottom - gapPx).coerceAtLeast(0)
    val spaceAbove = (anchorTop - topBoundPx - gapPx).coerceAtLeast(0)
    val openAbove = spaceBelow < desiredHeightPx && spaceAbove > spaceBelow
    val availablePx = if (openAbove) spaceAbove else spaceBelow
    if (availablePx <= 0) return

    val provider = remember(openAbove, gapPx, topBoundPx, bottomBoundPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val x = anchorBounds.left.coerceIn(
                    0,
                    (windowSize.width - popupContentSize.width).coerceAtLeast(0),
                )
                val maxY = (bottomBoundPx - popupContentSize.height).coerceAtLeast(topBoundPx)
                val y = if (openAbove) {
                    (anchorBounds.top - gapPx - popupContentSize.height)
                        .coerceIn(topBoundPx, maxY)
                } else {
                    (anchorBounds.bottom + gapPx)
                        .coerceIn(topBoundPx, maxY)
                }
                return IntOffset(x, y)
            }
        }
    }

    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismissRequest,
        // Keep focus on the text field so opening/updating suggestions does not hide IME.
        properties = PopupProperties(focusable = false),
    ) {
        Surface(
            modifier = Modifier
                .width(width)
                .heightIn(max = with(density) { availablePx.toDp() }),
            shape = MenuDefaults.shape,
            color = MenuDefaults.containerColor,
            tonalElevation = MenuDefaults.TonalElevation,
            shadowElevation = MenuDefaults.ShadowElevation,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 2.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun SearchRow(
    state: FindChordsUiState,
    callbacks: FindChordsCallbacks,
    focusRequester: FocusRequester,
    compact: Boolean = false,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var engineExpanded by rememberSaveable { mutableStateOf(false) }
    var searchFocused by rememberSaveable { mutableStateOf(false) }
    val restoreFocusOnAttach = remember { searchFocused }
    var fieldFocused by remember { mutableStateOf(false) }
    var fieldBounds by remember { mutableStateOf(Rect.Zero) }
    var engineBounds by remember { mutableStateOf(Rect.Zero) }
    val windowInfo = LocalWindowInfo.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchLabel = stringResource(R.string.search_for_chords)
    val filtered = remember(state.searchText, state.suggestions) {
        state.suggestions
            .filter { state.searchText.isBlank() || it.contains(state.searchText, ignoreCase = true) }
            .take(4)
    }

    // The recreated window needs a few frames before the field can take focus again.
    LaunchedEffect(restoreFocusOnAttach) {
        if (!restoreFocusOnAttach) return@LaunchedEffect
        repeat(10) {
            withFrameNanos { }
            if (fieldFocused) {
                keyboardController?.show()
                return@LaunchedEffect
            }
            focusRequester.requestFocus()
        }
        withFrameNanos { }
        if (fieldFocused) keyboardController?.show()
    }
    // Ignore transient blur during rotation; clear only if focus stays away.
    LaunchedEffect(fieldFocused) {
        if (!fieldFocused) {
            repeat(30) { withFrameNanos { } }
            if (windowInfo.isWindowFocused) {
                searchFocused = false
            }
        }
    }
    LaunchedEffect(compact) {
        if (compact) {
            engineExpanded = false
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = if (compact) 0.dp else 4.dp),
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .onGloballyPositioned { fieldBounds = it.boundsInWindow() },
        ) {
            OutlinedTextField(
                value = state.searchText,
                onValueChange = {
                    callbacks.onSearchTextChange(it)
                    expanded = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        fieldFocused = it.isFocused
                        if (it.isFocused) {
                            searchFocused = true
                            if (filtered.isNotEmpty()) expanded = true
                        }
                    },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.chord_search_hint)) },
                leadingIcon = {
                    TooltipIconButton(
                        label = stringResource(
                            R.string.search_engine_selector,
                            stringResource(state.searchEngine.labelRes),
                        ),
                        onClick = { engineExpanded = true },
                        modifier = Modifier.onGloballyPositioned {
                            engineBounds = it.boundsInWindow()
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(state.searchEngine.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                trailingIcon = {
                    TooltipIconButton(
                        label = searchLabel,
                        onClick = callbacks::onSearch,
                        enabled = state.searchText.isNotBlank(),
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { callbacks.onSearch() }),
            )
            AnchoredPopupMenu(
                expanded = expanded && filtered.isNotEmpty(),
                onDismissRequest = { expanded = false },
                anchorBounds = fieldBounds,
                width = maxWidth,
                itemCount = filtered.size,
                compact = compact,
            ) {
                filtered.forEach { suggestion ->
                    DropdownMenuItem(
                        text = { Text(suggestion) },
                        onClick = {
                            expanded = false
                            callbacks.onSearchTextChange(suggestion)
                        },
                    )
                }
            }
            AnchoredPopupMenu(
                expanded = engineExpanded,
                onDismissRequest = { engineExpanded = false },
                anchorBounds = engineBounds,
                width = 200.dp,
                itemCount = SearchEngine.entries.size,
                compact = false,
            ) {
                SearchEngine.entries.forEach { engine ->
                    val selected = engine == state.searchEngine
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                engineExpanded = false
                                callbacks.onSearchEngineChange(engine)
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(engine.iconRes),
                                contentDescription = null,
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(engine.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
            }
        }
        if (!compact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.recentCharts.isEmpty()) {
                    AssistChip(
                        onClick = callbacks::onMenuOpenFile,
                        label = { Text(stringResource(R.string.saved_charts)) },
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.recentCharts.forEach { file ->
                            AssistChip(
                                onClick = { callbacks.onOpenRecentFile(file) },
                                label = {
                                    Text(
                                        text = chartTitleFromFilename(file),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                    AssistChip(
                        onClick = callbacks::onMenuOpenFile,
                        label = {
                            Text(
                                text = stringResource(R.string.all_saved_charts),
                                maxLines = 1,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChordView(state: FindChordsUiState, widthClass: WindowWidthClass) {
    val showSidePane = widthClass == WindowWidthClass.Expanded
    val context = LocalContext.current
    val scheme = state.colorScheme
    val background = scheme?.getBackgroundColor(context)?.let { Color(it) }
        ?: MaterialTheme.colorScheme.background
    val foreground = scheme?.getForegroundColor(context)?.let { Color(it) }
        ?: MaterialTheme.colorScheme.onBackground
    val linkColor = scheme?.getLinkColor(context)?.let { Color(it) }
        ?: MaterialTheme.colorScheme.primary
    val linkStyles = remember(linkColor) {
        TextLinkStyles(
            style = SpanStyle(
                color = linkColor,
                textDecoration = TextDecoration.Underline,
            ),
        )
    }
    val display = state.chordDisplay

    var textOrigin by remember { mutableStateOf(Offset.Zero) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var popup by remember { mutableStateOf<ChordPopup?>(null) }
    val density = LocalDensity.current
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var chartWidthPx by remember { mutableStateOf(0) }

    Box(
        Modifier
            .fillMaxSize()
            .background(background)
            .onGloballyPositioned {
                rootOrigin = it.localToWindow(Offset.Zero)
                boxSize = it.size
            },
    ) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxHeight().onSizeChanged { chartWidthPx = it.width }) {
        if (display != null) {
            var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
            val currentLayoutResult by rememberUpdatedState(layoutResult)

            fun showChordPopup(index: Int) {
                val layout = currentLayoutResult ?: return
                val range = display.chordRanges.getOrNull(index) ?: return
                val box = layout.getBoundingBox(range.first)
                popup = ChordPopup(
                    chord = display.chords[index],
                    offset = textOrigin - rootOrigin + Offset(box.left, box.bottom),
                )
            }

            val annotated = remember(display, linkStyles) {
                buildAnnotatedString {
                    append(display.text)
                    display.chordRanges.forEachIndexed { index, range ->
                        addLink(
                            LinkAnnotation.Clickable(
                                tag = index.toString(),
                                styles = linkStyles,
                                linkInteractionListener = { showChordPopup(index) },
                            ),
                            range.first,
                            range.last + 1,
                        )
                    }
                }
            }
            val verticalScrollState = rememberScrollState(initial = state.chartScrollY)
            val horizontalScrollState = rememberScrollState(initial = state.chartScrollX)
            LaunchedEffect(verticalScrollState) {
                snapshotFlow { verticalScrollState.value }.collect { state.chartScrollY = it }
            }
            LaunchedEffect(horizontalScrollState) {
                snapshotFlow { horizontalScrollState.value }.collect { state.chartScrollX = it }
            }
            val noteNamingForActions = state.noteNaming ?: NoteNaming.English
            val chordActions = remember(display, noteNamingForActions) {
                // One action per distinct chord name (first occurrence wins):
                // a long song would otherwise present 100+ duplicate labels.
                val seen = HashSet<String>()
                display.chords.mapIndexedNotNull { index, chord ->
                    val label = chord.toPrintableString(noteNamingForActions)
                    if (!seen.add(label)) {
                        null
                    } else {
                        CustomAccessibilityAction(label = label) {
                            showChordPopup(index)
                            true
                        }
                    }
                }
            }
            Text(
                text = annotated,
                color = foreground,
                fontFamily = FontFamily.Monospace,
                fontSize = state.textSizeSp.sp,
                lineHeight = (state.textSizeSp * 1.4f).sp,
                softWrap = false,
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { customActions = chordActions }
                    .verticalScroll(verticalScrollState)
                    .horizontalScroll(horizontalScrollState)
                    .padding(16.dp)
                    .onGloballyPositioned { textOrigin = it.localToWindow(Offset.Zero) },
                onTextLayout = { layoutResult = it },
            )
            val maxHorizontalScroll = horizontalScrollState.maxValue
            if (maxHorizontalScroll > 0 && chartWidthPx > 0) {
                val trackWidthPx = (chartWidthPx - with(density) { 32.dp.roundToPx() }).coerceAtLeast(1)
                val viewportFraction = (chartWidthPx.toFloat() / (chartWidthPx + maxHorizontalScroll))
                    .coerceIn(0f, 1f)
                val thumbWidthPx = (trackWidthPx * viewportFraction)
                    .coerceAtLeast(with(density) { 24.dp.toPx() })
                    .coerceAtMost(trackWidthPx.toFloat())
                val scrollFraction = horizontalScrollState.value.toFloat() / maxHorizontalScroll
                val thumbOffsetPx = ((trackWidthPx - thumbWidthPx) * scrollFraction)
                    .roundToInt()
                    .coerceAtLeast(0)
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(foreground.copy(alpha = 0.22f), MaterialTheme.shapes.extraSmall),
                ) {
                    Box(
                        Modifier
                            .offset { IntOffset(thumbOffsetPx, 0) }
                            .width(with(density) { thumbWidthPx.toDp() })
                            .fillMaxHeight()
                            .background(foreground.copy(alpha = 0.65f), MaterialTheme.shapes.extraSmall),
                    )
                }
            }
        }

            if (!showSidePane) {
        popup?.let { current ->
            val popupWidthPx = with(density) { 280.dp.roundToPx() }
            val popupHeightPx = with(density) { 220.dp.roundToPx() }
            val x = current.offset.x.roundToInt()
                .coerceIn(0, (boxSize.width - popupWidthPx).coerceAtLeast(0))
            val desiredY = current.offset.y.roundToInt()
            val y = if (desiredY + popupHeightPx > boxSize.height) {
                (desiredY - popupHeightPx).coerceAtLeast(0)
            } else {
                desiredY
            }
            Popup(
                offset = IntOffset(x, y),
                onDismissRequest = { popup = null },
                properties = PopupProperties(focusable = true),
            ) {
                ChordPopupContent(
                    chord = current.chord,
                    noteNaming = state.noteNaming ?: NoteNaming.English,
                )
            }
        }
            }
            }
            if (showSidePane) {
                popup?.let { current ->
                    ChordDetailsPane(
                        chord = current.chord,
                        noteNaming = state.noteNaming ?: NoteNaming.English,
                        onClose = { popup = null },
                        modifier = Modifier.width(320.dp).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChordDetailsPane(
    chord: Chord,
    noteNaming: NoteNaming,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = chord.toPrintableString(noteNaming),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                TooltipIconButton(
                    label = stringResource(R.string.close),
                    onClick = onClose,
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null)
                }
            }
            Spacer(Modifier.height(8.dp))
            ChordDiagramList(
                chord = chord,
                noteNaming = noteNaming,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        }
    }
}

private data class ChordPopup(val chord: Chord, val offset: Offset)

@Composable
private fun ChordPopupContent(chord: Chord, noteNaming: NoteNaming) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.width(280.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = chord.toPrintableString(noteNaming),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            ChordDiagramList(
                chord = chord,
                noteNaming = noteNaming,
                modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
            )
        }
    }
}

@Composable
private fun FindChordsDialogs(state: FindChordsUiState, callbacks: FindChordsCallbacks) {
    when (val dialog = state.dialog) {
        MainDialog.UnsavedChanges -> AlertDialog(
            onDismissRequest = callbacks::onDialogDismiss,
            title = { Text(stringResource(R.string.unsaved_chart_title)) },
            text = { Text(stringResource(R.string.unsaved_chart_message)) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = callbacks::onDialogDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                    TextButton(onClick = callbacks::onUnsavedDiscard) {
                        Text(stringResource(R.string.discard))
                    }
                    TextButton(onClick = callbacks::onUnsavedSave) {
                        Text(stringResource(R.string.save))
                    }
                }
            },
        )

        is MainDialog.Intro -> AlertDialog(
            onDismissRequest = callbacks::onIntroConfirmed,
            title = { Text(stringResource(R.string.first_run_title)) },
            text = {
                Text(
                    text = dialog.message,
                    modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                TextButton(onClick = callbacks::onIntroConfirmed) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        )

        is MainDialog.ConfirmChart -> {
            var text by remember(dialog) { mutableStateOf(dialog.text) }
            AlertDialog(
                onDismissRequest = callbacks::onDialogDismiss,
                title = {
                    Text(stringResource(if (dialog.editMode) R.string.edit_chords else R.string.confirm_chordchart))
                },
                text = {
                    Column {
                        Text(
                            text = stringResource(
                                if (dialog.editMode) R.string.edit_chords_hint
                                else R.string.confirm_chords_hint
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                            minLines = 8,
                            maxLines = 12,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { callbacks.onConfirmChart(text) }) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = callbacks::onDialogDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
            )
        }

        is MainDialog.SaveFile -> {
            var text by remember(dialog) { mutableStateOf(dialog.suggestedName) }
            AlertDialog(
                onDismissRequest = callbacks::onDialogDismiss,
                title = { Text(stringResource(R.string.save_file)) },
                text = {
                    Column {
                        Text(stringResource(R.string.enter_filename))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (dialog.invalid) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.enter_good_filename),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { callbacks.onSaveFile(text) }) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = callbacks::onDialogDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
            )
        }

        is MainDialog.OverwriteFile -> AlertDialog(
            onDismissRequest = callbacks::onDialogDismiss,
            title = { Text(stringResource(R.string.overwrite_file_title)) },
            text = { Text(stringResource(R.string.overwrite_file)) },
            confirmButton = {
                TextButton(onClick = { callbacks.onOverwriteFile(dialog.filename) }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = callbacks::onDialogDismiss) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )

        is MainDialog.OpenFile -> AlertDialog(
            onDismissRequest = callbacks::onDialogDismiss,
            title = { Text(stringResource(R.string.open_file)) },
            text = {
                if (dialog.filenames.isEmpty()) {
                    Text(stringResource(R.string.no_files_to_open))
                } else {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.sort_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FilterChip(
                                selected = !dialog.sortedByDate,
                                onClick = {
                                    if (dialog.sortedByDate) callbacks.onToggleOpenFileSort()
                                },
                                label = { Text(stringResource(R.string.sort_az)) },
                            )
                            FilterChip(
                                selected = dialog.sortedByDate,
                                onClick = {
                                    if (!dialog.sortedByDate) callbacks.onToggleOpenFileSort()
                                },
                                label = { Text(stringResource(R.string.sort_by_date)) },
                            )
                        }
                        LazyColumn(Modifier.heightIn(max = 400.dp)) {
                            itemsIndexed(dialog.filenames) { index, filename ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = index == dialog.selected,
                                            role = Role.RadioButton,
                                            onClick = { callbacks.onSelectOpenFile(index) },
                                        )
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(selected = index == dialog.selected, onClick = null)
                                    Column(Modifier.padding(start = 12.dp)) {
                                        Text(chartTitleFromFilename(filename))
                                        Text(
                                            text = dialog.modifiedDates.getOrElse(index) { "" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = callbacks::onMenuManageFiles,
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(stringResource(R.string.manage_saved_files))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = dialog.selected in dialog.filenames.indices,
                    onClick = { callbacks.onOpenFile(dialog.filenames[dialog.selected]) },
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = callbacks::onDialogDismiss) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )

        is MainDialog.DeleteFiles -> {
            var checked by remember(dialog) { mutableStateOf(dialog.checked.copyOf()) }
            AlertDialog(
                onDismissRequest = callbacks::onDialogDismiss,
                title = { Text(stringResource(R.string.manage_saved_files)) },
                text = {
                    Column {
                        if (dialog.filenames.isEmpty()) {
                            Text(stringResource(R.string.no_saved_files))
                        } else {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(onClick = callbacks::onDeleteAllFiles) {
                                    Text(stringResource(R.string.delete_all))
                                }
                            }
                            Text(
                                stringResource(
                                    if (checked.any { it }) R.string.select_files_to_delete
                                    else R.string.select_at_least_one_file
                                )
                            )
                        }
                        LazyColumn(Modifier.heightIn(max = 400.dp)) {
                            itemsIndexed(dialog.filenames) { index, filename ->
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .selectable(
                                                selected = checked[index],
                                                role = Role.Checkbox,
                                                onClick = {
                                                    checked = checked.copyOf().also { it[index] = !it[index] }
                                                },
                                            )
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = checked[index],
                                            onCheckedChange = null,
                                        )
                                    Text(
                                        chartTitleFromFilename(filename),
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = checked.any { it },
                        onClick = { callbacks.onDeleteFiles(checked) },
                    ) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = callbacks::onDialogDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
            )
        }

        is MainDialog.ConfirmDelete -> {
            val count = dialog.checked.count { it }
            AlertDialog(
                onDismissRequest = callbacks::onDialogDismiss,
                title = { Text(stringResource(R.string.delete_saved_file)) },
                text = { Text(stringResource(R.string.are_you_sure, count)) },
                confirmButton = {
                    TextButton(onClick = { callbacks.onConfirmDelete(dialog.checked) }) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = callbacks::onDialogDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
            )
        }

        is MainDialog.Transpose -> {
            var transpose by remember(dialog) { mutableStateOf(dialog.transpose) }
            var capo by remember(dialog) { mutableStateOf(dialog.capo) }
            AlertDialog(
                onDismissRequest = callbacks::onDialogDismiss,
                title = { Text(stringResource(R.string.transpose)) },
                text = {
                    Column {
                        Text(stringResource(R.string.transpose_title), style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = transpose.toFloat(),
                            onValueChange = { transpose = it.roundToInt() },
                            valueRange = DialogHelper.TRANSPOSE_MIN.toFloat()..DialogHelper.TRANSPOSE_MAX.toFloat(),
                            steps = DialogHelper.TRANSPOSE_MAX - DialogHelper.TRANSPOSE_MIN - 1,
                        )
                        Text(formatSigned(transpose), Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.capo_title), style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = capo.toFloat(),
                            onValueChange = { capo = it.roundToInt() },
                            valueRange = DialogHelper.CAPO_MIN.toFloat()..DialogHelper.CAPO_MAX.toFloat(),
                            steps = DialogHelper.CAPO_MAX - DialogHelper.CAPO_MIN - 1,
                        )
                        Text(formatSigned(capo), Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Text(
                            stringResource(R.string.capo_explanation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                transpose = 0
                                capo = 0
                            },
                            enabled = transpose != 0 || capo != 0,
                        ) {
                            Text(stringResource(R.string.reset_to_zero))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { callbacks.onTranspose(capo, transpose) }) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = callbacks::onDialogDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
            )
        }

        null -> Unit
    }

    state.progress?.let { progress ->
        Dialog(onDismissRequest = {}) {
            Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 6.dp) {
                Column(
                    Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(progress.titleRes), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(progress.messageRes), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun formatSigned(value: Int): String = if (value > 0) "+$value" else value.toString()
