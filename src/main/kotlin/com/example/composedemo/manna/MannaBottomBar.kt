package com.example.composedemo.manna

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
    highlightCount: Int,
    onSelectRead: () -> Unit,
    onSelectHighlights: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    ShortNavigationBar {
        ShortNavigationBarItem(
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
            label = { Text("చదవండి") },
        )
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Highlights,
            onClick = onSelectHighlights,
            icon = {
                BadgedBox(
                    badge = {
                        if (highlightCount > 0) {
                            Badge {
                                Text(if (highlightCount > 99) "99+" else highlightCount.toString())
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (activeScreen is ActiveScreen.Highlights) {
                            Icons.Rounded.Filled.Highlight
                        } else {
                            Icons.Rounded.Highlight
                        },
                        contentDescription = null,
                    )
                }
            },
            label = { Text("హైలైట్లు") },
        )
        ShortNavigationBarItem(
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
            label = { Text("సెట్టింగ్‌లు") },
        )
    }
}
