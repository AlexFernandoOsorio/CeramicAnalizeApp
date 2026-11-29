package org.tesis.ie.ceramic.domain.models

data class CeramicCategory(
    val code: String,
    val shortName: String,
    val name: String,
    val type: String,
    val accent: String,
    val description: String,
    val forms: List<CeramicForm>
)
