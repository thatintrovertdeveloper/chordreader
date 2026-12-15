package com.rotsenacob.materialchordreader

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rotsenacob.materialchordreader.helper.PreferenceHelper
import com.rotsenacob.materialchordreader.helper.ThemeHelper
import com.rotsenacob.materialchordreader.ui.settings.SettingsScreen
import com.rotsenacob.materialchordreader.ui.theme.ChordReaderTheme

class SettingsActivity : ComponentActivity() {

    private var noteNamingChanged = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ThemeHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChordReaderTheme {
                SettingsScreen(
                    onBack = { finishWithResult() },
                    onRecreate = { recreate() },
                    onNoteNamingChanged = { noteNamingChanged = true },
                )
            }
        }
    }

    private fun finishWithResult() {
        setResult(
            RESULT_OK,
            Intent().putExtra(EXTRA_NOTE_NAMING_CHANGED, noteNamingChanged),
        )
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        PreferenceHelper.clearCache()
    }

    companion object {
        const val EXTRA_NOTE_NAMING_CHANGED = "noteNamingChanged"
    }
}
