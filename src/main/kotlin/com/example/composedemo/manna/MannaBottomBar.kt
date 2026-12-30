package com.example.composedemo.manna

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.Highlight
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
    val readSelected = activeScreen is ActiveScreen.Reader
    val highlightsSelected = activeScreen is ActiveScreen.Highlights
    val settingsSelected = activeScreen is ActiveScreen.Settings
    ShortNavigationBar {
        ShortNavigationBarItem(
            selected = readSelected,
            onClick = onSelectRead,
            icon = {
                Icon(
                    imageVector = if (readSelected) {
                        Icons.Rounded.Filled.MenuBook
                    } else {
                        Icons.Rounded.MenuBook
                    },
                    contentDescription = null,
                )
            },
            label = { Text("Read") },
        )
        ShortNavigationBarItem(
            selected = highlightsSelected,
            onClick = onSelectHighlights,
            icon = {
                Icon(
                    imageVector = if (highlightsSelected) {
                        Icons.Rounded.Filled.Highlight
                    } else {
                        Icons.Rounded.Highlight
                    },
                    contentDescription = null,
                )
            },
            label = { Text("Highlights") },
        )
        ShortNavigationBarItem(
            selected = settingsSelected,
            onClick = onSelectSettings,
            icon = {
                Icon(
                    imageVector = if (settingsSelected) {
                        Icons.Rounded.Filled.Settings
                    } else {
                        Icons.Rounded.Settings
                    },
                    contentDescription = null,
                )
            },
            label = { Text("Settings") },
        )
    }
}
