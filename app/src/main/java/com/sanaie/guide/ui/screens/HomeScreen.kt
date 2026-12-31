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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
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
import com.sanaie.guide.ui.LocalAppLanguage
import com.sanaie.guide.ui.appStrings
import com.sanaie.guide.ui.components.FormulaListItem
import com.sanaie.guide.ui.components.SimpleSearchBar
import com.sanaie.guide.ui.displayName
import com.sanaie.guide.ui.theme.GoldenRatio
import com.sanaie.guide.ui.theme.topBarContainerColor
import com.sanaie.guide.ui.theme.topBarContentColor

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
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectTrade: (String) -> Unit,
    onSelectFormula: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val s = appStrings()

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
                    containerColor = topBarContainerColor(),
                    titleContentColor = topBarContentColor(),
                    actionIconContentColor = topBarContentColor()
                ),
                title = {
                    Column {
                        Text(
                            text = s.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = topBarContentColor(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = s.appSubtitle(FormulaCatalog.trades.size, FormulaCatalog.allFormulas.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = topBarContentColor().copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = s.toggleTheme
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        BadgedBox(
                            badge = {
                                if (hasUpdateBadge) {
                                    Badge(containerColor = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = s.settings
                            )
                        }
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
            contentPadding = PaddingValues(GoldenRatio.Md),
            verticalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
        ) {
            item(key = "search_bar", contentType = "search") {
                SimpleSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = s.searchPlaceholder
                )
            }

            if (searchQuery.isNotBlank()) {
                item(key = "search_header", contentType = "header") {
                    Text(
                        text = s.searchResults(searchResults.size),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = GoldenRatio.Xxs)
                    )
                }
                if (searchResults.isEmpty()) {
                    item(key = "search_empty", contentType = "empty") {
                        EmptyStateCard(
                            title = s.searchEmptyTitle,
                            subtitle = s.searchEmptySubtitle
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
                        horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)
                    ) {
                        FilterChip(
                            selected = selectedTabIndex == TAB_ALL,
                            onClick = { onSelectTabIndex(TAB_ALL) },
                            label = { Text(s.tabAll) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        FilterChip(
                            selected = selectedTabIndex == TAB_FAVORITES,
                            onClick = { onSelectTabIndex(TAB_FAVORITES) },
                            label = { Text(s.tabFavorites(favoriteIds.size)) },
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
                            label = { Text(s.tabRecent) },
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
                                title = s.sectionCrafts,
                                badge = s.formulasCount(FormulaCatalog.craftsmanFormulaCount)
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
                                title = s.sectionEngineering,
                                badge = s.formulasCount(FormulaCatalog.engineeringFormulaCount),
                                modifier = Modifier.padding(top = GoldenRatio.Md)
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
                                    title = s.favEmptyTitle,
                                    subtitle = s.favEmptySubtitle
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
                                    title = s.recentEmptyTitle,
                                    subtitle = s.recentEmptySubtitle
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

            item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(GoldenRatio.Lg)) }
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
        horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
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
    val lang = LocalAppLanguage.current
    val s = appStrings()
    val name = trade.displayName(lang)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(GoldenRatio.CardRadius))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(GoldenRatio.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Golden section (~61.8% image / ~38.2% title): 104dp image with 64dp icon (104/64 ≈ 1.625)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = trade.icon,
                    contentDescription = name,
                    tint = accent,
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(GoldenRatio.Xs)
                        .clip(RoundedCornerShape(GoldenRatio.ControlRadius))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                        .padding(horizontal = GoldenRatio.Sm, vertical = GoldenRatio.Xxs)
                ) {
                    Text(
                        text = s.formulasCount(formulaCount),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = GoldenRatio.Sm, vertical = GoldenRatio.Md)
            )
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(GoldenRatio.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(GoldenRatio.Lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(GoldenRatio.Xs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
