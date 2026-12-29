/*
 * Copyright (C) 2026 OuterTune Project
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.dd3boh.outertune.desktop

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** How far the tab bar's blur reaches behind it, in pixels. */
private val BLUR_RADIUS = 32f

/** Height of the bottom tab bar. */
private val TAB_BAR_HEIGHT = 70.dp

/** The three tabs, in order. */
private val TABS = listOf(
    TabItem(label = "Equaliser", icon = OuterTuneIcons.equalizer),
    TabItem(label = "Compressor", icon = OuterTuneIcons.tune),
    TabItem(label = "Settings", icon = OuterTuneIcons.settings),
)

private data class TabItem(val label: String, val icon: ImageVector)

/**
 * Bottom tab bar for the equaliser: Equaliser, Compressor, Settings.
 *
 * Sits at the bottom of [NowPlayingScreen], above the mini player. The content for whichever tab
 * is chosen fills the space above it, scrolling on its own. With [liquidGlass] on, blur and a
 * translucent pane sit behind the controls so the cover shows through.
 *
 * The tab bar itself is always visible while this composable is in composition; the caller decides
 * whether to show it at all via [settings.eqBottomTabs].
 */
@Composable
fun EqBottomTabs(
    equalizer: Equalizer,
    compressor: Compressor,
    eqStore: EqStore,
    timeStretch: TimeStretch?,
    colourByValue: Boolean,
    onColour: Color,
    balance: Balance?,
    spectrum: VisualizerTap?,
    playedFrames: () -> Long,
    settings: Settings,
    onClose: () -> Unit,
) {
    val liquidGlass = settings.eqBottomTabLiquidGlass
    var selectedTab by remember { mutableStateOf(0) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (liquidGlass) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF121212).copy(alpha = 0.55f),
                            Color(0xFF0A0A0A).copy(alpha = 0.80f),
                        ),
                    )
                } else {
                    Color(0xFF1A1A1A)
                },
            )
            .then(if (liquidGlass) Modifier.blur(BLUR_RADIUS) else Modifier)
            .verticalScroll(scrollState),
    ) {
        // Content for the selected tab.
        when (selectedTab) {
            0 -> EqTabContent(
                equalizer = equalizer,
                compressor = compressor,
                eqStore = eqStore,
                timeStretch = timeStretch,
                colourByValue = colourByValue,
                onColour = onColour,
                balance = balance,
                spectrum = spectrum,
                playedFrames = playedFrames,
            )
            1 -> CompressorTabContent(
                compressor = compressor,
                accent = onColour,
                onColour = onColour,
            )
            2 -> EqSettingsTabContent(
                eqStore = eqStore,
                settings = settings,
                onColour = onColour,
            )
        }

        Spacer(modifier = Modifier.height(TAB_BAR_HEIGHT + 8.dp))
    }

    // The tab bar itself, pinned to the bottom edge.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(TAB_BAR_HEIGHT)
            .align(Alignment.BottomCenter)
            .background(
                if (liquidGlass) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF1A1A1A).copy(alpha = 0.45f),
                            Color(0xFF0A0A0A).copy(alpha = 0.65f),
                        ),
                    )
                } else {
                    Color(0xFF1A1A1A)
                },
            )
            .then(if (liquidGlass) Modifier.blur(20.dp) else Modifier)
            .clip(RoundedCornerShape(0.dp)) // square bottom corners meet the window edge
            .zIndex(1f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TABS.forEachIndexed { index, tab ->
                BottomTab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    icon = tab.icon,
                    label = tab.label,
                    colour = onColour,
                )
            }
        }
    }
}

