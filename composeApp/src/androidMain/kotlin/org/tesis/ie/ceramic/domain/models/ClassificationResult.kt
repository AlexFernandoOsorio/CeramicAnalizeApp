package org.tesis.ie.ceramic.domain.models

data class ClassificationResult(
    val topCandidates: List<Classification>,
    val recognized: Boolean,
)
