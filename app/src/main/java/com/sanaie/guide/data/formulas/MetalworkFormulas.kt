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
import kotlin.math.PI
import kotlin.math.pow

object MetalworkFormulas {
    const val TRADE_ID = "metalwork"

    private fun densityOf(metal: String): Pair<Double, String> = when (metal) {
        "aluminum" -> 2700.0 to "ألمنيوم"
        "stainless" -> 7930.0 to "ستانلس ستيل"
        "copper" -> 8960.0 to "نحاس"
        "brass" -> 8500.0 to "نحاس أصفر"
        else -> 7850.0 to "حديد"
    }

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "metal_sheet_weight",
            tradeId = TRADE_ID,
            title = "وزن الصاج والصفائح المعدنية",
            shortDescription = "احسب وزن لوح الصاج (حديد، ألمنيوم، ستانلس، نحاس) بدقة قبل التسعير",
            equationDisplay = "الوزن (كجم) = الطول(م) × العرض(م) × السمك(مم) × (الكثافة ÷ 1000)",
            variables = listOf(
                "الكثافة" to "الحديد = 7.85، الستانلس = 7.93، الألمنيوم = 2.70، النحاس = 8.96"
            ),
            explanation = "سواء بتفصل أبواب أو خزانات أو واجهات، المعادلة بتديك وزن اللوح الواحد والإجمالي وسعره لو عرفت سعر الكيلو.",
            practicalTip = "لوح الصاج القياسي غالباً 1×2 متر أو 1.22×2.44 متر.",
            outputUnit = "كجم",
            keywords = listOf("صاج", "وزن", "حديد", "ستانلس", "ألمنيوم", "لوح", "حداد"),
            inputs = listOf(
                InputField(
                    id = "metal", label = "نوع المعدن", defaultValue = "steel",
                    options = listOf(
                        SelectOption("steel", "حديد (7.85)"),
                        SelectOption("stainless", "ستانلس (7.93)"),
                        SelectOption("aluminum", "ألمنيوم (2.7)"),
                        SelectOption("copper", "نحاس (8.96)")
                    )
                ),
                InputField(id = "length", label = "الطول", unit = "متر", defaultValue = "2"),
                InputField(id = "width", label = "العرض", unit = "متر", defaultValue = "1"),
                InputField(id = "thick_mm", label = "السماكة", unit = "مم", defaultValue = "2"),
                InputField(id = "count", label = "العدد", unit = "لوح", defaultValue = "1", isInteger = true)
            ),
            calculate = { nums, choices ->
                val (dens, name) = densityOf(choices.choice("metal", "steel"))
                val l = nums.req("length")
                val w = nums.req("width")
                val t = nums.req("thick_mm")
                val c = nums.req("count")
                val factor = dens / 1000.0
                val single = l * w * t * factor
                val total = single * c
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الوزن الكلي ($name)",
                        primaryValue = format(total, 2),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("وزن اللوح الواحد", format(single, 2), "كجم", true),
                            ResultRow("وزن المتر المربع", format(t * factor, 2), "كجم/م²")
                        ),
                        stepByStep = listOf(
                            "وزن اللوح = ${format(l)} × ${format(w)} × ${format(t)} × ${format(factor, 2)} = ${format(single, 2)} كجم",
                            "الإجمالي = ${format(single, 2)} × ${format(c, 0)} = ${format(total, 2)} كجم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "metal_tube_weight",
            tradeId = TRADE_ID,
            title = "وزن العلب والمواسير الحديدية",
            shortDescription = "احسب وزن العلبة المربعة/المستطيلة أو الماسورة المفرغة لأي سماكة وطول",
            equationDisplay = "ماسورة دائرية: (القطر − السمك) × السمك × 0.02466 × الطول",
            variables = listOf(
                "العلبة المستطيلة" to "الوزن = ((2 × (العرض + الارتفاع) − 4 × السمك) × السمك × الكثافة) ÷ 1000000 × الطول",
                "الماسورة الدائرية" to "القطر الخارجي والسماكة بالملليمتر، والطول بالمتر"
            ),
            explanation = "المعادلة اللي بيعتمد عليها كل حداد وورشة كريتال لحساب وزن البوابات والتندات والأسوار.",
            practicalTip = "طول العود/الماسورة القياسي في السوق غالباً 6 متر.",
            outputUnit = "كجم",
            keywords = listOf("علبة", "ماسورة", "حديد", "مربع", "كريتال", "وزن عود"),
            inputs = listOf(
                InputField(
                    id = "shape", label = "شكل القطاع", defaultValue = "box",
                    options = listOf(
                        SelectOption("box", "علبة مربعة/مستطيلة"),
                        SelectOption("pipe", "ماسورة دائرية")
                    )
                ),
                InputField(id = "width_mm", label = "العرض (أو الضلع)", unit = "مم", defaultValue = "40", visibleWhen = { it["shape"] == "box" }),
                InputField(id = "height_mm", label = "الارتفاع", unit = "مم", defaultValue = "40", visibleWhen = { it["shape"] == "box" }),
                InputField(id = "od_mm", label = "القطر الخارجي", unit = "مم", defaultValue = "48", visibleWhen = { it["shape"] == "pipe" }),
                InputField(id = "thick_mm", label = "سمك الجدار (التخانة)", unit = "مم", defaultValue = "2"),
                InputField(id = "length_m", label = "الطول الكلي", unit = "متر", defaultValue = "6", hint = "عود قياسي = 6 م")
            ),
            calculate = { nums, choices ->
                val shape = choices.choice("shape", "box")
                val t = nums.req("thick_mm")
                val len = nums.req("length_m")
                val weightPerM: Double
                val formulaStep: String
                if (shape == "pipe") {
                    val od = nums.req("od_mm")
                    if (t * 2 >= od) return@FormulaDefinition CalculationOutput.Error("سمك الجدار أكبر من نصف القطر!")
                    weightPerM = (od - t) * t * 0.02466
                    formulaStep = "وزن المتر = (${format(od)} − ${format(t)}) × ${format(t)} × 0.02466 = ${format(weightPerM, 3)} كجم/م"
                } else {
                    val w = nums.req("width_mm")
                    val h = nums.req("height_mm")
                    if (t * 2 >= minOf(w, h)) return@FormulaDefinition CalculationOutput.Error("سمك الجدار غير منطقي مقارنة بمقاس العلبة.")
                    val areaMm2 = (w * h) - ((w - 2 * t) * (h - 2 * t))
                    weightPerM = (areaMm2 / 1_000_000.0) * 7850.0
                    formulaStep = "مساحة المعدن = ${format(areaMm2, 1)} مم² ← وزن المتر = ${format(weightPerM, 3)} كجم/م"
                }
                val total = weightPerM * len
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الوزن الكلي (حديد)",
                        primaryValue = format(total, 2),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("وزن المتر الطولي", format(weightPerM, 3), "كجم/م", true),
                            ResultRow("وزن العود (6 متر)", format(weightPerM * 6.0, 2), "كجم")
                        ),
                        stepByStep = listOf(
                            formulaStep,
                            "الوزن الكلي = ${format(weightPerM, 3)} × ${format(len)} = ${format(total, 2)} كجم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "metal_flat_bar",
            tradeId = TRADE_ID,
            title = "وزن الخوصة أو السيخ المصمت",
            shortDescription = "احسب وزن الخوصة الحديد أو القضيب الدائري المصمت",
            equationDisplay = "خوصة: العرض(مم) × السمك(مم) × الطول(م) × 0.00785",
            variables = listOf(
                "0.00785" to "ناتج كثافة الحديد مع تحويل الملليمتر إلى متر"
            ),
            explanation = "معادلة سريعة لحساب وزن الخوص والزوايا والأسياخ المصمتة المستخدمة في البوابات والشبابيك الحماية.",
            practicalTip = "للزاوية المتساوية (L) اجمع عرض الضلعين واطرح السماكة واستخدمها كعرض خوصة واحدة للتقريب السريع.",
            outputUnit = "كجم",
            keywords = listOf("خوصة", "زاوية", "سيخ مصمت", "مربع", "حديد"),
            inputs = listOf(
                InputField(id = "width_mm", label = "العرض", unit = "مم", defaultValue = "30"),
                InputField(id = "thick_mm", label = "السماكة", unit = "مم", defaultValue = "4"),
                InputField(id = "length_m", label = "الطول الكلي", unit = "متر", defaultValue = "6")
            ),
            calculate = { nums, _ ->
                val w = nums.req("width_mm")
                val t = nums.req("thick_mm")
                val l = nums.req("length_m")
                val perM = w * t * 0.00785
                val total = perM * l
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "وزن الخوصة الكلي",
                        primaryValue = format(total, 2),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("وزن المتر الطولي", format(perM, 3), "كجم/م", true)
                        ),
                        stepByStep = listOf(
                            "وزن المتر = ${format(w)} × ${format(t)} × 0.00785 = ${format(perM, 3)} كجم/م",
                            "الوزن الكلي = ${format(perM, 3)} × ${format(l)} = ${format(total, 2)} كجم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "metal_arc_length",
            tradeId = TRADE_ID,
            title = "طول القوس أو الإطار الدائري (درفلة)",
            shortDescription = "احسب طول الخوصة أو الماسورة المطلوبة لثني/درفلة دائرة أو جزء منها",
            equationDisplay = "طول القوس = π × القطر × (الزاوية ÷ 360)",
            variables = listOf(
                "الزاوية" to "360° لدائرة كاملة، 180° لنصف دائرة (أرش باب)، 90° لربع دائرة"
            ),
            explanation = "قبل ما تقطع الماسورة أو الخوصة للدرفلة، احسب الطول الصحيح على محور المنتصف عشان ماتقصرش منك.",
            practicalTip = "زود 15 إلى 20 سم على الطول الناتج عشان أطراف البداية والنهاية في ماكينة الدرفلة.",
            outputUnit = "متر",
            keywords = listOf("درفلة", "قوس", "دائرة", "أرش", "محيط", "ثني"),
            inputs = listOf(
                InputField(id = "diameter", label = "القطر (للمنتصف)", unit = "سم", defaultValue = "120"),
                InputField(id = "angle", label = "زاوية القوس", unit = "درجة", defaultValue = "180", hint = "180 لنصف دائرة، 360 لدائرة")
            ),
            calculate = { nums, _ ->
                val dCm = nums.req("diameter")
                val angle = nums.req("angle")
                val arcCm = PI * dCm * (angle / 360.0)
                val fullCm = PI * dCm
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "طول القطعة المطلوب للدرفلة",
                        primaryValue = format(arcCm / 100.0, 2),
                        primaryUnit = "متر",
                        breakdown = listOf(
                            ResultRow("بالسنتيمتر", format(arcCm, 1), "سم", true),
                            ResultRow("محيط الدائرة الكاملة", format(fullCm / 100.0, 2), "متر"),
                            ResultRow("مع زيادة 20 سم للدرفلة", format((arcCm + 20) / 100.0, 2), "متر")
                        ),
                        stepByStep = listOf(
                            "طول القوس = 3.1416 × ${format(dCm)} × (${format(angle)} ÷ 360) = ${format(arcCm, 1)} سم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "metal_welding_rod",
            tradeId = TRADE_ID,
            title = "اختيار أمبير ماكينة اللحام حسب قطر السيخ",
            shortDescription = "اعرف الأمبير المناسب لماكينة اللحام لسيخ 2.5 أو 3.2 أو 4 مم",
            equationDisplay = "الأمبير التقريبي ≈ قطر السيخ(مم) × 30 إلى 40",
            variables = listOf(
                "2.5 مم" to "الأكثر استخداماً للصاج والعلب الخفيفة (60–90 أمبير)",
                "3.2 مم" to "للحديد المتوسط والهياكل (95–130 أمبير)",
                "4.0 مم" to "للحديد السميك (130–180 أمبير)"
            ),
            explanation = "ظبط الأمبير الصح بيمنع تخرّق الصاج أو ضعف اللحام وتلزّق السيخ.",
            practicalTip = "ابدأ من الرقم الأوسط، ولو الشغل رأسي أو فوق الرأس قلّل الأمبير حوالي 10–15%.",
            outputUnit = "أمبير",
            keywords = listOf("لحام", "أمبير", "سيخ لحام", "إلكترود", "ماكينة"),
            inputs = listOf(
                InputField(
                    id = "rod_mm", label = "قطر سيخ اللحام", defaultValue = "2.5",
                    options = listOf(
                        SelectOption("1.6", "1.6 مم"),
                        SelectOption("2.0", "2.0 مم"),
                        SelectOption("2.5", "2.5 مم"),
                        SelectOption("3.2", "3.2 مم"),
                        SelectOption("4.0", "4.0 مم"),
                        SelectOption("5.0", "5.0 مم")
                    )
                )
            ),
            calculate = { _, choices ->
                val d = choices.choice("rod_mm", "2.5").toDouble()
                val low = (d * 28.0).toInt()
                val mid = (d * 35.0).toInt()
                val high = (d * 42.0).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الأمبير الموصى به (متوسط)",
                        primaryValue = "$mid",
                        primaryUnit = "أمبير",
                        breakdown = listOf(
                            ResultRow("النطاق الآمن", "$low – $high", "أمبير", true),
                            ResultRow("لحام رأسي / علوي", "${(mid * 0.88).toInt()}", "أمبير")
                        ),
                        stepByStep = listOf(
                            "الحد الأدنى ≈ ${format(d, 1)} × 28 = $low أمبير",
                            "المتوسط ≈ ${format(d, 1)} × 35 = $mid أمبير",
                            "الحد الأعلى ≈ ${format(d, 1)} × 42 = $high أمبير"
                        )
                    )
                )
            }
        )
    )
}
