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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.sanaie.guide.ui.components.HeaderIconButton
import com.sanaie.guide.ui.components.SimpleSearchBar

private const val TAB_ALL = 0
private const val TAB_FAVORITES = 1
private const val TAB_RECENT = 2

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
            // Seamless Antigravity-style header with subtle hairline divider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "دليل الصنايعي والمهندس",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${FormulaCatalog.trades.size} قسم  •  ${FormulaCatalog.allFormulas.size} معادلة جاهزة",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeaderIconButton(
                            icon = Icons.Rounded.SystemUpdate,
                            contentDescription = "التحديثات",
                            onClick = onOpenUpdates,
                            showBadge = hasUpdateBadge,
                            tint = if (hasUpdateBadge) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurface
                        )
                        HeaderIconButton(
                            icon = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "تبديل المظهر",
                            onClick = onToggleTheme
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "search_bar", contentType = "search") {
                SimpleSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "ابحث: خازوق، سلك، طوب، عزم، دهان..."
                )
            }

            if (searchQuery.isNotBlank()) {
                item(key = "search_header", contentType = "header") {
                    Text(
                        text = "نتائج البحث (${searchResults.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                if (searchResults.isEmpty()) {
                    item(key = "search_empty", contentType = "empty") {
                        EmptyStateCard(
                            title = "مفيش معادلة مطابقة لبحثك",
                            subtitle = "جرّب كلمة أبسط زي: خازوق، عزم، كانات، خرسانة، سلك، دهان."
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
                // Sleek segmented tab strip (zero bulky Material FilterChip chrome)
                item(key = "tabs", contentType = "tabs") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SegmentTab(
                                label = "الكل",
                                selected = selectedTabIndex == TAB_ALL,
                                onClick = { onSelectTabIndex(TAB_ALL) },
                                modifier = Modifier.weight(1f)
                            )
                            SegmentTab(
                                label = "المفضلة (${favoriteIds.size})",
                                icon = Icons.Rounded.Star,
                                selected = selectedTabIndex == TAB_FAVORITES,
                                onClick = { onSelectTabIndex(TAB_FAVORITES) },
                                modifier = Modifier.weight(1f)
                            )
                            SegmentTab(
                                label = "الأخيرة",
                                icon = Icons.Rounded.History,
                                selected = selectedTabIndex == TAB_RECENT,
                                onClick = { onSelectTabIndex(TAB_RECENT) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                when (selectedTabIndex) {
                    TAB_ALL -> {
                        item(key = "sec_craft", contentType = "header") {
                            SectionTitle(
                                title = "المهن والحرف الفنية",
                                badge = "${FormulaCatalog.craftsmanFormulaCount} معادلة",
                                modifier = Modifier.padding(top = 4.dp)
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
                                modifier = Modifier.padding(top = 8.dp)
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

            item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun SegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Surface(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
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
        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
    val accent = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.11f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = trade.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$formulaCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = trade.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = trade.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
