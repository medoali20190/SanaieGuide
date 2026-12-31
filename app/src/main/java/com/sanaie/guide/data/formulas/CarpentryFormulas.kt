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
import kotlin.math.roundToInt
import kotlin.math.sqrt

object CarpentryFormulas {
    const val TRADE_ID = "carpentry"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "carp_wood_volume",
            tradeId = TRADE_ID,
            title = "تكعيب الخشب (متر مكعب وبورد فوت)",
            shortDescription = "احسب تكعيب الألواح أو المراين والسعر الإجمالي للخشب",
            equationDisplay = "التكعيب (م³) = الطول(م) × (العرض(سم)/100) × (السماكة(مم)/1000) × العدد",
            variables = listOf(
                "الطول" to "طول اللوح بالمتر",
                "العرض" to "عرض اللوح بالسنتيمتر (مثال: 10 سم أو 15 سم)",
                "السماكة" to "تخانة اللوح بالملليمتر (مثال: 25 مم = بوصة، 50 مم = 2 بوصة)"
            ),
            explanation = "الخشب الموسكي والزان والسويد بيتباع بالمتر المكعب. المعادلة بتحوّل العرض والسماكة للمتر وتضربهم في الطول والعدد عشان تديك التكعيب المضبوط والسعر فوراً.",
            practicalTip = "السعر في المغلق غالباً بالصافي، لكن لو فيه قشرة أو عقد كتير زود 10% هالك في الكمية.",
            outputUnit = "م³",
            keywords = listOf("تكعيب", "خشب", "موسكي", "زان", "لوح", "مكعب", "سعر الخشب"),
            inputs = listOf(
                InputField(id = "length_m", label = "طول اللوح", unit = "متر", defaultValue = "4", hint = "مثال: 4"),
                InputField(id = "width_cm", label = "عرض اللوح", unit = "سم", defaultValue = "10", hint = "مثال: 10"),
                InputField(id = "thick_mm", label = "سماكة (تخانة) اللوح", unit = "مم", defaultValue = "50", hint = "مثال: 25 أو 50"),
                InputField(id = "count", label = "عدد الألواح", unit = "لوح", defaultValue = "10", isInteger = true),
                InputField(id = "price_m3", label = "سعر المتر المكعب (اختياري)", unit = "جنيه", defaultValue = "0", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val l = nums.req("length_m")
                val wCm = nums.req("width_cm")
                val tMm = nums.req("thick_mm")
                val count = nums.req("count")
                val price = nums.req("price_m3", 0.0)
                val singleM3 = l * (wCm / 100.0) * (tMm / 1000.0)
                val totalM3 = singleM3 * count
                val boardFeet = totalM3 * 423.776

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي تكعيب الخشب",
                        primaryValue = format(totalM3, 4),
                        primaryUnit = "م³",
                        breakdown = buildList {
                            add(ResultRow("تكعيب اللوح الواحد", format(singleM3, 4), "م³"))
                            add(ResultRow("عدد الألواح في 1 م³", format(1.0 / singleM3, 1), "لوح"))
                            add(ResultRow("بالبورد فوت (Board Feet)", format(boardFeet, 1), "BF"))
                            if (price > 0.0) {
                                add(ResultRow("التكلفة الإجمالية", format(totalM3 * price, 2), "جنيه", true))
                            }
                        },
                        stepByStep = listOf(
                            "تكعيب اللوح = ${format(l)} × ${format(wCm / 100.0, 3)} × ${format(tMm / 1000.0, 3)} = ${format(singleM3, 4)} م³",
                            "الإجمالي = ${format(singleM3, 4)} × ${format(count, 0)} = ${format(totalM3, 4)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "carp_stairs",
            tradeId = TRADE_ID,
            title = "تقسيم درجات السلم (النائمة والقائمة)",
            shortDescription = "احسب عدد الدرجات وارتفاع القائمة وعرض النائمة وطول الدرابزين",
            equationDisplay = "عدد القوائم = الارتفاع ÷ 17 سم  |  قاعدة بلونديل: (2 × قائمة) + نائمة ≈ 60–64 سم",
            variables = listOf(
                "القائمة (Riser)" to "ارتفاع الدرجة الواحدة (المريح بين 15 و18 سم)",
                "النائمة (Tread)" to "عرض موطئ القدم (المريح بين 27 و30 سم)"
            ),
            explanation = "أهم حاجة في السلم إن كل الدرجات تبقى قد بعض بالمللي عشان مفيش حد يتكعبل. المعادلة بتقسم الارتفاع الكلي بالتساوي وتتحقق من قاعدة الراحة العالمية.",
            practicalTip = "دايماً قيس الارتفاع الكلي من وش التشطيب تحت لحد وش التشطيب فوق (بعد السيراميك أو الرخام).",
            outputUnit = "درجة",
            keywords = listOf("سلم", "درجة", "قائمة", "نائمة", "درجات", "خشب"),
            inputs = listOf(
                InputField(id = "total_height_cm", label = "الارتفاع الكلي للدور", unit = "سم", defaultValue = "300", hint = "مثال: 300 سم (3 متر)"),
                InputField(id = "target_riser", label = "ارتفاع القائمة المفضل", unit = "سم", defaultValue = "17", hint = "عادة من 15 إلى 18"),
                InputField(id = "tread_cm", label = "عرض النائمة المطلوب", unit = "سم", defaultValue = "28", hint = "عادة من 27 إلى 30")
            ),
            calculate = { nums, _ ->
                val totalH = nums.req("total_height_cm")
                val targetR = nums.req("target_riser")
                val tread = nums.req("tread_cm")
                val risers = maxOf(1, (totalH / targetR).roundToInt())
                val actualRiser = totalH / risers
                val treads = maxOf(1, risers - 1)
                val totalRun = treads * tread
                val comfort = 2.0 * actualRiser + tread
                val stringer = sqrt(totalH * totalH + totalRun * totalRun)

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد القوائم (الدرجات الرأسية)",
                        primaryValue = "$risers",
                        primaryUnit = "درجة",
                        breakdown = listOf(
                            ResultRow("ارتفاع القائمة الفعلي", format(actualRiser, 2), "سم", true),
                            ResultRow("عدد النوائم", "$treads", "نائمة"),
                            ResultRow("المسافة الأفقية الكلية", format(totalRun / 100.0, 2), "متر"),
                            ResultRow("طول الفخذ/الوتر المائل للسلم", format(stringer / 100.0, 2), "متر"),
                            ResultRow("معامل الراحة (2ق + ن)", format(comfort, 1), "سم")
                        ),
                        stepByStep = listOf(
                            "عدد القوائم = ${format(totalH)} ÷ ${format(targetR)} ≈ $risers قائمة",
                            "ارتفاع القائمة الفعلي = ${format(totalH)} ÷ $risers = ${format(actualRiser, 2)} سم",
                            "فحص الراحة: (2 × ${format(actualRiser, 2)}) + ${format(tread)} = ${format(comfort, 1)} سم"
                        ),
                        note = if (comfort in 60.0..65.0) "مقاسات السلم مريحة ومثالية جداً!" else "ملاحظة: المعامل المثالي بين 60 و65 سم؛ جرّب تعديل عرض النائمة أو ارتفاع القائمة."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "carp_sheets_count",
            tradeId = TRADE_ID,
            title = "عدد ألواح الكونتر أو MDF المطلوبة",
            shortDescription = "احسب كام لوح كونتر أو أبلكاش أو MDF تحتاج لتنفيذ الشغل شامل الهالك",
            equationDisplay = "عدد الألواح = ⌈(إجمالي مساحة القطع × (1 + الهالك)) ÷ مساحة اللوح⌉",
            variables = listOf(
                "مقاس اللوح القياسي" to "الكونتر/MDF غالباً 1.22 × 2.44 م (= 2.9768 م²)",
                "الهالك" to "نسبة الفاقد من التقطيع والمنشار (عادة 12% إلى 20%)"
            ),
            explanation = "قبل ما تطلب خامات المطبخ أو الدولاب، احسب مجموع مساحات الوش والضهر والرفوف والجناب، والمعادلة هتقولك تطلب كام لوح بالضبط.",
            practicalTip = "لو الألواح ليها تجزيعات خشب (اتجاه واحد)، زود نسبة الهالك لـ 20% عشان تطابق العروق.",
            outputUnit = "لوح",
            keywords = listOf("كونتر", "ألواح", "mdf", "أبلكاش", "مطبخ", "دولاب", "شيت"),
            inputs = listOf(
                InputField(id = "needed_area", label = "إجمالي مساحة القطع المطلوبة", unit = "م²", defaultValue = "14", hint = "مثال: 14"),
                InputField(id = "sheet_w", label = "عرض اللوح", unit = "متر", defaultValue = "1.22", hint = "القياسي 1.22"),
                InputField(id = "sheet_l", label = "طول اللوح", unit = "متر", defaultValue = "2.44", hint = "القياسي 2.44"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "15", allowZero = true)
            ),
            calculate = { nums, _ ->
                val need = nums.req("needed_area")
                val sw = nums.req("sheet_w")
                val sl = nums.req("sheet_l")
                val waste = nums.req("waste", 0.0)
                val sheetArea = sw * sl
                val withWaste = need * (1.0 + waste / 100.0)
                val sheets = ceil(withWaste / sheetArea).toInt()

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الألواح المطلوب شراؤها",
                        primaryValue = "$sheets",
                        primaryUnit = "لوح",
                        breakdown = listOf(
                            ResultRow("مساحة اللوح الواحد", format(sheetArea, 2), "م²"),
                            ResultRow("المساحة مع الهالك", format(withWaste, 2), "م²"),
                            ResultRow("إجمالي مساحة الألواح", format(sheets * sheetArea, 2), "م²", true)
                        ),
                        stepByStep = listOf(
                            "مساحة اللوح = ${format(sw)} × ${format(sl)} = ${format(sheetArea, 3)} م²",
                            "المساحة بالهالك = ${format(need)} × (1 + ${format(waste)}%) = ${format(withWaste, 2)} م²",
                            "عدد الألواح = ${format(withWaste, 2)} ÷ ${format(sheetArea, 3)} ← نقرّب للأعلى: $sheets لوح"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "carp_trim_perimeter",
            tradeId = TRADE_ID,
            title = "حساب أمتار الوزر والكرانيش والبرور",
            shortDescription = "احسب إجمالي الطول بالمتر وعدد الأعواد مع خصم فتحات الأبواب",
            equationDisplay = "الصافي = 2 × (الطول + العرض) − عرض الأبواب",
            variables = listOf(
                "2 × (الطول + العرض)" to "محيط الغرفة بالكامل",
                "عرض الأبواب" to "يتخصم فقط في الوزر الأرضي، ومابيتخصمش في الكرانيش"
            ),
            explanation = "سواء بتركب وزر أرضي (سوكلة) أو كرانيش أو حليات، المعادلة بتحسب الطول الصافي وتقترح عدد الأعواد المطلوبة بالهالك.",
            practicalTip = "القطع على زاوية 45 درجة في الأركان بيزود الهالك شوية، فحط 10% زيادة دايماً.",
            outputUnit = "متر طولي",
            keywords = listOf("وزر", "كرانيش", "برور", "حليات", "محيط", "حلق"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "5"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "4"),
                InputField(id = "doors_w", label = "مجموع عرض الأبواب (للخصم)", unit = "متر", defaultValue = "0.9", isOptional = true, allowZero = true),
                InputField(id = "piece_len", label = "طول العود الواحد", unit = "متر", defaultValue = "2.4", hint = "غالباً 2 أو 2.4 أو 3"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "10", allowZero = true)
            ),
            calculate = { nums, _ ->
                val l = nums.req("length")
                val w = nums.req("width")
                val doors = nums.req("doors_w", 0.0)
                val piece = nums.req("piece_len")
                val waste = nums.req("waste", 0.0)
                val net = maxOf(0.0, 2.0 * (l + w) - doors)
                val withWaste = net * (1.0 + waste / 100.0)
                val count = ceil(withWaste / piece).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الأعواد المطلوب",
                        primaryValue = "$count",
                        primaryUnit = "عود",
                        breakdown = listOf(
                            ResultRow("المحيط الكامل", format(2.0 * (l + w)), "متر"),
                            ResultRow("الطول الصافي بعد الخصم", format(net), "متر"),
                            ResultRow("الطول شامل الهالك", format(withWaste), "متر", true)
                        ),
                        stepByStep = listOf(
                            "الصافي = 2 × (${format(l)} + ${format(w)}) − ${format(doors)} = ${format(net)} م",
                            "شامل الهالك = ${format(net)} × (1 + ${format(waste)}%) = ${format(withWaste)} م",
                            "عدد الأعواد = ⌈${format(withWaste)} ÷ ${format(piece)}⌉ = $count عود"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "carp_square_diagonal",
            tradeId = TRADE_ID,
            title = "ضبط الزاوية القائمة (فيثاغورس / 3-4-5)",
            shortDescription = "اتأكد إن الحلق أو البرواز أو الغرفة مربعين 90° بالظبط باستخدام المتر",
            equationDisplay = "الوتر = √(الضلع الأول² + الضلع الثاني²)",
            variables = listOf(
                "الضلع الأول (A)" to "مقاس أحد الضلعين (مثال: 60 أو 300 سم)",
                "الضلع الثاني (B)" to "مقاس الضلع العمودي عليه (مثال: 80 أو 400 سم)"
            ),
            explanation = "أضمن طريقة لضبط الزاوية القائمة من غير زاوية كبيرة هي قياس الوتر بين الضلعين؛ لو المقاس الفعلي طلع بيساوي الناتج هنا يبقى الزاوية 90° بالمللي.",
            practicalTip = "قاعدة 60-80-100 سم للنجارة الصغيرة، و3-4-5 متر للغرف والأرضيات والأساسات.",
            outputUnit = "سم",
            keywords = listOf("زاوية قائمة", "وتر", "فيثاغورس", "تربيع", "3-4-5", "حلق"),
            inputs = listOf(
                InputField(id = "side_a", label = "الضلع الأول (A)", unit = "سم أو م", defaultValue = "60"),
                InputField(id = "side_b", label = "الضلع الثاني (B)", unit = "نفس الوحدة", defaultValue = "80"),
                InputField(id = "measured", label = "الوتر المقاس فعلياً (اختياري)", unit = "نفس الوحدة", defaultValue = "0", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val a = nums.req("side_a")
                val b = nums.req("side_b")
                val measured = nums.req("measured", 0.0)
                val diag = sqrt(a * a + b * b)
                val diff = if (measured > 0.0) measured - diag else 0.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "طول الوتر للزاوية القائمة (90°)",
                        primaryValue = format(diag, 2),
                        primaryUnit = "نفس وحدة الإدخال",
                        breakdown = buildList {
                            if (measured > 0.0) {
                                val status = when {
                                    kotlin.math.abs(diff) < 0.2 -> "مربّعة ومضبوطة 90°!"
                                    diff > 0 -> "مفتوحة (أكبر من 90°) بمقدار ${format(diff, 2)}"
                                    else -> "ضيقة (أقل من 90°) بمقدار ${format(-diff, 2)}"
                                }
                                add(ResultRow("الحالة", status, "", true))
                            }
                        },
                        stepByStep = listOf(
                            "الوتر = √(${format(a)}² + ${format(b)}²)",
                            "الوتر = √(${format(a * a)} + ${format(b * b)}) = ${format(diag, 2)}"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "carp_miter_angle",
            tradeId = TRADE_ID,
            title = "زوايا التقطيع للأشكال المضلعة",
            shortDescription = "احسب زاوية المنشار (Miter Angle) لضبط قفل الفريمات السداسية والثمانية وأي شكل",
            equationDisplay = "زاوية المنشار = 180 ÷ عدد الأضلاع",
            variables = listOf(
                "عدد الأضلاع" to "4 للمربع، 5 للخماسي، 6 للسداسي، 8 للمثمن"
            ),
            explanation = "لما تعمل برواز أو ترابيزة أو كرانيش لشكل مضلع، كل ضلع بيتقطع بزاوية معينة عشان يتقفل من غير فراغات. المعادلة بتديك الرقم اللي تظبط عليه المنشار الديسك مباشرة.",
            practicalTip = "اعمل تجربة على حتة خشب فاضلة الأول وتأكد إن القفل مظبوط قبل ما تقطع الخشب الأساسي.",
            outputUnit = "درجة",
            keywords = listOf("زاوية منشار", "تقطيع", "سداسي", "مثمن", "برواز", "ديسك"),
            inputs = listOf(
                InputField(
                    id = "sides", label = "عدد أضلاع الشكل", defaultValue = "4",
                    options = listOf(
                        SelectOption("3", "مثلث (3)"),
                        SelectOption("4", "مربع (4)"),
                        SelectOption("5", "خماسي (5)"),
                        SelectOption("6", "سداسي (6)"),
                        SelectOption("8", "مثمن (8)")
                    )
                )
            ),
            calculate = { _, choices ->
                val n = choices.choice("sides", "4").toInt()
                val miter = 180.0 / n
                val corner = 180.0 - (360.0 / n)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "زاوية ضبط المنشار (Miter)",
                        primaryValue = format(miter, 1),
                        primaryUnit = "درجة (°)",
                        breakdown = listOf(
                            ResultRow("الزاوية الداخلية الكاملة لكل ركن", format(corner, 1), "°", true),
                            ResultRow("الزاوية المكملة (على منقلة 90°)", format(90.0 - miter, 1), "°")
                        ),
                        stepByStep = listOf(
                            "زاوية القطع الواحدة = 180 ÷ $n = ${format(miter, 1)}°",
                            "مجموع قطعتين في الركن = 2 × ${format(miter, 1)} = ${format(2 * miter, 1)}°"
                        )
                    )
                )
            }
        )
    )
}
