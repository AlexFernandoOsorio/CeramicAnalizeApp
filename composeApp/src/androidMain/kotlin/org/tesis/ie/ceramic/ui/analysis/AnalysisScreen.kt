package org.tesis.ie.ceramic.ui.analysis

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.tesis.ie.ceramic.domain.CeramicClassifier
import org.tesis.ie.ceramic.domain.CeramicClassifierFactory
import org.tesis.ie.ceramic.domain.models.CeramicImage
import org.tesis.ie.ceramic.domain.models.ClassificationResult
import org.tesis.ie.ceramic.domain.usecases.ClassifyCeramicImage
import org.tesis.ie.ceramic.ui.theme.CeramicColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    bitmap: Bitmap,
    classifierFactory: CeramicClassifierFactory,
    onBackClick: () -> Unit,
    onAnalysisComplete: (ClassificationResult) -> Unit
) {
    var progress by remember { mutableIntStateOf(0) }

    LaunchedEffect(bitmap) {
        val result = withContext(Dispatchers.Default) {
            val classifier = classifierFactory.create()
            try {
                val pixels = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                ClassifyCeramicImage(classifier)(
                    CeramicImage(bitmap.width, bitmap.height, pixels)
                )
            } finally {
                classifier.close()
            }
        }

        while (progress < 100) {
            progress = (progress + 2).coerceAtMost(100)
            delay(45)
        }
        onAnalysisComplete(result)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Analisis",
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = FontWeight.Bold,
                        color = CeramicColors.Text
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CeramicColors.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(22.dp))
            Text("Procesando...", fontSize = 28.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "$progress%",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = CeramicColors.Accent,
                trackColor = CeramicColors.Divider
            )

            Spacer(Modifier.height(18.dp))
            Text(
                "Estamos analizando su muestra y le devolveremos los resultados en breve.",
                fontSize = 22.sp,
                lineHeight = 31.sp
            )

            Spacer(Modifier.height(24.dp))
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Muestra seleccionada",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(Modifier.height(20.dp))
            Text("ID de muestra", fontSize = 20.sp)
            Text("12345", fontSize = 18.sp, color = Color(0xFF777777))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AnalysisScreenPreview() {
    val bitmap = Bitmap.createBitmap(320, 320, Bitmap.Config.ARGB_8888)
    val classifierFactory = CeramicClassifierFactory {
        object : CeramicClassifier {
            override fun classify(image: CeramicImage) = emptyList<org.tesis.ie.ceramic.domain.models.Classification>()
            override fun close() = Unit
        }
    }

    AnalysisScreen(
        bitmap = bitmap,
        classifierFactory = classifierFactory,
        onBackClick = {},
        onAnalysisComplete = {}
    )
}
