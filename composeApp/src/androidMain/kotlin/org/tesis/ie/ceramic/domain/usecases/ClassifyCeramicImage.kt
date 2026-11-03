package org.tesis.ie.ceramic.domain.usecases

import org.tesis.ie.ceramic.domain.CeramicClassifier
import org.tesis.ie.ceramic.domain.models.CeramicImage
import org.tesis.ie.ceramic.domain.models.ClassificationResult

class ClassifyCeramicImage(
    private val classifier: CeramicClassifier
) {
    operator fun invoke(image: CeramicImage): ClassificationResult {
        val candidates = classifier.classify(image)
            .sortedByDescending { it.score }
            .take(TOP_CANDIDATES)

        return ClassificationResult(
            topCandidates = candidates,
            recognized = candidates.firstOrNull()?.score?.let { it >= RECOGNITION_THRESHOLD } == true
        )
    }

    companion object {
        const val RECOGNITION_THRESHOLD = 0.59f
        private const val TOP_CANDIDATES = 5
    }
}
