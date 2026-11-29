package org.tesis.ie.ceramic.data

import android.content.Context
import org.json.JSONArray
import org.tesis.ie.ceramic.domain.CategoryRepository
import org.tesis.ie.ceramic.domain.models.CeramicCategory
import org.tesis.ie.ceramic.domain.models.CeramicForm

class AssetCategoryRepository(
    private val context: Context
) : CategoryRepository {

    override fun getCategories(): List<CeramicCategory> {
        val json = context.assets.open(CATEGORIES_FILE)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val array = JSONArray(json)

        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val formsJson = item.getJSONArray("formas")
                val forms = buildList {
                    for (formIndex in 0 until formsJson.length()) {
                        val form = formsJson.getJSONObject(formIndex)
                        add(
                            CeramicForm(
                                id = form.getString("id"),
                                name = form.getString("nombre"),
                                description = form.optString("descripcion")
                            )
                        )
                    }
                }

                add(
                    CeramicCategory(
                        code = item.getString("codigo"),
                        shortName = item.getString("nombreCorto"),
                        name = item.getString("nombre"),
                        type = item.optString("tipo"),
                        accent = item.getString("acento"),
                        description = item.getString("descripcion"),
                        forms = forms
                    )
                )
            }
        }
    }

    private companion object {
        const val CATEGORIES_FILE = "data/categories.json"
    }
}
