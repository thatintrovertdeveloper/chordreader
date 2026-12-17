package com.rotsenacob.materialchordreader.ui.about

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.rotsenacob.materialchordreader.R
import com.rotsenacob.materialchordreader.helper.PackageHelper
import com.rotsenacob.materialchordreader.ui.common.TooltipIconButton
import com.rotsenacob.materialchordreader.ui.theme.ChordReaderTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val backLabel = stringResource(R.string.back)
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)

    val html = remember(context, privacyPolicyUrl) {
        val raw = context.resources.openRawResource(R.raw.about_body)
            .bufferedReader()
            .use { it.readText() }
        String.format(raw, PackageHelper.getVersionName(context), privacyPolicyUrl)
    }

    val css = remember(colors) {
        val textColor = colors.onSurface.toArgb().toCssColor()
        val linkColor = colors.primary.toArgb().toCssColor()
        val dividerColor = colors.outline.toArgb().toCssColor()
        """
        <style>
        body{font-family:sans-serif;line-height:1.5;padding:8px 16px 24px;background:transparent;color:$textColor;}
        a{color:$linkColor;}
        hr{border:0;border-top:1px solid $dividerColor;margin:20px 0;}
        ul{padding-left:20px;}
        </style>
        """.trimIndent()
    }

    var loading by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_chord_reader)) },
                navigationIcon = {
                    TooltipIconButton(
                        label = backLabel,
                        onClick = onBack,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            AndroidView(
                modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth().fillMaxHeight(),
                factory = { webViewContext ->
                    WebView(webViewContext).apply {
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                                if (url.startsWith("http") || url.startsWith("mailto") || url.startsWith("market")) {
                                    webViewContext.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    )
                                    return true
                                }
                                return false
                            }

                            override fun onPageFinished(view: WebView, url: String) {
                                super.onPageFinished(view, url)
                                loading = false
                            }
                        }
                        loadDataWithBaseURL(null, css + html, "text/html", "utf-8", null)
                    }
                },
            )
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 32.dp)
                )
            }
        }
    }
}

private fun Int.toCssColor(): String = String.format("#%06X", 0xFFFFFF and this)

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    ChordReaderTheme {
        AboutScreen(onBack = {})
    }
}
