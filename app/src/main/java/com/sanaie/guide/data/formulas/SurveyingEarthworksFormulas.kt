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
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object SurveyingEarthworksFormulas {
    const val TRADE_ID = "surveying"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "surv_cut_fill_swell",
            tradeId = TRADE_ID,
            title = "حجم الحفر والردم (الانتفاش والدمك)",
            shortDescription = "احسب الحجم الهندسي والحجم المنفوش بعد الحفر والحجم اللازم للردم المدموك",
            equationDisplay = "الحجم المنفوش = الحفر الهندسي × (1 + الانتفاش%)  |  الردم المطلوب = الردم الهندسي ÷ معامل الدمك",
            variables = listOf(
                "الانتفاش (Swell)" to "الرمل 10–15%، التربة الطينية 20–30%، الصخر المكسّر 35–50%",
                "معامل الدمك" to "غالباً 0.80 إلى 0.90 (حجم مدموك مقارنة بالتربة المورّدة)"
            ),
            explanation = "المهندس في الموقع لازم يفرق بين «متر المكعب الهندسي» على اللوحة و«متر المكعب المنفوش» على القلاب، عشان يحاسب مقاول الحفر وتوريد الرمل صح.",
            practicalTip = "تأكد في العقد هل المحاسبة على الحجم الهندسي من الميزانية الشبكية أم على عدد نقلات العربيات.",
            outputUnit = "م³",
            keywords = listOf("حفر", "ردم", "انتفاش", "دمك", "تربة", "مساحة", "مكعب هندسي"),
            inputs = listOf(
                InputField(id = "length", label = "طول منطقة الحفر/الردم", unit = "متر", defaultValue = "20"),
                InputField(id = "width", label = "عرض المنطقة", unit = "متر", defaultValue = "12"),
                InputField(id = "depth", label = "متوسط العمق / الارتفاع", unit = "متر", defaultValue = "2.5"),
                InputField(id = "swell_pct", label = "نسبة الانتفاش عند الحفر", unit = "%", defaultValue = "25", allowZero = true),
                InputField(id = "compact_factor", label = "معامل الدمك للردم", unit = "", defaultValue = "0.85", hint = "عادة من 0.80 إلى 0.92")
            ),
            calculate = { nums, _ ->
                val l = nums.req("length")
                val w = nums.req("width")
                val d = nums.req("depth")
                val swell = nums.req("swell_pct", 0.0)
                val comp = nums.req("compact_factor")
                if (comp <= 0.1 || comp > 1.0) return@FormulaDefinition CalculationOutput.Error("معامل الدمك يجب أن يكون بين 0.1 و 1.0")
                val bankVol = l * w * d
                val looseVol = bankVol * (1.0 + swell / 100.0)
                val borrowVol = bankVol / comp
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الحجم المنفوش بعد الحفر (Loose)",
                        primaryValue = format(looseVol, 1),
                        primaryUnit = "م³",
                        breakdown = listOf(
                            ResultRow("الحجم الهندسي الصافي (Bank)", format(bankVol, 1), "م³", true),
                            ResultRow("حجم التربة المورّدة للردم والدمك", format(borrowVol, 1), "م³")
                        ),
                        stepByStep = listOf(
                            "الحجم الهندسي = ${format(l)} × ${format(w)} × ${format(d)} = ${format(bankVol, 1)} م³",
                            "الحجم المنفوش = ${format(bankVol, 1)} × (1 + ${format(swell)}%) = ${format(looseVol, 1)} م³",
                            "المطلوب توريده للردم المدموك = ${format(bankVol, 1)} ÷ ${format(comp)} = ${format(borrowVol, 1)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "surv_truck_trips",
            tradeId = TRADE_ID,
            title = "عدد نقلات العربيات (القلاب / اللوري)",
            shortDescription = "احسب كام نقلة قلاب لنقل ناتج الحفر أو توريد الرمل والسن",
            equationDisplay = "عدد النقلات = ⌈(الحجم الهندسي × (1 + الانتفاش%)) ÷ سعة القلاب⌉",
            variables = listOf(
                "سعة القلاب" to "قلاب 6 م³، 10 م³، 12 م³، أو تريلا 20–24 م³"
            ),
            explanation = "بتساعد مهندس الموقع في حساب تكلفة النقل وجدولة عدد القلابات المطلوبة لإنهاء الحفر في المدة المحددة.",
            practicalTip = "القلاب نادراً ما يتملي 100% هندسياً؛ استخدم السعة الفعلية الآمنة (مثلاً 9 م³ للقلاب 10 م³).",
            outputUnit = "نقلة",
            keywords = listOf("قلاب", "نقلة", "لوري", "تريلا", "نقل أتربة", "حفر"),
            inputs = listOf(
                InputField(id = "bank_vol", label = "حجم الحفر الهندسي", unit = "م³", defaultValue = "450"),
                InputField(id = "swell_pct", label = "نسبة الانتفاش", unit = "%", defaultValue = "25", allowZero = true),
                InputField(id = "truck_cap", label = "سعة القلاب الفعلية", unit = "م³/نقلة", defaultValue = "12"),
                InputField(id = "trip_cost", label = "سعر النقلة (اختياري)", unit = "جنيه", defaultValue = "0", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val bank = nums.req("bank_vol")
                val swell = nums.req("swell_pct", 0.0)
                val cap = nums.req("truck_cap")
                val cost = nums.req("trip_cost", 0.0)
                val loose = bank * (1.0 + swell / 100.0)
                val trips = ceil(loose / cap).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد النقلات المطلوب",
                        primaryValue = "$trips",
                        primaryUnit = "نقلة",
                        breakdown = buildList {
                            add(ResultRow("الحجم المنفوش الكلي", format(loose, 1), "م³", true))
                            if (cost > 0.0) add(ResultRow("إجمالي تكلفة النقل", format(trips * cost, 0), "جنيه", true))
                        },
                        stepByStep = listOf(
                            "الحجم المنفوش = ${format(bank)} × (1 + ${format(swell)}%) = ${format(loose, 1)} م³",
                            "النقلات = ⌈${format(loose, 1)} ÷ ${format(cap)}⌉ = $trips نقلة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "surv_cut_fill_level",
            tradeId = TRADE_ID,
            title = "الميزانية الشبكية وفرق منسوب التسوية",
            shortDescription = "احسب كمية القطع (Cut) أو الردم (Fill) بين منسوب الأرض ومنسوب التأسيس",
            equationDisplay = "الحجم = المساحة × (منسوب الأرض الطبيعي − منسوب التأسيس المطلوب)",
            variables = listOf(
                "قراءة القامة / المنسوب" to "إذا كان متوسط الأرض الطبيعية أعلى من التأسيس = قطع (حفر)، والعكس = ردم"
            ),
            explanation = "بعد أخذ متوسط مناسيب نقط الميزانية الشبكية بالميزان (الليفل)، المعادلة بتحددلك فوراً الموقع محتاج حفر ولا ردم وكام متر مكعب.",
            practicalTip = "كل ما تقسم الأرض لمربعات أصغر (مثلاً 5×5 أو 10×10 م)، كل ما دقة الحساب تزيد.",
            outputUnit = "م³",
            keywords = listOf("ميزانية شبكية", "منسوب", "قطع", "ردم", "حفر", "ليفل", "تسوية"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة الأرض / الشبكة", unit = "م²", defaultValue = "600"),
                InputField(id = "ngl", label = "متوسط منسوب الأرض الطبيعية", unit = "متر", defaultValue = "10.85", allowNegative = true, allowZero = true),
                InputField(id = "fl", label = "منسوب التسوية / التأسيس المطلوب", unit = "متر", defaultValue = "9.50", allowNegative = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val ngl = nums.req("ngl", 0.0)
                val fl = nums.req("fl", 0.0)
                val diff = ngl - fl
                val vol = area * abs(diff)
                val label = when {
                    diff > 0.001 -> "حجم القطع / الحفر (Cut)"
                    diff < -0.001 -> "حجم الردم (Fill)"
                    else -> "الأرض على المنسوب تماماً"
                }
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = label,
                        primaryValue = format(vol, 1),
                        primaryUnit = "م³",
                        breakdown = listOf(
                            ResultRow("متوسط فرق المنسوب", format(abs(diff), 3), "متر", true),
                            ResultRow("بالمتر المنفوش (+25% تقريباً)", format(vol * 1.25, 1), "م³")
                        ),
                        stepByStep = listOf(
                            "فرق المنسوب = ${format(ngl, 3)} − ${format(fl, 3)} = ${format(diff, 3)} م",
                            "الحجم = ${format(area)} × ${format(abs(diff), 3)} = ${format(vol, 1)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "surv_slope_grade",
            tradeId = TRADE_ID,
            title = "حساب الميول (النسبة المئوية، 1:X، والزاوية)",
            shortDescription = "حوّل فرق الارتفاع والمسافة الأفقية إلى ميل مئوي ونسبة وزاوية بالدرجات",
            equationDisplay = "الميل % = (ΔH ÷ L) × 100   |   الزاوية = arctan(ΔH ÷ L)",
            variables = listOf(
                "ΔH" to "فرق الارتفاع الرأسي بالمتر",
                "L" to "المسافة الأفقية بالمتر"
            ),
            explanation = "أساسية في تصميم وتنفيذ منحدرات الجراجات (رامبات)، الطرق، جوانب الحفر الآمن، وشبكات الصرف.",
            practicalTip = "أقصى ميل مريح لرامب سيارات الجراج غالباً 12–15% (حوالي 1:7 إلى 1:8).",
            outputUnit = "%",
            keywords = listOf("ميل", "رامب", "منحدر", "زاوية", "طرق", "صرف", "grade"),
            inputs = listOf(
                InputField(id = "rise", label = "فرق الارتفاع (ΔH)", unit = "متر", defaultValue = "1.5"),
                InputField(id = "run", label = "المسافة الأفقية (L)", unit = "متر", defaultValue = "12")
            ),
            calculate = { nums, _ ->
                val rise = nums.req("rise")
                val run = nums.req("run")
                val ratio = rise / run
                val pct = ratio * 100.0
                val oneToX = if (rise != 0.0) run / rise else 0.0
                val deg = Math.toDegrees(atan(ratio))
                val slopeLen = sqrt(rise * rise + run * run)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "نسبة الميل المئوية",
                        primaryValue = format(pct, 2),
                        primaryUnit = "%",
                        breakdown = listOf(
                            ResultRow("نسبة الميل (رأسي : أفقي)", "1 : ${format(oneToX, 2)}", "", true),
                            ResultRow("زاوية الميل بالدرجات", format(deg, 2), "°"),
                            ResultRow("طول الخط المائل الفعلي", format(slopeLen, 2), "متر"),
                            ResultRow("الهبوط لكل 1 متر أفقي", format(ratio * 100.0, 2), "سم/م")
                        ),
                        stepByStep = listOf(
                            "الميل % = (${format(rise)} ÷ ${format(run)}) × 100 = ${format(pct, 2)}%",
                            "الطول المائل = √(${format(rise)}² + ${format(run)}²) = ${format(slopeLen, 2)} م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "surv_slope_correction",
            tradeId = TRADE_ID,
            title = "تحويل المسافة المائلة إلى أفقية ورأسية",
            shortDescription = "احسب المسافة الأفقية الصافية وفرق المنسوب عند القياس بزاوية ميل (توتال ستيشن/شريط)",
            equationDisplay = "الأفقية H = S × cos(θ)   |   الرأسية V = S × sin(θ)",
            variables = listOf(
                "S" to "المسافة المائلة المقاسة مباشرة",
                "θ" to "زاوية الميل بالدرجات مع الأفقي"
            ),
            explanation = "الخرائط واللوحات الهندسية دايماً بتعتمد على المسافات الأفقية مش المائلة؛ المعادلة بتصحح القياس فوراً.",
            practicalTip = "عند الزوايا الصغيرة جداً أقل من 2°، الفرق بين المائل والأفقي بيكون بسيط جداً لكنه مؤثر في المسافات الطويلة.",
            outputUnit = "متر",
            keywords = listOf("مسافة مائلة", "أفقية", "زاوية", "توتال ستيشن", "تصحيح شريط"),
            inputs = listOf(
                InputField(id = "slope_dist", label = "المسافة المائلة (S)", unit = "متر", defaultValue = "45"),
                InputField(id = "angle_deg", label = "زاوية الميل عن الأفقي (θ)", unit = "درجة", defaultValue = "12", allowZero = true)
            ),
            calculate = { nums, _ ->
                val s = nums.req("slope_dist")
                val deg = nums.req("angle_deg", 0.0)
                val rad = Math.toRadians(deg)
                val h = s * cos(rad)
                val v = s * sin(rad)
                val corr = s - h
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "المسافة الأفقية الصحيحة (H)",
                        primaryValue = format(h, 3),
                        primaryUnit = "متر",
                        breakdown = listOf(
                            ResultRow("فرق المنسوب الرأسي (V)", format(v, 3), "متر", true),
                            ResultRow("مقدار التصحيح (S − H)", format(corr, 3), "متر")
                        ),
                        stepByStep = listOf(
                            "H = ${format(s)} × cos(${format(deg)}°) = ${format(h, 3)} م",
                            "V = ${format(s)} × sin(${format(deg)}°) = ${format(v, 3)} م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "surv_irregular_quad",
            tradeId = TRADE_ID,
            title = "مساحة قطعة أرض غير منتظمة (4 أضلاع + قطر)",
            shortDescription = "احسب مساحة أرض رباعية الأضلاع غير متعامدة باستخدام صيغة هيرون",
            equationDisplay = "تُقسم لمثلثين بالقطر (d): S = √(p(p−a)(p−b)(p−c)) لكل مثلث",
            variables = listOf(
                "a, b, c, d" to "أطوال الأضلاع الأربعة بالترتيب بالمتر",
                "diag" to "طول القطر الواصل بين الزاويتين المتقابلتين (يفصل بين الضلعين a,b والضلعين c,d)"
            ),
            explanation = "لما تستلم قطعة أرض مش مستطيلة، قياس الأضلاع الأربعة لوحدهم مش كفاية؛ بتقيس قطر واحد ومعادلة هيرون بتطلع المساحة الهندسية الدقيقة بالظبط.",
            practicalTip = "اتأكد إن مجموع أي ضلعين في المثلث أكبر من الضلع الثالث عشان يكون القياس صحيح.",
            outputUnit = "م²",
            keywords = listOf("أرض", "غير منتظمة", "هيرون", "قطر", "مساحة أرض", "فدان", "قيراط"),
            inputs = listOf(
                InputField(id = "a", label = "الضلع الأول (a)", unit = "متر", defaultValue = "15"),
                InputField(id = "b", label = "الضلع الثاني (b)", unit = "متر", defaultValue = "20"),
                InputField(id = "c", label = "الضلع الثالث (c)", unit = "متر", defaultValue = "18"),
                InputField(id = "d", label = "الضلع الرابع (d)", unit = "متر", defaultValue = "22"),
                InputField(id = "diag", label = "القطر بين (a,b) و(c,d)", unit = "متر", defaultValue = "26")
            ),
            calculate = { nums, _ ->
                val a = nums.req("a")
                val b = nums.req("b")
                val c = nums.req("c")
                val d = nums.req("d")
                val diag = nums.req("diag")
                val p1 = (a + b + diag) / 2.0
                val p2 = (c + d + diag) / 2.0
                val t1Sq = p1 * (p1 - a) * (p1 - b) * (p1 - diag)
                val t2Sq = p2 * (p2 - c) * (p2 - d) * (p2 - diag)
                if (t1Sq <= 0.0 || t2Sq <= 0.0) {
                    return@FormulaDefinition CalculationOutput.Error("الأبعاد المدخلة لا تكوّن مثلثين صحيحين؛ راجع طول القطر والأضلاع.")
                }
                val a1 = sqrt(t1Sq)
                val a2 = sqrt(t2Sq)
                val total = a1 + a2
                val qirat = total / 175.035
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "المساحة الإجمالية للأرض",
                        primaryValue = format(total, 2),
                        primaryUnit = "م²",
                        breakdown = listOf(
                            ResultRow("مساحة المثلث الأول (a, b, قطر)", format(a1, 2), "م²"),
                            ResultRow("مساحة المثلث الثاني (c, d, قطر)", format(a2, 2), "م²"),
                            ResultRow("بالقيراط المصري (175 م²)", format(qirat, 2), "قيراط", true),
                            ResultRow("بالفدان (4200 م²)", format(total / 4200.83, 3), "فدان")
                        ),
                        stepByStep = listOf(
                            "المثلث 1 (هيرون) = ${format(a1, 2)} م²",
                            "المثلث 2 (هيرون) = ${format(a2, 2)} م²",
                            "الإجمالي = ${format(total, 2)} م²"
                        )
                    )
                )
            }
        )
    )
}
