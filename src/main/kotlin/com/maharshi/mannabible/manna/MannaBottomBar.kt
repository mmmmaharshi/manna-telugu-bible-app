package com.maharshi.mannabible.manna

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.InkMarker
import io.github.hlcaptain.symbols.material.rounded.vectors.MenuBook
import io.github.hlcaptain.symbols.material.rounded.vectors.Settings

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MannaBottomBar(
    activeScreen: ActiveScreen,
    onSelectRead: () -> Unit,
    onSelectHighlights: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    ShortNavigationBar {
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Reader,
            onClick = {
                if (activeScreen !is ActiveScreen.Reader) {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                }
                onSelectRead()
            },
            icon = {
                Icon(
                    imageVector = if (activeScreen is ActiveScreen.Reader) {
                        Icons.Rounded.Filled.MenuBook
                    } else {
                        Icons.Rounded.MenuBook
                    },
                    contentDescription = null,
                )
            },
            label = { Text("చదవండి") },
        )
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Highlights,
            onClick = {
                if (activeScreen !is ActiveScreen.Highlights) {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                }
                onSelectHighlights()
            },
            icon = {
                Icon(
                    imageVector = if (activeScreen is ActiveScreen.Highlights) {
                        Icons.Rounded.Filled.InkMarker
                    } else {
                        Icons.Rounded.InkMarker
                    },
                    contentDescription = null,
                )
            },
            label = { Text("హైలెట్లు") },
        )
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Settings,
            onClick = {
                if (activeScreen !is ActiveScreen.Settings) {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                }
                onSelectSettings()
            },
            icon = {
                Icon(
                    imageVector = if (activeScreen is ActiveScreen.Settings) {
                        Icons.Rounded.Filled.Settings
                    } else {
                        Icons.Rounded.Settings
                    },
                    contentDescription = null,
                )
            },
            label = { Text("సెట్టింగులు") },
        )
    }
}
