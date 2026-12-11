package com.minimalclock.widget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.minimalclock.widget.data.ClockConfig

private val HAND_SWATCHES = listOf(
    0xFFFFFFFF.toInt(), // Pure White
    0xFF000000.toInt(), // Pure Black
    0xFFE5E5EA.toInt(), // Soft Silver
    0xFF8E8E93.toInt(), // Slate Gray
    0xFFFF3B30.toInt(), // Swiss Red
    0xFFFF9500.toInt(), // Braun Orange
    0xFFFFCC00.toInt(), // Warm Gold
    0xFF34C759.toInt(), // Emerald
    0xFF00C7BE.toInt(), // Cyan
    0xFF007AFF.toInt(), // Cobalt Blue
    0xFFAF52DE.toInt()  // Violet
)

@Composable
fun SettingsScreen(
    config: ClockConfig,
    canPinWidget: Boolean,
    onConfigChange: (ClockConfig) -> Unit,
    onPickDialImage: () -> Unit,
    onRemoveDialImage: () -> Unit,
    onPinWidget: () -> Unit,
    onResetDefaults: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0D0F14)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // FIXED TOP SECTION (Header + Pinned Live Preview)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0D0F14))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ambmo clock",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Minimalist home-screen clock widget",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                    if (canPinWidget) {
                        Button(
                            onClick = onPinWidget,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Add Widget", fontWeight = FontWeight.Medium)
                        }
                    }
                }

                ClockPreview(
                    config = config,
                    onDialTransformChange = { zoom, offsetX, offsetY ->
                        onConfigChange(
                            config.copy(
                                dialImageZoom = zoom,
                                dialImageOffsetX = offsetX,
                                dialImageOffsetY = offsetY
                            )
                        )
                    }
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // SCROLLABLE SETTINGS SECTION BELOW
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SectionCard(title = "Clock Dial Image") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onPickDialImage,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(if (config.dialImagePath == null) "Upload Image" else "Change Image")
                            }

                            if (config.dialImagePath != null) {
                                OutlinedButton(
                                    onClick = onRemoveDialImage
                                ) {
                                    Text("Remove", color = Color(0xFFFF453A))
                                }
                            }
                        }

                        if (config.dialImagePath != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = config.dialCircularCrop,
                                    onClick = { onConfigChange(config.copy(dialCircularCrop = true)) },
                                    label = { Text("Circle Crop") }
                                )
                                FilterChip(
                                    selected = !config.dialCircularCrop,
                                    onClick = { onConfigChange(config.copy(dialCircularCrop = false)) },
                                    label = { Text("Square") }
                                )
                            }

                            LabeledSlider(
                                label = "Zoom",
                                value = config.dialImageZoom,
                                valueRange = 0.50f..4.00f,
                                valueDisplay = "${(config.dialImageZoom * 100).toInt()}%",
                                onValueChange = { onConfigChange(config.copy(dialImageZoom = it)) }
                            )

                            LabeledSlider(
                                label = "Horizontal Position",
                                value = config.dialImageOffsetX,
                                valueRange = -1.50f..1.50f,
                                valueDisplay = "${(config.dialImageOffsetX * 100).toInt()}%",
                                onValueChange = { onConfigChange(config.copy(dialImageOffsetX = it)) }
                            )

                            LabeledSlider(
                                label = "Vertical Position",
                                value = config.dialImageOffsetY,
                                valueRange = -1.50f..1.50f,
                                valueDisplay = "${(config.dialImageOffsetY * 100).toInt()}%",
                                onValueChange = { onConfigChange(config.copy(dialImageOffsetY = it)) }
                            )

                            LabeledSlider(
                                label = "Image Opacity",
                                value = config.dialImageOpacity,
                                valueRange = 0.15f..1.00f,
                                valueDisplay = "${(config.dialImageOpacity * 100).toInt()}%",
                                onValueChange = { onConfigChange(config.copy(dialImageOpacity = it)) }
                            )

                            OutlinedButton(
                                onClick = {
                                    onConfigChange(
                                        config.copy(
                                            dialImageZoom = 1.0f,
                                            dialImageOffsetX = 0.0f,
                                            dialImageOffsetY = 0.0f
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Center & Reset Image Position", color = Color.White.copy(alpha = 0.85f))
                            }
                        } else {
                            Text(
                                text = "Optional: Choose a photo for your clock dial, then pinch or drag on the preview above to zoom and align it.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.55f)
                            )
                        }
                    }
                }

                item {
                    SectionCard(title = "Movement & Display") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = config.smoothSweepPreview,
                                onClick = { onConfigChange(config.copy(smoothSweepPreview = true)) },
                                label = { Text("Smooth Sweep (Preview)") }
                            )
                            FilterChip(
                                selected = !config.smoothSweepPreview,
                                onClick = { onConfigChange(config.copy(smoothSweepPreview = false)) },
                                label = { Text("1s Tick") }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Show Second Hand", color = Color.White)
                            Switch(
                                checked = config.showSecondHand,
                                onCheckedChange = { onConfigChange(config.copy(showSecondHand = it)) }
                            )
                        }

                        LabeledSlider(
                            label = "Overall Clock Scale",
                            value = config.scaleFactor,
                            valueRange = 0.50f..1.00f,
                            valueDisplay = "${(config.scaleFactor * 100).toInt()}%",
                            onValueChange = { onConfigChange(config.copy(scaleFactor = it)) }
                        )
                    }
                }

                item {
                    SectionCard(title = "Hour Hand") {
                        ColorSwatchRow(
                            selectedColor = config.hourColor,
                            onColorSelected = { onConfigChange(config.copy(hourColor = it)) }
                        )
                        LabeledSlider(
                            label = "Thickness",
                            value = config.hourThicknessDp,
                            valueRange = 1.5f..12.0f,
                            valueDisplay = String.format("%.1f dp", config.hourThicknessDp),
                            onValueChange = { onConfigChange(config.copy(hourThicknessDp = it)) }
                        )
                        LabeledSlider(
                            label = "Length",
                            value = config.hourLengthRatio,
                            valueRange = 0.30f..0.75f,
                            valueDisplay = "${(config.hourLengthRatio * 100).toInt()}%",
                            onValueChange = { onConfigChange(config.copy(hourLengthRatio = it)) }
                        )
                    }
                }

                item {
                    SectionCard(title = "Minute Hand") {
                        ColorSwatchRow(
                            selectedColor = config.minuteColor,
                            onColorSelected = { onConfigChange(config.copy(minuteColor = it)) }
                        )
                        LabeledSlider(
                            label = "Thickness",
                            value = config.minuteThicknessDp,
                            valueRange = 1.0f..10.0f,
                            valueDisplay = String.format("%.1f dp", config.minuteThicknessDp),
                            onValueChange = { onConfigChange(config.copy(minuteThicknessDp = it)) }
                        )
                        LabeledSlider(
                            label = "Length",
                            value = config.minuteLengthRatio,
                            valueRange = 0.50f..0.95f,
                            valueDisplay = "${(config.minuteLengthRatio * 100).toInt()}%",
                            onValueChange = { onConfigChange(config.copy(minuteLengthRatio = it)) }
                        )
                    }
                }

                if (config.showSecondHand) {
                    item {
                        SectionCard(title = "Second Hand") {
                            ColorSwatchRow(
                                selectedColor = config.secondColor,
                                onColorSelected = { onConfigChange(config.copy(secondColor = it)) }
                            )
                            LabeledSlider(
                                label = "Thickness",
                                value = config.secondThicknessDp,
                                valueRange = 0.8f..5.0f,
                                valueDisplay = String.format("%.1f dp", config.secondThicknessDp),
                                onValueChange = { onConfigChange(config.copy(secondThicknessDp = it)) }
                            )
                            LabeledSlider(
                                label = "Length",
                                value = config.secondLengthRatio,
                                valueRange = 0.55f..1.00f,
                                valueDisplay = "${(config.secondLengthRatio * 100).toInt()}%",
                                onValueChange = { onConfigChange(config.copy(secondLengthRatio = it)) }
                            )
                            LabeledSlider(
                                label = "Counterweight Tail",
                                value = config.secondTailRatio,
                                valueRange = 0.0f..0.30f,
                                valueDisplay = "${(config.secondTailRatio * 100).toInt()}%",
                                onValueChange = { onConfigChange(config.copy(secondTailRatio = it)) }
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onResetDefaults,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Restore Default Settings", color = Color.White)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF161922))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        content()
    }
}

@Composable
private fun ColorSwatchRow(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(HAND_SWATCHES) { swatch ->
            val isSelected = swatch == selectedColor
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(swatch))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(swatch) }
            )
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueDisplay: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = valueDisplay,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}
