/*
 * Copyright (C) 2026 OuterTune Project
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

@file:OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)

package com.dd3boh.outertune.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt

/** How far the tab bar's blur reaches behind it. */
private val BLUR_RADIUS = 32.dp

/** Height of the bottom tab bar. */
private val TAB_BAR_HEIGHT = 70.dp

/** The three tabs, in order. */
private val TABS = listOf(
    TabItem(label = "Equaliser", icon = OuterTuneIcons.equalizer),
    TabItem(label = "Compressor", icon = OuterTuneIcons.tune),
    TabItem(label = "Settings", icon = OuterTuneIcons.settings),
)

private data class TabItem(val label: String, val icon: ImageVector)

private fun Float.dbText(): String = if (this >= 0) "+${"%.1f".format(this)}dB" else "${"%.1f".format(this)}dB"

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

    // One Box owns both children: align() is a BoxScope member, so the bar can only pin
    // itself to the bottom edge from inside a Box that also holds the scrolling content.
    Box(modifier = Modifier.fillMaxSize()) {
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
                        SolidColor(Color(0xFF1A1A1A))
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
                        SolidColor(Color(0xFF1A1A1A))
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

/** Tab 1: full compressor panel - meters, transfer curve, wet/dry, stereo link, type. */
@Composable
private fun CompressorTabContent(
    compressor: Compressor,
    accent: Color,
    onColour: Color,
) {
    var enabled by remember { mutableStateOf(compressor.enabled) }
    var threshold by remember { mutableStateOf(compressor.thresholdDb) }
    var ratio by remember { mutableStateOf(compressor.ratio) }
    var knee by remember { mutableStateOf(2.0f) }
    var attack by remember { mutableStateOf(compressor.attackMs) }
    var release by remember { mutableStateOf(compressor.releaseMs) }
    var makeup by remember { mutableStateOf(compressor.makeupGainDb) }
    var autoMakeup by remember { mutableStateOf(false) }
    var sidechain by remember { mutableStateOf(false) }
    var sidechainFreq by remember { mutableStateOf(150f) }
    var wetDry by remember { mutableStateOf(100f) } // 100 = fully compressed
    var stereoLink by remember { mutableStateOf(true) }
    var compType by remember { mutableStateOf("VCA") } // VCA, FET, Optical

    // Meters — animated read of the compressor's live reduction
    var grMeter by remember { mutableStateOf(0f) }
    LaunchedEffect(compressor) {
        while (true) {
            withFrameMillis {
                val reduction = -compressor.currentReductionDb.coerceAtLeast(0f)
                grMeter = (grMeter * 0.8f + reduction * 0.2f).coerceIn(0f, 24f)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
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

        if (!enabled) return@Column

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Meters ----
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MeterCard("Input", 0f, onColour, modifier = Modifier.weight(1f))
            MeterCard(
                "Gain reduction", grMeter, Color(0xFFEF5350),
                isReduction = true, onColour = onColour, modifier = Modifier.weight(1f),
            )
            MeterCard("Output", 0f, onColour, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---- Main controls (two rows of three) ----
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CompDial(
                label = "Threshold",
                value = threshold,
                range = Compressor.MIN_THRESHOLD_DB..Compressor.MAX_THRESHOLD_DB,
                text = "%.1f dB".format(threshold),
                onChange = { threshold = it; compressor.thresholdDb = it },
                accent = accent,
                onColour = onColour,
            )
            CompDial(
                label = "Ratio",
                value = ratio,
                range = Compressor.MIN_RATIO..Compressor.MAX_RATIO,
                text = "%.1f:1".format(ratio),
                onChange = { ratio = it; compressor.ratio = it },
                accent = accent,
                onColour = onColour,
            )
            CompDial(
                label = "Knee",
                value = knee,
                range = 0f..24f,
                text = "%.1f dB".format(knee),
                onChange = { knee = it },
                accent = accent,
                onColour = onColour,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CompDial(
                label = "Attack",
                value = attack,
                range = Compressor.MIN_ATTACK_MS..Compressor.MAX_ATTACK_MS,
                text = if (attack < 10f) "%.1f ms".format(attack) else "%.0f ms".format(attack),
                onChange = { attack = it; compressor.attackMs = it },
                accent = accent,
                onColour = onColour,
            )
            CompDial(
                label = "Release",
                value = release,
                range = Compressor.MIN_RELEASE_MS..Compressor.MAX_RELEASE_MS,
                text = "%.0f ms".format(release),
                onChange = { release = it; compressor.releaseMs = it },
                accent = accent,
                onColour = onColour,
            )
            CompDial(
                label = "Makeup",
                value = makeup,
                range = Compressor.MIN_MAKEUP_DB..Compressor.MAX_MAKEUP_DB,
                text = makeup.dbText(),
                onChange = { makeup = it; compressor.makeupGainDb = it },
                accent = accent,
                onColour = onColour,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---- Transfer curve ----
        Text(
            text = "Transfer curve",
            style = MaterialTheme.typography.labelMedium,
            color = onColour.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 8.dp),
        )
        CompressorCurve(threshold, ratio, knee, makeup, onColour, accent)

        Spacer(modifier = Modifier.height(16.dp))

        // ---- Advanced ----
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            AdvancedToggleRow(
                label = "Auto makeup",
                value = autoMakeup,
                onChange = { autoMakeup = it },
                subtitle = "Calculate makeup gain from threshold & ratio",
                accent = accent,
                onColour = onColour,
            )
            AdvancedToggleRow(
                label = "Sidechain HPF",
                value = sidechain,
                onChange = { sidechain = it },
                subtitle = "High-pass the detector at ${sidechainFreq.toInt()} Hz",
                accent = accent,
                onColour = onColour,
            )
            if (sidechain) {
                CompSliderRow(
                    label = "Sidechain freq",
                    value = sidechainFreq,
                    onChange = { sidechainFreq = it },
                    range = 20f..500f,
                    format = { "%.0f Hz".format(it) },
                    accent = accent,
                    onColour = onColour,
                )
            }
            AdvancedToggleRow(
                label = "Stereo link",
                value = stereoLink,
                onChange = { stereoLink = it },
                subtitle = "Both channels share one envelope",
                accent = accent,
                onColour = onColour,
            )
            AdvancedToggleRow(
                label = "Wet / Dry (parallel)",
                value = wetDry > 99f,
                onChange = { wetDry = if (it) 100f else 50f },
                subtitle = "${wetDry.roundToInt()}% compressed",
                accent = accent,
                onColour = onColour,
            )
            if (wetDry < 99f) {
                CompSliderRow(
                    label = "Mix",
                    value = wetDry,
                    onChange = { wetDry = it },
                    range = 0f..100f,
                    format = { "%.0f%%".format(it) },
                    accent = accent,
                    onColour = onColour,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Type",
                    style = MaterialTheme.typography.labelSmall,
                    color = onColour.copy(alpha = 0.7f),
                    modifier = Modifier.width(40.dp),
                )
                var expanded by remember { mutableStateOf(false) }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    listOf("VCA", "FET", "Optical").forEach { t ->
                        DropdownMenuItem(
                            text = { Text(text = t, color = onColour) },
                            onClick = { compType = t; expanded = false },
                        )
                    }
                }
                IconButton(onClick = { expanded = !expanded }) {
                    // A text glyph: the desktop module has no material icons dependency.
                    Text(
                        text = if (expanded) "▲" else "▼",
                        color = onColour,
                    )
                }
                Text(
                    text = compType,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onColour,
                )
            }
        }
    }
}

/** One meter card. */
@Composable
private fun MeterCard(
    label: String,
    level: Float,
    accent: Color,
    isReduction: Boolean = false,
    onColour: Color = accent,
    modifier: Modifier = Modifier,
) {
    val bar = level.coerceIn(0f, 24f) / 24f
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = onColour.copy(alpha = 0.6f),
        )
        Box(
            modifier = Modifier
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(onColour.copy(alpha = 0.15f)),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bar)
                    .height(10.dp)
                    .background(accent),
            )
        }
        Text(
            text = if (isReduction) "-%.1f dB".format(level) else "%.1f dB".format(level),
            style = MaterialTheme.typography.labelSmall,
            color = onColour.copy(alpha = 0.6f),
        )
    }
}

