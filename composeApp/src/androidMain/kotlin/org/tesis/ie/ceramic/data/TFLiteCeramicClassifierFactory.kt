package org.tesis.ie.ceramic.data

import android.content.Context
import org.tesis.ie.ceramic.domain.CeramicClassifier
import org.tesis.ie.ceramic.domain.CeramicClassifierFactory

class TFLiteCeramicClassifierFactory(
    context: Context
) : CeramicClassifierFactory {
    private val applicationContext = context.applicationContext

    override fun create(): CeramicClassifier = TFLITECeramicModel(applicationContext)
}
