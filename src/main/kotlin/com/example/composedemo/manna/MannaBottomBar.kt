package com.example.composedemo.manna

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
    NavigationBar {
        NavigationBarItem(
            selected = activeScreen is ActiveScreen.Reader,
            onClick = onSelectRead,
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
            label = { Text("Read") },
        )
        NavigationBarItem(
            selected = activeScreen is ActiveScreen.Highlights,
            onClick = onSelectHighlights,
            icon = {
                Icon(
                    imageVector = if (activeScreen is ActiveScreen.Highlights) {
                        Icons.Rounded.Filled.Highlight
                    } else {
                        Icons.Rounded.Highlight
                    },
                    contentDescription = null,
                )
            },
            label = { Text("Highlights") },
        )
        NavigationBarItem(
            selected = activeScreen is ActiveScreen.Settings,
            onClick = onSelectSettings,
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
            label = { Text("Settings") },
        )
    }
}
