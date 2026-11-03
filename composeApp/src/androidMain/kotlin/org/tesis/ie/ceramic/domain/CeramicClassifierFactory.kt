package org.tesis.ie.ceramic.domain

fun interface CeramicClassifierFactory {
    /** Creates a classifier whose resources must be released with [CeramicClassifier.close]. */
    fun create(): CeramicClassifier
}
