// Settings: theme (AMOLED / Dark / Light) and list style (numbers / bullets).
package dev.local.simplenotes.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.local.simplenotes.AppGraph
import dev.local.simplenotes.R
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.data.settings.ListStyle
import dev.local.simplenotes.data.settings.Style
import dev.local.simplenotes.data.settings.ThemeMode
import dev.local.simplenotes.ui.theme.HairlineDivider
import dev.local.simplenotes.ui.theme.LocalStyle
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.PanelBox
import dev.local.simplenotes.ui.theme.SectionLabel
import dev.local.simplenotes.ui.theme.SegmentedPills
import dev.local.simplenotes.ui.theme.TopIconButton
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TopIconButton(R.drawable.ic_back, "Back", onClick = onBack)
            Spacer(Modifier.height(0.dp))
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                color = colors.text,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Spacer(Modifier.height(32.dp))
        SectionLabel("APPEARANCE")
        Spacer(Modifier.height(8.dp))
        PanelBox(Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.text,
                    )
                if (LocalStyle.current.bracketed) {
                    // Mono settings rows: dotted leader before the value.
                    Box(
                        Modifier.weight(1f).height(24.dp).padding(horizontal = 8.dp)
                            .drawBehind {
                                var x = 2.dp.toPx()
                                while (x < size.width) {
                                    drawCircle(colors.secondary, radius = 1.dp.toPx(), center = Offset(x, size.height / 2))
                                    x += 8.dp.toPx()
                                }
                            },
                    )
                }
                    SegmentedPills(
                        options = listOf("AMOLED", "Dark", "Light"),
                        selectedIndex = settings.theme.ordinal,
                        onSelect = { index ->
                            scope.launch { AppGraph.settings.setTheme(ThemeMode.entries[index]) }
                        },
                    )
                }
                HairlineDivider(Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Style",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.text,
                    )
                if (LocalStyle.current.bracketed) {
                    // Mono settings rows: dotted leader before the value.
                    Box(
                        Modifier.weight(1f).height(24.dp).padding(horizontal = 8.dp)
                            .drawBehind {
                                var x = 2.dp.toPx()
                                while (x < size.width) {
                                    drawCircle(colors.secondary, radius = 1.dp.toPx(), center = Offset(x, size.height / 2))
                                    x += 8.dp.toPx()
                                }
                            },
                    )
                }
                    SegmentedPills(
                        options = Style.entries.map { it.label },
                        selectedIndex = settings.style.ordinal,
                        onSelect = { index ->
                            scope.launch { AppGraph.settings.setStyle(Style.entries[index]) }
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("LISTS")
        Spacer(Modifier.height(8.dp))
        PanelBox(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "List style",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.text,
                )
                if (LocalStyle.current.bracketed) {
                    // Mono settings rows: dotted leader before the value.
                    Box(
                        Modifier.weight(1f).height(24.dp).padding(horizontal = 8.dp)
                            .drawBehind {
                                var x = 2.dp.toPx()
                                while (x < size.width) {
                                    drawCircle(colors.secondary, radius = 1.dp.toPx(), center = Offset(x, size.height / 2))
                                    x += 8.dp.toPx()
                                }
                            },
                    )
                }
                SegmentedPills(
                    options = listOf("1. Numbers", "\u2022 Bullets"),
                    selectedIndex = if (settings.listStyle == ListStyle.Numbers) 0 else 1,
                    onSelect = { index ->
                        scope.launch {
                            AppGraph.settings.setListStyle(
                                if (index == 0) ListStyle.Numbers else ListStyle.Bullets
                            )
                        }
                    },
                )
            }
        }
    }
}
