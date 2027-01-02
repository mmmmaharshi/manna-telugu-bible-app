package com.maharshi.mannabible.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.DarkMode
import io.github.hlcaptain.symbols.material.rounded.vectors.Info
import io.github.hlcaptain.symbols.material.rounded.vectors.LightMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    verseFontSize: Float,
    onVerseFontSizeChange: (Float) -> Unit,
    onOpenAbout: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Scaffold(
        topBar = {
            MannaTopAppBar(
                title = "సెట్టింగులు",
                subtitle = "రూపం మరియు పఠనం",
                actions = {
                    MannaTopAppBarButton(
                        icon = Icons.Rounded.Info,
                        contentDescription = "గురించి",
                        onClick = onOpenAbout,
                    )
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeading("పఠన రూపం")
            MannaCard {
                ListItem(
                    modifier =
                        Modifier.toggleable(
                            value = darkTheme,
                            role = Role.Switch,
                            onValueChange = { enabled ->
                                haptic.performHapticFeedback(
                                    if (enabled) {
                                        HapticFeedbackType.ToggleOn
                                    } else {
                                        HapticFeedbackType.ToggleOff
                                    },
                                )
                                onDarkThemeChange(enabled)
                            },
                        ),
                    leadingContent = {
                        Icon(
                            imageVector =
                                if (darkTheme) {
                                    Icons.Rounded.Filled.DarkMode
                                } else {
                                    Icons.Rounded.LightMode
                                },
                            contentDescription = null,
                        )
                    },
                    content = {
                        Text("డార్క్ థీమ్", style = MaterialTheme.typography.titleMediumEmphasized)
                    },
                    supportingContent = {
                        Text("చదవడానికి డార్క్ నేపథ్యాన్ని ఉపయోగించండి")
                    },
                    trailingContent = {
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = null,
                        )
                    },
                )
            }
            MannaCard {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "వచనాల పాఠ్య పరిమాణం",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${verseFontSize.roundToInt()} sp",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Text(
                        text = "వచన పాఠ్యానికి మాత్రమే వర్తిస్తుంది",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    val sliderState =
                        rememberSliderState(
                            value = verseFontSize,
                            steps = VERSE_FONT_SIZE_STEPS,
                            trackRange = MIN_VERSE_FONT_SIZE..MAX_VERSE_FONT_SIZE,
                        )
                    Slider(
                        state = sliderState,
                        onValueChange = { value ->
                            val normalized = normalizeVerseFontSize(value)
                            sliderState.value = normalized
                            onVerseFontSizeChange(normalized)
                        },
                        modifier =
                            Modifier.semantics {
                                contentDescription = "వచనాల పాఠ్య పరిమాణం"
                                stateDescription = "${verseFontSize.roundToInt()} sp"
                            },
                    )
                }
            }
        }
    }
}
