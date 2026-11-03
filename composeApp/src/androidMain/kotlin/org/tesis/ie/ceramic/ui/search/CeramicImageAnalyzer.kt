package org.tesis.ie.ceramic.ui.search

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import org.tesis.ie.ceramic.domain.models.CeramicImage
import org.tesis.ie.ceramic.domain.models.ClassificationResult
import org.tesis.ie.ceramic.domain.usecases.ClassifyCeramicImage

class CeramicImageAnalyzer(
    private val classifyCeramicImage: ClassifyCeramicImage,
    private val onResults: (ClassificationResult) -> Unit
) : ImageAnalysis.Analyzer {

    private var frameSkipCounter = 0

    override fun analyze(image: ImageProxy) {
        try {
            if (frameSkipCounter++ % 60 == 0) {
                val frame = image.toBitmap()
                val rotationDegrees = image.imageInfo.rotationDegrees
                val orientedBitmap = if (rotationDegrees % 360 == 0) {
                    frame
                } else {
                    Bitmap.createBitmap(
                        frame,
                        0,
                        0,
                        frame.width,
                        frame.height,
                        Matrix().apply { postRotate(rotationDegrees.toFloat()) },
                        true
                    ).also { frame.recycle() }
                }

                try {
                    val pixels = IntArray(orientedBitmap.width * orientedBitmap.height)
                    orientedBitmap.getPixels(
                        pixels,
                        0,
                        orientedBitmap.width,
                        0,
                        0,
                        orientedBitmap.width,
                        orientedBitmap.height
                    )
                    onResults(
                        classifyCeramicImage(
                            CeramicImage(orientedBitmap.width, orientedBitmap.height, pixels)
                        )
                    )
                } finally {
                    orientedBitmap.recycle()
                }
            }
        } finally {
            image.close()
        }
    }
}