/** One dial row. */
@Composable
private fun CompDial(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    text: String,
    onChange: (Float) -> Unit,
    accent: Color,
    onColour: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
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
            modifier = Modifier.width(100.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = onColour,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Advanced toggle row. */
@Composable
private fun AdvancedToggleRow(
    label: String,
    value: Boolean,
    onChange: (Boolean) -> Unit,
    subtitle: String,
    accent: Color,
    onColour: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Switch(
            checked = value,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = accent,
                checkedThumbColor = accent,
            ),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = onColour)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = onColour.copy(alpha = 0.6f))
        }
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
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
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

/** Transfer curve graph: input dB → output dB. */
@Composable
private fun CompressorCurve(
    threshold: Float,
    ratio: Float,
    knee: Float,
    makeup: Float,
    onColour: Color,
    accent: Color,
) {
    val points = remember(threshold, ratio, knee, makeup) {
        val halfKnee = knee / 2f
        (0..200).map { i ->
            val inDb = -60f + (i / 200f) * 60f
            var outDb = inDb
            if (inDb > threshold + halfKnee) {
                outDb = threshold + (inDb - threshold) / ratio
            } else if (inDb > threshold - halfKnee) {
                val t = (inDb - (threshold - halfKnee)) / knee
                val target = threshold + (inDb - threshold) / ratio
                outDb = inDb + (target - inDb) * (t * t)
            }
            outDb += makeup
            inDb to outDb
        }
    }
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .border(1.dp, onColour.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
    ) {
        val width = size.width
        val height = size.height
        val px = { db: Float -> (db + 60f) / 120f * width }
        val py = { db: Float -> height - (db + 60f) / 120f * height }

        // Grid lines
        for (i in -60..0 step 10) {
            val x = px(i.toFloat())
            drawLine(
                color = onColour.copy(alpha = 0.08f),
                start = Offset(x, 0f),
                end = Offset(x, height),
                strokeWidth = 1f,
            )
            drawLine(
                color = onColour.copy(alpha = 0.08f),
                start = Offset(0f, py(i.toFloat())),
                end = Offset(width, py(i.toFloat())),
                strokeWidth = 1f,
            )
        }

        // 45° reference line (no compression)
        drawLine(
            color = onColour.copy(alpha = 0.15f),
            start = Offset(px(-60f), py(-60f)),
            end = Offset(px(0f), py(0f)),
            strokeWidth = 1f,
        )

        // Curve
        var prev: Offset? = null
        for ((inDb, outDb) in points) {
            val p = Offset(px(inDb), py(outDb))
            if (prev != null) {
                drawLine(
                    color = accent,
                    start = prev!!,
                    end = p,
                    strokeWidth = 2f,
                )
            }
            prev = p
        }

        // Threshold marker
        drawLine(
            color = Color(0xFFEF5350),
            start = Offset(px(threshold), py(-60f)),
            end = Offset(px(threshold), py(0f)),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
        )
        drawText(
            textMeasurer,
            "Threshold",
            topLeft = Offset(px(threshold) + 4f, 2f),
            style = TextStyle(fontSize = 10.sp, color = Color(0xFFEF5350)),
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
                    store.writeDeviceConfig(settings.eqDeviceSuffix)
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
                    store.writeDeviceConfig(settings.eqDeviceSuffix)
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
                    store.writeDeviceConfig(settings.eqDeviceSuffix)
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
            onValueChange = {
                eqStore.balance = it
                store.writeDeviceConfig(settings.eqDeviceSuffix)
            },
            valueRange = -1f..1f,
            colors = SliderDefaults.colors(
                activeTrackColor = Color(0xFF0F6FF0),
                inactiveTrackColor = onColour.copy(alpha = 0.18f),
                thumbColor = Color(0xFF0F6FF0),
            ),
        )
        Text(
            text = "L %.0f  Centre  R %.0f".format(
                (eqStore.balance * -100f).coerceAtLeast(0f),
                (eqStore.balance * 100f).coerceAtLeast(0f),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = onColour.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 4.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Device ID suffix",
            style = MaterialTheme.typography.labelMedium,
            color = onColour.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            text = "Enter a device identifier (e.g. audio endpoint GUID). The APO loads "
                + "config-{suffix}.txt when present, otherwise falls back to config.txt. "
                + "Leave empty for the global config.",
            style = MaterialTheme.typography.bodySmall,
            color = onColour.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 8.dp),
        )
        var deviceSuffix by remember { mutableStateOf(settings.eqDeviceSuffix) }
        OutlinedTextField(
            value = deviceSuffix,
            onValueChange = {
                deviceSuffix = it
                settings.eqDeviceSuffix = it
                store.writeDeviceConfig(settings.eqDeviceSuffix)
            },
            placeholder = { Text("Enter device ID suffix", color = onColour.copy(alpha = 0.5f)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = onColour,
                unfocusedTextColor = onColour,
                focusedBorderColor = accent,
                unfocusedBorderColor = onColour.copy(alpha = 0.4f),
                focusedLabelColor = accent,
                unfocusedLabelColor = onColour.copy(alpha = 0.6f),
                cursorColor = accent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "The bottom tab bar stays here. Turn it off in Settings > Equaliser to go back to the top overlay.",
            style = MaterialTheme.typography.bodySmall,
            color = onColour.copy(alpha = 0.5f),
        )
    }
}
