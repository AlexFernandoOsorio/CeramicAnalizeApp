package org.tesis.ie.ceramic.ui.categories

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.tesis.ie.ceramic.data.AssetCategoryRepository
import org.tesis.ie.ceramic.domain.models.CeramicCategory
import org.tesis.ie.ceramic.domain.models.CeramicForm
import org.tesis.ie.ceramic.ui.theme.CeramicColors
import org.tesis.ie.ceramic.ui.theme.CeramicTheme

private val Forest = CeramicColors.Text
private val Olive = CeramicColors.MutedAccent
private val PrimaryAccent = CeramicColors.Accent
private val White = CeramicColors.White

@DrawableRes
private fun CeramicCategory.imageRes(context: android.content.Context): Int =
    context.resources.getIdentifier(
        "category_${code.lowercase().replace("ñ", "nn")}",
        "drawable",
        context.packageName
    )

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ListCategoriesScreen(
    onBackClick: () -> Unit,
    onClassifyClick: () -> Unit,
    categoriesOverride: List<CeramicCategory>? = null
) {
    val context = LocalContext.current
    val categories = remember(categoriesOverride) {
        categoriesOverride ?: AssetCategoryRepository(context).getCategories()
    }
    val pagerState = rememberPagerState(pageCount = { categories.size })
    val pagerScope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var sheetCategory by remember { mutableStateOf<CeramicCategory?>(null) }
    var highlightedForm by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pagerState.currentPage) { selectedTab = 0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Categorías") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${categories.size}",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(Color.White.copy(alpha = 0.16f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        },
        containerColor = White
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val category = categories[page]
                val categoryImage = category.imageRes(context)
                val accent = CeramicColors.Accent

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(22.dp))
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .alpha(if (categoryImage != 0) 1f else 0f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (categoryImage != 0) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(categoryImage),
                                contentDescription = category.name,
                                modifier = Modifier.size(190.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "CLASE ${category.code}",
                        color = Olive,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = category.shortName.uppercase(),
                        color = Forest,
                        fontWeight = FontWeight.Light,
                        fontSize = 25.sp
                    )
                    Text(
                        text = category.name,
                        color = Forest,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryAction(
                            label = "Ver ${category.forms.size} formas",
                            background = PrimaryAccent,
                            foreground = White,
                            onClick = {
                                sheetCategory = category
                                highlightedForm = null
                            }
                        )
                        CategoryAction(
                            label = "Clasificar pieza",
                            background = PrimaryAccent.copy(alpha = 0.5f),
                            foreground = White,
                            onClick = onClassifyClick
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(252.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFCF4).copy(alpha = 0.94f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Olive.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                    .padding(4.dp)
                            ) {
                                CategoryTab("Descripción", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                                CategoryTab("Formas", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            if (selectedTab == 0) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp, 68.dp)
                                            .background(accent.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            category.code,
                                            color = Forest,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 34.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(category.name, fontWeight = FontWeight.Black, fontSize = 17.sp)
                                        Text(category.type, color = Olive, fontSize = 12.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    category.description,
                                    color = Forest,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    maxLines = 7,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(category.forms) { form ->
                                        Text(
                                            text = form.id,
                                            color = Forest,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            modifier = Modifier
                                                .background(accent.copy(alpha = 0.18f), CircleShape)
                                                .clickable {
                                                    sheetCategory = category
                                                    highlightedForm = form.id
                                                }
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LazyRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(CeramicColors.White)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(categories.indices.toList()) { index ->
                    val category = categories[index]
                    val categoryImage = category.imageRes(context)
                    val selected = pagerState.currentPage == index
                    Column(
                        modifier = Modifier
                            .width(66.dp)
                            .height(96.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) CeramicColors.SoftAccent else Color.Transparent
                            )
                            .clickable { pagerScope.launch { pagerState.animateScrollToPage(index) } }
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(categoryImage),
                            contentDescription = category.shortName,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            category.code,
                            color = if (selected) PrimaryAccent else CeramicColors.SecondaryText,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                        Text(
                            category.shortName,
                            color = if (selected) PrimaryAccent else CeramicColors.SecondaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

        }
    }

    sheetCategory?.let { category ->
        ModalBottomSheet(
            onDismissRequest = {
                sheetCategory = null
                highlightedForm = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CategorySheet(
                category = category,
                highlightedForm = highlightedForm,
                onClose = {
                    sheetCategory = null
                    highlightedForm = null
                }
            )
        }
    }
}

@Composable
private fun CategoryAction(label: String, background: Color, foreground: Color, onClick: () -> Unit) {
    Text(
        text = label,
        color = foreground,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 13.sp,
        modifier = Modifier
            .background(background, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun CategoryTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (selected) Forest else Olive,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        fontSize = 13.sp,
        modifier = modifier
            .background(if (selected) Color.White else Color.Transparent, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
}

@Composable
private fun CategorySheet(
    category: CeramicCategory,
    highlightedForm: String?,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val categoryImage = category.imageRes(context)
    var expandedId by remember(category.code, highlightedForm) { mutableStateOf(highlightedForm) }
    val listState = rememberLazyListState()

    LaunchedEffect(category.code, highlightedForm) {
        val index = category.forms.indexOfFirst { it.id == highlightedForm }
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryAccent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (categoryImage != 0) {
                androidx.compose.foundation.Image(
                    painter = painterResource(categoryImage),
                    contentDescription = null,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("CLASE ${category.code}", color = Olive, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(category.name, color = Forest, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            IconButton(onClick = onClose) {
                Text("×", color = Forest, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 12.dp)
        ) {
            items(category.forms) { form ->
                val expanded = expandedId == form.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (expanded) CeramicColors.Accent.copy(alpha = 0.16f) else Color.Transparent,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { expandedId = if (expanded) null else form.id }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            form.id,
                            color = Forest,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .background(Olive.copy(alpha = 0.12f), RoundedCornerShape(7.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(form.name, color = Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    if (expanded) {
                        Text(
                            form.description,
                            color = PrimaryAccent,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(start = 48.dp, top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ListCategoriesScreenPreview() {
    val previewCategories = listOf(
        CeramicCategory(
            code = "A",
            shortName = "Cántaros",
            name = "Cántaros de base cónica",
            type = "Con gollete",
            accent = "#EF3B35",
            description = "La forma más conocida y frecuente de la cerámica inca, con cuerpo ovoide y base cónica.",
            forms = listOf(
                CeramicForm(
                    id = "A1",
                    name = "Cántaro de base cónica simple",
                    description = "Vasija de gollete alto, cuerpo ovoide y base cónica."
                ),
                CeramicForm(
                    id = "A2",
                    name = "Cántaro con hombros altos",
                    description = "Variante de cuerpo ovoide con hombros pronunciados."
                )
            )
        )
    )

    CeramicTheme {
        ListCategoriesScreen(
            onBackClick = {},
            onClassifyClick = {},
            categoriesOverride = previewCategories
        )
    }
}