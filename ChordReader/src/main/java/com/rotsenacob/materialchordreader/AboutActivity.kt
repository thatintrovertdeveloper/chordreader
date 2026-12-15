package com.rotsenacob.materialchordreader

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rotsenacob.materialchordreader.helper.ThemeHelper
import com.rotsenacob.materialchordreader.ui.about.AboutScreen
import com.rotsenacob.materialchordreader.ui.theme.ChordReaderTheme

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
