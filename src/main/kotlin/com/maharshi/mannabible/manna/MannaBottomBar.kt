package com.maharshi.mannabible.manna

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.Flare
import io.github.hlcaptain.symbols.material.rounded.vectors.MenuBook
import io.github.hlcaptain.symbols.material.rounded.vectors.Settings

private data class BottomBarTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MannaBottomBar(
    activeScreen: ActiveScreen,
    onSelectRead: () -> Unit,
    onSelectHighlights: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val tabs =
        listOf(
            BottomBarTab(
                label = "చదవండి",
                icon = Icons.Rounded.MenuBook,
                selectedIcon = Icons.Rounded.Filled.MenuBook,
                selected = activeScreen is ActiveScreen.Reader,
                onClick = onSelectRead,
            ),
            BottomBarTab(
                label = "హైలెట్లు",
                icon = Icons.Rounded.Flare,
                selectedIcon = Icons.Rounded.Filled.Flare,
                selected = activeScreen is ActiveScreen.Highlights,
                onClick = onSelectHighlights,
            ),
            BottomBarTab(
                label = "సెట్టింగులు",
                icon = Icons.Rounded.Settings,
                selectedIcon = Icons.Rounded.Filled.Settings,
                selected = activeScreen is ActiveScreen.Settings,
                onClick = onSelectSettings,
            ),
        )
    ShortNavigationBar {
        tabs.forEach { tab ->
            ShortNavigationBarItem(
                selected = tab.selected,
                onClick = {
                    if (!tab.selected) {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    }
                    tab.onClick()
                },
                icon = {
                    Icon(
                        imageVector =
                            if (tab.selected) {
                                tab.selectedIcon
                            } else {
                                tab.icon
                            },
                        contentDescription = null,
                    )
                },
                label = { Text(tab.label) },
            )
        }
    }
}
