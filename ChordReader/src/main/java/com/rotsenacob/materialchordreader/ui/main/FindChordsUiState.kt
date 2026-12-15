package org.handmadeideas.chordreader.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import org.handmadeideas.chordreader.R
import org.handmadeideas.chordreader.chords.Chord
import org.handmadeideas.chordreader.chords.NoteNaming
import org.handmadeideas.chordreader.data.ColorScheme
import org.handmadeideas.chordreader.data.SearchEngine

enum class MainMode { Searching, Viewing }

data class ChordDisplay(
    val text: String,
    val chordRanges: List<IntRange>,
    val chords: List<Chord>,
)

sealed interface MainDialog {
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

class FindChordsUiState {
    var mode by mutableStateOf(MainMode.Searching)
    var filename by mutableStateOf<String?>(null)
    var searchText by mutableStateOf("")
    var suggestions by mutableStateOf<List<String>>(emptyList())
    var webVisible by mutableStateOf(false)
    var loading by mutableStateOf(false)
    var infoVisible by mutableStateOf(true)
    var messageRes by mutableStateOf(R.string.find_chords_intro_message)
    var messageClickable by mutableStateOf(false)
    var chordDisplay by mutableStateOf<ChordDisplay?>(null)
    var dialog by mutableStateOf<MainDialog?>(null)
    var progress by mutableStateOf<ProgressState?>(null)
    var colorScheme by mutableStateOf<ColorScheme?>(null)
    var textSizeSp by mutableStateOf(16f)
    var noteNaming by mutableStateOf<NoteNaming?>(null)
    var searchEngine by mutableStateOf(SearchEngine.Google)
    var webCanGoBack by mutableStateOf(false)
}
