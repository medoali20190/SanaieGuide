package com.sanaie.guide.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Defines a craftsman trade category shown on the home screen.
 */
@Immutable
data class TradeCategory(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val accentHex: Long,
    val softBgHex: Long
) {
    val accentColor: Color get() = Color(accentHex)
}

/**
 * Single selectable option for segmented/chip fields (e.g., 1-phase vs 3-phase).
 */
@Immutable
data class SelectOption(
    val value: String,
    val label: String
)

/**
 * Describes a single user input field inside a formula calculator screen.
 */
@Immutable
data class InputField(
    val id: String,
    val label: String,
    val unit: String = "",
    val hint: String = "",
    val defaultValue: String = "",
    val isOptional: Boolean = false,
    val isInteger: Boolean = false,
    val allowNegative: Boolean = false,
    val allowZero: Boolean = false,
    val options: List<SelectOption>? = null,
    val visibleWhen: ((Map<String, String>) -> Boolean)? = null
) {
    val isSelect: Boolean get() = !options.isNullOrEmpty()
}

/**
 * A single breakdown item displayed below the primary result.
 */
@Immutable
data class ResultRow(
    val label: String,
    val value: String,
    val unit: String = "",
    val isHighlighted: Boolean = false
)

/**
 * Structured output returned by every formula calculation.
 */
@Immutable
data class CalculationResult(
    val primaryLabel: String,
    val primaryValue: String,
    val primaryUnit: String,
    val breakdown: List<ResultRow> = emptyList(),
    val stepByStep: List<String> = emptyList(),
    val note: String? = null,
    val warning: String? = null
)

@Immutable
sealed class CalculationOutput {
    data class Success(val result: CalculationResult) : CalculationOutput()
    data class Error(val message: String) : CalculationOutput()
}

/**
 * Complete definition of a single craftsman equation: metadata, inputs, explanation, and math.
 */
@Immutable
data class FormulaDefinition(
    val id: String,
    val tradeId: String,
    val title: String,
    val shortDescription: String,
    val equationDisplay: String,
    val variables: List<Pair<String, String>>,
    val explanation: String,
    val practicalTip: String,
    val outputUnit: String,
    val inputs: List<InputField>,
    val keywords: List<String> = emptyList(),
    val calculate: (nums: Map<String, Double>, choices: Map<String, String>) -> CalculationOutput
)

/**
 * Small helper to safely retrieve a numeric value with a readable error fallback.
 */
internal fun Map<String, Double>.req(key: String, default: Double = 0.0): Double = this[key] ?: default
internal fun Map<String, String>.choice(key: String, default: String): String = this[key] ?: default
