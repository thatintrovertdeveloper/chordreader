package com.rotsenacob.materialchordreader.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Width buckets matching the Material 3 window size classes.
 *
 * Uses the current window's configuration, so it also reacts to multi-window,
 * foldable posture changes and desktop window resizing.
 */
enum class WindowWidthClass {
    Compact,
    Medium,
    Expanded,
}

@Composable
fun rememberWindowWidthClass(): WindowWidthClass {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp < 600 -> WindowWidthClass.Compact
        widthDp < 840 -> WindowWidthClass.Medium
        else -> WindowWidthClass.Expanded
    }
}
