package com.sanaie.guide.update

import com.sanaie.guide.data.CalculationOutput
import com.sanaie.guide.data.CalculationResult
import com.sanaie.guide.data.FormulaDefinition
import com.sanaie.guide.data.InputField
import com.sanaie.guide.data.ResultRow
import com.sanaie.guide.util.NumberFormat
import org.json.JSONArray
import org.json.JSONObject

data class DynamicFormulaBundle(
    val version: Int,
    val formulas: List<FormulaDefinition>
)

/**
 * Parses remotely fetched JSON formula definitions into native [FormulaDefinition] objects
 * so new or updated equations appear inside the app immediately without reinstalling an APK.
 */
object DynamicFormulaEngine {

    fun parseBundle(jsonText: String): DynamicFormulaBundle {
        val root = JSONObject(jsonText)
        val version = root.optInt("version", 1)
        val array = root.optJSONArray("formulas") ?: JSONArray()
        val parsed = buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                parseFormula(obj)?.let(::add)
            }
        }
        return DynamicFormulaBundle(version = version, formulas = parsed)
    }

    private fun parseFormula(obj: JSONObject): FormulaDefinition? {
        val id = obj.optString("id").trim()
        val tradeId = obj.optString("trade_id").trim()
        val title = obj.optString("title").trim()
        val primaryExpr = obj.optString("primary_expr").trim()
        if (id.isEmpty() || tradeId.isEmpty() || title.isEmpty() || primaryExpr.isEmpty()) {
            return null
        }

        val shortDescription = obj.optString("short_description").ifBlank { title }
        val equationDisplay = obj.optString("equation_display").ifBlank { primaryExpr }
        val explanation = obj.optString("explanation")
        val practicalTip = obj.optString("practical_tip")
        val outputUnit = obj.optString("output_unit")
        val primaryLabel = obj.optString("primary_label").ifBlank { "النتيجة" }
        val primaryDecimals = obj.optInt("primary_decimals", 2).coerceIn(0, 4)
        val note = obj.optString("note").takeIf { it.isNotBlank() }

        val keywords = buildList {
            val kwArr = obj.optJSONArray("keywords")
            if (kwArr != null) {
                for (k in 0 until kwArr.length()) {
                    val word = kwArr.optString(k).trim()
                    if (word.isNotEmpty()) add(word)
                }
            }
        }

        val variables = buildList {
            val varArr = obj.optJSONArray("variables")
            if (varArr != null) {
                for (v in 0 until varArr.length()) {
                    val item = varArr.optJSONObject(v) ?: continue
                    val symbol = item.optString("symbol").trim()
                    val meaning = item.optString("meaning").trim()
                    if (symbol.isNotEmpty()) add(symbol to meaning)
                }
            }
        }

        val inputs = buildList {
            val inArr = obj.optJSONArray("inputs")
            if (inArr != null) {
                for (j in 0 until inArr.length()) {
                    val item = inArr.optJSONObject(j) ?: continue
                    val fieldId = item.optString("id").trim()
                    val label = item.optString("label").trim()
                    if (fieldId.isEmpty() || label.isEmpty()) continue
                    add(
                        InputField(
                            id = fieldId,
                            label = label,
                            unit = item.optString("unit"),
                            hint = item.optString("hint"),
                            defaultValue = item.optString("default_value", "1"),
                            isOptional = item.optBoolean("optional", false),
                            isInteger = item.optBoolean("integer", false),
                            allowNegative = item.optBoolean("allow_negative", false),
                            allowZero = item.optBoolean("allow_zero", false)
                        )
                    )
                }
            }
        }

        data class BreakdownSpec(
            val label: String,
            val expr: String,
            val unit: String,
            val decimals: Int,
            val highlight: Boolean
        )

        val breakdownSpecs = buildList {
            val bArr = obj.optJSONArray("breakdown")
            if (bArr != null) {
                for (j in 0 until bArr.length()) {
                    val item = bArr.optJSONObject(j) ?: continue
                    val label = item.optString("label").trim()
                    val expr = item.optString("expr").trim()
                    if (label.isEmpty() || expr.isEmpty()) continue
                    add(
                        BreakdownSpec(
                            label = label,
                            expr = expr,
                            unit = item.optString("unit"),
                            decimals = item.optInt("decimals", 2).coerceIn(0, 4),
                            highlight = item.optBoolean("highlight", false)
                        )
                    )
                }
            }
        }

        return FormulaDefinition(
            id = id,
            tradeId = tradeId,
            title = title,
            shortDescription = shortDescription,
            equationDisplay = equationDisplay,
            variables = variables,
            explanation = explanation,
            practicalTip = practicalTip,
            outputUnit = outputUnit,
            inputs = inputs,
            keywords = keywords,
            calculate = { nums, _ ->
                try {
                    val primaryVal = MathExpressionEvaluator.evaluate(primaryExpr, nums)
                    if (primaryVal.isNaN() || primaryVal.isInfinite()) {
                        return@FormulaDefinition CalculationOutput.Error("القيم المدخلة نتج عنها رقم غير معرّف.")
                    }
                    val formattedPrimary = NumberFormat.format(primaryVal, primaryDecimals)
                    val rows = breakdownSpecs.mapNotNull { spec ->
                        runCatching {
                            val v = MathExpressionEvaluator.evaluate(spec.expr, nums)
                            if (v.isNaN() || v.isInfinite()) null
                            else ResultRow(
                                label = spec.label,
                                value = NumberFormat.format(v, spec.decimals),
                                unit = spec.unit,
                                isHighlighted = spec.highlight
                            )
                        }.getOrNull()
                    }
                    val steps = buildList {
                        add("تطبيق المعادلة: $primaryExpr")
                        add("الناتج = $formattedPrimary $outputUnit".trim())
                    }
                    CalculationOutput.Success(
                        CalculationResult(
                            primaryLabel = primaryLabel,
                            primaryValue = formattedPrimary,
                            primaryUnit = outputUnit,
                            breakdown = rows,
                            stepByStep = steps,
                            note = note
                        )
                    )
                } catch (e: ArithmeticException) {
                    CalculationOutput.Error("عملية حسابية غير صالحة (مثل القسمة على صفر أو جذر سالب).")
                } catch (e: Exception) {
                    CalculationOutput.Error("تعذر حساب المعادلة: راجع القيم المدخلة.")
                }
            }
        )
    }
}
