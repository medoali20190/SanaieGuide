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

object HvacFormulas {
    const val TRADE_ID = "hvac"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "hvac_ac_sizing",
            tradeId = TRADE_ID,
            title = "قدرة التكييف المناسبة للغرفة (حصان وBTU)",
            shortDescription = "احسب حجم التكييف المطلوب حسب مساحة الغرفة ودرجة الحرارة والدور",
            equationDisplay = "BTU/h = الحجم (م³) × معامل الحمل (250–350)  أو  المساحة (م²) × (600–800)",
            variables = listOf(
                "الدور الأخير أو شمس مباشرة" to "يزود الحمل الحراري بنسبة 20–30%",
                "1 حصان تبريد" to "≈ 8000 BTU/h (في السوق المصري: 1.5 حصان = 12000 BTU)"
            ),
            explanation = "تركيب تكييف أصغر من الغرفة بيخليه شغال طول الوقت وبيسحب كهرباء وبيبوظ بسرعة. المعادلة بتحسبلك الحجم الصح على مقاس الغرفة.",
            practicalTip = "لو الغرفة فيها مطبخ أو أجهزة كهربائية كتير أو عدد أشخاص كبير، زوّد القدرة درجة واحدة.",
            outputUnit = "حصان",
            keywords = listOf("تكييف", "حصان", "btu", "طن تبريد", "تبريد", "غرفة"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "4"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "4.5"),
                InputField(id = "height", label = "ارتفاع السقف", unit = "متر", defaultValue = "3"),
                InputField(
                    id = "sun", label = "تعرض الغرفة للشمس", defaultValue = "normal",
                    options = listOf(
                        SelectOption("shaded", "ظل / دور أرضي"),
                        SelectOption("normal", "عادي / دور وسط"),
                        SelectOption("hot", "شمس / دور أخير")
                    )
                ),
                InputField(id = "people", label = "عدد الأشخاص غالباً", unit = "شخص", defaultValue = "2", isInteger = true)
            ),
            calculate = { nums, choices ->
                val l = nums.req("length")
                val w = nums.req("width")
                val h = nums.req("height")
                val people = nums.req("people")
                val factor = when (choices.choice("sun", "normal")) {
                    "shaded" -> 230.0
                    "hot" -> 330.0
                    else -> 275.0
                }
                val vol = l * w * h
                val btu = vol * factor + people * 450.0
                val hp = btu / 8000.0
                val ton = btu / 12000.0
                val marketUnit = when {
                    btu <= 12500 -> "1.5 حصان (12,000 BTU)"
                    btu <= 18500 -> "2.25 حصان (18,000 BTU)"
                    btu <= 24500 -> "3 حصان (24,000 BTU)"
                    btu <= 30500 -> "4 حصان (30,000 BTU)"
                    btu <= 37000 -> "5 حصان (36,000 BTU)"
                    else -> "أكثر من 5 حصان (مركزي/أكثر من جهاز)"
                }
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "القدرة المقترحة في السوق",
                        primaryValue = marketUnit,
                        primaryUnit = "",
                        breakdown = listOf(
                            ResultRow("الحمل الحراري المحسوب", format(btu, 0), "BTU/h", true),
                            ResultRow("بالحصان الحسابي", format(hp, 2), "حصان"),
                            ResultRow("بطن التبريد", format(ton, 2), "طن"),
                            ResultRow("حجم الغرفة", format(vol, 1), "م³")
                        ),
                        stepByStep = listOf(
                            "الحجم = ${format(l)} × ${format(w)} × ${format(h)} = ${format(vol, 1)} م³",
                            "الحمل = (${format(vol, 1)} × ${format(factor, 0)}) + (${format(people, 0)} × 450) = ${format(btu, 0)} BTU/h"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "hvac_unit_convert",
            tradeId = TRADE_ID,
            title = "التحويل بين BTU والحصان والطن والكيلووات",
            shortDescription = "حوّل وحدات التبريد والتكييف العالمية والمصرية في ثانية",
            equationDisplay = "1 طن = 12,000 BTU = 3.517 kW ≈ 1.5 حصان تكييف",
            variables = listOf(
                "1 طن تبريد" to "يعادل 12,000 وحدة حرارية بريطانية في الساعة (BTU/h)"
            ),
            explanation = "الكتالوجات الأجنبية بتكتب بالطن أو الكيلووات، والمحلات في مصر بتبيع بالحصان. المعادلة دي بتسهل التحويل بينهم فوراً.",
            practicalTip = "تكييف «1.5 حصان» في السوق المصري قدرته الاسمية عادة 12,000 BTU (1 طن تبريد).",
            outputUnit = "BTU/h",
            keywords = listOf("تحويل", "btu", "طن", "حصان", "كيلووات", "تبريد"),
            inputs = listOf(
                InputField(
                    id = "unit", label = "الوحدة اللي معاك", defaultValue = "hp",
                    options = listOf(
                        SelectOption("btu", "BTU/h"),
                        SelectOption("hp", "حصان"),
                        SelectOption("ton", "طن تبريد"),
                        SelectOption("kw", "كيلووات (kW)")
                    )
                ),
                InputField(id = "value", label = "القيمة", unit = "", defaultValue = "2.25")
            ),
            calculate = { nums, choices ->
                val v = nums.req("value")
                val btu = when (choices.choice("unit", "hp")) {
                    "hp" -> v * 8000.0
                    "ton" -> v * 12000.0
                    "kw" -> v * 3412.14
                    else -> v
                }
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "القيمة بوحدة BTU/h",
                        primaryValue = format(btu, 0),
                        primaryUnit = "BTU/h",
                        breakdown = listOf(
                            ResultRow("بالحصان السوقي", format(btu / 8000.0, 2), "حصان", true),
                            ResultRow("بطن التبريد", format(btu / 12000.0, 2), "طن", true),
                            ResultRow("بالكيلووات الحراري", format(btu / 3412.14, 2), "kW")
                        ),
                        stepByStep = listOf(
                            "بعد التحويل إلى BTU/h = ${format(btu, 0)}",
                            "طن = ${format(btu, 0)} ÷ 12,000 = ${format(btu / 12000.0, 2)}"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "hvac_cfm",
            tradeId = TRADE_ID,
            title = "حساب الهواء والشفاطات (CFM)",
            shortDescription = "احسب قدرة الشفاط أو المروحة المطلوبة لتغيير هواء المكان",
            equationDisplay = "CFM = (الحجم بالمتر³ × 35.315 × عدد مرات تغيير الهواء/ساعة) ÷ 60",
            variables = listOf(
                "تغيير الهواء (ACH)" to "الحمام 8–10، المطبخ 12–15، المخزن 4–6، المطعم 15–20 مرة/ساعة"
            ),
            explanation = "بدل ما تجيب شفاط صوته عالي على الفاضي أو ضعيف ما يسحبش البخار، المعادلة بتحددلك الـ CFM المضبوطة.",
            practicalTip = "لو مسار الدكت طويل أو فيه أكواع كتير، زوّد قدرة الشفاط 20%.",
            outputUnit = "CFM",
            keywords = listOf("شفاط", "تهوية", "هواء", "cfm", "مطبخ", "حمام"),
            inputs = listOf(
                InputField(id = "length", label = "طول المكان", unit = "متر", defaultValue = "4"),
                InputField(id = "width", label = "عرض المكان", unit = "متر", defaultValue = "3"),
                InputField(id = "height", label = "ارتفاع السقف", unit = "متر", defaultValue = "3"),
                InputField(
                    id = "ach", label = "عدد مرات تجديد الهواء/ساعة", defaultValue = "12",
                    options = listOf(
                        SelectOption("6", "غرفة/مكتب (6)"),
                        SelectOption("10", "حمام (10)"),
                        SelectOption("15", "مطبخ/كافيه (15)"),
                        SelectOption("20", "ورشة/مدخنة (20)")
                    )
                )
            ),
            calculate = { nums, choices ->
                val vol = nums.req("length") * nums.req("width") * nums.req("height")
                val ach = choices.choice("ach", "12").toDouble()
                val m3h = vol * ach
                val cfm = (vol * 35.3147 * ach) / 60.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "تدفق الهواء المطلوب",
                        primaryValue = format(cfm, 0),
                        primaryUnit = "CFM",
                        breakdown = listOf(
                            ResultRow("بالمتر المكعب / ساعة", format(m3h, 0), "م³/ساعة", true),
                            ResultRow("حجم المكان", format(vol, 1), "م³")
                        ),
                        stepByStep = listOf(
                            "م³/ساعة = ${format(vol, 1)} × ${format(ach, 0)} = ${format(m3h, 0)}",
                            "CFM = (${format(vol, 1)} × 35.315 × ${format(ach, 0)}) ÷ 60 = ${format(cfm, 0)} CFM"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "hvac_duct_size",
            tradeId = TRADE_ID,
            title = "مقاس الدكت (مجرى الهواء) وسرعة الهواء",
            shortDescription = "احسب سرعة الهواء داخل دكت مستطيل للتأكد إنه مابيعملش صوت",
            equationDisplay = "السرعة (م/ث) = التدفق (م³/ث) ÷ مساحة مقطع الدكت (م²)",
            variables = listOf(
                "السرعة الهادئة" to "للمكاتب والغرف من 3 إلى 5 م/ث لتفادي صوت الصفير"
            ),
            explanation = "لما تصمم أو تعدّل دكت مركزي، المعادلة بتأكدلك إن مقاس الفتحة مناسب لكمية الهواء.",
            practicalTip = "كل ما الدكت يقرب من المربع (النسبة بين العرض والارتفاع أقل من 3:1) كل ما الصوت والفاقد يقلوا.",
            outputUnit = "م/ث",
            keywords = listOf("دكت", "مجرى هواء", "صاج", "سرعة", "تكييف مركزي"),
            inputs = listOf(
                InputField(id = "cfm", label = "كمية الهواء", unit = "CFM", defaultValue = "600"),
                InputField(id = "w_cm", label = "عرض الدكت", unit = "سم", defaultValue = "40"),
                InputField(id = "h_cm", label = "ارتفاع الدكت", unit = "سم", defaultValue = "25")
            ),
            calculate = { nums, _ ->
                val cfm = nums.req("cfm")
                val wM = nums.req("w_cm") / 100.0
                val hM = nums.req("h_cm") / 100.0
                val area = wM * hM
                val m3s = cfm * 0.000471947
                val vel = m3s / area
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "سرعة الهواء داخل الدكت",
                        primaryValue = format(vel, 2),
                        primaryUnit = "م/ث",
                        breakdown = listOf(
                            ResultRow("بالقدم / دقيقة (FPM)", format(vel * 196.85, 0), "FPM", true),
                            ResultRow("مساحة مقطع الدكت", format(area, 3), "م²")
                        ),
                        stepByStep = listOf(
                            "التدفق بالمتر³/ث = ${format(cfm)} × 0.000472 = ${format(m3s, 3)}",
                            "السرعة = ${format(m3s, 3)} ÷ ${format(area, 3)} = ${format(vel, 2)} م/ث"
                        ),
                        warning = if (vel > 6.5) "السرعة عالية وقد تسبب صوت هواء مزعج؛ يُفضّل تكبير مقاس الدكت." else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "hvac_copper_extra_gas",
            tradeId = TRADE_ID,
            title = "تزويد الفريون لمواسير النحاس الإضافية",
            shortDescription = "احسب كمية الفريون الإضافية (جرام) عند زيادة طول المواسير عن 5 متر",
            equationDisplay = "الإضافة (جرام) = (طول الماسورة − الطول القياسي) × معدل الإضافة لكل متر",
            variables = listOf(
                "معدل الإضافة" to "غالباً 15 إلى 20 جرام فريون لكل متر زيادة (راجع كتالوج الجهاز)"
            ),
            explanation = "لما تركّب وحدة خارجية بعيدة عن الداخلية أكتر من 5 متر، لازم تزوّد شحنة فريون بالجرام عشان التبريد ما يضعفش.",
            practicalTip = "وزن الإضافة لازم يكون بميزان فريون رقمي — وراجع نشرة التركيب لكل ماركة.",
            outputUnit = "جرام",
            keywords = listOf("فريون", "مواسير نحاس", "شحن", "طول", "تكييف"),
            inputs = listOf(
                InputField(id = "total_len", label = "إجمالي طول مواسير النحاس", unit = "متر", defaultValue = "9"),
                InputField(id = "std_len", label = "الطول القياسي المغطى بالشحنة", unit = "متر", defaultValue = "5"),
                InputField(id = "g_per_m", label = "جرام فريون لكل متر إضافي", unit = "جرام/متر", defaultValue = "20")
            ),
            calculate = { nums, _ ->
                val total = nums.req("total_len")
                val std = nums.req("std_len")
                val rate = nums.req("g_per_m")
                val extraLen = maxOf(0.0, total - std)
                val extraG = extraLen * rate
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "كمية الفريون الإضافية",
                        primaryValue = format(extraG, 0),
                        primaryUnit = "جرام",
                        breakdown = listOf(
                            ResultRow("الطول الزائد عن القياسي", format(extraLen, 1), "متر", true)
                        ),
                        stepByStep = listOf(
                            "الطول الإضافي = ${format(total)} − ${format(std)} = ${format(extraLen, 1)} متر",
                            "الفريون الإضافي = ${format(extraLen, 1)} × ${format(rate)} = ${format(extraG, 0)} جرام"
                        )
                    )
                )
            }
        )
    )
}
