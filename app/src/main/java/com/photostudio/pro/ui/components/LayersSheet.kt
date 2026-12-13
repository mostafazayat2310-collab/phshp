package com.photostudio.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photostudio.pro.model.LayerBlendMode
import com.photostudio.pro.model.StudioLayer
import com.photostudio.pro.ui.theme.StudioColors

@Composable
fun LayersPanel(
    layers: List<StudioLayer>,
    selectedLayerId: String?,
    onSelectLayer: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onMoveLayer: (String, Boolean) -> Unit,
    onDeleteLayer: (String) -> Unit,
    onOpacityChange: (String, Float) -> Unit,
    onBlendModeChange: (String, LayerBlendMode) -> Unit,
    onAddImageLayer: () -> Unit,
    onClose: () -> Unit
) {
    val selectedLayer = layers.find { it.id == selectedLayerId }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioColors.SurfaceDark)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Layers (${layers.size})",
                color = StudioColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onAddImageLayer,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = StudioColors.Primary.copy(alpha = 0.2f),
                        contentColor = StudioColors.PrimaryGlow
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Photo", fontSize = 12.sp)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = StudioColors.TextSecondary)
                }
            }
        }

        if (selectedLayer != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = StudioColors.SurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Layer Opacity", color = StudioColors.TextSecondary, fontSize = 12.sp)
                        Text("${(selectedLayer.opacity * 100).toInt()}%", color = StudioColors.AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = selectedLayer.opacity,
                        onValueChange = { onOpacityChange(selectedLayer.id, it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = StudioColors.AccentCyan,
                            activeTrackColor = StudioColors.AccentCyan
                        )
                    )
                    Text("Blend Mode", color = StudioColors.TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LayerBlendMode.entries) { mode ->
                            val isSelected = selectedLayer.blendMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = { onBlendModeChange(selectedLayer.id, mode) },
                                label = { Text(mode.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.heightIn(max = 280.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(layers.reversed(), key = { it.id }) { layer ->
                val isSelected = layer.id == selectedLayerId
                val icon = when (layer) {
                    is StudioLayer.ImageLayer -> Icons.Rounded.Image
                    is StudioLayer.TextLayer -> Icons.Rounded.TextFields
                    is StudioLayer.ShapeLayer -> Icons.Rounded.Category
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) StudioColors.Primary.copy(alpha = 0.16f) else StudioColors.SurfaceElevated)
                        .border(
                            1.dp,
                            if (isSelected) StudioColors.Primary else StudioColors.CardBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectLayer(layer.id) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = StudioColors.AccentCyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = layer.name,
                            color = StudioColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${layer.blendMode.label} • ${(layer.opacity * 100).toInt()}%",
                            color = StudioColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    IconButton(onClick = { onMoveLayer(layer.id, true) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Up", tint = StudioColors.TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onMoveLayer(layer.id, false) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Down", tint = StudioColors.TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onToggleVisibility(layer.id) }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            if (layer.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Visibility",
                            tint = if (layer.isVisible) StudioColors.TextPrimary else StudioColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onToggleLock(layer.id) }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            if (layer.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "Lock",
                            tint = if (layer.isLocked) StudioColors.AccentGold else StudioColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onDeleteLayer(layer.id) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = StudioColors.Danger, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
