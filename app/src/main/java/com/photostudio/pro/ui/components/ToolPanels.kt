package com.photostudio.pro.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photostudio.pro.model.*
import com.photostudio.pro.ui.theme.StudioColors
import com.photostudio.pro.viewmodel.EditorViewModel

@Composable
fun ActiveToolPanel(
    state: EditorUiState,
    viewModel: EditorViewModel,
    onAddOverlayPhoto: () -> Unit
) {
    Surface(
        color = StudioColors.SurfaceDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        when (state.activeTool) {
            EditorToolCategory.AI -> AiToolsPanel(
                onRemoveBg = viewModel::runAiRemoveBackground,
                onBokeh = viewModel::runAiPortraitBokeh,
                onBeautify = viewModel::runAiBeautifyFace,
                onAutoEnhance = viewModel::runAiAutoEnhance,
                onAddOverlay = onAddOverlayPhoto
            )

            EditorToolCategory.ADJUST -> AdjustmentsPanel(
                adjustments = state.adjustments,
                onChange = { viewModel.updateAdjustments(it) },
                onReset = viewModel::resetAdjustments
            )

            EditorToolCategory.FILTERS -> FiltersPanel(
                activeFilter = state.activeFilter,
                thumbnails = state.filterThumbnails,
                onSelect = viewModel::selectFilter
            )

            EditorToolCategory.TEXT -> TextToolsPanel(
                selectedTextLayer = state.layers.find { it.id == state.selectedLayerId } as? StudioLayer.TextLayer,
                onAddText = { txt, col, bg, font -> viewModel.addTextLayer(txt, col, bg, font) },
                onUpdateText = { txt, col, bg, clearBg, font, stroke ->
                    viewModel.updateSelectedTextLayer(txt, col, bg, clearBg, font, stroke)
                }
            )

            EditorToolCategory.DRAW -> DrawToolsPanel(
                state = state,
                viewModel = viewModel
            )

            EditorToolCategory.STICKERS -> ShapesPanel(
                onAddShape = viewModel::addShapeLayer
            )

            EditorToolCategory.CROP -> CropToolsPanel(
                onSelectAspect = viewModel::applyAspectRatioCrop,
                onRotate90 = viewModel::rotateActiveImage90,
                onFlipH = viewModel::flipActiveImageHorizontal
            )

            EditorToolCategory.TEMPLATES -> TemplatesInlinePanel(
                templates = viewModel.availableTemplates,
                onSelect = viewModel::loadTemplate
            )
        }
    }
}

@Composable
private fun AiToolsPanel(
    onRemoveBg: () -> Unit,
    onBokeh: () -> Unit,
    onBeautify: () -> Unit,
    onAutoEnhance: () -> Unit,
    onAddOverlay: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ActionPillCard("AI Cutout", "Remove BG", Icons.Rounded.AutoFixHigh, StudioColors.AccentCyan, onRemoveBg)
        }
        item {
            ActionPillCard("AI Bokeh", "Blur BG", Icons.Rounded.BlurOn, StudioColors.PrimaryGlow, onBokeh)
        }
        item {
            ActionPillCard("Face Retouch", "AI Smooth", Icons.Rounded.Face, StudioColors.AccentPink, onBeautify)
        }
        item {
            ActionPillCard("Auto Enhance", "Smart Tone", Icons.Rounded.AutoAwesome, StudioColors.AccentGold, onAutoEnhance)
        }
        item {
            ActionPillCard("Add Layer", "Overlay Img", Icons.Rounded.AddPhotoAlternate, StudioColors.Success, onAddOverlay)
        }
    }
}

