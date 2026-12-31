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

object PaintingFormulas {
    const val TRADE_ID = "painting"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "paint_room_area",
            tradeId = TRADE_ID,
            title = "مساحة دهان الغرفة الصافية",
            shortDescription = "احسب مساحة الحوائط والسقف مع خصم الأبواب والشبابيك بسهولة",
            equationDisplay = "مساحة الحوائط = 2 × (طول + عرض) × ارتفاع − مساحة الفتحات",
            variables = listOf(
                "محيط الغرفة" to "2 × (الطول + العرض)",
                "الفتحات" to "مساحة الأبواب والشبابيك بالمتر المربع"
            ),
            explanation = "قبل ما تحسب البستلات أو تتفق مع العميل على المقاولة، احسب المساحة الفعلية الصافية للحوائط والسقف مع خصم الأبواب والشبابيك بدقة.",
            practicalTip = "بعض الصنايعية بيحسبوا السقف لوحده لأنه أحياناً بيكون بلون أو نوع دهان مختلف، عشان كده عرضناهولك منفصل.",
            outputUnit = "م²",
            keywords = listOf("مساحة", "دهان", "حوائط", "سقف", "خصم", "أبواب", "شبابيك", "نقاش"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "4"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "5"),
                InputField(id = "height", label = "ارتفاع السقف", unit = "متر", defaultValue = "2.9"),
                InputField(id = "openings", label = "إجمالي مساحة الأبواب والشبابيك", unit = "م²", defaultValue = "3.5", isOptional = true, allowZero = true),
                InputField(
                    id = "include_ceiling", label = "هل السقف ضمن الدهان؟", defaultValue = "yes",
                    options = listOf(SelectOption("yes", "نعم، بالحوائط والسقف"), SelectOption("no", "حوائط فقط"))
                )
            ),
            calculate = { nums, choices ->
                val l = nums.req("length")
                val w = nums.req("width")
                val h = nums.req("height")
                val open = nums.req("openings", 0.0)
                val addCeil = choices.choice("include_ceiling", "yes") == "yes"
                val grossWalls = 2.0 * (l + w) * h
                val netWalls = maxOf(0.0, grossWalls - open)
                val ceilArea = if (addCeil) l * w else 0.0
                val total = netWalls + ceilArea
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "المساحة الصافية للدهان",
                        primaryValue = format(total, 2),
                        primaryUnit = "م²",
                        breakdown = listOf(
                            ResultRow("مساحة الحوائط الإجمالية", format(grossWalls, 2), "م²"),
                            ResultRow("الحوائط الصافية بعد الخصم", format(netWalls, 2), "م²", true),
                            ResultRow("مساحة السقف", format(ceilArea, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "الحوائط = 2 × (${format(l)} + ${format(w)}) × ${format(h)} = ${format(grossWalls, 2)} م²",
                            "بعد الخصم = ${format(grossWalls, 2)} − ${format(open)} = ${format(netWalls, 2)} م²",
                            if (addCeil) "مع السقف = ${format(netWalls, 2)} + ${format(ceilArea, 2)} = ${format(total, 2)} م²" else "الحوائط فقط = ${format(total, 2)} م²"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "paint_quantity",
            tradeId = TRADE_ID,
            title = "كمية الدهان المطلوبة (لتر وبستلات)",
            shortDescription = "احسب كام لتر وكام بستلة/جالون دهان بلاستيك أو زيت حسب عدد الوشوش",
            equationDisplay = "اللترات = (المساحة × عدد الوشوش × (1 + الهالك)) ÷ معدل الفرد (م²/لتر)",
            variables = listOf(
                "معدل الفرد" to "الدهان البلاستيك الجيد يفرد 8–10 م²/لتر للوش الواحد (الزيت 10–12)",
                "عدد الوشوش" to "عادة 2 وش للتجديد و3 وشوش للتأسيس أو تغيير اللون من غامق لفاتح"
            ),
            explanation = "المعادلة دي بتطلعلك عدد اللترات الصافية وبتحوّلها لعدد البستلات (أو الجالونات) المطلوب شراؤها من المحل.",
            practicalTip = "البستلة الكبيرة غالباً 15–18 كجم (≈ 10 إلى 12 لتر حسب الكثافة)، والجالون ≈ 3 لتر أو 3.78 لتر.",
            outputUnit = "لتر",
            keywords = listOf("كمية دهان", "بستلة", "جالون", "بلاستيك", "زيت", "وش", "فرد"),
            inputs = listOf(
                InputField(id = "area", label = "المساحة الصافية", unit = "م²", defaultValue = "65"),
                InputField(id = "coats", label = "عدد الوشوش", unit = "وش", defaultValue = "2", isInteger = true),
                InputField(id = "coverage", label = "معدل فرد اللتر للوش الواحد", unit = "م²/لتر", defaultValue = "9", hint = "عادة من 8 إلى 11"),
                InputField(id = "can_size", label = "حجم العبوة (بستلة / جالون)", unit = "لتر", defaultValue = "10", hint = "مثال: 3 للجالون أو 10 للبستلة"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "10", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val coats = nums.req("coats")
                val cov = nums.req("coverage")
                val can = nums.req("can_size")
                val waste = nums.req("waste", 0.0)
                val liters = (area * coats * (1.0 + waste / 100.0)) / cov
                val cans = ceil(liters / can).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "كمية الدهان المطلوبة",
                        primaryValue = format(liters, 1),
                        primaryUnit = "لتر",
                        breakdown = listOf(
                            ResultRow("عدد العبوات المقترح", "$cans", "عبوة (${format(can, 1)} لتر)", true),
                            ResultRow("مساحة الدهان الإجمالية للوشوش", format(area * coats, 1), "م²"),
                            ResultRow("الكمية الصافية بدون هالك", format((area * coats) / cov, 1), "لتر")
                        ),
                        stepByStep = listOf(
                            "المساحة × الوشوش = ${format(area)} × ${format(coats, 0)} = ${format(area * coats)} م²",
                            "اللترات مع الهالك = (${format(area * coats)} × (1 + ${format(waste)}%)) ÷ ${format(cov)} = ${format(liters, 1)} لتر",
                            "عدد العبوات = ⌈${format(liters, 1)} ÷ ${format(can)}⌉ = $cans عبوة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "paint_putty_sealer",
            tradeId = TRADE_ID,
            title = "كمية المعجون والسيلر (التأسيس)",
            shortDescription = "احسب شكائر/بستلات المعجون والسيلر المطلوبة لتأسيس حوائط جديدة",
            equationDisplay = "المعجون (كجم) ≈ المساحة × 0.45 × عدد السكاكين  |  السيلر (لتر) ≈ المساحة ÷ 9",
            variables = listOf(
                "عدد السكاكين" to "التأسيس القياسي على المحارة بيكون 2 أو 3 سكاكين معجون",
                "معدل فرد السيلر" to "السيلر المائي يفرد غالباً 8–10 م² لكل لتر بعد التخفيف"
            ),
            explanation = "قبل البلاستيك، أهم خطوة هي السيلر وسكاكين المعجون. المعادلة بتقدّر الكمية اللي محتاجها عشان الحائط يطلع ناعم ومن غير ما تشتري خامات زيادة تركن.",
            practicalTip = "المحارة الخشنة بتسحب معجون أكتر من المحارة الممسوسة؛ لو الحائط خشن زوّد الاستهلاك 20%.",
            outputUnit = "كجم",
            keywords = listOf("معجون", "سيلر", "برايمر", "تأسيس", "سكينة", "شكارة"),
            inputs = listOf(
                InputField(id = "area", label = "المساحة الصافية للمحارة", unit = "م²", defaultValue = "80"),
                InputField(id = "coats", label = "عدد سكاكين المعجون", unit = "سكينة", defaultValue = "3", isInteger = true),
                InputField(id = "rate", label = "استهلاك السكينة الواحدة", unit = "كجم/م²", defaultValue = "0.45", hint = "متوسط 0.4 إلى 0.5")
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val coats = nums.req("coats")
                val rate = nums.req("rate")
                val puttyKg = area * coats * rate
                val puttyPails = ceil(puttyKg / 15.0).toInt()
                val sealerLiters = area / 9.0
                val sealerGallons = ceil(sealerLiters / 3.0).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "كمية المعجون التقريبية",
                        primaryValue = format(puttyKg, 1),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("بستلات معجون (بستلة 15 كجم)", "$puttyPails", "بستلة", true),
                            ResultRow("كمية السيلر المائي التقريبية", format(sealerLiters, 1), "لتر"),
                            ResultRow("جالونات سيلر (3 لتر)", "$sealerGallons", "جالون")
                        ),
                        stepByStep = listOf(
                            "المعجون = ${format(area)} × ${format(coats, 0)} × ${format(rate)} = ${format(puttyKg, 1)} كجم",
                            "السيلر = ${format(area)} ÷ 9 = ${format(sealerLiters, 1)} لتر"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "paint_wallpaper",
            tradeId = TRADE_ID,
            title = "عدد رولات ورق الحائط",
            shortDescription = "احسب كام رول ورق حائط تحتاج لحائط أو غرفة كاملة",
            equationDisplay = "عدد الرولات = ⌈(محيط الحوائط ÷ عرض الرول) ÷ (طول الرول ÷ ارتفاع الحائط)⌉",
            variables = listOf(
                "عرض الرول القياسي" to "غالباً 0.53 م (53 سم) أو 1.06 م (رول كوري)",
                "طول الرول القياسي" to "غالباً 10 متر أو 15 متر"
            ),
            explanation = "بدل ما تحسب بالمساحة فقط وتتفاجئ بنقص عشان الشرائط مابتتقطعش عشوائي، المعادلة بتحسب كام شريط كامل يطلعه الرول الواحد وتديك عدد الرولات الصحيح.",
            practicalTip = "لو الورق فيه رسمة أو نقشة متكررة (باترن)، زود 10–15% رول إضافي لتطابق الرسمات.",
            outputUnit = "رول",
            keywords = listOf("ورق حائط", "رول", "شريط", "تكرار", "ديكور"),
            inputs = listOf(
                InputField(id = "wall_width", label = "إجمالي عرض الحائط (أو المحيط)", unit = "متر", defaultValue = "4.5"),
                InputField(id = "wall_height", label = "ارتفاع الحائط", unit = "متر", defaultValue = "2.9"),
                InputField(id = "roll_width", label = "عرض الرول", unit = "متر", defaultValue = "0.53", hint = "قياسي 0.53 أو 1.06"),
                InputField(id = "roll_length", label = "طول الرول", unit = "متر", defaultValue = "10", hint = "قياسي 10 أو 15")
            ),
            calculate = { nums, _ ->
                val ww = nums.req("wall_width")
                val wh = nums.req("wall_height")
                val rw = nums.req("roll_width")
                val rl = nums.req("roll_length")
                if (wh > rl) return@FormulaDefinition CalculationOutput.Error("ارتفاع الحائط أكبر من طول الرول الواحد.")
                val stripsNeeded = ceil(ww / rw).toInt()
                val stripsPerRoll = kotlin.math.floor(rl / wh).toInt().coerceAtLeast(1)
                val rolls = ceil(stripsNeeded.toDouble() / stripsPerRoll).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الرولات المطلوب",
                        primaryValue = "$rolls",
                        primaryUnit = "رول",
                        breakdown = listOf(
                            ResultRow("عدد الشرائط المطلوبة", "$stripsNeeded", "شريط"),
                            ResultRow("عدد الشرائط الكاملة في الرول", "$stripsPerRoll", "شريط/رول", true),
                            ResultRow("المساحة التقريبية للورق", format(ww * wh, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "الشرائط المطلوبة = ⌈${format(ww)} ÷ ${format(rw)}⌉ = $stripsNeeded شريط",
                            "شرائط الرول الواحد = ⌊${format(rl)} ÷ ${format(wh)}⌋ = $stripsPerRoll شريط",
                            "عدد الرولات = ⌈$stripsNeeded ÷ $stripsPerRoll⌉ = $rolls رول"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "paint_dilution",
            tradeId = TRADE_ID,
            title = "نسبة تخفيف الدهان (ماء أو ثنر)",
            shortDescription = "احسب كمية الماء أو الثنر المضبوطة لتخفيف أي كمية دهان",
            equationDisplay = "كمية المخفف = كمية الدهان × (نسبة التخفيف ÷ 100)",
            variables = listOf(
                "نسبة التخفيف" to "البلاستيك عادة 10% إلى 25% ماء، واللاكية 10% إلى 20% ثنر/نفط"
            ),
            explanation = "التخفيف المضبوط بيمنع التسييل وبيحافظ على قوة التغطية واللون. المعادلة بتحسب بالظبط تحط كام مللي أو لتر على العبوة.",
            practicalTip = "راجع دايماً نشرة العلبة؛ وش التأسيس بيتخفف أكتر شوية من الوش النهائي.",
            outputUnit = "لتر",
            keywords = listOf("تخفيف", "ماء", "ثنر", "نفط", "نسبة", "خلط"),
            inputs = listOf(
                InputField(id = "paint_qty", label = "كمية الدهان", unit = "لتر أو كجم", defaultValue = "3"),
                InputField(id = "pct", label = "نسبة التخفيف المطلوبة", unit = "%", defaultValue = "15", hint = "مثال: 10 إلى 25")
            ),
            calculate = { nums, _ ->
                val qty = nums.req("paint_qty")
                val pct = nums.req("pct")
                val thinner = qty * (pct / 100.0)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "كمية الماء / الثنر المطلوبة",
                        primaryValue = format(thinner, 2),
                        primaryUnit = "لتر (أو كجم)",
                        breakdown = listOf(
                            ResultRow("بالمليلتر (سم³)", format(thinner * 1000.0, 0), "مل"),
                            ResultRow("إجمالي الخليط النهائي", format(qty + thinner, 2), "لتر/كجم", true)
                        ),
                        stepByStep = listOf(
                            "المخفف = ${format(qty)} × (${format(pct)} ÷ 100) = ${format(thinner, 2)}"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "paint_total_cost",
            tradeId = TRADE_ID,
            title = "تكلفة الدهانات والمصنعية الإجمالية",
            shortDescription = "احسب تكلفة المقاولة بالمتر المربع شامل الخامات والمصنعية",
            equationDisplay = "الإجمالي = المساحة × (سعر المتر مصنعية + سعر المتر خامات)",
            variables = listOf(
                "سعر المصنعية" to "أجر النقاش لكل متر مربع",
                "سعر الخامات" to "متوسط تكلفة الخامات لكل متر مربع (أو ادخل إجمالي الخامات)"
            ),
            explanation = "بتساعدك تعمل مقايسة واضحة وسريعة تبعتها للعميل في رسالة واحدة وتفصّل له المصنعية من الخامات.",
            practicalTip = "اعمل دايماً بند منفصل للشغل الإضافي زي الأبواب أو الديكورات الخاصة عشان الحساب يبقى صافي وواضح.",
            outputUnit = "جنيه",
            keywords = listOf("تكلفة", "مقايسة", "مصنعية", "سعر متر", "حساب"),
            inputs = listOf(
                InputField(id = "area", label = "إجمالي المساحة الصافية", unit = "م²", defaultValue = "120"),
                InputField(id = "labor_rate", label = "مصنعية المتر المربع", unit = "جنيه/م²", defaultValue = "35", allowZero = true),
                InputField(id = "material_rate", label = "متوسط خامات المتر المربع", unit = "جنيه/م²", defaultValue = "45", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val labor = nums.req("labor_rate", 0.0)
                val mat = nums.req("material_rate", 0.0)
                val laborTotal = area * labor
                val matTotal = area * mat
                val total = laborTotal + matTotal
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الإجمالي التقديري للشغل",
                        primaryValue = format(total, 0),
                        primaryUnit = "جنيه",
                        breakdown = listOf(
                            ResultRow("إجمالي المصنعية", format(laborTotal, 0), "جنيه"),
                            ResultRow("إجمالي الخامات", format(matTotal, 0), "جنيه"),
                            ResultRow("تكلفة المتر شاملة", format(labor + mat, 1), "جنيه/م²", true)
                        ),
                        stepByStep = listOf(
                            "المصنعية = ${format(area)} × ${format(labor)} = ${format(laborTotal, 0)}",
                            "الخامات = ${format(area)} × ${format(mat)} = ${format(matTotal, 0)}",
                            "الإجمالي = ${format(total, 0)}"
                        )
                    )
                )
            }
        )
    )
}
