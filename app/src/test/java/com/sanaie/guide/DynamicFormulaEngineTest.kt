package com.sanaie.guide

import com.sanaie.guide.data.CalculationOutput
import com.sanaie.guide.data.CalculationResult
import com.sanaie.guide.data.FormulaCatalog
import com.sanaie.guide.data.FormulaDefinition
import com.sanaie.guide.data.InputField
import com.sanaie.guide.update.MathExpressionEvaluator
import com.sanaie.guide.update.UpdateConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicFormulaEngineTest {

    @Test
    fun evaluatorHandlesPrecedenceParenthesesAndFunctions() {
        val vars = mapOf("w" to 4.0, "L" to 5.0, "a" to 3.0, "b" to 4.0)
        assertEquals(12.5, MathExpressionEvaluator.evaluate("w * L^2 / 8", vars), 0.0001)
        assertEquals(5.0, MathExpressionEvaluator.evaluate("sqrt(a^2 + b^2)", vars), 0.0001)
        assertEquals(13.0, MathExpressionEvaluator.evaluate("ceil(12.1)", emptyMap()), 0.0001)
        assertEquals(0.5, MathExpressionEvaluator.evaluate("sin(30)", emptyMap()), 0.0001)
        assertEquals(14.0, MathExpressionEvaluator.evaluate("2 + 3 * (2 + 2)", emptyMap()), 0.0001)
        assertEquals(-6.0, MathExpressionEvaluator.evaluate("-2 * 3", emptyMap()), 0.0001)
    }

    @Test(expected = ArithmeticException::class)
    fun evaluatorRejectsDivisionByZero() {
        MathExpressionEvaluator.evaluate("10 / (5 - 5)", emptyMap())
    }

    @Test(expected = IllegalArgumentException::class)
    fun evaluatorRejectsUnknownVariable() {
        MathExpressionEvaluator.evaluate("x + 2", mapOf("y" to 3.0))
    }

    @Test
    fun catalogMergesAndResetsDynamicFormulasSafely() {
        val initialCount = FormulaCatalog.builtInFormulas.size
        val sampleRemote = FormulaDefinition(
            id = "test_remote_ota_1",
            tradeId = "masonry",
            title = "معادلة تجريبية عن بعد",
            shortDescription = "اختبار الدمج المباشر",
            equationDisplay = "x * 2",
            variables = emptyList(),
            explanation = "شرح",
            practicalTip = "نصيحة",
            outputUnit = "م",
            inputs = listOf(InputField(id = "x", label = "x", defaultValue = "5")),
            keywords = listOf("عن بعد"),
            calculate = { nums, _ ->
                CalculationOutput.Success(
                    CalculationResult("نتيجة", ((nums["x"] ?: 0.0) * 2).toString(), "م")
                )
            }
        )

        try {
            FormulaCatalog.applyDynamicFormulas(listOf(sampleRemote))
            assertEquals(initialCount + 1, FormulaCatalog.allFormulas.size)
            assertTrue(FormulaCatalog.search("تجريبية").any { it.id == "test_remote_ota_1" })
        } finally {
            FormulaCatalog.resetToBuiltIn()
        }
        assertEquals(initialCount, FormulaCatalog.allFormulas.size)
        assertFalse(FormulaCatalog.allFormulas.any { it.id == "test_remote_ota_1" })
    }

    @Test
    fun updateConfigDetectsPlaceholderUrl() {
        assertTrue(UpdateConfig.isConfiguredUrl(UpdateConfig.DEFAULT_MANIFEST_URL))
        assertFalse(UpdateConfig.isConfiguredUrl("https://raw.githubusercontent.com/USERNAME/SanaieGuide/main/updates/manifest.json"))
        assertFalse(UpdateConfig.isConfiguredUrl(""))
        assertTrue(UpdateConfig.isConfiguredUrl("https://example.com/updates/manifest.json"))
    }
}