@Composable
private fun ActionPillCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        color = StudioColors.SurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .border(1.dp, StudioColors.CardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = StudioColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = StudioColors.TextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun AdjustmentsPanel(
    adjustments: ImageAdjustments,
    onChange: (ImageAdjustments) -> Unit,
    onReset: () -> Unit
) {
    var selectedParam by remember { mutableStateOf("Brightness") }
    val params = listOf(
        "Brightness", "Contrast", "Saturation", "Exposure",
        "Warmth", "Tint", "Highlights", "Shadows", "Vignette"
    )

    val currentValue = when (selectedParam) {
        "Brightness" -> adjustments.brightness
        "Contrast" -> adjustments.contrast
        "Saturation" -> adjustments.saturation
        "Exposure" -> adjustments.exposure
        "Warmth" -> adjustments.warmth
        "Tint" -> adjustments.tint
        "Highlights" -> adjustments.highlights
        "Shadows" -> adjustments.shadows
        else -> adjustments.vignette
    }
    val range = if (selectedParam == "Vignette") 0f..100f else -100f..100f

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$selectedParam: ${currentValue.toInt()}",
                color = StudioColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!adjustments.isDefault()) {
                TextButton(onClick = onReset, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("Reset All", color = StudioColors.AccentPink, fontSize = 12.sp)
                }
            }
        }

        Slider(
            value = currentValue,
            onValueChange = { v ->
                val updated = when (selectedParam) {
                    "Brightness" -> adjustments.copy(brightness = v)
                    "Contrast" -> adjustments.copy(contrast = v)
                    "Saturation" -> adjustments.copy(saturation = v)
                    "Exposure" -> adjustments.copy(exposure = v)
                    "Warmth" -> adjustments.copy(warmth = v)
                    "Tint" -> adjustments.copy(tint = v)
                    "Highlights" -> adjustments.copy(highlights = v)
                    "Shadows" -> adjustments.copy(shadows = v)
                    else -> adjustments.copy(vignette = v)
                }
                onChange(updated)
            },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = StudioColors.PrimaryGlow,
                activeTrackColor = StudioColors.Primary
            )
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(params) { param ->
                FilterChip(
                    selected = selectedParam == param,
                    onClick = { selectedParam = param },
                    label = { Text(param, fontSize = 12.sp) }
                )
            }
        }
    }
}

