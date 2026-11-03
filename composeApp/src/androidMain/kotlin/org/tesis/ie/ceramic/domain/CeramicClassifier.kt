package org.tesis.ie.ceramic.domain

import org.tesis.ie.ceramic.domain.models.CeramicImage
import org.tesis.ie.ceramic.domain.models.Classification

interface CeramicClassifier {

    /** Returns the model probabilities for every supported ceramic class. */
    fun classify(image: CeramicImage): List<Classification>

    fun close()
}