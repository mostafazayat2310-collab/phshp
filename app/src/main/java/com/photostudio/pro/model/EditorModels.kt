package com.photostudio.pro.model

import android.graphics.Bitmap
import android.graphics.PorterDuff
import java.util.UUID

enum class EditorToolCategory(val label: String) {
    AI("AI Studio"),
    ADJUST("Adjust"),
    FILTERS("Filters"),
    TEXT("Text"),
    DRAW("Draw"),
    STICKERS("Shapes"),
    CROP("Crop"),
    TEMPLATES("Templates")
}

enum class LayerBlendMode(val label: String, val porterDuff: PorterDuff.Mode) {
    NORMAL("Normal", PorterDuff.Mode.SRC_OVER),
    MULTIPLY("Multiply", PorterDuff.Mode.MULTIPLY),
    SCREEN("Screen", PorterDuff.Mode.SCREEN),
    OVERLAY("Overlay", PorterDuff.Mode.OVERLAY),
    DARKEN("Darken", PorterDuff.Mode.DARKEN),
    LIGHTEN("Lighten", PorterDuff.Mode.LIGHTEN)
}

enum class ShapeType(val label: String) {
    RECTANGLE("Rectangle"),
    ROUNDED_RECT("Badge"),
    CIRCLE("Circle"),
    STAR("Star"),
    ARROW("Arrow")
}

enum class AspectRatioPreset(val label: String, val widthRatio: Int, val heightRatio: Int) {
    FREE("Original", 0, 0),
    SQUARE("1:1 Post", 1, 1),
    PORTRAIT_4_5("4:5 IG", 4, 5),
    STORY_9_16("9:16 Reels", 9, 16),
    YOUTUBE_16_9("16:9 YT", 16, 9),
    POSTER_3_4("3:4 Poster", 3, 4)
}

enum class StudioFont(val label: String, val isBold: Boolean, val isSerif: Boolean, val isMono: Boolean) {
    MODERN_SANS("Modern", false, false, false),
    BOLD_IMPACT("Impact", true, false, false),
    ELEGANT_SERIF("Editorial", false, true, false),
    BOLD_SERIF("Magazine", true, true, false),
    TECH_MONO("Mono", true, false, true)
}

data class ImageAdjustments(
    val brightness: Float = 0f,     // -100 to 100
    val contrast: Float = 0f,       // -100 to 100
    val saturation: Float = 0f,     // -100 to 100
    val exposure: Float = 0f,       // -100 to 100
    val warmth: Float = 0f,         // -100 to 100
    val tint: Float = 0f,           // -100 to 100
    val highlights: Float = 0f,     // -100 to 100
    val shadows: Float = 0f,        // -100 to 100
    val sharpness: Float = 0f,      // 0 to 100
    val vignette: Float = 0f        // 0 to 100
) {
    fun isDefault(): Boolean =
        brightness == 0f && contrast == 0f && saturation == 0f &&
        exposure == 0f && warmth == 0f && tint == 0f &&
        highlights == 0f && shadows == 0f && sharpness == 0f && vignette == 0f
}

enum class FilterPreset(val label: String, val accentColor: Long) {
    NONE("Original", 0xFF636B80),
    CINEMA("Cinema", 0xFF00D2D3),
    TEAL_ORANGE("Teal & Orange", 0xFFFF9F43),
    VINTAGE("Vintage Film", 0xFFD4A373),
    NOIR("Noir B&W", 0xFFB2BEC3),
    CYBERPUNK("Cyberpunk", 0xFFFF5E7E),
    GOLDEN_HOUR("Golden Hour", 0xFFFFC312),
    MATTE_FADE("Matte Fade", 0xFFA29BFE),
    HDR_POP("HDR Pop", 0xFF2ED573),
    ARCTIC("Cold Arctic", 0xFF74B9FF),
    WARM_SUNSET("Sunset", 0xFFFF7675),
    SEPIA("Sepia", 0xFFCC8E35),
    PASTEL("Pastel", 0xFFFDCB6E),
    DRAMATIC("Dramatic", 0xFF6C5CE7)
}

data class BrushPoint(val x: Float, val y: Float)

