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

object MasonryFormulas {
    const val TRADE_ID = "masonry"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "mason_bricks",
            tradeId = TRADE_ID,
            title = "عدد الطوب ومونة البناء لحائط",
            shortDescription = "احسب عدد الطوب الأحمر أو الأسمنتي وشكائر الأسمنت والرمل لنصف طوبة أو طوبة كاملة",
            equationDisplay = "الطوب/م² ≈ (1 ÷ ((طول الطوبة + 0.01) × (ارتفاع الطوبة + 0.01)))",
            variables = listOf(
                "0.01 م" to "سمك العرموس (المونة) بين الطوب = 1 سم تقريباً",
                "سمك الحائط" to "نصف طوبة (12 سم) أو طوبة كاملة (25 سم)"
            ),
            explanation = "سواء بتبني طوب أحمر طفلي أو طوب أسمنتي، المعادلة بتحسبلك عدد الطوب بدقة مع الهالك وكمان مونة البناء (أسمنت ورمل) التقريبية.",
            practicalTip = "زود 5% هالك للطوب العادي و8% لو فيه تقطيع كتير أو فتحات شبابيك وأبواب.",
            outputUnit = "طوبة",
            keywords = listOf("طوب", "بناء", "أحمر", "أسمنتي", "نص طوبة", "مونة", "أسمنت"),
            inputs = listOf(
                InputField(id = "wall_len", label = "طول الحائط", unit = "متر", defaultValue = "4"),
                InputField(id = "wall_h", label = "ارتفاع الحائط", unit = "متر", defaultValue = "3"),
                InputField(id = "openings", label = "مساحة الفتحات (أبواب/شبابيك)", unit = "م²", defaultValue = "0", isOptional = true, allowZero = true),
                InputField(
                    id = "wall_type", label = "سمك الحائط", defaultValue = "half",
                    options = listOf(SelectOption("half", "نصف طوبة (12 سم)"), SelectOption("full", "طوبة كاملة (25 سم)"))
                ),
                InputField(id = "brick_l", label = "طول الطوبة", unit = "سم", defaultValue = "25", hint = "مصري: 25×12×6 أو 20×10×6"),
                InputField(id = "brick_h", label = "ارتفاع الطوبة", unit = "سم", defaultValue = "6"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "5", allowZero = true)
            ),
            calculate = { nums, choices ->
                val wl = nums.req("wall_len")
                val wh = nums.req("wall_h")
                val open = nums.req("openings", 0.0)
                val fullWall = choices.choice("wall_type", "half") == "full"
                val blM = nums.req("brick_l") / 100.0
                val bhM = nums.req("brick_h") / 100.0
                val waste = nums.req("waste", 0.0)
                val netArea = maxOf(0.0, wl * wh - open)
                val bricksPerM2 = (1.0 / ((blM + 0.01) * (bhM + 0.01))) * (if (fullWall) 2.0 else 1.0)
                val totalBricks = ceil(netArea * bricksPerM2 * (1.0 + waste / 100.0)).toInt()
                val sandM3 = netArea * (if (fullWall) 0.045 else 0.022)
                val cementBags = ceil(sandM3 * 6.0).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الطوب المطلوب",
                        primaryValue = "$totalBricks",
                        primaryUnit = "طوبة",
                        breakdown = listOf(
                            ResultRow("مساحة الحائط الصافية", format(netArea, 2), "م²"),
                            ResultRow("الطوب لكل م²", format(bricksPerM2, 0), "طوبة/م²"),
                            ResultRow("أسمنت المونة التقريبي", "$cementBags", "شكارة", true),
                            ResultRow("رمل المونة التقريبي", format(sandM3, 2), "م³")
                        ),
                        stepByStep = listOf(
                            "المساحة الصافية = (${format(wl)} × ${format(wh)}) − ${format(open)} = ${format(netArea, 2)} م²",
                            "عدد الطوب/م² = ${format(bricksPerM2, 1)} طوبة",
                            "الإجمالي مع ${format(waste, 0)}% هالك = $totalBricks طوبة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mason_concrete_mix",
            tradeId = TRADE_ID,
            title = "مكونات الخرسانة (أسمنت، رمل، زلط، ماء)",
            shortDescription = "احسب كميات الخامات لأي حجم صبة خرسانية عادية أو مسلحة",
            equationDisplay = "مسلحة قياسية (م³): 7 شكائر أسمنت + 0.4 م³ رمل + 0.8 م³ زلط + 175 لتر ماء",
            variables = listOf(
                "350 كجم/م³" to "خرسانة مسلحة قياسية (7 شكائر أسمنت 50 كجم لكل م³)",
                "250 كجم/م³" to "خرسانة عادية (فرشة نظافة / أرضية) = 5 شكائر لكل م³"
            ),
            explanation = "المعادلة الأساسية لكل مقاول ومشرف صبة؛ بتحوّل مكعب الصبة المطلوب لكميات جاهزة للطلب من المورد مباشرة.",
            practicalTip = "ما تزودش المية في الخلطة عشان تبقى سهلة الصب؛ المية الزيادة بتضعف الخرسانة وبتعمل شروخ.",
            outputUnit = "شكارة",
            keywords = listOf("خرسانة", "صبة", "أسمنت", "رمل", "زلط", "سن", "مسلحة", "عادية"),
            inputs = listOf(
                InputField(id = "volume_m3", label = "حجم الخرسانة المطلوب", unit = "م³", defaultValue = "10"),
                InputField(
                    id = "grade", label = "نوع الخلطة", defaultValue = "350",
                    options = listOf(
                        SelectOption("250", "عادية 250 كجم/م³"),
                        SelectOption("300", "متوسطة 300 كجم/م³"),
                        SelectOption("350", "مسلحة 350 كجم/م³"),
                        SelectOption("400", "عالية 400 كجم/م³")
                    )
                )
            ),
            calculate = { nums, choices ->
                val vol = nums.req("volume_m3")
                val kgPerM3 = choices.choice("grade", "350").toDouble()
                val bagsPerM3 = kgPerM3 / 50.0
                val totalBags = ceil(vol * bagsPerM3).toInt()
                val sand = vol * 0.4
                val gravel = vol * 0.8
                val water = totalBags * 25.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد شكائر الأسمنت (50 كجم)",
                        primaryValue = "$totalBags",
                        primaryUnit = "شكارة",
                        breakdown = listOf(
                            ResultRow("كمية الزلط / السن", format(gravel, 2), "م³", true),
                            ResultRow("كمية الرمل", format(sand, 2), "م³", true),
                            ResultRow("كمية المياه التقريبية", format(water, 0), "لتر"),
                            ResultRow("وزن الأسمنت بالطن", format(totalBags * 0.05, 2), "طن")
                        ),
                        stepByStep = listOf(
                            "الأسمنت = ${format(vol)} م³ × ${format(bagsPerM3, 1)} شكارة/م³ ≈ $totalBags شكارة",
                            "الرمل = ${format(vol)} × 0.4 = ${format(sand, 2)} م³ | الزلط = ${format(vol)} × 0.8 = ${format(gravel, 2)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mason_rebar_weight",
            tradeId = TRADE_ID,
            title = "وزن حديد التسليح (D² ÷ 162)",
            shortDescription = "احسب وزن المتر الطولي ووزن السيخ الواحد والكمية الكلية لأي قطر حديد",
            equationDisplay = "وزن المتر الطولي (كجم/م) = (القطر بالمللي²) ÷ 162",
            variables = listOf(
                "D" to "قطر سيخ الحديد بالملليمتر (6، 8، 10، 12، 16، 18، 22...)",
                "162" to "ثابت هندسي ناتج من كثافة الحديد (7850 كجم/م³)"
            ),
            explanation = "أشهر معادلة في الموقع كله! تقدر تعرف وزن أي ربطة أو عدد أسياخ في ثانية وتراجع بيها وزن التوريد على الميزان.",
            practicalTip = "طول السيخ القياسي 12 متر؛ يعني سيخ 12 مم وزنه ≈ 10.67 كجم، وسيخ 16 مم وزنه ≈ 18.96 كجم.",
            outputUnit = "كجم",
            keywords = listOf("حديد", "تسليح", "وزن", "سيخ", "قطر", "162", "طن"),
            inputs = listOf(
                InputField(id = "diameter_mm", label = "قطر السيخ (مم)", unit = "مم", defaultValue = "12", hint = "8، 10، 12، 16، 18..."),
                InputField(id = "bar_len", label = "طول السيخ الواحد", unit = "متر", defaultValue = "12", hint = "القياسي 12 متر"),
                InputField(id = "count", label = "عدد الأسياخ", unit = "سيخ", defaultValue = "20", isInteger = true)
            ),
            calculate = { nums, _ ->
                val d = nums.req("diameter_mm")
                val len = nums.req("bar_len")
                val count = nums.req("count")
                val perM = (d * d) / 162.0
                val perBar = perM * len
                val totalKg = perBar * count
                val barsPerTon = 1000.0 / perBar
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الوزن الكلي للحديد",
                        primaryValue = format(totalKg, 1),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("بالطن", format(totalKg / 1000.0, 3), "طن", true),
                            ResultRow("وزن المتر الطولي", format(perM, 3), "كجم/م"),
                            ResultRow("وزن السيخ الواحد", format(perBar, 2), "كجم"),
                            ResultRow("عدد الأسياخ في الطن الواحد", format(barsPerTon, 1), "سيخ/طن")
                        ),
                        stepByStep = listOf(
                            "وزن المتر = (${format(d, 0)}²) ÷ 162 = ${format(perM, 3)} كجم/م",
                            "وزن السيخ (${format(len)} م) = ${format(perM, 3)} × ${format(len)} = ${format(perBar, 2)} كجم",
                            "الوزن الكلي = ${format(perBar, 2)} × ${format(count, 0)} = ${format(totalKg, 1)} كجم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mason_element_volume",
            tradeId = TRADE_ID,
            title = "تكعيب القواعد والأعمدة والكمرات",
            shortDescription = "احسب حجم الخرسانة لعدد من القواعد أو الأعمدة أو الكمرات دفعة واحدة",
            equationDisplay = "الحجم الكلي (م³) = الطول × العرض × الارتفاع × العدد",
            variables = listOf(
                "الوحدة" to "تأكد إن كل الأبعاد بالمتر (مثلاً عمود 30×60 سم = 0.3 × 0.6 م)"
            ),
            explanation = "لما تحصر صبة أعمدة أو قواعد متماثلة، بتدخل أبعاد العنصر الواحد والعدد وبتطلع لك الكمية الكلية عشان تدخلها في حساب مكونات الخرسانة.",
            practicalTip = "دايماً أضف 3% إلى 5% زيادة في طلب سيارة الخرسانة الجاهزة لتعويض الفقد في البامب.",
            outputUnit = "م³",
            keywords = listOf("قاعدة", "عمود", "كمرة", "سقف", "تكعيب", "خرسانة", "مكعب"),
            inputs = listOf(
                InputField(id = "length", label = "الطول", unit = "متر", defaultValue = "0.6"),
                InputField(id = "width", label = "العرض", unit = "متر", defaultValue = "0.3"),
                InputField(id = "height", label = "الارتفاع / السمك", unit = "متر", defaultValue = "3.0"),
                InputField(id = "count", label = "العدد", unit = "عنصر", defaultValue = "8", isInteger = true)
            ),
            calculate = { nums, _ ->
                val l = nums.req("length")
                val w = nums.req("width")
                val h = nums.req("height")
                val c = nums.req("count")
                val single = l * w * h
                val total = single * c
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي حجم الخرسانة",
                        primaryValue = format(total, 2),
                        primaryUnit = "م³",
                        breakdown = listOf(
                            ResultRow("حجم العنصر الواحد", format(single, 3), "م³"),
                            ResultRow("مع احتياطي 5% للبامب", format(total * 1.05, 2), "م³", true)
                        ),
                        stepByStep = listOf(
                            "حجم الواحد = ${format(l)} × ${format(w)} × ${format(h)} = ${format(single, 3)} م³",
                            "الإجمالي = ${format(single, 3)} × ${format(c, 0)} = ${format(total, 2)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mason_slab_concrete",
            tradeId = TRADE_ID,
            title = "مكعب صبة السقف والكمرات التقريبي",
            shortDescription = "احسب تكعيب سقف خرسانة مسلحة مع تقدير تقريبي لكمية الحديد",
            equationDisplay = "حجم السقف = المساحة × سمك البلاطة  +  (نسبة تقديرية للكمرات ≈ 30–35%)",
            variables = listOf(
                "سمك البلاطة" to "السقف العادي (سوليد سلاب) 12–15 سم، والفلات سلاب 18–22 سم",
                "الحديد التقريبي" to "السوليد ≈ 80–90 كجم/م³، والفلات ≈ 110–130 كجم/م³"
            ),
            explanation = "طريقة سريعة ومفيدة لتقدير مبدئي لكمية الخرسانة والحديد قبل التعاقد أو مراجعة جدول الكميات.",
            practicalTip = "الكمية الدقيقة للحديد لازم تتراجع دايماً على اللوحة الإنشائية.",
            outputUnit = "م³",
            keywords = listOf("سقف", "بلاطة", "كمرات", "فلات سلاب", "حديد سقف", "صبة"),
            inputs = listOf(
                InputField(id = "area", label = "مسطح السقف", unit = "م²", defaultValue = "120"),
                InputField(id = "thickness_cm", label = "سمك البلاطة", unit = "سم", defaultValue = "14"),
                InputField(
                    id = "slab_type", label = "نوع السقف", defaultValue = "solid",
                    options = listOf(
                        SelectOption("solid", "سوليد سلاب (بكمرات)"),
                        SelectOption("flat", "فلات سلاب (بدون كمرات)")
                    )
                )
            ),
            calculate = { nums, choices ->
                val area = nums.req("area")
                val tM = nums.req("thickness_cm") / 100.0
                val isFlat = choices.choice("slab_type", "solid") == "flat"
                val baseVol = area * tM
                val totalVol = if (isFlat) baseVol else baseVol * 1.3
                val steelKg = totalVol * (if (isFlat) 115.0 else 85.0)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "حجم خرسانة السقف التقديري",
                        primaryValue = format(totalVol, 2),
                        primaryUnit = "م³",
                        breakdown = listOf(
                            ResultRow("حجم البلاطة الصافي", format(baseVol, 2), "م³"),
                            ResultRow("الحديد التقديري", format(steelKg / 1000.0, 2), "طن", true),
                            ResultRow("الحديد بالكيلو", format(steelKg, 0), "كجم")
                        ),
                        stepByStep = listOf(
                            "حجم البلاطة = ${format(area)} × ${format(tM, 2)} = ${format(baseVol, 2)} م³",
                            if (isFlat) "فلات سلاب بدون كمرات = ${format(totalVol, 2)} م³" else "مع إضافة ~30% للكمرات = ${format(totalVol, 2)} م³"
                        ),
                        note = "أرقام الحديد تقديرية للتسعير المبدئي فقط وليست بديلاً عن التصميم الإنشائي."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mason_wire_mesh",
            tradeId = TRADE_ID,
            title = "عدد ألواح شبك الحديد الملحوم",
            shortDescription = "احسب عدد حصائر شبك التسليح لأرضية أو سقف مع التراكب",
            equationDisplay = "عدد الحصائر = ⌈(المساحة × 1.15 للتراكب) ÷ مساحة الحصيرة⌉",
            variables = listOf(
                "التراكب (Overlapping)" to "عادة بين 12% إلى 18% عند ربط الحصائر ببعضها"
            ),
            explanation = "لأرضيات المخازن والجراجات والأسطح، بتحسب كام حصيرة شبك حديد تحتاج عشان ما تنقصش وقت الصب.",
            practicalTip = "اربط التراكب بسلك رباط متين وارفع الشبك على بسكوت خرساني (3–5 سم).",
            outputUnit = "حصيرة",
            keywords = listOf("شبك حديد", "حصيرة", "أرضية", "تراكب"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة الأرضية", unit = "م²", defaultValue = "100"),
                InputField(id = "sheet_l", label = "طول الحصيرة", unit = "متر", defaultValue = "6"),
                InputField(id = "sheet_w", label = "عرض الحصيرة", unit = "متر", defaultValue = "2.4"),
                InputField(id = "overlap_pct", label = "نسبة التراكب", unit = "%", defaultValue = "15", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val sl = nums.req("sheet_l")
                val sw = nums.req("sheet_w")
                val ov = nums.req("overlap_pct", 0.0)
                val sheetA = sl * sw
                val count = ceil((area * (1.0 + ov / 100.0)) / sheetA).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد حصائر الشبك المطلوب",
                        primaryValue = "$count",
                        primaryUnit = "حصيرة",
                        breakdown = listOf(
                            ResultRow("مساحة الحصيرة الواحدة", format(sheetA, 2), "م²"),
                            ResultRow("المساحة مع التراكب", format(area * (1.0 + ov / 100.0), 2), "م²", true)
                        ),
                        stepByStep = listOf(
                            "مساحة الحصيرة = ${format(sl)} × ${format(sw)} = ${format(sheetA, 2)} م²",
                            "عدد الحصائر = ⌈(${format(area)} × (1 + ${format(ov)}%)) ÷ ${format(sheetA, 2)}⌉ = $count"
                        )
                    )
                )
            }
        )
    )
}
