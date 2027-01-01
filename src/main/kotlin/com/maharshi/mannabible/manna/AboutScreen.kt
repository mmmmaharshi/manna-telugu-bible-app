package com.maharshi.mannabible.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ArrowBack
import io.github.hlcaptain.symbols.material.rounded.vectors.Code
import io.github.hlcaptain.symbols.material.rounded.vectors.Link
import io.github.hlcaptain.symbols.material.rounded.vectors.OpenInNew
import io.github.hlcaptain.symbols.material.rounded.vectors.Person

private const val DEVELOPER_URL = "https://github.com/mmmmaharshi"
private const val BIBLE_DATABASE_URL = "https://github.com/godlytalias/Bible-Database"
private const val WORDPROJECT_URL = "https://www.wordproject.org"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    val openLink: (String) -> Unit = { url ->
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
        runCatching { uriHandler.openUri(url) }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onBack()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "సెట్టింగులకు తిరిగి వెళ్లండి",
                        )
                    }
                },
                title = {
                    Text(
                        text = "గురించి",
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                subtitle = {
                    Text(
                        text = "యాప్ మరియు మూలాలు",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AboutHeading("డెవలపర్")
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                ListItem(
                    onClick = { openLink(DEVELOPER_URL) },
                    leadingContent = {
                        Icon(Icons.Rounded.Person, contentDescription = null)
                    },
                    content = {
                        Text("Manohar Maharshi", style = MaterialTheme.typography.titleMediumEmphasized)
                    },
                    supportingContent = {
                        Text("GitHub: @mmmmaharshi")
                    },
                    trailingContent = {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                    },
                )
            }

            AboutHeading("బైబిల్ మూలాలు")
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        onClick = { openLink(BIBLE_DATABASE_URL) },
                        leadingContent = {
                            Icon(Icons.Rounded.Code, contentDescription = null)
                        },
                        content = {
                            Text(
                                text = "godlytalias/Bible-Database",
                                style = MaterialTheme.typography.titleMediumEmphasized,
                            )
                        },
                        supportingContent = {
                            Text("తెలుగు బైబిల్ డేటా మూలం · GPLv3")
                        },
                        trailingContent = {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        },
                    )
                    ListItem(
                        onClick = { openLink(WORDPROJECT_URL) },
                        leadingContent = {
                            Icon(Icons.Rounded.Link, contentDescription = null)
                        },
                        content = {
                            Text("Wordproject", style = MaterialTheme.typography.titleMediumEmphasized)
                        },
                        supportingContent = {
                            Text("మూల అనువాద మూలం · wordproject.org")
                        },
                        trailingContent = {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        },
                    )
                }
            }

            AboutHeading("లైసెన్స్")
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Text(
                    text = "ఈ యాప్‌లోని తెలుగు బైబిల్ డేటా godlytalias/Bible-Database నుండి తీసుకోబడింది. దీని మూలం Wordproject మరియు ఇది GNU General Public License v3 కింద విడుదల చేయబడింది. © 2015 Godly T.Alias.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .semantics { heading() },
    )
}
