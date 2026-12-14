package org.handmadeideas.chordreader

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.handmadeideas.chordreader.helper.ThemeHelper
import org.handmadeideas.chordreader.ui.about.AboutScreen
import org.handmadeideas.chordreader.ui.theme.ChordReaderTheme

class AboutActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ThemeHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChordReaderTheme {
                AboutScreen(onBack = { finish() })
            }
        }
    }
}
