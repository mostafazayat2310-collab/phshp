package com.photostudio.pro.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.photostudio.pro.engine.AiEngine
import com.photostudio.pro.engine.ExportManager
import com.photostudio.pro.engine.ImageProcessor
import com.photostudio.pro.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditorViewModel : ViewModel() {

    private data class HistorySnapshot(
        val canvasWidth: Int,
        val canvasHeight: Int,
        val canvasBackgroundArgb: Int,
        val layers: List<StudioLayer>,
        val brushStrokes: List<BrushStroke>,
        val adjustments: ImageAdjustments,
        val activeFilter: FilterPreset
    )

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<HistorySnapshot>()
    private val redoStack = ArrayDeque<HistorySnapshot>()

    val availableTemplates = listOf(
        StudioTemplate(
            id = "yt_thumb",
            title = "YouTube Viral Thumbnail",
            category = "YouTube",
            width = 1280,
            height = 720,
            backgroundColorArgb = 0xFF10131C.toInt(),
            accentColorArgb = 0xFFFF4757.toInt(),
            headline = "BREAKING NEWS!",
            subheadline = "WATCH TILL THE END"
        ),
        StudioTemplate(
            id = "ig_quote",
            title = "Instagram Bold Poster",
            category = "Instagram",
            width = 1080,
            height = 1080,
            backgroundColorArgb = 0xFF1A1423.toInt(),
            accentColorArgb = 0xFF7C5CFF.toInt(),
            headline = "CREATE WITHOUT LIMITS",
            subheadline = "STUDIO EDITION 2026"
        ),
        StudioTemplate(
            id = "reels_cover",
            title = "Reels / TikTok Cover",
            category = "Reels",
            width = 1080,
            height = 1920,
            backgroundColorArgb = 0xFF0A192F.toInt(),
            accentColorArgb = 0xFF00D2D3.toInt(),
            headline = "TOP 5 SECRETS",
            subheadline = "SWIPE UP NOW"
        ),
        StudioTemplate(
            id = "match_day",
            title = "Matchday Football Card",
            category = "Sports",
            width = 1080,
            height = 1350,
            backgroundColorArgb = 0xFF0B2518.toInt(),
            accentColorArgb = 0xFFFFC312.toInt(),
            headline = "MATCHDAY",
            subheadline = "TONIGHT • 21:00"
        )
    )

    private fun pushHistory() {
        val s = _uiState.value
        undoStack.addLast(
            HistorySnapshot(
                s.canvasWidth,
                s.canvasHeight,
                s.canvasBackgroundArgb,
                s.layers,
                s.brushStrokes,
                s.adjustments,
                s.activeFilter
            )
        )
        if (undoStack.size > 25) undoStack.removeFirst()
        redoStack.clear()
        updateHistoryFlags()
    }

    private fun updateHistoryFlags() {
        _uiState.update { it.copy(canUndo = undoStack.isNotEmpty(), canRedo = redoStack.isNotEmpty()) }
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        val cur = _uiState.value
        redoStack.addLast(
            HistorySnapshot(
                cur.canvasWidth, cur.canvasHeight, cur.canvasBackgroundArgb,
                cur.layers, cur.brushStrokes, cur.adjustments, cur.activeFilter
            )
        )
        _uiState.update {
            it.copy(
                canvasWidth = prev.canvasWidth,
                canvasHeight = prev.canvasHeight,
                canvasBackgroundArgb = prev.canvasBackgroundArgb,
                layers = prev.layers,
                brushStrokes = prev.brushStrokes,
                adjustments = prev.adjustments,
                activeFilter = prev.activeFilter
            )
        }
        updateHistoryFlags()
        rerender()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        val cur = _uiState.value
        undoStack.addLast(
            HistorySnapshot(
                cur.canvasWidth, cur.canvasHeight, cur.canvasBackgroundArgb,
                cur.layers, cur.brushStrokes, cur.adjustments, cur.activeFilter
            )
        )
        _uiState.update {
            it.copy(
                canvasWidth = next.canvasWidth,
                canvasHeight = next.canvasHeight,
                canvasBackgroundArgb = next.canvasBackgroundArgb,
                layers = next.layers,
                brushStrokes = next.brushStrokes,
                adjustments = next.adjustments,
                activeFilter = next.activeFilter
            )
        }
        updateHistoryFlags()
        rerender()
    }

    fun initBlankCanvas(width: Int = 1080, height: Int = 1080, bgColor: Int = Color.parseColor("#181C26")) {
        undoStack.clear()
        redoStack.clear()
        _uiState.value = EditorUiState(
            canvasWidth = width,
            canvasHeight = height,
            canvasBackgroundArgb = bgColor
        )
        rerender()
    }

    fun loadImageFromUri(context: Context, uri: Uri, addAsOverlay: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val bitmap = decodeScaledBitmap(context, uri, 2048) ?: return@launch
            withContext(Dispatchers.Main) {
                if (!addAsOverlay) {
                    undoStack.clear()
                    redoStack.clear()
                    val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
                    val cW = 1200
                    val cH = (cW / ratio).toInt().coerceIn(400, 2200)
                    val bgLayer = StudioLayer.ImageLayer(
                        name = "Base Photo",
                        bitmap = bitmap,
                        isBackground = true
                    )
                    _uiState.value = EditorUiState(
                        canvasWidth = cW,
                        canvasHeight = cH,
                        canvasBackgroundArgb = Color.BLACK,
                        layers = listOf(bgLayer),
                        selectedLayerId = bgLayer.id
                    )
                    generateFilterThumbnails(bitmap)
                } else {
                    pushHistory()
                    val newLayer = StudioLayer.ImageLayer(
                        name = "Overlay Image",
                        bitmap = bitmap,
                        isBackground = false
                    )
                    _uiState.update {
                        it.copy(
                            layers = it.layers + newLayer,
                            selectedLayerId = newLayer.id
                        )
                    }
                }
                rerender()
            }
        }
    }

    fun loadTemplate(template: StudioTemplate) {
        undoStack.clear()
        redoStack.clear()
        val accentShape = StudioLayer.ShapeLayer(
            name = "Accent Banner",
            shapeType = ShapeType.ROUNDED_RECT,
            fillColorArgb = template.accentColorArgb,
            width = template.width * 0.72f,
            height = 120f,
            offsetY = template.height * 0.14f
        )
        val titleLayer = StudioLayer.TextLayer(
            name = "Headline",
            text = template.headline,
            colorArgb = Color.WHITE,
            fontSize = 86f,
            font = StudioFont.BOLD_IMPACT,
            offsetY = -40f
        )
        val subLayer = StudioLayer.TextLayer(
            name = "Subheadline",
            text = template.subheadline,
            colorArgb = Color.WHITE,
            fontSize = 42f,
            font = StudioFont.TECH_MONO,
            offsetY = template.height * 0.14f
        )
        _uiState.value = EditorUiState(
            canvasWidth = template.width,
            canvasHeight = template.height,
            canvasBackgroundArgb = template.backgroundColorArgb,
            layers = listOf(accentShape, titleLayer, subLayer),
            selectedLayerId = titleLayer.id
        )
        rerender()
    }

    private fun generateFilterThumbnails(source: Bitmap) {
        viewModelScope.launch(Dispatchers.Default) {
            val map = FilterPreset.entries.associateWith { preset ->
                ImageProcessor.generateFilterPreview(source, preset)
            }
            _uiState.update { it.copy(filterThumbnails = map) }
        }
    }

    fun selectTool(tool: EditorToolCategory) {
        _uiState.update {
            it.copy(
                activeTool = tool,
                isDrawingMode = (tool == EditorToolCategory.DRAW)
            )
        }
    }

    fun selectLayer(id: String?) {
        _uiState.update { it.copy(selectedLayerId = id) }
    }

    fun updateAdjustments(newAdjustments: ImageAdjustments, recordHistory: Boolean = false) {
        if (recordHistory) pushHistory()
        _uiState.update { it.copy(adjustments = newAdjustments) }
        rerender()
    }

    fun resetAdjustments() {
        pushHistory()
        _uiState.update { it.copy(adjustments = ImageAdjustments()) }
        rerender()
    }

    fun selectFilter(preset: FilterPreset) {
        pushHistory()
        _uiState.update { it.copy(activeFilter = preset) }
        rerender()
    }

    fun addTextLayer(
        text: String,
        colorArgb: Int = Color.WHITE,
        bgArgb: Int? = null,
        font: StudioFont = StudioFont.BOLD_IMPACT
    ) {
        if (text.isBlank()) return
        pushHistory()
        val layer = StudioLayer.TextLayer(
            name = text.take(14),
            text = text,
            colorArgb = colorArgb,
            backgroundColorArgb = bgArgb,
            font = font
        )
        _uiState.update {
            it.copy(
                layers = it.layers + layer,
                selectedLayerId = layer.id
            )
        }
        rerender()
    }

    fun updateSelectedTextLayer(
        text: String? = null,
        colorArgb: Int? = null,
        bgArgb: Int? = null,
        clearBg: Boolean = false,
        font: StudioFont? = null,
        strokeWidth: Float? = null
    ) {
        val targetId = _uiState.value.selectedLayerId ?: return
        val existing = _uiState.value.layers.find { it.id == targetId } as? StudioLayer.TextLayer ?: return
        pushHistory()
        val updated = existing.copy(
            text = text ?: existing.text,
            name = (text ?: existing.text).take(14),
            colorArgb = colorArgb ?: existing.colorArgb,
            backgroundColorArgb = if (clearBg) null else (bgArgb ?: existing.backgroundColorArgb),
            font = font ?: existing.font,
            strokeWidth = strokeWidth ?: existing.strokeWidth
        )
        replaceLayer(updated)
    }

    fun addShapeLayer(shapeType: ShapeType, colorArgb: Int) {
        pushHistory()
        val layer = StudioLayer.ShapeLayer(
            name = shapeType.label,
            shapeType = shapeType,
            fillColorArgb = colorArgb
        )
        _uiState.update {
            it.copy(
                layers = it.layers + layer,
                selectedLayerId = layer.id
            )
        }
        rerender()
    }

    fun transformSelectedLayer(dx: Float, dy: Float, scaleFactor: Float, rotationDelta: Float) {
        val targetId = _uiState.value.selectedLayerId ?: return
        val layer = _uiState.value.layers.find { it.id == targetId } ?: return
        if (layer.isLocked) return

        val updated: StudioLayer = when (layer) {
            is StudioLayer.ImageLayer -> layer.copy(
                offsetX = layer.offsetX + dx,
                offsetY = layer.offsetY + dy,
                scale = (layer.scale * scaleFactor).coerceIn(0.15f, 6f),
                rotation = layer.rotation + rotationDelta
            )
            is StudioLayer.TextLayer -> layer.copy(
                offsetX = layer.offsetX + dx,
                offsetY = layer.offsetY + dy,
                scale = (layer.scale * scaleFactor).coerceIn(0.2f, 6f),
                rotation = layer.rotation + rotationDelta
            )
            is StudioLayer.ShapeLayer -> layer.copy(
                offsetX = layer.offsetX + dx,
                offsetY = layer.offsetY + dy,
                scale = (layer.scale * scaleFactor).coerceIn(0.2f, 6f),
                rotation = layer.rotation + rotationDelta
            )
        }
        replaceLayer(updated, rerenderNow = true)
    }

    fun toggleLayerVisibility(layerId: String) {
        val layer = _uiState.value.layers.find { it.id == layerId } ?: return
        pushHistory()
        val updated = when (layer) {
            is StudioLayer.ImageLayer -> layer.copy(isVisible = !layer.isVisible)
            is StudioLayer.TextLayer -> layer.copy(isVisible = !layer.isVisible)
            is StudioLayer.ShapeLayer -> layer.copy(isVisible = !layer.isVisible)
        }
        replaceLayer(updated)
    }

    fun toggleLayerLock(layerId: String) {
        val layer = _uiState.value.layers.find { it.id == layerId } ?: return
        val updated = when (layer) {
            is StudioLayer.ImageLayer -> layer.copy(isLocked = !layer.isLocked)
            is StudioLayer.TextLayer -> layer.copy(isLocked = !layer.isLocked)
            is StudioLayer.ShapeLayer -> layer.copy(isLocked = !layer.isLocked)
        }
        replaceLayer(updated, rerenderNow = false)
    }

    fun updateLayerOpacity(layerId: String, opacity: Float) {
        val layer = _uiState.value.layers.find { it.id == layerId } ?: return
        val updated = when (layer) {
            is StudioLayer.ImageLayer -> layer.copy(opacity = opacity)
            is StudioLayer.TextLayer -> layer.copy(opacity = opacity)
            is StudioLayer.ShapeLayer -> layer.copy(opacity = opacity)
        }
        replaceLayer(updated)
    }

    fun updateLayerBlendMode(layerId: String, mode: LayerBlendMode) {
        val layer = _uiState.value.layers.find { it.id == layerId } ?: return
        pushHistory()
        val updated = when (layer) {
            is StudioLayer.ImageLayer -> layer.copy(blendMode = mode)
            is StudioLayer.TextLayer -> layer.copy(blendMode = mode)
            is StudioLayer.ShapeLayer -> layer.copy(blendMode = mode)
        }
        replaceLayer(updated)
    }

    fun moveLayer(layerId: String, moveUp: Boolean) {
        val list = _uiState.value.layers.toMutableList()
        val idx = list.indexOfFirst { it.id == layerId }
        if (idx == -1) return
        val targetIdx = if (moveUp) idx + 1 else idx - 1
        if (targetIdx !in list.indices) return
        pushHistory()
        val item = list.removeAt(idx)
        list.add(targetIdx, item)
        _uiState.update { it.copy(layers = list) }
        rerender()
    }

    fun deleteLayer(layerId: String) {
        pushHistory()
        val remaining = _uiState.value.layers.filterNot { it.id == layerId }
        _uiState.update {
            it.copy(
                layers = remaining,
                selectedLayerId = remaining.lastOrNull()?.id
            )
        }
        rerender()
    }

    fun setBrushColor(argb: Int) = _uiState.update { it.copy(brushColorArgb = argb, brushIsEraser = false) }
    fun setBrushSize(size: Float) = _uiState.update { it.copy(brushSize = size) }
    fun setBrushOpacity(opacity: Float) = _uiState.update { it.copy(brushOpacity = opacity) }
    fun toggleEraser(enabled: Boolean) = _uiState.update { it.copy(brushIsEraser = enabled) }
    fun toggleGlowBrush(enabled: Boolean) = _uiState.update { it.copy(brushIsGlow = enabled, brushIsEraser = false) }

    fun addBrushStroke(points: List<BrushPoint>) {
        if (points.size < 2) return
        pushHistory()
        val s = _uiState.value
        val stroke = BrushStroke(
            points = points,
            colorArgb = s.brushColorArgb,
            strokeWidth = s.brushSize,
            opacity = s.brushOpacity,
            isEraser = s.brushIsEraser,
            isGlow = s.brushIsGlow
        )
        _uiState.update { it.copy(brushStrokes = it.brushStrokes + stroke) }
        rerender()
    }

    fun clearBrushStrokes() {
        if (_uiState.value.brushStrokes.isEmpty()) return
        pushHistory()
        _uiState.update { it.copy(brushStrokes = emptyList()) }
        rerender()
    }

    fun applyAspectRatioCrop(preset: AspectRatioPreset) {
        val targetImageLayer = getActiveImageLayer() ?: return
        if (preset == AspectRatioPreset.FREE) return
        pushHistory()
        val cropped = ImageProcessor.cropBitmapToAspectRatio(
            targetImageLayer.bitmap,
            preset.widthRatio,
            preset.heightRatio
        )
        val ratio = cropped.width.toFloat() / cropped.height.toFloat()
        val cW = 1200
        val cH = (cW / ratio).toInt().coerceIn(400, 2200)
        val updated = targetImageLayer.copy(bitmap = cropped)
        _uiState.update { it.copy(canvasWidth = cW, canvasHeight = cH) }
        replaceLayer(updated)
    }

    fun rotateActiveImage90() {
        val layer = getActiveImageLayer() ?: return
        pushHistory()
        val rotated = ImageProcessor.rotateBitmap90(layer.bitmap)
        replaceLayer(layer.copy(bitmap = rotated))
    }

    fun flipActiveImageHorizontal() {
        val layer = getActiveImageLayer() ?: return
        pushHistory()
        val flipped = ImageProcessor.flipBitmapHorizontal(layer.bitmap)
        replaceLayer(layer.copy(bitmap = flipped))
    }

    fun runAiRemoveBackground() {
        val layer = getActiveImageLayer() ?: run {
            showMessage("Add or select a photo layer first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAi = true, aiStatusMessage = "AI Removing Background...") }
            try {
                val cutout = withContext(Dispatchers.Default) {
                    AiEngine.removeBackground(layer.bitmap)
                }
                if (cutout != null) {
                    pushHistory()
                    _uiState.update { it.copy(canvasBackgroundArgb = Color.TRANSPARENT) }
                    replaceLayer(layer.copy(bitmap = cutout, name = "${layer.name} (Cutout)"))
                    showMessage("Background removed with AI")
                } else {
                    showMessage("No clear subject detected")
                }
            } catch (e: Exception) {
                showMessage("AI model initializing or unavailable: ${e.localizedMessage}")
            } finally {
                _uiState.update { it.copy(isProcessingAi = false, aiStatusMessage = null) }
            }
        }
    }

    fun runAiPortraitBokeh() {
        val layer = getActiveImageLayer() ?: run {
            showMessage("Add or select a photo layer first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAi = true, aiStatusMessage = "Applying AI Portrait Bokeh...") }
            try {
                val result = withContext(Dispatchers.Default) {
                    AiEngine.applyPortraitBokeh(layer.bitmap)
                }
                if (result != null) {
                    pushHistory()
                    replaceLayer(layer.copy(bitmap = result))
                    showMessage("AI Bokeh applied")
                } else {
                    showMessage("Could not segment subject for bokeh")
                }
            } catch (e: Exception) {
                showMessage("AI Bokeh failed: ${e.localizedMessage}")
            } finally {
                _uiState.update { it.copy(isProcessingAi = false, aiStatusMessage = null) }
            }
        }
    }

    fun runAiBeautifyFace() {
        val layer = getActiveImageLayer() ?: run {
            showMessage("Add or select a photo layer first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAi = true, aiStatusMessage = "AI Face Retouching...") }
            try {
                val result = withContext(Dispatchers.Default) {
                    AiEngine.beautifyFaces(layer.bitmap)
                }
                pushHistory()
                replaceLayer(layer.copy(bitmap = result))
                showMessage("AI Portrait Retouch applied")
            } catch (e: Exception) {
                showMessage("Face retouch error: ${e.localizedMessage}")
            } finally {
                _uiState.update { it.copy(isProcessingAi = false, aiStatusMessage = null) }
            }
        }
    }

    fun runAiAutoEnhance() {
        val layer = getActiveImageLayer() ?: run {
            showMessage("Add or select a photo layer first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAi = true, aiStatusMessage = "Auto Enhancing...") }
            val enhanced = withContext(Dispatchers.Default) {
                ImageProcessor.autoEnhanceBitmap(layer.bitmap)
            }
            pushHistory()
            replaceLayer(layer.copy(bitmap = enhanced))
            _uiState.update { it.copy(isProcessingAi = false, aiStatusMessage = null) }
            showMessage("Smart Auto-Enhance applied")
        }
    }

    fun setCompareOriginal(comparing: Boolean) {
        _uiState.update { it.copy(isComparingOriginal = comparing) }
        rerender()
    }

    fun exportToGallery(context: Context, format: ExportFormat, quality: Int) {
        viewModelScope.launch {
            val s = _uiState.value
            val fullBitmap = withContext(Dispatchers.Default) {
                ImageProcessor.renderComposition(
                    s.canvasWidth,
                    s.canvasHeight,
                    s.canvasBackgroundArgb,
                    s.layers,
                    s.brushStrokes,
                    s.adjustments,
                    s.activeFilter
                )
            }
            val uri = withContext(Dispatchers.IO) {
                ExportManager.saveToGallery(context, fullBitmap, format, quality)
            }
            if (uri != null) {
                showMessage("Saved to Pictures/PhotoStudioPro")
            } else {
                showMessage("Failed to save image")
            }
        }
    }

    fun shareComposition(context: Context, format: ExportFormat, quality: Int) {
        viewModelScope.launch {
            val s = _uiState.value
            val fullBitmap = withContext(Dispatchers.Default) {
                ImageProcessor.renderComposition(
                    s.canvasWidth,
                    s.canvasHeight,
                    s.canvasBackgroundArgb,
                    s.layers,
                    s.brushStrokes,
                    s.adjustments,
                    s.activeFilter
                )
            }
            withContext(Dispatchers.IO) {
                ExportManager.shareBitmap(context, fullBitmap, format, quality)
            }
        }
    }

    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    private fun getActiveImageLayer(): StudioLayer.ImageLayer? {
        val s = _uiState.value
        val selected = s.layers.find { it.id == s.selectedLayerId } as? StudioLayer.ImageLayer
        return selected ?: s.layers.filterIsInstance<StudioLayer.ImageLayer>().firstOrNull()
    }

    private fun replaceLayer(updated: StudioLayer, rerenderNow: Boolean = true) {
        _uiState.update { state ->
            state.copy(layers = state.layers.map { if (it.id == updated.id) updated else it })
        }
        if (rerenderNow) rerender()
    }

    private fun rerender() {
        val s = _uiState.value
        viewModelScope.launch(Dispatchers.Default) {
            val rendered = ImageProcessor.renderComposition(
                s.canvasWidth,
                s.canvasHeight,
                s.canvasBackgroundArgb,
                s.layers,
                s.brushStrokes,
                s.adjustments,
                s.activeFilter,
                ignoreFiltersAndAdjustments = s.isComparingOriginal
            )
            _uiState.update { it.copy(renderedPreview = rendered) }
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inMutable = true
        }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        }
    }
}
