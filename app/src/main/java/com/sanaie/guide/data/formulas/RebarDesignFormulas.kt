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
import kotlin.math.ceil
import kotlin.math.pow

object RebarDesignFormulas {
    const val TRADE_ID = "rebar_design"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "reb_beam_as",
            tradeId = TRADE_ID,
            title = "حساب حديد التسليح التقريبي للكمرة (As)",
            shortDescription = "احسب مساحة الحديد وعدد الأسياخ المطلوبة لمقاومة عزم تصميمي Mu",
            equationDisplay = "As (مم²) = (M_u × 10⁶) ÷ (0.87 × f_y × j × d)",
            variables = listOf(
                "Mu" to "العزم التصميمي الأقصى (kN·m أو طن·م × 9.81)",
                "d" to "العمق الفعّال = السمك الكلي t − الغطاء الخرساني (عادة 5 سم)",
                "j" to "معامل ذراع العزم (تقريباً 0.80 إلى 0.82 للتصميم المبدئي)"
            ),
            explanation = "أداة سريعة لمهندس التصميم أو المراجعة في الموقع لحساب عدد الأسياخ المطلوب لأي عزم انحناء مع التحقق التقريبي.",
            practicalTip = "دائماً راجع نسبة التسليح الدنيا والقصوى (ρ_min و ρ_max) وتأكد إن عرض الكمرة يكفي لرص الأسياخ بمسافة صافية للصب.",
            outputUnit = "سيخ",
            keywords = listOf("تسليح", "حديد كمرة", "as", "عزم", "أسياخ", "تصميم"),
            inputs = listOf(
                InputField(id = "mu_tm", label = "العزم التصميمي (Mu)", unit = "طن·م", defaultValue = "14"),
                InputField(id = "d_cm", label = "العمق الفعّال (d)", unit = "سم", defaultValue = "55", hint = "السمك − 5 سم"),
                InputField(id = "fy", label = "إجهاد خضوع الحديد (fy)", unit = "MPa", defaultValue = "400"),
                InputField(id = "bar_d", label = "قطر السيخ المستخدم", unit = "مم", defaultValue = "16", hint = "12، 16، 18، 22...")
            ),
            calculate = { nums, _ ->
                val muKnM = nums.req("mu_tm") * 9.81
                val dMm = nums.req("d_cm") * 10.0
                val fy = nums.req("fy")
                val barD = nums.req("bar_d")
                val j = 0.81
                val asReq = (muKnM * 1_000_000.0) / (0.87 * fy * j * dMm)
                val barArea = PI * (barD / 2.0).pow(2)
                val barsCount = maxOf(2, ceil(asReq / barArea).toInt())
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الأسياخ المقترح (Φ${format(barD, 0)})",
                        primaryValue = "$barsCount",
                        primaryUnit = "سيخ Φ${format(barD, 0)}",
                        breakdown = listOf(
                            ResultRow("مساحة الحديد المطلوبة (As)", format(asReq / 100.0, 2), "سم²", true),
                            ResultRow("مساحة الحديد الموفّرة", format((barsCount * barArea) / 100.0, 2), "سم²"),
                            ResultRow("العزم بـ kN·m", format(muKnM, 1), "kN·m")
                        ),
                        stepByStep = listOf(
                            "As = (${format(muKnM, 1)} × 10⁶) ÷ (0.87 × ${format(fy, 0)} × 0.81 × ${format(dMm, 0)}) = ${format(asReq, 0)} مم²",
                            "مساحة السيخ الواحد = ${format(barArea, 1)} مم² ← العدد = $barsCount أسياخ"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "reb_lap_length",
            tradeId = TRADE_ID,
            title = "طول التماسك والتراكب (الرباط / الأشاير)",
            shortDescription = "احسب طول الوصلة (Ld / Ls) للأعمدة أو الكمرات في الشد أو الضغط",
            equationDisplay = "تقريب عملي: شد ≈ 50–60 Ø  |  ضغط ≈ 40 Ø (أو بحد أدنى 100 سم للأشاير)",
            variables = listOf(
                "Ø" to "قطر السيخ بالملليمتر (أو بالسنتيمتر في الناتج)",
                "شد / ضغط" to "الشد في الكمرات والبلاطات يحتاج وصلة أطول من الضغط في الأعمدة"
            ),
            explanation = "أكتر سؤال بيتكرر وقت استلام حدادة الأعمدة والأسقف! المعادلة بتطلع لك طول الأشارة أو التراكب بالظبط.",
            practicalTip = "تختلف القيمة الدقيقة في الكود حسب رتبة الخرسانة وموقع الوصلة (نهاية علوية أو سفلية) ونسبة الأسياخ الموصولة.",
            outputUnit = "سم",
            keywords = listOf("تراكب", "رباط", "تماسك", "أشاير", "وصلة", "lap length"),
            inputs = listOf(
                InputField(id = "bar_d_mm", label = "قطر السيخ (Ø)", unit = "مم", defaultValue = "16"),
                InputField(
                    id = "zone", label = "نوع الإجهاد", defaultValue = "tension",
                    options = listOf(
                        SelectOption("tension", "شد (كمرات/بلاطات/أسياخ سفلية)"),
                        SelectOption("compression", "ضغط (أعمدة)"),
                        SelectOption("tension_top", "شد علوي (×1.3)")
                    )
                ),
                InputField(
                    id = "fcu", label = "رتبة الخرسانة (fcu)", defaultValue = "30",
                    options = listOf(
                        SelectOption("25", "C25 (25 MPa)"),
                        SelectOption("30", "C30 (30 MPa)"),
                        SelectOption("35", "C35 (35 MPa)")
                    )
                )
            ),
            calculate = { nums, choices ->
                val dMm = nums.req("bar_d_mm")
                val fcu = choices.choice("fcu", "30").toDouble()
                val fcuFactor = when {
                    fcu >= 35.0 -> 0.92
                    fcu <= 25.0 -> 1.08
                    else -> 1.0
                }
                val baseMult = when (choices.choice("zone", "tension")) {
                    "compression" -> 40.0
                    "tension_top" -> 65.0
                    else -> 55.0
                }
                val mult = baseMult * fcuFactor
                val lenMm = maxOf(if (baseMult == 40.0) 600.0 else 300.0, dMm * mult)
                val lenCm = lenMm / 10.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "طول التراكب / الرباط المقترح",
                        primaryValue = format(lenCm, 0),
                        primaryUnit = "سم",
                        breakdown = listOf(
                            ResultRow("بالمتر", format(lenCm / 100.0, 2), "متر", true),
                            ResultRow("المضاعف التقريبي", "${format(mult, 0)} × Ø", "")
                        ),
                        stepByStep = listOf(
                            "المضاعف التقريبي مع C${format(fcu, 0)} = ${format(mult, 1)} × قطر السيخ",
                            "الطول = ${format(dMm, 0)} × ${format(mult, 1)} = ${format(lenMm, 0)} مم ≈ ${format(lenCm, 0)} سم"
                        ),
                        note = "في أشاير الأعمدة يُفضّل عملياً ألا يقل الطول عن 100 سم (أو 40Ø أيهما أكبر)."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "reb_stirrups_bbs",
            tradeId = TRADE_ID,
            title = "طول وعدد الكانات (BBS) للكمرة أو العمود",
            shortDescription = "احسب طول تفريد الكانة الواحدة وعدد الكانات وإجمالي وزنها",
            equationDisplay = "طول الكانة = 2 × ((b − 2c) + (h − 2c)) + طول الأقفال (20 سم)",
            variables = listOf(
                "c" to "الغطاء الخرساني (عادة 2.5 سم للكمرات والأعمدة، و5 سم للأساسات)",
                "الأقفال" to "2 × 10Ø تقريباً (أو 15–20 سم للكانات القياسية)"
            ),
            explanation = "معادلة حصر وتفريد الحديد (Bar Bending Schedule) الأساسية عشان تطلع عدد الأسياخ المطلوبة للكانات بدون هدر.",
            practicalTip = "في التكثيف عند أول وآخر الكمرة أو العمود، بتزيد عدد الكانات في أول وآخر متر (حسب اللوحة).",
            outputUnit = "كانة",
            keywords = listOf("كانات", "تفريد", "bbs", "وزن كانات", "كمرة", "عمود", "stirrups"),
            inputs = listOf(
                InputField(id = "b_cm", label = "عرض القطاع (b)", unit = "سم", defaultValue = "25"),
                InputField(id = "h_cm", label = "عمق / طول القطاع (h)", unit = "سم", defaultValue = "60"),
                InputField(id = "cover_cm", label = "الغطاء الخرساني (c)", unit = "سم", defaultValue = "2.5"),
                InputField(id = "member_len", label = "طول الكمرة أو ارتفاع العمود", unit = "متر", defaultValue = "4.0"),
                InputField(id = "per_meter", label = "عدد الكانات في المتر", unit = "كانة/م", defaultValue = "6"),
                InputField(id = "stirrup_d", label = "قطر سيخ الكانة", unit = "مم", defaultValue = "8")
            ),
            calculate = { nums, _ ->
                val b = nums.req("b_cm")
                val h = nums.req("h_cm")
                val c = nums.req("cover_cm")
                val lenM = nums.req("member_len")
                val perM = nums.req("per_meter")
                val dMm = nums.req("stirrup_d")
                val innerB = maxOf(0.0, b - 2.0 * c)
                val innerH = maxOf(0.0, h - 2.0 * c)
                val hooksCm = maxOf(16.0, 2.0 * 10.0 * (dMm / 10.0))
                val singleLenCm = 2.0 * (innerB + innerH) + hooksCm
                val count = ceil(lenM * perM).toInt() + 1
                val totalLenM = (singleLenCm / 100.0) * count
                val totalWeightKg = totalLenM * ((dMm * dMm) / 162.0)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الكانات المطلوب",
                        primaryValue = "$count",
                        primaryUnit = "كانة",
                        breakdown = listOf(
                            ResultRow("طول تفريد الكانة الواحدة", format(singleLenCm, 0), "سم", true),
                            ResultRow("إجمالي أطوال الكانات", format(totalLenM, 1), "متر"),
                            ResultRow("إجمالي وزن الكانات", format(totalWeightKg, 1), "كجم", true),
                            ResultRow("السيخ 12 م يطلّع", format(1200.0 / singleLenCm, 1), "كانة")
                        ),
                        stepByStep = listOf(
                            "أبعاد الكانة الصافية = ${format(innerB, 1)} × ${format(innerH, 1)} سم",
                            "طول الكانة + الأقفال = 2×(${format(innerB, 1)} + ${format(innerH, 1)}) + ${format(hooksCm, 0)} = ${format(singleLenCm, 0)} سم",
                            "العدد = ⌈${format(lenM)} × ${format(perM)}⌉ + 1 = $count كانة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "reb_steel_ratio",
            tradeId = TRADE_ID,
            title = "فحص نسبة التسليح (ρ و ρ_min)",
            shortDescription = "تحقق أن مساحة الحديد الموضوعة في القطاع أعلى من الحد الأدنى المطلوب",
            equationDisplay = "ρ = (As ÷ (b × d)) × 100   |   ρ_min للكمرات ≈ 0.25% (fy=400)",
            variables = listOf(
                "As" to "عدد الأسياخ × مساحة مقطع السيخ الواحد"
            ),
            explanation = "التأكد من نسبة التسليح يحمي الكمرة أو العمود من الانهيار المفاجئ (الهش) لو الحديد أقل من الأدنى أو أكثر من الأقصى.",
            practicalTip = "الحد الأدنى الشائع في الأعمدة غالباً 0.8% والحد الأقصى 4% (للأعمدة الداخلية).",
            outputUnit = "%",
            keywords = listOf("نسبة تسليح", "rho", "حديد", "مراجعة لوحات"),
            inputs = listOf(
                InputField(id = "count", label = "عدد الأسياخ", unit = "سيخ", defaultValue = "4", isInteger = true),
                InputField(id = "bar_d", label = "قطر السيخ", unit = "مم", defaultValue = "16"),
                InputField(id = "b_cm", label = "عرض القطاع (b)", unit = "سم", defaultValue = "25"),
                InputField(id = "d_cm", label = "العمق الفعّال (d)", unit = "سم", defaultValue = "55")
            ),
            calculate = { nums, _ ->
                val count = nums.req("count")
                val d = nums.req("bar_d")
                val b = nums.req("b_cm")
                val dc = nums.req("d_cm")
                val asCm2 = count * (PI * ((d / 10.0) / 2.0).pow(2))
                val rhoPct = (asCm2 / (b * dc)) * 100.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "نسبة التسليح (ρ)",
                        primaryValue = format(rhoPct, 2),
                        primaryUnit = "%",
                        breakdown = listOf(
                            ResultRow("مساحة الحديد (As)", format(asCm2, 2), "سم²", true),
                            ResultRow("مساحة القطاع الفعّالة (b×d)", format(b * dc, 0), "سم²")
                        ),
                        stepByStep = listOf(
                            "As = ${format(count, 0)} × π × (${format(d / 20.0, 2)})² = ${format(asCm2, 2)} سم²",
                            "ρ = (${format(asCm2, 2)} ÷ ${format(b * dc, 0)}) × 100 = ${format(rhoPct, 2)}%"
                        ),
                        warning = if (rhoPct < 0.25) "تنبيه: نسبة التسليح أقل من الحد الأدنى التقريبي للكمرات (0.25%)."
                        else if (rhoPct > 2.5) "تنبيه: نسبة التسليح مرتفعة، تحقق من قطاع الكمرة والانهيار الضغطي."
                        else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "reb_bar_swap",
            tradeId = TRADE_ID,
            title = "استبدال قطر حديد بقطر آخر مكافئ",
            shortDescription = "احسب كام سيخ من قطر متاح يساوي نفس مساحة عدد أسياخ من قطر آخر",
            equationDisplay = "العدد الجديد = ⌈العدد القديم × (القطر القديم² ÷ القطر الجديد²)⌉",
            variables = listOf(
                "التطبيق" to "مثال: لو اللوحة فيها 4Φ16 ومفيش غير Ø12 في الموقع، محتاج كام سيخ؟"
            ),
            explanation = "مشكلة يومية في الموقع لما قطر معين يكون ناقص في المخزن وعايز المهندس يستبدله بنفس الكفاءة الإنشائية.",
            practicalTip = "تأكد إن العدد الجديد يترص براحة جوه عرض الكمرة مع ترك خلوص مناسب للزلط (السن).",
            outputUnit = "سيخ",
            keywords = listOf("استبدال قطر", "تحويل أسياخ", "حديد مكافئ", "قطر"),
            inputs = listOf(
                InputField(id = "old_count", label = "عدد الأسياخ الأصلي", unit = "سيخ", defaultValue = "4", isInteger = true),
                InputField(id = "old_d", label = "القطر الأصلي", unit = "مم", defaultValue = "16"),
                InputField(id = "new_d", label = "القطر البديل المتاح", unit = "مم", defaultValue = "12")
            ),
            calculate = { nums, _ ->
                val oldC = nums.req("old_count")
                val oldD = nums.req("old_d")
                val newD = nums.req("new_d")
                val exact = oldC * ((oldD * oldD) / (newD * newD))
                val newCount = ceil(exact).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "العدد المكافئ من قطر Ø${format(newD, 0)}",
                        primaryValue = "$newCount",
                        primaryUnit = "سيخ Φ${format(newD, 0)}",
                        breakdown = listOf(
                            ResultRow("العدد الحسابي الدقيق", format(exact, 2), "سيخ", true)
                        ),
                        stepByStep = listOf(
                            "العدد الجديد = ${format(oldC, 0)} × (${format(oldD, 0)}² ÷ ${format(newD, 0)}²) = ${format(exact, 2)} ← نقرّب للأعلى: $newCount أسياخ"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "reb_spacing",
            tradeId = TRADE_ID,
            title = "المسافة بين أسياخ البلاطة وعددها بالمتر",
            shortDescription = "احسب المسافة بالضبط بين الأسياخ (أو عدد الأسياخ في المتر الطولي)",
            equationDisplay = "المسافة (سم) = 100 ÷ عدد الأسياخ في المتر",
            variables = listOf(
                "الاستخدام" to "مثلاً 6Φ10/م تعني مسافة ≈ 16.7 سم، و7Φ12/م تعني مسافة ≈ 14.3 سم"
            ),
            explanation = "سريعة جداً لمهندس التنفيذ والحداد وهو بيعلّم بالطبشورة على شدة السقف قبل رص الحديد.",
            practicalTip = "عادة المسافة في البلاطات تتراوح بين 10 سم (10/م) و20 سم (5/م) ولا يجب أن تزيد عن 20 سم.",
            outputUnit = "سم",
            keywords = listOf("مسافة", "أسياخ في المتر", "بلاطة", "تقسيط", "حدادة"),
            inputs = listOf(
                InputField(id = "bars_per_m", label = "عدد الأسياخ في المتر", unit = "سيخ/م", defaultValue = "6"),
                InputField(id = "strip_len_m", label = "طول الشريحة / السقف (اختياري)", unit = "متر", defaultValue = "5", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val bpm = nums.req("bars_per_m")
                val stripLen = nums.req("strip_len_m", 0.0)
                val spacingCm = 100.0 / bpm
                val totalBars = if (stripLen > 0.0) ceil(stripLen * bpm).toInt() + 1 else 0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "المسافة بين الأسياخ (من المركز للمركز)",
                        primaryValue = format(spacingCm, 1),
                        primaryUnit = "سم",
                        breakdown = buildList {
                            if (totalBars > 0) {
                                add(ResultRow("عدد الأسياخ الكلي في ${format(stripLen, 1)} م", "$totalBars", "سيخ", true))
                            }
                        },
                        stepByStep = listOf(
                            "المسافة = 100 ÷ ${format(bpm)} = ${format(spacingCm, 1)} سم"
                        ),
                        warning = if (spacingCm > 20.0) "تنبيه: المسافة أكبر من 20 سم (أقصى مسافة شائعة في معظم البلاطات)." else null
                    )
                )
            }
        )
    )
}
