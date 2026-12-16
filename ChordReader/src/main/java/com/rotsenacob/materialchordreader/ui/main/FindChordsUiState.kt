package com.rotsenacob.materialchordreader.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import com.rotsenacob.materialchordreader.R
import com.rotsenacob.materialchordreader.chords.Chord
import com.rotsenacob.materialchordreader.chords.NoteNaming
import com.rotsenacob.materialchordreader.data.ColorScheme
import com.rotsenacob.materialchordreader.data.SearchEngine

enum class MainMode { Searching, Viewing }

data class ChordDisplay(
    val text: String,
    val chordRanges: List<IntRange>,
    val chords: List<Chord>,
)

sealed interface MainDialog {
    object UnsavedChanges : MainDialog
    data class Intro(val message: AnnotatedString) : MainDialog
    data class ConfirmChart(val editMode: Boolean, val text: String) : MainDialog
    data class SaveFile(val suggestedName: String, val invalid: Boolean = false) : MainDialog
    data class OverwriteFile(val filename: String) : MainDialog
    data class OpenFile(
        val filenames: List<String>,
        val selected: Int,
        val sortedByDate: Boolean,
    ) : MainDialog
    data class DeleteFiles(
        val filenames: List<String>,
        val checked: BooleanArray,
    ) : MainDialog
    data class ConfirmDelete(
        val filenames: List<String>,
        val checked: BooleanArray,
    ) : MainDialog
    data class Transpose(val capo: Int, val transpose: Int) : MainDialog
}

data class ProgressState(val titleRes: Int, val messageRes: Int)

data class SnackbarEvent(
    val id: Long,
    val messageRes: Int,
    val messageArg: String? = null,
    val actionLabelRes: Int? = null,
)

class FindChordsUiState {
    var mode by mutableStateOf(MainMode.Searching)
    var filename by mutableStateOf<String?>(null)
    var viewingTitle by mutableStateOf<String?>(null)
    var chartDirty by mutableStateOf(false)
    var recentCharts by mutableStateOf<List<String>>(emptyList())
    var searchText by mutableStateOf("")
    var suggestions by mutableStateOf<List<String>>(emptyList())
    var webVisible by mutableStateOf(false)
    var loading by mutableStateOf(false)
    var infoVisible by mutableStateOf(true)
    var messageRes by mutableStateOf(R.string.find_chords_intro_message)
    var messageClickable by mutableStateOf(false)
    var loadFailed by mutableStateOf(false)
    var chordDisplay by mutableStateOf<ChordDisplay?>(null)
    var dialog by mutableStateOf<MainDialog?>(null)
    var progress by mutableStateOf<ProgressState?>(null)
    var colorScheme by mutableStateOf<ColorScheme?>(null)
    var textSizeSp by mutableStateOf(16f)
    var textSizeIndex by mutableStateOf(2)
    var chartScrollY by mutableStateOf(0)
    var chartScrollX by mutableStateOf(0)
    var noteNaming by mutableStateOf<NoteNaming?>(null)
    var searchEngine by mutableStateOf(SearchEngine.Google)
    var webCanGoBack by mutableStateOf(false)
    var snackbarEvent by mutableStateOf<SnackbarEvent?>(null)
    /** Deleted files awaiting possible Undo, keyed by SnackbarEvent id. */
    var pendingDeletedFiles by mutableStateOf<Map<Long, List<Pair<String, String>>>>(emptyMap())
}

fun chartTitleFromFilename(filename: String): String {
    val trimmed = filename.trim()
    val withoutExtension = if (trimmed.endsWith(".txt", ignoreCase = true)) {
        trimmed.dropLast(4)
    } else {
        trimmed
    }
    return withoutExtension.replace('_', ' ').trim().ifEmpty { trimmed }
}
