package com.sanaie.guide.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanaie.guide.data.CalculationOutput
import com.sanaie.guide.data.CalculationResult
import com.sanaie.guide.data.FormulaDefinition
import com.sanaie.guide.data.InputField
import com.sanaie.guide.data.TradeCategory
import com.sanaie.guide.ui.LocalAppLanguage
import com.sanaie.guide.ui.appStrings
import com.sanaie.guide.ui.components.SmallTag
import com.sanaie.guide.ui.displayName
import com.sanaie.guide.ui.theme.GoldenRatio
import com.sanaie.guide.util.NumberFormat

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormulaCalculatorScreen(
    formula: FormulaDefinition,
    trade: TradeCategory?,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val accent = trade?.accentColor ?: MaterialTheme.colorScheme.primary

    val numericInputs = remember(formula.id) {
        mutableStateMapOf<String, String>().apply {
            formula.inputs.filter { !it.isSelect }.forEach { put(it.id, it.defaultValue) }
        }
    }
    val choiceInputs = remember(formula.id) {
        mutableStateMapOf<String, String>().apply {
            formula.inputs.filter { it.isSelect }.forEach { put(it.id, it.defaultValue) }
        }
    }

    val visibleFields by remember(formula.id) {
        derivedStateOf {
            formula.inputs.filter { field ->
                field.visibleWhen?.invoke(choiceInputs) ?: true
            }
        }
    }

    val output: CalculationOutput by remember(formula.id) {
        derivedStateOf {
            evaluateFormula(formula, visibleFields, numericInputs, choiceInputs)
        }
    }

    var showExplanationSheet by remember(formula.id) { mutableStateOf(false) }

    val s = appStrings()
    val lang = LocalAppLanguage.current
    val tradeDisplayName = trade?.displayName(lang)

    val selectFields = visibleFields.filter { it.isSelect }
    val numberFieldPairs = visibleFields.filter { !it.isSelect }.chunked(2)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = com.sanaie.guide.ui.theme.topBarContainerColor(),
                    titleContentColor = com.sanaie.guide.ui.theme.topBarContentColor(),
                    navigationIconContentColor = com.sanaie.guide.ui.theme.topBarContentColor(),
                    actionIconContentColor = com.sanaie.guide.ui.theme.topBarContentColor()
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
                        text = tradeDisplayName ?: s.appTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                actions = {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = if (isFavorite) s.favRemove else s.favAdd,
                            tint = if (isFavorite) Color(0xFFFBBF24) else com.sanaie.guide.ui.theme.topBarContentColor()
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            // Top area: Compact header + 2-column inputs (scrolls cleanly only if many fields/keyboard).
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
                verticalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
            ) {
                // Header
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)
                    ) {
                        if (tradeDisplayName != null) {
                            SmallTag(text = tradeDisplayName, color = accent)
                        }
                        Text(
                            text = formula.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(GoldenRatio.Xxs))
                    Text(
                        text = formula.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Compact Inputs Card (2-column grid for numeric inputs keeps ResultCard inside frame!)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(GoldenRatio.CardRadius),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(GoldenRatio.Md),
                        verticalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(GoldenRatio.Xs))
                                Text(
                                    text = s.inputData,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = s.instantCalc,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        selectFields.forEach { field ->
                            Column(verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xxs)) {
                                Text(
                                    text = field.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Xs),
                                    verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xxs)
                                ) {
                                    field.options.orEmpty().forEach { option ->
                                        val selected = choiceInputs[field.id] == option.value
                                        FilterChip(
                                            selected = selected,
                                            onClick = { choiceInputs[field.id] = option.value },
                                            label = {
                                                Text(
                                                    text = option.label,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        numberFieldPairs.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
                            ) {
                                pair.forEach { field ->
                                    CompactNumberField(
                                        field = field,
                                        value = numericInputs[field.id].orEmpty(),
                                        onValueChange = { numericInputs[field.id] = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    formula.inputs.filter { !it.isSelect }.forEach {
                                        numericInputs[it.id] = it.defaultValue
                                    }
                                    formula.inputs.filter { it.isSelect }.forEach {
                                        choiceInputs[it.id] = it.defaultValue
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                contentPadding = PaddingValues(horizontal = GoldenRatio.Xs, vertical = 0.dp),
                                shape = RoundedCornerShape(GoldenRatio.ControlRadius)
                            ) {
                                Icon(Icons.Rounded.RestartAlt, null, Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(GoldenRatio.Xxs))
                                Text(s.quickExample, style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = {
                                    formula.inputs.filter { !it.isSelect }.forEach {
                                        numericInputs[it.id] = ""
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                contentPadding = PaddingValues(horizontal = GoldenRatio.Xs, vertical = 0.dp),
                                shape = RoundedCornerShape(GoldenRatio.ControlRadius)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(GoldenRatio.Xxs))
                                Text(s.clearValues, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Bottom anchored FULL ResultCard with small breathing gap at the bottom
            when (val currentOutput = output) {
                is CalculationOutput.Error -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
                        shape = RoundedCornerShape(GoldenRatio.ResultRadius),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = currentOutput.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { showExplanationSheet = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "عرض شرح المعادلة",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                is CalculationOutput.Success -> {
                    FlushFullResultCard(
                        result = currentOutput.result,
                        onCopy = {
                            val text = buildCopySummary(formula, currentOutput.result)
                            clipboard.setText(AnnotatedString(text))
                            Toast.makeText(context, s.copiedToast, Toast.LENGTH_SHORT).show()
                        },
                        onShowExplanation = { showExplanationSheet = true }
                    )
                }
            }
        }
    }

    if (showExplanationSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showExplanationSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ExplanationSheetContent(
                formula = formula,
                stepByStep = (output as? CalculationOutput.Success)?.result?.stepByStep.orEmpty()
            )
        }
    }
}

@Composable
private fun CompactNumberField(
    field: InputField,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor = if (focused) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1)
    val borderWidth = if (focused) 1.5.dp else 1.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xxs)
    ) {
        Text(
            text = field.label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(GoldenRatio.ControlRadius))
                .background(com.sanaie.guide.ui.theme.NumberFieldSurface)
                .border(borderWidth, borderColor, RoundedCornerShape(GoldenRatio.ControlRadius))
                .padding(horizontal = GoldenRatio.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && field.hint.isNotBlank()) {
                    Text(
                        text = field.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                        textStyle = TextStyle(
                            color = Color.Black,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start
                        ),
                        cursorBrush = SolidColor(com.sanaie.guide.ui.theme.BrandNavy),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (field.isInteger) KeyboardType.Number else KeyboardType.Decimal
                        )
                    )
                }
            }
            if (field.unit.isNotBlank()) {
                Spacer(modifier = Modifier.width(GoldenRatio.Xs))
                Text(
                    text = field.unit,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = com.sanaie.guide.ui.theme.BrandNavy,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FlushFullResultCard(
    result: CalculationResult,
    onCopy: () -> Unit,
    onShowExplanation: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
        shape = RoundedCornerShape(GoldenRatio.ResultRadius),
        color = com.sanaie.guide.ui.theme.ResultCardSurface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, com.sanaie.guide.ui.theme.ResultCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
            verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)
        ) {
            // Primary total (30.sp : 18.5.sp ≈ φ) + Copy + Arrow button for Explanation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.primaryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = com.sanaie.guide.ui.theme.ResultCardLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)
                    ) {
                        Text(
                            text = result.primaryValue,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (result.primaryUnit.isNotBlank()) {
                            Text(
                                text = result.primaryUnit,
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.sanaie.guide.ui.theme.ResultCardInk,
                                modifier = Modifier.padding(bottom = 3.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)
                ) {
                    Button(
                        onClick = onCopy,
                        contentPadding = PaddingValues(horizontal = GoldenRatio.Sm, vertical = GoldenRatio.Xxs),
                        shape = RoundedCornerShape(GoldenRatio.ControlRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = com.sanaie.guide.ui.theme.BrandNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ النتيجة",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(GoldenRatio.Xxs))
                        Text(com.sanaie.guide.ui.appStrings().copy, style = MaterialTheme.typography.labelMedium)
                    }

                    // Arrow button to reveal full equation explanation below
                    Surface(
                        onClick = onShowExplanation,
                        shape = RoundedCornerShape(GoldenRatio.ControlRadius),
                        color = Color.White,
                        border = BorderStroke(1.dp, com.sanaie.guide.ui.theme.ResultCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = GoldenRatio.Sm, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = com.sanaie.guide.ui.appStrings().explanationBtn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = com.sanaie.guide.ui.theme.BrandNavy
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "عرض شرح المعادلة",
                                tint = com.sanaie.guide.ui.theme.BrandNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (result.breakdown.isNotEmpty() || !result.warning.isNullOrBlank() || !result.note.isNullOrBlank()) {
                HorizontalDivider(color = com.sanaie.guide.ui.theme.BrandNavy.copy(alpha = 0.16f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xxs)
                ) {
                    result.breakdown.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = com.sanaie.guide.ui.theme.ResultCardLabel,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (row.unit.isNotBlank()) "${row.value} ${row.unit}" else row.value,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (row.isHighlighted) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = 14.5.sp
                                ),
                                color = Color.Black
                            )
                        }
                    }

                    if (!result.warning.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(GoldenRatio.ControlRadius),
                            color = Color(0xFFFEE2E2)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = GoldenRatio.Sm, vertical = GoldenRatio.Xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(GoldenRatio.Xs))
                                Text(
                                    text = result.warning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF7F1D1D)
                                )
                            }
                        }
                    }

                    if (!result.note.isNullOrBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = null,
                                tint = com.sanaie.guide.ui.theme.ResultCardLabel,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(GoldenRatio.Xxs))
                            Text(
                                text = result.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = com.sanaie.guide.ui.theme.ResultCardInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplanationSheetContent(
    formula: FormulaDefinition,
    stepByStep: List<String>
) {
    val s = appStrings()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Xs)
            .padding(bottom = GoldenRatio.Lg),
        verticalArrangement = Arrangement.spacedBy(GoldenRatio.Sm)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(GoldenRatio.Xs))
            Text(
                text = s.explanationSheetTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(GoldenRatio.ControlRadius))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = formula.equationDisplay,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }

        Text(
            text = formula.explanation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (formula.variables.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)) {
                Text(
                    text = s.variablesTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                formula.variables.forEach { (symbol, meaning) ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "• $symbol: ",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = meaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (stepByStep.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Column(verticalArrangement = Arrangement.spacedBy(GoldenRatio.Xs)) {
                Text(
                    text = s.stepsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                stepByStep.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (formula.practicalTip.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(GoldenRatio.ControlRadius),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GoldenRatio.Md, vertical = GoldenRatio.Sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(GoldenRatio.Xs))
                    Column {
                        Text(
                            text = s.tipTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(GoldenRatio.Xxs))
                        Text(
                            text = formula.practicalTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

private fun evaluateFormula(
    formula: FormulaDefinition,
    visibleFields: List<InputField>,
    numericInputs: Map<String, String>,
    choiceInputs: Map<String, String>
): CalculationOutput {
    val parsedNums = mutableMapOf<String, Double>()
    for (field in visibleFields) {
        if (field.isSelect) continue
        val raw = numericInputs[field.id].orEmpty().trim()
        if (raw.isEmpty()) {
            if (field.isOptional) {
                parsedNums[field.id] = 0.0
                continue
            } else {
                return CalculationOutput.Error("من فضلك أدخل قيمة «${field.label}» لحساب النتيجة.")
            }
        }
        val num = NumberFormat.parseUserNumber(raw)
            ?: return CalculationOutput.Error("قيمة «${field.label}» غير صحيحة، أدخل رقماً فقط.")
        if (!field.allowNegative && num < 0.0) {
            return CalculationOutput.Error("قيمة «${field.label}» لا يمكن أن تكون بالسالب.")
        }
        if (!field.allowZero && num == 0.0 && !field.isOptional) {
            return CalculationOutput.Error("قيمة «${field.label}» يجب أن تكون أكبر من الصفر.")
        }
        parsedNums[field.id] = num
    }
    return try {
        formula.calculate(parsedNums, choiceInputs)
    } catch (e: Exception) {
        CalculationOutput.Error("حدث خطأ أثناء الحساب، راجع القيم المدخلة.")
    }
}

private fun buildCopySummary(formula: FormulaDefinition, result: CalculationResult): String = buildString {
    appendLine("• ${formula.title}")
    appendLine("${result.primaryLabel}: ${result.primaryValue} ${result.primaryUnit}".trim())
    if (result.breakdown.isNotEmpty()) {
        appendLine("---")
        result.breakdown.forEach { row ->
            appendLine("- ${row.label}: ${row.value} ${row.unit}".trim())
        }
    }
    append("تم الحساب بواسطة تطبيق دليل الصنايعي")
}
