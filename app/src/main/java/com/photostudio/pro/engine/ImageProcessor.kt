package com.photostudio.pro.engine

import android.graphics.*
import com.photostudio.pro.model.*
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object ImageProcessor {

    fun createColorMatrix(adj: ImageAdjustments, filter: FilterPreset): ColorMatrix {
        val cm = ColorMatrix()

        // 1. Filter Preset Matrix
        val filterMatrix = getFilterColorMatrix(filter)
        cm.postConcat(filterMatrix)

        // 2. Exposure & Brightness
        val expScale = 1f + (adj.exposure / 100f) * 0.6f
        val brightOffset = (adj.brightness / 100f) * 80f
        if (adj.exposure != 0f || adj.brightness != 0f) {
            val expCm = ColorMatrix(
                floatArrayOf(
                    expScale, 0f, 0f, 0f, brightOffset,
                    0f, expScale, 0f, 0f, brightOffset,
                    0f, 0f, expScale, 0f, brightOffset,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(expCm)
        }

        // 3. Contrast
        if (adj.contrast != 0f) {
            val c = 1f + (adj.contrast / 100f) * 0.8f
            val translate = (-0.5f * c + 0.5f) * 255f
            val contrastCm = ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, translate,
                    0f, c, 0f, 0f, translate,
                    0f, 0f, c, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(contrastCm)
        }

        // 4. Saturation
        if (adj.saturation != 0f) {
            val satCm = ColorMatrix()
            satCm.setSaturation(1f + (adj.saturation / 100f))
            cm.postConcat(satCm)
        }

        // 5. Warmth & Tint
        if (adj.warmth != 0f || adj.tint != 0f) {
            val w = (adj.warmth / 100f) * 35f
            val t = (adj.tint / 100f) * 30f
            val tempCm = ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, w,
                    0f, 1f, 0f, 0f, -t * 0.5f,
                    0f, 0f, 1f, 0f, -w,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(tempCm)
        }

        // 6. Highlights & Shadows approximation via tonal lift/crush
        if (adj.highlights != 0f || adj.shadows != 0f) {
            val sh = (adj.shadows / 100f) * 22f
            val hi = 1f + (adj.highlights / 100f) * 0.15f
            val toneCm = ColorMatrix(
                floatArrayOf(
                    hi, 0f, 0f, 0f, sh,
                    0f, hi, 0f, 0f, sh,
                    0f, 0f, hi, 0f, sh,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(toneCm)
        }

        return cm
    }

    private fun getFilterColorMatrix(preset: FilterPreset): ColorMatrix {
        return when (preset) {
            FilterPreset.NONE -> ColorMatrix()
            FilterPreset.NOIR -> ColorMatrix().apply { setSaturation(0f) }.also {
                it.postConcat(
                    ColorMatrix(
                        floatArrayOf(
                            1.25f, 0f, 0f, 0f, -20f,
                            0f, 1.25f, 0f, 0f, -20f,
                            0f, 0f, 1.25f, 0f, -20f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
            }
            FilterPreset.SEPIA -> ColorMatrix(
                floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.CINEMA -> ColorMatrix(
                floatArrayOf(
                    1.1f, 0f, 0f, 0f, -8f,
                    0f, 1.05f, 0f, 0f, 0f,
                    0f, 0f, 1.15f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.TEAL_ORANGE -> ColorMatrix(
                floatArrayOf(
                    1.2f, 0.1f, -0.1f, 0f, 10f,
                    0f, 1.0f, 0.1f, 0f, 0f,
                    -0.1f, 0.1f, 1.25f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.VINTAGE -> ColorMatrix(
                floatArrayOf(
                    0.95f, 0.12f, 0.05f, 0f, 12f,
                    0.05f, 0.9f, 0.05f, 0f, 8f,
                    0f, 0.08f, 0.75f, 0f, 15f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.CYBERPUNK -> ColorMatrix(
                floatArrayOf(
                    1.3f, 0f, 0.2f, 0f, 5f,
                    0f, 0.9f, 0.25f, 0f, -10f,
                    0.15f, 0f, 1.35f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.GOLDEN_HOUR -> ColorMatrix(
                floatArrayOf(
                    1.2f, 0.08f, 0f, 0f, 18f,
                    0.05f, 1.08f, 0f, 0f, 10f,
                    0f, 0f, 0.82f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.MATTE_FADE -> ColorMatrix(
                floatArrayOf(
                    0.85f, 0f, 0f, 0f, 22f,
                    0f, 0.85f, 0f, 0f, 22f,
                    0f, 0f, 0.88f, 0f, 26f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.HDR_POP -> ColorMatrix(
                floatArrayOf(
                    1.32f, 0f, 0f, 0f, -24f,
                    0f, 1.32f, 0f, 0f, -24f,
                    0f, 0f, 1.32f, 0f, -24f,
                    0f, 0f, 0f, 1f, 0f
                )
            ).also {
                val sat = ColorMatrix().apply { setSaturation(1.25f) }
                it.postConcat(sat)
            }
            FilterPreset.ARCTIC -> ColorMatrix(
                floatArrayOf(
                    0.9f, 0f, 0f, 0f, -5f,
                    0f, 1.02f, 0f, 0f, 5f,
                    0f, 0.08f, 1.25f, 0f, 22f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.WARM_SUNSET -> ColorMatrix(
                floatArrayOf(
                    1.25f, 0.05f, 0f, 0f, 20f,
                    0f, 0.95f, 0f, 0f, 5f,
                    0f, 0f, 0.85f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.PASTEL -> ColorMatrix(
                floatArrayOf(
                    0.92f, 0.05f, 0.05f, 0f, 20f,
                    0.05f, 0.92f, 0.05f, 0f, 18f,
                    0.05f, 0.05f, 0.95f, 0f, 24f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FilterPreset.DRAMATIC -> ColorMatrix(
                floatArrayOf(
                    1.4f, 0f, 0f, 0f, -35f,
                    0f, 1.4f, 0f, 0f, -35f,
                    0f, 0f, 1.4f, 0f, -35f,
                    0f, 0f, 0f, 1f, 0f
                )
            ).also {
                val sat = ColorMatrix().apply { setSaturation(0.7f) }
                it.postConcat(sat)
            }
        }
    }

    fun renderComposition(
        width: Int,
        height: Int,
        backgroundArgb: Int,
        layers: List<StudioLayer>,
        brushStrokes: List<BrushStroke>,
        adjustments: ImageAdjustments,
        activeFilter: FilterPreset,
        ignoreFiltersAndAdjustments: Boolean = false
    ): Bitmap {
        val out = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        if (backgroundArgb != Color.TRANSPARENT) {
            canvas.drawColor(backgroundArgb)
        }

        val colorMatrix = if (ignoreFiltersAndAdjustments) {
            ColorMatrix()
        } else {
            createColorMatrix(adjustments, activeFilter)
        }
        val globalColorFilter = ColorMatrixColorFilter(colorMatrix)

        for (layer in layers) {
            if (!layer.isVisible) continue
            canvas.save()

            val cx = width / 2f + layer.offsetX
            val cy = height / 2f + layer.offsetY
            canvas.translate(cx, cy)
            canvas.rotate(layer.rotation)
            canvas.scale(layer.scale, layer.scale)

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = (layer.opacity * 255).toInt().coerceIn(0, 255)
                if (layer.blendMode != LayerBlendMode.NORMAL) {
                    xfermode = PorterDuffXfermode(layer.blendMode.porterDuff)
                }
            }

            when (layer) {
                is StudioLayer.ImageLayer -> {
                    paint.colorFilter = globalColorFilter
                    val bmp = layer.bitmap
                    val fitScale = if (layer.isBackground) {
                        min(width.toFloat() / bmp.width, height.toFloat() / bmp.height)
                    } else {
                        min(width.toFloat() / bmp.width, height.toFloat() / bmp.height) * 0.7f
                    }
                    val drawW = bmp.width * fitScale
                    val drawH = bmp.height * fitScale
                    val dst = RectF(-drawW / 2f, -drawH / 2f, drawW / 2f, drawH / 2f)
                    canvas.drawBitmap(bmp, null, dst, paint)
                }

                is StudioLayer.ShapeLayer -> {
                    paint.style = Paint.Style.FILL
                    paint.color = layer.fillColorArgb
                    paint.alpha = (layer.opacity * 255).toInt().coerceIn(0, 255)
                    val hw = layer.width / 2f
                    val hh = layer.height / 2f
                    val rect = RectF(-hw, -hh, hw, hh)
                    when (layer.shapeType) {
                        ShapeType.RECTANGLE -> canvas.drawRect(rect, paint)
                        ShapeType.ROUNDED_RECT -> canvas.drawRoundRect(rect, 32f, 32f, paint)
                        ShapeType.CIRCLE -> canvas.drawOval(rect, paint)
                        ShapeType.STAR -> drawStar(canvas, 0f, 0f, min(hw, hh), min(hw, hh) * 0.45f, 5, paint)
                        ShapeType.ARROW -> drawArrow(canvas, rect, paint)
                    }
                    layer.strokeColorArgb?.let { strokeCol ->
                        val strokePaint = Paint(paint).apply {
                            style = Paint.Style.STROKE
                            color = strokeCol
                            strokeWidth = 6f
                        }
                        when (layer.shapeType) {
                            ShapeType.RECTANGLE -> canvas.drawRect(rect, strokePaint)
                            ShapeType.ROUNDED_RECT -> canvas.drawRoundRect(rect, 32f, 32f, strokePaint)
                            ShapeType.CIRCLE -> canvas.drawOval(rect, strokePaint)
                            else -> Unit
                        }
                    }
                }

                is StudioLayer.TextLayer -> {
                    val typeface = when (layer.font) {
                        StudioFont.MODERN_SANS -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                        StudioFont.BOLD_IMPACT -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        StudioFont.ELEGANT_SERIF -> Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                        StudioFont.BOLD_SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                        StudioFont.TECH_MONO -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    }
                    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        this.typeface = typeface
                        textSize = layer.fontSize
                        textAlign = Paint.Align.CENTER
                        color = layer.colorArgb
                        alpha = (layer.opacity * 255).toInt().coerceIn(0, 255)
                        if (layer.hasShadow) {
                            setShadowLayer(12f, 4f, 6f, Color.argb(160, 0, 0, 0))
                        }
                    }

                    val lines = layer.text.split("\n")
                    val lineHeight = textPaint.fontSpacing
                    val totalHeight = lineHeight * lines.size
                    var maxLineW = 0f
                    lines.forEach { maxLineW = maxOf(maxLineW, textPaint.measureText(it)) }

                    layer.backgroundColorArgb?.let { bgCol ->
                        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = bgCol
                            alpha = (layer.opacity * 230).toInt().coerceIn(0, 255)
                        }
                        val padX = 28f
                        val padY = 16f
                        val bgRect = RectF(
                            -maxLineW / 2f - padX,
                            -totalHeight / 2f - padY,
                            maxLineW / 2f + padX,
                            totalHeight / 2f + padY
                        )
                        canvas.drawRoundRect(bgRect, 20f, 20f, bgPaint)
                    }

                    var y = -totalHeight / 2f + lineHeight * 0.75f
                    for (line in lines) {
                        if (layer.strokeWidth > 0f && layer.strokeColorArgb != null) {
                            val strokePaint = Paint(textPaint).apply {
                                style = Paint.Style.STROKE
                                strokeWidth = layer.strokeWidth
                                color = layer.strokeColorArgb
                                clearShadowLayer()
                            }
                            canvas.drawText(line, 0f, y, strokePaint)
                        }
                        canvas.drawText(line, 0f, y, textPaint)
                        y += lineHeight
                    }
                }
            }
            canvas.restore()
        }

        // Draw Brush Strokes layer
        if (brushStrokes.isNotEmpty()) {
            val strokeLayerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
            for (stroke in brushStrokes) {
                if (stroke.points.isEmpty()) continue
                val path = Path()
                path.moveTo(stroke.points.first().x * width, stroke.points.first().y * height)
                for (i in 1 until stroke.points.size) {
                    val p = stroke.points[i]
                    path.lineTo(p.x * width, p.y * height)
                }
                val brushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                    strokeWidth = stroke.strokeWidth
                    if (stroke.isEraser) {
                        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                    } else {
                        color = stroke.colorArgb
                        alpha = (stroke.opacity * 255).toInt().coerceIn(0, 255)
                        if (stroke.isGlow) {
                            maskFilter = BlurMaskFilter(stroke.strokeWidth * 0.7f, BlurMaskFilter.Blur.SOLID)
                        }
                    }
                }
                canvas.drawPath(path, brushPaint)
            }
            canvas.restoreToCount(strokeLayerId)
        }

        // Apply Vignette if > 0
        if (!ignoreFiltersAndAdjustments && adjustments.vignette > 0f) {
            val strength = (adjustments.vignette / 100f).coerceIn(0f, 1f)
            val radius = maxOf(width, height) * 0.75f
            val gradient = RadialGradient(
                width / 2f,
                height / 2f,
                radius,
                intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb((strength * 210).toInt(), 0, 0, 0)),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
            val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = gradient
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vigPaint)
        }

        return out
    }

    fun generateFilterPreview(source: Bitmap, preset: FilterPreset): Bitmap {
        val thumbSize = 140
        val ratio = min(thumbSize.toFloat() / source.width, thumbSize.toFloat() / source.height)
        val w = (source.width * ratio).toInt().coerceAtLeast(1)
        val h = (source.height * ratio).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(source, w, h, true)
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(getFilterColorMatrix(preset))
        }
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        return out
    }

    fun autoEnhanceBitmap(source: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cm = ColorMatrix(
            floatArrayOf(
                1.18f, 0f, 0f, 0f, -12f,
                0f, 1.18f, 0f, 0f, -12f,
                0f, 0f, 1.18f, 0f, -12f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val sat = ColorMatrix().apply { setSaturation(1.18f) }
        cm.postConcat(sat)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    fun applyBoxBlur(source: Bitmap): Bitmap {
        val scale = 0.12f
        val smallW = (source.width * scale).toInt().coerceAtLeast(4)
        val smallH = (source.height * scale).toInt().coerceAtLeast(4)
        val small = Bitmap.createScaledBitmap(source, smallW, smallH, true)
        return Bitmap.createScaledBitmap(small, source.width, source.height, true)
    }

    fun cropBitmapToAspectRatio(source: Bitmap, ratioW: Int, ratioH: Int): Bitmap {
        if (ratioW <= 0 || ratioH <= 0) return source
        val targetRatio = ratioW.toFloat() / ratioH.toFloat()
        val srcRatio = source.width.toFloat() / source.height.toFloat()
        var cropW = source.width
        var cropH = source.height
        var x = 0
        var y = 0
        if (srcRatio > targetRatio) {
            cropW = (source.height * targetRatio).toInt()
            x = (source.width - cropW) / 2
        } else {
            cropH = (source.width / targetRatio).toInt()
            y = (source.height - cropH) / 2
        }
        return Bitmap.createBitmap(source, x.coerceAtLeast(0), y.coerceAtLeast(0), cropW.coerceAtLeast(1), cropH.coerceAtLeast(1))
    }

    fun rotateBitmap90(source: Bitmap): Bitmap {
        val matrix = Matrix().apply { postRotate(90f) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun flipBitmapHorizontal(source: Bitmap): Bitmap {
        val matrix = Matrix().apply { postScale(-1f, 1f, source.width / 2f, source.height / 2f) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int, paint: Paint) {
        val path = Path()
        val step = Math.PI / points
        var angle = -Math.PI / 2.0
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) outerR else innerR
            val x = (cx + cos(angle) * r).toFloat()
            val y = (cy + sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            angle += step
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawArrow(canvas: Canvas, rect: RectF, paint: Paint) {
        val path = Path()
        val midY = rect.centerY()
        val headX = rect.right - rect.width() * 0.35f
        val shaftH = rect.height() * 0.25f
        path.moveTo(rect.left, midY - shaftH)
        path.lineTo(headX, midY - shaftH)
        path.lineTo(headX, rect.top)
        path.lineTo(rect.right, midY)
        path.lineTo(headX, rect.bottom)
        path.lineTo(headX, midY + shaftH)
        path.lineTo(rect.left, midY + shaftH)
        path.close()
        canvas.drawPath(path, paint)
    }
}
