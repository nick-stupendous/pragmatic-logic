package foss.pragmaticlogic.app.ui.components

import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import foss.pragmaticlogic.app.ui.state.AccentPalette
import foss.pragmaticlogic.app.ui.state.AppearanceState
import foss.pragmaticlogic.app.ui.state.FontSelection
import foss.pragmaticlogic.app.ui.theme.ThemeMode

private fun swatchColor(palette: AccentPalette): Color = when (palette) {
    AccentPalette.TERRACOTTA -> Color(0xFF9E3A1E)
    AccentPalette.COBALT -> Color(0xFF1D4ED8)
    AccentPalette.FOREST -> Color(0xFF1F6F4A)
    AccentPalette.SLATE -> Color(0xFF334155)
    AccentPalette.PLUM -> Color(0xFF7E22CE)
    AccentPalette.MONO -> Color(0xFF262626)
}

@Composable
private fun RgbVectorColorPicker(
    initialArgb: Int,
    onColorPicked: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialHsv = remember(initialArgb) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialArgb, it) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }

    val currentArgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
    val r = AndroidColor.red(currentArgb)
    val g = AndroidColor.green(currentArgb)
    val b = AndroidColor.blue(currentArgb)
    val hex = "#%02X%02X%02X".format(r, g, b)
    val pureHueColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        sat = (offset.x / size.width).coerceIn(0f, 1f)
                        value = (1f - offset.y / size.height).coerceIn(0f, 1f)
                        onColorPicked(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        sat = (change.position.x / size.width).coerceIn(0f, 1f)
                        value = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                        onColorPicked(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                    }
                }
        ) {
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHueColor)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val cx = sat * size.width
            val cy = (1f - value) * size.height
            drawCircle(Color.Black, radius = 12f, center = Offset(cx, cy), style = Stroke(4f))
            drawCircle(Color.White, radius = 9f, center = Offset(cx, cy), style = Stroke(3f))
        }

        val hueStops = remember {
            List(7) { idx ->
                Color(AndroidColor.HSVToColor(floatArrayOf(idx * 60f, 1f, 1f)))
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(13.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        hue = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                        onColorPicked(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        hue = ((change.position.x / size.width).coerceIn(0f, 1f)) * 360f
                        onColorPicked(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                    }
                }
        ) {
            drawRect(brush = Brush.horizontalGradient(hueStops))
            val hx = (hue / 360f) * size.width
            drawCircle(Color.White, radius = size.height * 0.44f, center = Offset(hx, size.height / 2f), style = Stroke(4f))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(currentArgb))
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
            Text(
                text = "RGB($r, $g, $b) · $hex",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceControlsSection(
    state: AppearanceState,
    onUpdate: (AppearanceState) -> Unit,
    onImportFontUri: (Uri) -> Unit,
    onClearCustomFont: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportFontUri(uri)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val label = when (mode) {
                    ThemeMode.LIGHT -> "Light"
                    ThemeMode.DARK -> "Dark"
                    ThemeMode.FOLLOW_SYSTEM -> "System"
                }
                FilterChip(
                    selected = state.themeMode == mode,
                    onClick = { onUpdate(state.copy(themeMode = mode)) },
                    label = { Text(label) }
                )
            }
        }

        Text("Button Color", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccentPalette.entries.forEach { palette ->
                FilterChip(
                    selected = !state.useDynamicColor && state.customAccentArgb == null && state.accentPalette == palette,
                    onClick = {
                        onUpdate(
                            state.copy(
                                accentPalette = palette,
                                customAccentArgb = null,
                                useDynamicColor = false
                            )
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(swatchColor(palette))
                        )
                    },
                    label = { Text(palette.displayName) }
                )
            }
        }

        RgbVectorColorPicker(
            initialArgb = state.customAccentArgb ?: swatchColor(state.accentPalette).toArgb(),
            onColorPicked = { pickedArgb ->
                onUpdate(
                    state.copy(
                        customAccentArgb = pickedArgb,
                        useDynamicColor = false
                    )
                )
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onUpdate(state.copy(useDynamicColor = !state.useDynamicColor))
                }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Match wallpaper colors (Android 12+)")
            Switch(
                checked = state.useDynamicColor,
                onCheckedChange = { onUpdate(state.copy(useDynamicColor = it)) }
            )
        }

        Text("Font", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FontSelection.entries.forEach { preset ->
                val label = when (preset) {
                    FontSelection.DEFAULT -> "Default"
                    FontSelection.SANS_SERIF -> "Sans"
                    FontSelection.SERIF -> "Serif"
                    FontSelection.MONOSPACE -> "Mono"
                    FontSelection.CUSTOM -> state.customFontLabel ?: "Custom"
                }
                FilterChip(
                    selected = state.fontPreset == preset,
                    onClick = { onUpdate(state.copy(fontPreset = preset)) },
                    label = { Text(label) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream"))
                }
            ) {
                Text("Import .ttf / .otf")
            }
            if (state.customFontFileName != null) {
                OutlinedButton(
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    onClick = onClearCustomFont
                ) {
                    Text("Reset Font")
                }
            }
        }

        state.fontError?.let { err ->
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
