package org.tesis.ie.ceramic.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tesis.ie.ceramic.domain.CeramicClassifier
import org.tesis.ie.ceramic.domain.models.CeramicImage
import org.tesis.ie.ceramic.domain.models.Classification
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TFLITECeramicModel(context: Context) : CeramicClassifier {

    private val interpreter: Interpreter
    private val labels: List<String>

    init {
        val modelBuffer = context.assets.openFd(MODEL_FILE).use { asset ->
            asset.createInputStream().channel.use { channel ->
                channel.map(
                    java.nio.channels.FileChannel.MapMode.READ_ONLY,
                    asset.startOffset,
                    asset.declaredLength
                )
            }
        }
        interpreter = Interpreter(modelBuffer, Interpreter.Options().setNumThreads(4))
        require(interpreter.getInputTensor(0).shape().contentEquals(INPUT_SHAPE)) {
            "El modelo espera una entrada ${INPUT_SHAPE.contentToString()}."
        }
        require(interpreter.getInputTensor(0).dataType() == DataType.FLOAT32) {
            "El modelo debe recibir una entrada float32."
        }

        val codes = context.assets.open(LABELS_FILE).bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.map(String::trim).filter(String::isNotEmpty).toList()
        }
        require(codes == LABEL_NAMES.keys.toList()) {
            "$LABELS_FILE debe contener los códigos A-P en el orden de salida del modelo."
        }
        labels = codes.map { code -> "$code - ${LABEL_NAMES.getValue(code)}" }
    }

    override fun classify(image: CeramicImage): List<Classification> {
        val source = Bitmap.createBitmap(
            image.pixels,
            image.width,
            image.height,
            Bitmap.Config.ARGB_8888
        )
        val input = try {
            letterbox(source)
        } finally {
            source.recycle()
        }
        val inputBuffer = ByteBuffer.allocateDirect(INPUT_BYTES).order(ByteOrder.nativeOrder())
        val pixels = IntArray(IMAGE_SIZE * IMAGE_SIZE)
        try {
            input.getPixels(pixels, 0, IMAGE_SIZE, 0, 0, IMAGE_SIZE, IMAGE_SIZE)
        } finally {
            input.recycle()
        }

        for (pixel in pixels) {
            inputBuffer.putFloat(((pixel shr 16) and 0xFF).toFloat())
            inputBuffer.putFloat(((pixel shr 8) and 0xFF).toFloat())
            inputBuffer.putFloat((pixel and 0xFF).toFloat())
        }
        inputBuffer.rewind()

        val probabilityOutputIndex = outputIndexForSize(PROBABILITY_COUNT)
        val embeddingOutputIndex = outputIndexForSize(EMBEDDING_SIZE)
        val probabilities = Array(1) { FloatArray(PROBABILITY_COUNT) }
        val embedding = Array(1) { FloatArray(EMBEDDING_SIZE) }
        interpreter.runForMultipleInputsOutputs(
            arrayOf(inputBuffer),
            mapOf(
                probabilityOutputIndex to probabilities,
                embeddingOutputIndex to embedding
            )
        )

        return probabilities[0].indices
            .map { index -> Classification(labels[index], probabilities[0][index]) }
    }

    private fun letterbox(bitmap: Bitmap): Bitmap {
        val scale = IMAGE_SIZE.toFloat() / maxOf(bitmap.width, bitmap.height)
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val output = Bitmap.createBitmap(IMAGE_SIZE, IMAGE_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawColor(Color.rgb(128, 128, 128))
        val left = (IMAGE_SIZE - width) / 2f
        val top = (IMAGE_SIZE - height) / 2f
        canvas.drawBitmap(
            bitmap,
            null,
            android.graphics.RectF(left, top, left + width, top + height),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )
        return output
    }

    private fun outputIndexForSize(size: Int): Int {
        val matches = (0 until interpreter.outputTensorCount)
            .filter { interpreter.getOutputTensor(it).shape().contentEquals(intArrayOf(1, size)) }
        require(matches.size == 1) {
            "No se encontró exactamente una salida del modelo con forma [1, $size]."
        }
        return matches.single()
    }

    override fun close() {
        interpreter.close()
    }

    private companion object {
        const val MODEL_FILE = "modelo_fp16.tflite"
        const val LABELS_FILE = "labels.txt"
        const val IMAGE_SIZE = 224
        const val PROBABILITY_COUNT = 17
        const val EMBEDDING_SIZE = 960
        const val INPUT_BYTES = IMAGE_SIZE * IMAGE_SIZE * 3 * Float.SIZE_BYTES
        val INPUT_SHAPE = intArrayOf(1, IMAGE_SIZE, IMAGE_SIZE, 3)

        val LABEL_NAMES = linkedMapOf(
            "A" to "Cántaros de base cónica (aríbalos)",
            "B" to "Botellas / cántaros de cuello estrecho y alargado",
            "C" to "Jarras / cántaros de cuello ancho y alargado",
            "D" to "Vasijas de boca ancha y asas laterales",
            "E" to "Ollas de base cónica-aguda",
            "F" to "Recipientes de paredes verticales-oblicuas (cuencos de dos asas)",
            "G" to "Ollas de cuerpo esférico",
            "H" to "Ollas con soporte (con o sin pie)",
            "I" to "Platos y escudillas",
            "J" to "Platos con soporte-aplicación",
            "K" to "Cuencos",
            "L" to "Utensilios",
            "M" to "Vasos",
            "N" to "Accesorios con aditamento (tapas)",
            "Ñ" to "Instrumentos útiles",
            "O" to "Instrumentos de entretenimiento",
            "P" to "Caleros"
        )
    }
}