/** One tab in the bottom bar: an icon and a label, highlighted when selected. */
@Composable
private fun BottomTab(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    colour: Color,
) {
    val selectedColour = if (selected) colour else colour.copy(alpha = 0.5f)
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = selectedColour,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = selectedColour,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** Tab 0: the full equaliser panel - bands, presets, response graph. */
@Composable
private fun EqTabContent(
    equalizer: Equalizer,
    compressor: Compressor?,
    eqStore: EqStore,
    timeStretch: TimeStretch?,
    colourByValue: Boolean,
    onColour: Color,
    balance: Balance?,
    spectrum: VisualizerTap?,
    playedFrames: () -> Long,
) {
    EqualizerPanel(
        equalizer = equalizer,
        accent = onColour,
        onColour = onColour,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        timeStretch = timeStretch,
        compressor = null, // the compressor has its own tab; do not double it up
        colourByValue = colourByValue,
        store = eqStore,
        balance = balance,
        spectrum = spectrum,
        playedFrames = playedFrames,
    )
}

/** Tab 1: compressor dials - threshold, ratio, attack, release, makeup, plus a gain meter. */
@Composable
private fun CompressorTabContent(
    compressor: Compressor,
    accent: Color,
    onColour: Color,
) {
    var enabled by remember { mutableStateOf(compressor.enabled) }
    var threshold by remember { mutableStateOf(compressor.thresholdDb) }
    var ratio by remember { mutableStateOf(compressor.ratio) }
    var attack by remember { mutableStateOf(compressor.attackMs) }
    var release by remember { mutableStateOf(compressor.releaseMs) }
    var makeup by remember { mutableStateOf(compressor.makeupGainDb) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        PanelHeader(title = "Compressor", onColour = onColour) {
            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    compressor.enabled = it
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = accent,
                    checkedThumbColor = accent,
                ),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Gain reduction meter.
        var shown by remember { mutableStateOf(0f) }
        LaunchedEffect(compressor) {
            while (true) {
                withFrameMillis {
                    val now = -compressor.currentReductionDb
                    shown = if (now > shown) now else shown + (now - shown) * 0.25f
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(onColour.copy(alpha = 0.15f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((shown / 24f).coerceIn(0f, 1f))
                        .height(8.dp)
                        .background(accent),
                )
            }
            Text(
                text = "-%.1f dB".format(shown),
                style = MaterialTheme.typography.labelSmall,
                color = onColour.copy(alpha = 0.7f),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Six dials as sliders, two rows of three.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            CompSliderRow(
                label = "Threshold",
                value = threshold,
                onChange = { threshold = it; compressor.thresholdDb = it },
                range = Compressor.MIN_THRESHOLD_DB..Compressor.MAX_THRESHOLD_DB,
                format = { "%.1f dB".format(it) },
                accent = accent,
                onColour = onColour,
            )
            CompSliderRow(
                label = "Ratio",
                value = ratio,
                onChange = { ratio = it; compressor.ratio = it },
                range = Compressor.MIN_RATIO..Compressor.MAX_RATIO,
                format = { "%.1f:1".format(it) },
                accent = accent,
                onColour = onColour,
            )
            CompSliderRow(
                label = "Attack",
                value = attack,
                onChange = { attack = it; compressor.attackMs = it },
                range = Compressor.MIN_ATTACK_MS..Compressor.MAX_ATTACK_MS,
                format = { if (it < 10f) "%.1f ms".format(it) else "%.0f ms".format(it) },
                accent = accent,
                onColour = onColour,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            CompSliderRow(
                label = "Release",
                value = release,
                onChange = { release = it; compressor.releaseMs = it },
                range = Compressor.MIN_RELEASE_MS..Compressor.MAX_RELEASE_MS,
                format = { "%.0f ms".format(it) },
                accent = accent,
                onColour = onColour,
            )
            CompSliderRow(
                label = "Makeup",
                value = makeup,
                onChange = { makeup = it; compressor.makeupGainDb = it },
                range = Compressor.MIN_MAKEUP_DB..Compressor.MAX_MAKEUP_DB,
                format = { "+%.1f dB".format(it) },
                accent = accent,
                onColour = onColour,
            )
            Spacer(modifier = Modifier.width(0.dp)) // keep three-cell alignment
        }

        Text(
            text = "Threshold, ratio, attack, release and makeup gain - the same dials as the phone's compressor section.",
            style = MaterialTheme.typography.bodySmall,
            color = onColour.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

/** One slider row inside the compressor tab. */
@Composable
private fun CompSliderRow(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    accent: Color,
    onColour: Color,
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = onColour.copy(alpha = 0.7f),
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                activeTrackColor = accent,
                inactiveTrackColor = onColour.copy(alpha = 0.18f),
                thumbColor = accent,
            ),
            modifier = Modifier.width(110.dp),
        )
        Text(
            text = format(value),
            style = MaterialTheme.typography.labelSmall,
            color = onColour,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Tab 2: EQ settings - bypass, limiter, preamp, volume, spectrum, balance. */
@Composable
private fun EqSettingsTabContent(
    eqStore: EqStore,
    settings: Settings,
    onColour: Color,
) {
    var bypass by remember { mutableStateOf(!eqStore.enabled) }
    var cutMakeup by remember { mutableStateOf(settings.eqCutMakeup) }
    var spectrum by remember { mutableStateOf(settings.eqSpectrum) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        PanelHeader(title = "Settings", onColour = onColour)

        Spacer(modifier = Modifier.height(16.dp))

        // Master bypass.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Switch(
                checked = !bypass,
                onCheckedChange = {
                    bypass = it
                    eqStore.enabled = it
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Color(0xFF0F6FF0),
                    checkedThumbColor = Color(0xFF3D8BF8),
                ),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Equaliser on",
                style = MaterialTheme.typography.bodyMedium,
                color = onColour,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cut makeup.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Switch(
                checked = cutMakeup,
                onCheckedChange = {
                    cutMakeup = it
                    settings.eqCutMakeup = it
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Color(0xFF0F6FF0),
                    checkedThumbColor = Color(0xFF3D8BF8),
                ),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Turn up for cuts",
                style = MaterialTheme.typography.bodyMedium,
                color = onColour,
            )
            Text(
                text = "(boosts only: headroom instead)",
                style = MaterialTheme.typography.bodySmall,
                color = onColour.copy(alpha = 0.6f),
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Spectrum behind the curve.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Switch(
                checked = spectrum,
                onCheckedChange = {
                    spectrum = it
                    settings.eqSpectrum = it
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Color(0xFF0F6FF0),
                    checkedThumbColor = Color(0xFF3D8BF8),
                ),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Live spectrum behind curve",
                style = MaterialTheme.typography.bodyMedium,
                color = onColour,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Balance",
            style = MaterialTheme.typography.labelMedium,
            color = onColour.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Slider(
            value = eqStore.balance,
            onValueChange = { eqStore.balance = it },
            valueRange = -1f..1f,
            colors = SliderDefaults.colors(
                activeTrackColor = Color(0xFF0F6FF0),
                inactiveTrackColor = onColour.copy(alpha = 0.18f),
                thumbColor = Color(0xFF0F6FF0),
            ),
        )
        Text(
            text = "L %.0f  Centre  R %.0f".format(
                (eqStore.balance * -100).coerceAtLeast(0),
                (eqStore.balance * 100).coerceAtLeast(0),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = onColour.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 4.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "The bottom tab bar stays here. Turn it off in Settings > Equaliser to go back to the top overlay.",
            style = MaterialTheme.typography.bodySmall,
            color = onColour.copy(alpha = 0.5f),
        )
    }
}
