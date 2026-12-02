package com.Eyeveil.app

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

class FaceCountAnalyzer(
    private val minIntervalMs: Long = 500L,
    private val onResult: (faceCount: Int) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setMinFaceSize(0.08f)
            .build()
    )

    private var lastAnalyzedTime = 0L

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val now = System.currentTimeMillis()
        val mediaImage = imageProxy.image

        if (mediaImage == null || now - lastAnalyzedTime < minIntervalMs) {
            imageProxy.close()
            return
        }
        lastAnalyzedTime = now

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        detector.process(image)
            .addOnSuccessListener { faces -> onResult(faces.size) }
            .addOnFailureListener { onResult(-1) }
            .addOnCompleteListener { imageProxy.close() }
    }

    fun close() = detector.close()
}