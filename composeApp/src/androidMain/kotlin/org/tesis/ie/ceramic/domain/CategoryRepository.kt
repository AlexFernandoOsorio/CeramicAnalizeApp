package org.tesis.ie.ceramic.domain

import org.tesis.ie.ceramic.domain.models.CeramicCategory

interface CategoryRepository {
    fun getCategories(): List<CeramicCategory>
}
