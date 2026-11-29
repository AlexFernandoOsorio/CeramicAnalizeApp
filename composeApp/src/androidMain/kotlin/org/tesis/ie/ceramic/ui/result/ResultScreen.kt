package org.tesis.ie.ceramic.ui.result

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.tesis.ie.ceramic.domain.models.ClassificationResult
import org.tesis.ie.ceramic.domain.models.Classification
import org.tesis.ie.ceramic.R
import org.tesis.ie.ceramic.ui.theme.CeramicTheme
import org.tesis.ie.ceramic.ui.theme.CeramicColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    bitmap: Bitmap?,
    result: ClassificationResult,
    onBackClick: () -> Unit,
    onMoreInfoClick: () -> Unit
) {
    val candidate = result.topCandidates.firstOrNull()
    val title = candidate?.name ?: "Ceramica no reconocida"
    val probability = (candidate?.score ?: 0f) * 100f
    val code = title.substringBefore(" ").trim()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Resultado",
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
                .background(CeramicColors.White)
        ) {
            Text(
                if (result.recognized) title.drop(4).trimStart() else "No reconocido",
                fontSize = 31.sp,
                color = CeramicColors.MutedAccent,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
            Text(
                "Probabilidad: %.1f%%".format(probability),
                fontSize = 17.sp,
                color = CeramicColors.MutedAccent,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = CeramicColors.MutedAccent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoRow("Lugar", "Peru", Modifier.weight(1f))
                InfoRow("Fecha", "Periodo por determinar", Modifier.weight(1f))
            }
            HorizontalDivider(color = CeramicColors.MutedAccent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoRow("Material", "Ceramico", Modifier.weight(1f))
                InfoRow("Tipo", code, Modifier.weight(1f))
            }
            HorizontalDivider(color = CeramicColors.MutedAccent)

            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    painterResource(R.drawable.ic_manual),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = CeramicColors.Text
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Probabilidades", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    result.topCandidates.take(5).forEach {
                        Text(
                            "${it.name.drop(4).trimStart()}: %.1f%%".format(it.score * 100f),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = CeramicColors.SecondaryText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Resultado",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEFEFEF))
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onMoreInfoClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CeramicColors.Accent)
            ) {
                Text("Mas informacion", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(vertical = 12.dp)) {
        Text(label, fontSize = 17.sp, color = CeramicColors.MutedAccent)
        Text(value, fontSize = 20.sp, color = CeramicColors.Text)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResultScreenPreview() {
    CeramicTheme {
        ResultScreen(
            bitmap = null,
            result = ClassificationResult(
                topCandidates = listOf(
                    Classification("A - Cerámica de la cultura Chimú (1100-1470 d.C.)", 0.94f),
                    Classification("B - Cerámica Lambayeque", 0.04f),
                    Classification("C - Cerámica Moche", 0.02f)
                ),
                recognized = true
            ),
            onBackClick = {},
            onMoreInfoClick = {}
        )
    }
}
