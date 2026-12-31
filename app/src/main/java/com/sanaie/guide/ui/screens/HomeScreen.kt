package com.sanaie.guide.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanaie.guide.data.FormulaCatalog
import com.sanaie.guide.data.TradeCategory
import com.sanaie.guide.ui.components.FormulaListItem
import com.sanaie.guide.ui.components.SimpleSearchBar

private const val TAB_ALL = 0
private const val TAB_FAVORITES = 1
private const val TAB_RECENT = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    listState: LazyListState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedTabIndex: Int,
    onSelectTabIndex: (Int) -> Unit,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    darkTheme: Boolean,
    hasUpdateBadge: Boolean,
    onOpenUpdates: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectTrade: (String) -> Unit,
    onSelectFormula: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val searchResults = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList() else FormulaCatalog.search(searchQuery)
    }

    val favoriteFormulas = remember(favoriteIds, selectedTabIndex) {
        if (selectedTabIndex == TAB_FAVORITES) FormulaCatalog.allFormulas.filter { it.id in favoriteIds }
        else emptyList()
    }

    val recentFormulas = remember(recentIds, selectedTabIndex) {
        if (selectedTabIndex == TAB_RECENT) recentIds.mapNotNull { FormulaCatalog.getFormula(it) }
        else emptyList()
    }

    val craftsmanPairs = remember { FormulaCatalog.craftsmanTrades.chunked(2) }
    val engineeringPairs = remember { FormulaCatalog.engineeringTrades.chunked(2) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = "دليل الصنايعي والمهندس",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "${FormulaCatalog.trades.size} قسم • ${FormulaCatalog.allFormulas.size} معادلة جاهزة للحساب",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenUpdates) {
                        BadgedBox(
                            badge = {
                                if (hasUpdateBadge) {
                                    Badge(containerColor = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "التحديثات"
                            )
                        }
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "تبديل المظهر"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "search_bar", contentType = "search") {
                SimpleSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "ابحث عن أي معادلة (عزم، كانات، تربة، سلك، طوب...)"
                )
            }

            if (searchQuery.isNotBlank()) {
                item(key = "search_header", contentType = "header") {
                    Text(
                        text = "نتائج البحث (${searchResults.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                if (searchResults.isEmpty()) {
                    item(key = "search_empty", contentType = "empty") {
                        EmptyStateCard(
                            title = "مفيش معادلة مطابقة لبحثك",
                            subtitle = "جرّب كلمة أبسط زي: عزم، كانات، خرسانة، مساحة، سلك، دهان، أو خزان."
                        )
                    }
                } else {
                    items(
                        items = searchResults,
                        key = { it.id },
                        contentType = { "formula" }
                    ) { formula ->
                        FormulaListItem(
                            formula = formula,
                            trade = FormulaCatalog.getTrade(formula.tradeId),
                            isFavorite = formula.id in favoriteIds,
                            showTradeBadge = true,
                            onClick = { onSelectFormula(formula.id) },
                            onToggleFavorite = { onToggleFavorite(formula.id) }
                        )
                    }
                }
            } else {
                item(key = "tabs", contentType = "tabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTabIndex == TAB_ALL,
                            onClick = { onSelectTabIndex(TAB_ALL) },
                            label = { Text("الكل") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        FilterChip(
                            selected = selectedTabIndex == TAB_FAVORITES,
                            onClick = { onSelectTabIndex(TAB_FAVORITES) },
                            label = { Text("المفضلة (${favoriteIds.size})") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                        FilterChip(
                            selected = selectedTabIndex == TAB_RECENT,
                            onClick = { onSelectTabIndex(TAB_RECENT) },
                            label = { Text("الأخيرة") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                when (selectedTabIndex) {
                    TAB_ALL -> {
                        item(key = "sec_craft", contentType = "header") {
                            SectionTitle(
                                title = "المهن والحرف الفنية",
                                badge = "${FormulaCatalog.craftsmanFormulaCount} معادلة"
                            )
                        }
                        items(
                            items = craftsmanPairs,
                            key = { pair -> "craft_${pair.first().id}" },
                            contentType = { "trade_pair" }
                        ) { pair ->
                            TradePairRow(pair = pair, onSelectTrade = onSelectTrade)
                        }

                        item(key = "sec_eng", contentType = "header") {
                            SectionTitle(
                                title = "مراحل الإنشاء والهندسة المدنية",
                                badge = "${FormulaCatalog.engineeringFormulaCount} معادلة",
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(
                            items = engineeringPairs,
                            key = { pair -> "eng_${pair.first().id}" },
                            contentType = { "trade_pair" }
                        ) { pair ->
                            TradePairRow(pair = pair, onSelectTrade = onSelectTrade)
                        }
                    }

                    TAB_FAVORITES -> {
                        if (favoriteFormulas.isEmpty()) {
                            item(key = "fav_empty", contentType = "empty") {
                                EmptyStateCard(
                                    title = "لسه مفيش معادلات في المفضلة",
                                    subtitle = "اضغط على علامة النجمة جنب أي معادلة عشان توصلها بسرعة من هنا."
                                )
                            }
                        } else {
                            items(
                                items = favoriteFormulas,
                                key = { it.id },
                                contentType = { "formula" }
                            ) { formula ->
                                FormulaListItem(
                                    formula = formula,
                                    trade = FormulaCatalog.getTrade(formula.tradeId),
                                    isFavorite = true,
                                    showTradeBadge = true,
                                    onClick = { onSelectFormula(formula.id) },
                                    onToggleFavorite = { onToggleFavorite(formula.id) }
                                )
                            }
                        }
                    }

                    TAB_RECENT -> {
                        if (recentFormulas.isEmpty()) {
                            item(key = "recent_empty", contentType = "empty") {
                                EmptyStateCard(
                                    title = "مفيش معادلات مفتوحة مؤخراً",
                                    subtitle = "المعادلات اللي بتفتحها وتحسب بيها هتظهر هنا للوصول السريع."
                                )
                            }
                        } else {
                            items(
                                items = recentFormulas,
                                key = { it.id },
                                contentType = { "formula" }
                            ) { formula ->
                                FormulaListItem(
                                    formula = formula,
                                    trade = FormulaCatalog.getTrade(formula.tradeId),
                                    isFavorite = formula.id in favoriteIds,
                                    showTradeBadge = true,
                                    onClick = { onSelectFormula(formula.id) },
                                    onToggleFavorite = { onToggleFavorite(formula.id) }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    badge: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = badge,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun TradePairRow(
    pair: List<TradeCategory>,
    onSelectTrade: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        pair.forEach { trade ->
            TradeGridCard(
                trade = trade,
                formulaCount = FormulaCatalog.getFormulaCount(trade.id),
                onClick = { onSelectTrade(trade.id) },
                modifier = Modifier.weight(1f)
            )
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TradeGridCard(
    trade: TradeCategory,
    formulaCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = trade.accentColor

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = trade.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$formulaCount معادلات",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = trade.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = trade.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
