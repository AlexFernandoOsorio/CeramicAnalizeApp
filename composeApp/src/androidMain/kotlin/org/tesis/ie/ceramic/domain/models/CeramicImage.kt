package org.tesis.ie.ceramic.domain.models

/** Platform-independent ARGB pixel data used as the classifier's input boundary. */
class CeramicImage(
    val width: Int,
    val height: Int,
    pixels: IntArray
) {
    val pixels: IntArray = pixels.copyOf()

    init {
        require(width > 0 && height > 0) { "Las dimensiones de la imagen deben ser positivas." }
        require(pixels.size.toLong() == width.toLong() * height) {
            "La cantidad de píxeles no coincide con las dimensiones."
        }
    }
}
