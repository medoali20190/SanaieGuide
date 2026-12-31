package com.sanaie.guide

import com.sanaie.guide.data.CalculationOutput
import com.sanaie.guide.data.FormulaCatalog
import com.sanaie.guide.util.NumberFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaCalculationsTest {

    @Test
    fun allFormulaIdsAreUniqueAndLinkedToExistingTrade() {
        val tradeIds = FormulaCatalog.trades.map { it.id }.toSet()
        val seenIds = mutableSetOf<String>()
        FormulaCatalog.allFormulas.forEach { formula ->
            assertTrue("Duplicate formula id: ${formula.id}", seenIds.add(formula.id))
            assertTrue("Unknown tradeId ${formula.tradeId} for ${formula.id}", formula.tradeId in tradeIds)
            assertTrue("Empty title for ${formula.id}", formula.title.isNotBlank())
            assertTrue("Empty equation for ${formula.id}", formula.equationDisplay.isNotBlank())
            assertTrue("Empty explanation for ${formula.id}", formula.explanation.isNotBlank())
        }
        assertEquals(17, FormulaCatalog.trades.size)
        assertEquals(102, FormulaCatalog.builtInFormulas.size)
    }

    @Test
    fun everyFormulaCalculatesSuccessfullyWithDefaultInputs() {
        FormulaCatalog.allFormulas.forEach { formula ->
            val choices = formula.inputs.filter { it.isSelect }.associate { it.id to it.defaultValue }
            val visibleNumeric = formula.inputs.filter {
                !it.isSelect && (it.visibleWhen?.invoke(choices) ?: true)
            }
            val nums = visibleNumeric.associate { field ->
                val parsed = NumberFormat.parseUserNumber(field.defaultValue)
                assertNotNull("Invalid default number for ${formula.id}.${field.id}", parsed)
                field.id to parsed!!
            }

            val output = formula.calculate(nums, choices)
            assertTrue(
                "Formula ${formula.id} failed with default inputs: $output",
                output is CalculationOutput.Success
            )
            val result = (output as CalculationOutput.Success).result
            assertTrue("Blank primaryValue in ${formula.id}", result.primaryValue.isNotBlank())
            assertFalse("NaN found in ${formula.id}", result.primaryValue.contains("NaN"))
            assertFalse("Infinity found in ${formula.id}", result.primaryValue.contains("Infinity"))
        }
    }

    @Test
    fun pileConcreteAndCylindricalConversionMatchReference() {
        val pileVol = FormulaCatalog.getFormula("fnd_pile_concrete_volume")!!
        val pileOut = pileVol.calculate(
            mapOf("diameter_cm" to 60.0, "length_m" to 10.0, "count" to 1.0, "overpour_pct" to 0.0, "mixer_cap" to 9.0),
            emptyMap()
        ) as CalculationOutput.Success
        // pi * 0.3^2 * 10 = 2.8274 -> 2.83 m3
        assertEquals("2.83", pileOut.result.primaryValue)

        val conv = FormulaCatalog.getFormula("fnd_cyl_meter_convert")!!
        val m3ToCyl = conv.calculate(
            mapOf("diameter_cm" to 60.0, "value" to 1.0),
            mapOf("mode" to "m3_to_cyl")
        ) as CalculationOutput.Success
        // 1 / (pi * 0.3^2) = 3.5367 -> 3.54 cylindrical meters
        assertEquals("3.54", m3ToCyl.result.primaryValue)

        val cylToM3 = conv.calculate(
            mapOf("diameter_cm" to 60.0, "value" to 10.0),
            mapOf("mode" to "cyl_to_m3")
        ) as CalculationOutput.Success
        assertEquals("2.827", cylToM3.result.primaryValue)
    }

    @Test
    fun rebarWeightMatchesStandardFormula() {
        val formula = FormulaCatalog.getFormula("mason_rebar_weight")!!
        val out = formula.calculate(
            mapOf("diameter_mm" to 12.0, "bar_len" to 12.0, "count" to 1.0),
            emptyMap()
        ) as CalculationOutput.Success
        // 12^2 / 162 * 12 = 10.666... kg
        assertEquals("10.7", out.result.primaryValue)
    }

    @Test
    fun ohmLawCalculatesCurrentCorrectly() {
        val formula = FormulaCatalog.getFormula("elec_ohm_law")!!
        val out = formula.calculate(
            mapOf("voltage" to 220.0, "resistance" to 22.0),
            mapOf("mode" to "current")
        ) as CalculationOutput.Success
        assertEquals("10", out.result.primaryValue)
    }

    @Test
    fun structuralBeamAndCubeStrengthMatchReference() {
        val beam = FormulaCatalog.getFormula("str_simple_udl")!!
        val beamOut = beam.calculate(
            mapOf("w_load" to 4.0, "span_l" to 5.0),
            emptyMap()
        ) as CalculationOutput.Success
        // M = 4 * 25 / 8 = 12.5
        assertEquals("12.5", beamOut.result.primaryValue)

        val cube = FormulaCatalog.getFormula("mgmt_cube_strength")!!
        val cubeOut = cube.calculate(
            mapOf("load_kn" to 675.0, "side_cm" to 15.0, "target_mpa" to 30.0),
            mapOf("age" to "28")
        ) as CalculationOutput.Success
        // 675,000 / 22,500 = 30 MPa
        assertEquals("30", cubeOut.result.primaryValue)

        val earth = FormulaCatalog.getFormula("fnd_earth_pressure")!!
        val earthOut = earth.calculate(
            mapOf("phi_deg" to 30.0, "gamma" to 1.8, "height" to 4.0),
            emptyMap()
        ) as CalculationOutput.Success
        // sin(30) = 0.5 => Ka = 0.5/1.5 = 1/3 => Pa = 0.5 * (1/3) * 1.8 * 16 = 4.8
        assertEquals("4.8", earthOut.result.primaryValue)
    }

    @Test
    fun arabicDigitsAndDecimalSeparatorsParseCleanly() {
        assertEquals(12.5, NumberFormat.parseUserNumber("١٢٫٥")!!, 0.0001)
        assertEquals(3.75, NumberFormat.parseUserNumber("3,75")!!, 0.0001)
        assertEquals(220.0, NumberFormat.parseUserNumber(" 220 ")!!, 0.0001)
    }

    @Test
    fun arabicSearchNormalizesHamzaAndTaMarbuta() {
        val wireResults = FormulaCatalog.search("اسلاك")
        assertTrue(wireResults.isNotEmpty())
        val plasterResults = FormulaCatalog.search("محاره")
        assertTrue(plasterResults.any { it.tradeId == "plastering" })
        val tileResults = FormulaCatalog.search("سيراميك")
        assertTrue(tileResults.any { it.tradeId == "tiling" })
        val beamResults = FormulaCatalog.search("كانات")
        assertTrue(beamResults.any { it.tradeId == "rebar_design" })
    }

    @Test
    fun tankVolumeMatchesCylindricalAndRectangular() {
        val formula = FormulaCatalog.getFormula("plumb_tank_volume")!!
        val rect = formula.calculate(
            mapOf("length" to 2.0, "width" to 1.0, "height" to 1.5),
            mapOf("shape" to "rect")
        ) as CalculationOutput.Success
        assertEquals("3,000", rect.result.primaryValue)

        val cyl = formula.calculate(
            mapOf("diameter" to 1.0, "height" to 1.0),
            mapOf("shape" to "cyl")
        ) as CalculationOutput.Success
        // pi * 0.5^2 * 1 * 1000 = 785.398 -> 785
        assertEquals("785", cyl.result.primaryValue)
    }
}