@Composable
private fun FiltersPanel(
    activeFilter: FilterPreset,
    thumbnails: Map<FilterPreset, android.graphics.Bitmap>,
    onSelect: (FilterPreset) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(FilterPreset.entries) { preset ->
            val selected = preset == activeFilter
            val thumb = thumbnails[preset]
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onSelect(preset) }
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(preset.accentColor).copy(alpha = 0.25f))
                        .border(
                            if (selected) 2.dp else 1.dp,
                            if (selected) StudioColors.PrimaryGlow else StudioColors.CardBorder,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = preset.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = preset.label.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = preset.label,
                    color = if (selected) StudioColors.PrimaryGlow else StudioColors.TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TextToolsPanel(
    selectedTextLayer: StudioLayer.TextLayer?,
    onAddText: (String, Int, Int?, StudioFont) -> Unit,
    onUpdateText: (String?, Int?, Int?, Boolean, StudioFont?, Float?) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var isEditingExisting by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }

    val colors = listOf(
        AndroidColor.WHITE, AndroidColor.BLACK, 0xFFFFC312.toInt(),
        0xFFFF4757.toInt(), 0xFF00D2D3.toInt(), 0xFF7C5CFF.toInt(), 0xFF2ED573.toInt()
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    isEditingExisting = false
                    draftText = ""
                    showAddDialog = true
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("New Text", fontSize = 12.sp)
            }

            if (selectedTextLayer != null) {
                OutlinedButton(
                    onClick = {
                        isEditingExisting = true
                        draftText = selectedTextLayer.text
                        showAddDialog = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Edit Text", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        val nextStroke = if (selectedTextLayer.strokeWidth > 0f) 0f else 8f
                        onUpdateText(null, null, null, false, null, nextStroke)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (selectedTextLayer.strokeWidth > 0f) "Outline: ON" else "Outline", fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            items(colors) { col ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .clickable {
                            if (selectedTextLayer != null) {
                                onUpdateText(null, col, null, false, null, null)
                            }
                        }
                )
            }
            items(StudioFont.entries) { font ->
                FilterChip(
                    selected = selectedTextLayer?.font == font,
                    onClick = {
                        if (selectedTextLayer != null) {
                            onUpdateText(null, null, null, false, font, null)
                        }
                    },
                    label = { Text(font.label, fontSize = 11.sp) }
                )
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = StudioColors.SurfaceDark,
            title = { Text(if (isEditingExisting) "Edit Text" else "Add Text", color = StudioColors.TextPrimary) },
            text = {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    placeholder = { Text("Write something...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (draftText.isNotBlank()) {
                        if (isEditingExisting) {
                            onUpdateText(draftText, null, null, false, null, null)
                        } else {
                            onAddText(draftText, AndroidColor.WHITE, null, StudioFont.BOLD_IMPACT)
                        }
                    }
                    showAddDialog = false
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DrawToolsPanel(
    state: EditorUiState,
    viewModel: EditorViewModel
) {
    val palette = listOf(
        AndroidColor.WHITE, AndroidColor.BLACK, 0xFFFF4757.toInt(),
        0xFF00D2D3.toInt(), 0xFFFFC312.toInt(), 0xFF7C5CFF.toInt(), 0xFF2ED573.toInt()
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Brush Size: ${state.brushSize.toInt()}px", color = StudioColors.TextPrimary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = state.brushIsGlow,
                    onClick = { viewModel.toggleGlowBrush(!state.brushIsGlow) },
                    label = { Text("Neon", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = state.brushIsEraser,
                    onClick = { viewModel.toggleEraser(!state.brushIsEraser) },
                    label = { Text("Eraser", fontSize = 11.sp) }
                )
                TextButton(onClick = viewModel::clearBrushStrokes) {
                    Text("Clear", color = StudioColors.Danger, fontSize = 12.sp)
                }
            }
        }
        Slider(
            value = state.brushSize,
            onValueChange = viewModel::setBrushSize,
            valueRange = 4f..90f
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(palette) { col ->
                val selected = !state.brushIsEraser && state.brushColorArgb == col
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(if (selected) 2.5.dp else 1.dp, Color.White, CircleShape)
                        .clickable { viewModel.setBrushColor(col) }
                )
            }
        }
    }
}

@Composable
private fun ShapesPanel(onAddShape: (ShapeType, Int) -> Unit) {
    val colors = listOf(
        0xFF7C5CFF.toInt(), 0xFF00D2D3.toInt(), 0xFFFF4757.toInt(),
        0xFFFFC312.toInt(), 0xFF2ED573.toInt(), AndroidColor.WHITE
    )
    var selectedColor by remember { mutableIntStateOf(colors.first()) }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ShapeType.entries) { shape ->
                OutlinedButton(
                    onClick = { onAddShape(shape, selectedColor) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ ${shape.label}", fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(colors) { col ->
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(if (selectedColor == col) 2.5.dp else 1.dp, Color.White, CircleShape)
                        .clickable { selectedColor = col }
                )
            }
        }
    }
}

@Composable
private fun CropToolsPanel(
    onSelectAspect: (AspectRatioPreset) -> Unit,
    onRotate90: () -> Unit,
    onFlipH: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledTonalButton(onClick = onRotate90) {
                Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Rotate 90°", fontSize = 12.sp)
            }
            FilledTonalButton(onClick = onFlipH) {
                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Flip H", fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AspectRatioPreset.entries) { ratio ->
                AssistChip(
                    onClick = { onSelectAspect(ratio) },
                    label = { Text(ratio.label, fontSize = 12.sp) }
                )
            }
        }
    }
}

@Composable
private fun TemplatesInlinePanel(
    templates: List<StudioTemplate>,
    onSelect: (StudioTemplate) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(templates) { tpl ->
            Surface(
                color = Color(tpl.backgroundColorArgb),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .border(1.5.dp, Color(tpl.accentColorArgb), RoundedCornerShape(14.dp))
                    .clickable { onSelect(tpl) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(tpl.category, color = Color(tpl.accentColorArgb), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(tpl.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
