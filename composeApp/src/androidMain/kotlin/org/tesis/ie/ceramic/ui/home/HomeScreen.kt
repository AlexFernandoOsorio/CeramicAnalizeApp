package org.tesis.ie.ceramic.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.tesis.ie.ceramic.R
import org.tesis.ie.ceramic.ui.theme.CeramicColors

data class Category(@DrawableRes val iconResId: Int, val name: String, val backgroundColor: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onInvestigationClick: () -> Unit,
    onInformationClick: () -> Unit,
    onListCategoriesClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio", color = CeramicColors.Text) },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = CeramicColors.Text)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CeramicColors.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CeramicColors.Cream)
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            val categories = listOf(
                Category(R.drawable.ic_camera, stringResource(R.string.home_title1), CeramicColors.Accent),
                Category(R.drawable.ic_categories, stringResource(R.string.home_title2), CeramicColors.Accent),
                Category(R.drawable.ic_investigation, stringResource(R.string.home_title3), CeramicColors.Accent),
                Category(R.drawable.ic_contact, stringResource(R.string.home_title4), CeramicColors.Accent),
                Category(R.drawable.ic_manual, stringResource(R.string.home_title5), CeramicColors.Accent),
                Category(R.drawable.ic_info, stringResource(R.string.home_title6), CeramicColors.Accent)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(categories) { category ->
                    CategoryItem(
                        category = category,
                        onCategoryClick = { selectedCategory ->
                            if (selectedCategory.name == "Investigación") onInvestigationClick()
                            if (selectedCategory.name == "Información") onInformationClick()
                            if (selectedCategory.name == "Lista de categorías") onListCategoriesClick()
                            if (selectedCategory.name == "Reconocimiento") onSearchClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryItem(
    category: Category,
    onCategoryClick: (Category) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(IntrinsicSize.Max)
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(category.backgroundColor)
                .wrapContentSize(Alignment.Center)
                .clickable { onCategoryClick(category) }
        ) {
            androidx.compose.material3.Icon(
                painter = painterResource(id = category.iconResId),
                contentDescription = category.name,
                modifier = Modifier.size(40.dp),
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.name,
            fontSize = 13.sp,
            color = CeramicColors.Text,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        onSearchClick = {},
        onInvestigationClick = {},
        onInformationClick = {},
        onListCategoriesClick = {}
    )
}
