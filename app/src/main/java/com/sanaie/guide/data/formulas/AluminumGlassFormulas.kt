package com.sanaie.guide.data.formulas

import com.sanaie.guide.data.CalculationOutput
import com.sanaie.guide.data.CalculationResult
import com.sanaie.guide.data.FormulaDefinition
import com.sanaie.guide.data.InputField
import com.sanaie.guide.data.ResultRow
import com.sanaie.guide.data.SelectOption
import com.sanaie.guide.data.choice
import com.sanaie.guide.data.req
import com.sanaie.guide.util.NumberFormat.format
import kotlin.math.ceil

object AluminumGlassFormulas {
    const val TRADE_ID = "aluminum"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "alum_glass_weight",
            tradeId = TRADE_ID,
            title = "مساحة ووزن الزجاج",
            shortDescription = "احسب مساحة لوح الزجاج ووزنه بالكيلوجرام حسب السمك بالملليمتر",
            equationDisplay = "الوزن (كجم) = المساحة (م²) × السمك (مم) × 2.5",
            variables = listOf(
                "2.5" to "كثافة الزجاج القياسية (2500 كجم/م³)"
            ),
            explanation = "قبل ما تطلب زجاج سيكوريت أو دبل أو مزدوج، احسب الوزن عشان تطمّن إن المفصلات والعجل والمجرى يتحملوه.",
            practicalTip = "الزجاج الدبل (Double Glazing) اجمع سمك اللوحين مع بعض (مثلاً 6 + 6 = 12 مم) عشان تعرف الوزن التقريبي.",
            outputUnit = "كجم",
            keywords = listOf("زجاج", "سيكوريت", "وزن زجاج", "سمك", "مراية", "ألوميتال"),
            inputs = listOf(
                InputField(id = "width_cm", label = "عرض اللوح", unit = "سم", defaultValue = "120"),
                InputField(id = "height_cm", label = "ارتفاع اللوح", unit = "سم", defaultValue = "150"),
                InputField(id = "thick_mm", label = "سمك الزجاج", unit = "مم", defaultValue = "6", hint = "4، 6، 8، 10، 12"),
                InputField(id = "count", label = "عدد الألواح", unit = "لوح", defaultValue = "1", isInteger = true)
            ),
            calculate = { nums, _ ->
                val w = nums.req("width_cm") / 100.0
                val h = nums.req("height_cm") / 100.0
                val t = nums.req("thick_mm")
                val c = nums.req("count")
                val area = w * h
                val weightSingle = area * t * 2.5
                val totalWeight = weightSingle * c
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الوزن الإجمالي للزجاج",
                        primaryValue = format(totalWeight, 1),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("مساحة اللوح الواحد", format(area, 2), "م²"),
                            ResultRow("إجمالي المساحة", format(area * c, 2), "م²", true),
                            ResultRow("وزن اللوح الواحد", format(weightSingle, 1), "كجم")
                        ),
                        stepByStep = listOf(
                            "المساحة = ${format(w, 2)} × ${format(h, 2)} = ${format(area, 2)} م²",
                            "وزن اللوح = ${format(area, 2)} × ${format(t)} × 2.5 = ${format(weightSingle, 1)} كجم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "alum_sliding_cut",
            tradeId = TRADE_ID,
            title = "تقطيع ضلف الشباك الجرار (2 ضلفة)",
            shortDescription = "احسب عرض وارتفاع الضلفة التقريبي لشباك جرار بفتحة معلومة",
            equationDisplay = "عرض الضلفة ≈ (عرض الفتحة ÷ 2) + خصم/زيادة القطاع  |  الارتفاع ≈ ارتفاع الفتحة − خلوص المجرى",
            variables = listOf(
                "الخلوص" to "يختلف حسب نوع القطاع (PS صغير، PS كبير، السعد، جامبو) — تقدر تعدله بدقة"
            ),
            explanation = "حساب سريع ومرتب لمقاسات الضلفتين مع مراعاة تراكب المنتصف وخلوص الحلق.",
            practicalTip = "راجع جدول التقطيع الخاص بكل قطاع (PS / جامبو / تانجو) لأن كل شركة بتختلف في بعض المليمترات.",
            outputUnit = "سم",
            keywords = listOf("شباك", "جرار", "ضلفة", "تقطيع", "ألوميتال", "ps"),
            inputs = listOf(
                InputField(id = "opening_w", label = "عرض الشباك الكلي", unit = "سم", defaultValue = "160"),
                InputField(id = "opening_h", label = "ارتفاع الشباك الكلي", unit = "سم", defaultValue = "120"),
                InputField(id = "overlap_cm", label = "تراكب المنتصف (إضافة لكل ضلفة)", unit = "سم", defaultValue = "1.5", allowZero = true),
                InputField(id = "height_deduct", label = "خصم الحلق للارتفاع", unit = "سم", defaultValue = "6", allowZero = true)
            ),
            calculate = { nums, _ ->
                val ow = nums.req("opening_w")
                val oh = nums.req("opening_h")
                val ov = nums.req("overlap_cm", 0.0)
                val hd = nums.req("height_deduct", 0.0)
                val leafW = (ow / 2.0) + ov
                val leafH = maxOf(0.0, oh - hd)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مقاس الضلفة الواحدة (2 ضلفة)",
                        primaryValue = "${format(leafW, 1)} × ${format(leafH, 1)}",
                        primaryUnit = "سم",
                        breakdown = listOf(
                            ResultRow("عرض الضلفة", format(leafW, 1), "سم", true),
                            ResultRow("ارتفاع الضلفة", format(leafH, 1), "سم", true),
                            ResultRow("مساحة الشباك الإجمالية", format((ow * oh) / 10000.0, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "عرض الضلفة = (${format(ow)} ÷ 2) + ${format(ov)} = ${format(leafW, 1)} سم",
                            "ارتفاع الضلفة = ${format(oh)} − ${format(hd)} = ${format(leafH, 1)} سم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "alum_gasket_length",
            tradeId = TRADE_ID,
            title = "كمية الكاوتش والفرش العازل للشبابيك",
            shortDescription = "احسب أمتار الكاوتش أو الفرش المطلوبة لمجموعة شبابيك أو أبواب",
            equationDisplay = "الإجمالي = 2 × (العرض + الارتفاع) × العدد × عدد المسارات × 1.1",
            variables = listOf(
                "عدد المسارات" to "مثلاً جرار فيه فرش داخلي وخارجي = مسارين لكل ضلفة"
            ),
            explanation = "بدل ما الكاوتش أو الفرش يخلص وسط التجميع، المعادلة بتحسبلك الأمتار المطلوبة بدقة.",
            practicalTip = "زود دايماً 10% عشان الزوايا والانكماش مع الشد.",
            outputUnit = "متر",
            keywords = listOf("كاوتش", "فرش", "عازل", "أتربة", "محيط", "شباك"),
            inputs = listOf(
                InputField(id = "w_cm", label = "عرض الضلفة/الإطار", unit = "سم", defaultValue = "80"),
                InputField(id = "h_cm", label = "ارتفاع الضلفة/الإطار", unit = "سم", defaultValue = "120"),
                InputField(id = "count", label = "عدد الضلف", unit = "ضلفة", defaultValue = "4", isInteger = true),
                InputField(id = "tracks", label = "عدد الخطوط / المسارات", unit = "مسار", defaultValue = "2", isInteger = true)
            ),
            calculate = { nums, _ ->
                val w = nums.req("w_cm") / 100.0
                val h = nums.req("h_cm") / 100.0
                val c = nums.req("count")
                val tr = nums.req("tracks")
                val perim = 2.0 * (w + h)
                val total = perim * c * tr * 1.1
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي أمتار الكاوتش/الفرش",
                        primaryValue = format(total, 1),
                        primaryUnit = "متر",
                        breakdown = listOf(
                            ResultRow("محيط الضلفة الواحدة", format(perim, 2), "متر"),
                            ResultRow("الصافي بدون 10% زيادة", format(perim * c * tr, 1), "متر")
                        ),
                        stepByStep = listOf(
                            "محيط الضلفة = 2 × (${format(w, 2)} + ${format(h, 2)}) = ${format(perim, 2)} م",
                            "الإجمالي مع 10% = ${format(perim, 2)} × ${format(c, 0)} × ${format(tr, 0)} × 1.1 = ${format(total, 1)} م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "alum_cost",
            tradeId = TRADE_ID,
            title = "تسعير الشباك أو المطبخ الألوميتال",
            shortDescription = "احسب تكلفة الوحدة بالمتر المربع شامل الزجاج والاكسسوار",
            equationDisplay = "التكلفة = (العرض × الارتفاع) × سعر المتر + الاكسسوار والتركيب",
            variables = listOf(
                "حد أدنى للشباك" to "في السوق غالباً أي شباك أصغر من 1 م² يُحسب 1 م² (تقدر تفعّله من الاختيارات)"
            ),
            explanation = "طريقة واضحة وسريعة تحسب بيها سعر الشباك أو الباب قدام العميل وتطلع الفاتورة من غير أخطاء.",
            practicalTip = "راجع دايماً إن الزجاج السيكوريت أو السلك البليسيه متفق عليه جوه سعر المتر ولا بند مستقل.",
            outputUnit = "جنيه",
            keywords = listOf("سعر", "تكلفة", "ألوميتال", "شباك", "مطبخ", "مقايسة"),
            inputs = listOf(
                InputField(id = "w_cm", label = "العرض", unit = "سم", defaultValue = "140"),
                InputField(id = "h_cm", label = "الارتفاع", unit = "سم", defaultValue = "120"),
                InputField(id = "price_m2", label = "سعر المتر المربع", unit = "جنيه/م²", defaultValue = "3200"),
                InputField(id = "extras", label = "إضافات (سلك/تركيب/اكسسوار)", unit = "جنيه", defaultValue = "0", isOptional = true, allowZero = true),
                InputField(
                    id = "min_one", label = "الحد الأدنى للمحاسبة", defaultValue = "yes",
                    options = listOf(SelectOption("yes", "أقل شباك = 1 م²"), SelectOption("no", "المساحة الفعلية"))
                )
            ),
            calculate = { nums, choices ->
                val actual = (nums.req("w_cm") / 100.0) * (nums.req("h_cm") / 100.0)
                val billed = if (choices.choice("min_one", "yes") == "yes") maxOf(1.0, actual) else actual
                val price = nums.req("price_m2")
                val extras = nums.req("extras", 0.0)
                val total = billed * price + extras
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "السعر الإجمالي",
                        primaryValue = format(total, 0),
                        primaryUnit = "جنيه",
                        breakdown = listOf(
                            ResultRow("المساحة الفعلية", format(actual, 2), "م²"),
                            ResultRow("المساحة المحسوبة", format(billed, 2), "م²", true),
                            ResultRow("قيمة المتر", format(billed * price, 0), "جنيه")
                        ),
                        stepByStep = listOf(
                            "المساحة الفعلية = ${format(actual, 2)} م² ← المحسوبة = ${format(billed, 2)} م²",
                            "الإجمالي = (${format(billed, 2)} × ${format(price, 0)}) + ${format(extras, 0)} = ${format(total, 0)}"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "alum_silicone",
            tradeId = TRADE_ID,
            title = "عدد أنابيب السيليكون المطلوبة",
            shortDescription = "احسب كام أنبوبة سيليكون (310 مل) تحتاج لتقفيل فواصل الشبابيك والزجاج",
            equationDisplay = "طول خط الأنبوبة الواحدة ≈ 10–12 متر (لعرض فاصل 5–6 مم)",
            variables = listOf(
                "310 مل" to "حجم أنبوبة السيليكون القياسية"
            ),
            explanation = "بدل ما تشتري كرتونة زيادة أو تنقصك أنبوبة في آخر شباك، احسب عدد الأنابيب بدقة حسب مجموع الأمتار.",
            practicalTip = "استخدم سيليكون متعادل (Neutral) مع الألوميتال والمرايات عشان ما يأكسدش الفضة.",
            outputUnit = "أنبوبة",
            keywords = listOf("سيليكون", "فواصل", "تقفيل", "أنبوبة", "زجاج"),
            inputs = listOf(
                InputField(id = "total_m", label = "إجمالي طول الفواصل بالمتر", unit = "متر", defaultValue = "38"),
                InputField(id = "m_per_tube", label = "الأنبوبة تغطي كام متر", unit = "متر/أنبوبة", defaultValue = "10", hint = "عادة من 8 إلى 12 م")
            ),
            calculate = { nums, _ ->
                val total = nums.req("total_m")
                val cov = nums.req("m_per_tube")
                val tubes = ceil(total / cov).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد أنابيب السيليكون",
                        primaryValue = "$tubes",
                        primaryUnit = "أنبوبة",
                        breakdown = listOf(
                            ResultRow("الحساب الدقيق", format(total / cov, 2), "أنبوبة")
                        ),
                        stepByStep = listOf(
                            "العدد = ⌈${format(total)} ÷ ${format(cov)}⌉ = $tubes أنبوبة"
                        )
                    )
                )
            }
        )
    )
}
