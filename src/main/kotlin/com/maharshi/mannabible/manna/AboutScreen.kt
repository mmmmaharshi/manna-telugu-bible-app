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
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ArrowBack
import io.github.hlcaptain.symbols.material.rounded.vectors.Code
import io.github.hlcaptain.symbols.material.rounded.vectors.Link
import io.github.hlcaptain.symbols.material.rounded.vectors.OpenInNew
import io.github.hlcaptain.symbols.material.rounded.vectors.Person
import kotlinx.coroutines.launch

private const val DEVELOPER_URL = "https://github.com/mmmmaharshi"
private const val BIBLE_DATABASE_URL = "https://github.com/godlytalias/Bible-Database"
private const val WORDPROJECT_URL = "https://www.wordproject.org"

private data class AboutLink(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val url: String,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val openLink: (String) -> Unit = { url ->
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
        val opened = runCatching { uriHandler.openUri(url) }.isSuccess
        if (!opened) {
            scope.launch {
                snackbarHostState.showSnackbar("లింక్ తెరవడం సాధ్యపడలేదు")
            }
        }
    }
    val developerLinks =
        listOf(
            AboutLink(
                icon = Icons.Rounded.Person,
                title = "Manohar Maharshi",
                subtitle = "GitHub: @mmmmaharshi",
                url = DEVELOPER_URL,
            ),
        )
    val sourceLinks =
        listOf(
            AboutLink(
                icon = Icons.Rounded.Code,
                title = "godlytalias/Bible-Database",
                subtitle = "తెలుగు బైబిల్ డేటా మూలం · GPLv3",
                url = BIBLE_DATABASE_URL,
            ),
            AboutLink(
                icon = Icons.Rounded.Link,
                title = "Wordproject",
                subtitle = "మూల అనువాద మూలం · wordproject.org",
                url = WORDPROJECT_URL,
            ),
        )
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MannaTopAppBar(
                title = "గురించి",
                subtitle = "యాప్ మరియు మూలాలు",
                navigationIcon = {
                    MannaTopAppBarButton(
                        icon = Icons.Rounded.ArrowBack,
                        contentDescription = "సెట్టింగులకు తిరిగి వెళ్లండి",
                        onClick = onBack,
                    )
                },
            )
        },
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
            SectionHeading("డెవలపర్")
            AboutLinksCard(developerLinks, openLink)

            SectionHeading("బైబిల్ మూలాలు")
            AboutLinksCard(sourceLinks, openLink)

            SectionHeading("లైసెన్స్")
            MannaCard {
                Text(
                    text =
                        "ఈ యాప్‌లోని తెలుగు బైబిల్ డేటా godlytalias/Bible-Database నుండి తీసుకోబడింది. " +
                            "దీని మూలం Wordproject మరియు ఇది GNU General Public License v3 కింద విడుదల చేయబడింది. " +
                            "© 2015 Godly T.Alias.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun AboutLinksCard(
    links: List<AboutLink>,
    onOpenLink: (String) -> Unit,
) {
    MannaCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            links.forEach { link ->
                ListItem(
                    onClick = { onOpenLink(link.url) },
                    leadingContent = {
                        Icon(link.icon, contentDescription = null)
                    },
                    content = {
                        Text(
                            text = link.title,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                        )
                    },
                    supportingContent = {
                        Text(link.subtitle)
                    },
                    trailingContent = {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                    },
                )
            }
        }
    }
}
