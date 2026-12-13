package com.photostudio.pro.engine

import android.graphics.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.tasks.await

object AiEngine {

    suspend fun removeBackground(source: Bitmap): Bitmap? {
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundBitmap()
            .build()
        val segmenter = SubjectSegmentation.getClient(options)
        val inputImage = InputImage.fromBitmap(source, 0)
        val result = segmenter.process(inputImage).await()
        return result.foregroundBitmap
    }

    suspend fun applyPortraitBokeh(source: Bitmap): Bitmap? {
        val foreground = removeBackground(source) ?: return null
        val blurredBg = ImageProcessor.applyBoxBlur(source)
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(blurredBg, 0f, 0f, paint)
        canvas.drawBitmap(foreground, 0f, 0f, paint)
        return out
    }

    suspend fun beautifyFaces(source: Bitmap): Bitmap {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .build()
        val detector = FaceDetection.getClient(options)
        val inputImage = InputImage.fromBitmap(source, 0)
        val faces = detector.process(inputImage).await()

        if (faces.isEmpty()) {
            return ImageProcessor.autoEnhanceBitmap(source)
        }

        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)
        val softSource = ImageProcessor.applyBoxBlur(source)
        for (face in faces) {
            val rect = RectF(face.boundingBox)
            val path = Path().apply { addOval(rect, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(path)
            val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                alpha = 72
                colorFilter = ColorMatrixColorFilter(
                    ColorMatrix(
                        floatArrayOf(
                            1.06f, 0f, 0f, 0f, 8f,
                            0f, 1.04f, 0f, 0f, 6f,
                            0f, 0f, 1.0f, 0f, 2f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
            }
            canvas.drawBitmap(softSource, 0f, 0f, blendPaint)
            canvas.restore()
        }
        return out
    }
}