data class BrushStroke(
    val id: String = UUID.randomUUID().toString(),
    val points: List<BrushPoint>,
    val colorArgb: Int,
    val strokeWidth: Float,
    val opacity: Float = 1f,
    val isEraser: Boolean = false,
    val isGlow: Boolean = false
)

sealed class StudioLayer {
    abstract val id: String
    abstract val name: String
    abstract val isVisible: Boolean
    abstract val isLocked: Boolean
    abstract val opacity: Float
    abstract val blendMode: LayerBlendMode
    abstract val offsetX: Float
    abstract val offsetY: Float
    abstract val scale: Float
    abstract val rotation: Float

    data class ImageLayer(
        override val id: String = UUID.randomUUID().toString(),
        override val name: String = "Image Layer",
        val bitmap: Bitmap,
        val isBackground: Boolean = false,
        override val isVisible: Boolean = true,
        override val isLocked: Boolean = false,
        override val opacity: Float = 1f,
        override val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
        override val offsetX: Float = 0f,
        override val offsetY: Float = 0f,
        override val scale: Float = 1f,
        override val rotation: Float = 0f
    ) : StudioLayer()

    data class TextLayer(
        override val id: String = UUID.randomUUID().toString(),
        override val name: String = "Text",
        val text: String = "Tap to Edit",
        val colorArgb: Int = android.graphics.Color.WHITE,
        val backgroundColorArgb: Int? = null,
        val strokeColorArgb: Int? = android.graphics.Color.BLACK,
        val strokeWidth: Float = 0f,
        val hasShadow: Boolean = true,
        val fontSize: Float = 64f,
        val font: StudioFont = StudioFont.BOLD_IMPACT,
        override val isVisible: Boolean = true,
        override val isLocked: Boolean = false,
        override val opacity: Float = 1f,
        override val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
        override val offsetX: Float = 0f,
        override val offsetY: Float = 0f,
        override val scale: Float = 1f,
        override val rotation: Float = 0f
    ) : StudioLayer()

    data class ShapeLayer(
        override val id: String = UUID.randomUUID().toString(),
        override val name: String = "Shape",
        val shapeType: ShapeType = ShapeType.ROUNDED_RECT,
        val fillColorArgb: Int = 0xFF7C5CFF.toInt(),
        val strokeColorArgb: Int? = null,
        val width: Float = 260f,
        val height: Float = 160f,
        override val isVisible: Boolean = true,
        override val isLocked: Boolean = false,
        override val opacity: Float = 1f,
        override val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
        override val offsetX: Float = 0f,
        override val offsetY: Float = 0f,
        override val scale: Float = 1f,
        override val rotation: Float = 0f
    ) : StudioLayer()
}

data class StudioTemplate(
    val id: String,
    val title: String,
    val category: String,
    val width: Int,
    val height: Int,
    val backgroundColorArgb: Int,
    val accentColorArgb: Int,
    val headline: String,
    val subheadline: String
)

data class EditorUiState(
    val canvasWidth: Int = 1080,
    val canvasHeight: Int = 1080,
    val canvasBackgroundArgb: Int = android.graphics.Color.TRANSPARENT,
    val layers: List<StudioLayer> = emptyList(),
    val selectedLayerId: String? = null,
    val brushStrokes: List<BrushStroke> = emptyList(),
    val adjustments: ImageAdjustments = ImageAdjustments(),
    val activeFilter: FilterPreset = FilterPreset.NONE,
    val activeTool: EditorToolCategory = EditorToolCategory.AI,
    val isDrawingMode: Boolean = false,
    val brushColorArgb: Int = android.graphics.Color.WHITE,
    val brushSize: Float = 24f,
    val brushOpacity: Float = 1f,
    val brushIsEraser: Boolean = false,
    val brushIsGlow: Boolean = false,
    val isProcessingAi: Boolean = false,
    val aiStatusMessage: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isComparingOriginal: Boolean = false,
    val renderedPreview: Bitmap? = null,
    val filterThumbnails: Map<FilterPreset, Bitmap> = emptyMap(),
    val snackbarMessage: String? = null
)

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    PNG("PNG (Lossless / Transparent)", "png", "image/png"),
    JPEG("JPEG (High Quality)", "jpg", "image/jpeg"),
    WEBP("WebP (Modern)", "webp", "image/webp")
}
