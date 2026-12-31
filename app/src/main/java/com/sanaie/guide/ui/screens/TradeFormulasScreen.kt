package com.sanaie.guide.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sanaie.guide.data.FormulaCatalog
import com.sanaie.guide.data.TradeCategory
import com.sanaie.guide.ui.components.FormulaListItem
import com.sanaie.guide.ui.components.SimpleSearchBar
import com.sanaie.guide.ui.displayName
import com.sanaie.guide.ui.theme.GoldenRatio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeFormulasScreen(
    trade: TradeCategory,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onSelectFormula: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var query by rememberSaveable(trade.id) { mutableStateOf("") }
    val formulas = remember(trade.id, query) {
        FormulaCatalog.search(query, tradeId = trade.id)
    }
    val s = com.sanaie.guide.ui.appStrings()
    val lang = com.sanaie.guide.ui.LocalAppLanguage.current
    val tradeDisplayName = trade.displayName(lang)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = com.sanaie.guide.ui.theme.topBarContainerColor(),
                    titleContentColor = com.sanaie.guide.ui.theme.topBarContentColor(),
                    navigationIconContentColor = com.sanaie.guide.ui.theme.topBarContentColor()
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.back
                        )
                    }
                },
                title = {
                    Text(
                        text = tradeDisplayName,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(GoldenRatio.Md),
            verticalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
        ) {
            item(key = "trade_search", contentType = "search") {
                SimpleSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = s.searchInTrade(tradeDisplayName)
                )
            }

            items(
                items = formulas,
                key = { it.id },
                contentType = { "formula" }
            ) { formula ->
                FormulaListItem(
                    formula = formula,
                    trade = trade,
                    isFavorite = formula.id in favoriteIds,
                    showTradeBadge = false,
                    onClick = { onSelectFormula(formula.id) },
                    onToggleFavorite = { onToggleFavorite(formula.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(GoldenRatio.Lg)) }
        }
    }
}
