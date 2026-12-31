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
import kotlin.math.sin
import kotlin.math.sqrt

object FoundationsGeoFormulas {
    const val TRADE_ID = "foundations"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "fnd_isolated_area",
            tradeId = TRADE_ID,
            title = "الأبعاد المبدئية للقاعدة المنفصلة",
            shortDescription = "احسب المساحة وأبعاد القاعدة العادية/المسلحة من حمل العمود وإجهاد التربة",
            equationDisplay = "A = (P_working × 1.1) ÷ q_all   (1.1 للوزن الذاتي للقاعدة تقريباً)",
            variables = listOf(
                "P_working" to "حمل العمود التشغيلي (غير مصعّد) بالطن",
                "q_all" to "قدرة تحمّل التربة المسموح بها (كجم/سم² أو طن/م²؛ لاحظ 1 كجم/سم² = 10 طن/م²)"
            ),
            explanation = "أول خطوة في تصميم الأساسات السطحية! بتطلعلك مساحة القاعدة المطلوبة وأبعاد تقريبية مربعة أو مستطيلة لتحقيق أمان التربة.",
            practicalTip = "إذا تجاوزت مساحة القواعد المنفصلة 60% من مسطح الأرض، يفضّل التحول إلى لبشة مسلحة (Raft).",
            outputUnit = "م²",
            keywords = listOf("قاعدة", "أساسات", "تربة", "جهد تربة", "bearing", "عمود", "isolated"),
            inputs = listOf(
                InputField(id = "p_ton", label = "حمل العمود التشغيلي (P)", unit = "طن", defaultValue = "90"),
                InputField(id = "q_all", label = "قدرة تحمّل التربة (q_all)", unit = "طن/م²", defaultValue = "15", hint = "1.5 كجم/سم² = 15 طن/م²"),
                InputField(id = "self_weight_pct", label = "زيادة لوزن القاعدة والردم", unit = "%", defaultValue = "10", allowZero = true)
            ),
            calculate = { nums, _ ->
                val p = nums.req("p_ton")
                val q = nums.req("q_all")
                val sw = nums.req("self_weight_pct", 0.0)
                val pTotal = p * (1.0 + sw / 100.0)
                val reqArea = pTotal / q
                val side = sqrt(reqArea)
                val roundedSide = ceil(side * 20.0) / 20.0 // round up to nearest 5 cm
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مساحة القاعدة المطلوبة",
                        primaryValue = format(reqArea, 2),
                        primaryUnit = "م²",
                        breakdown = listOf(
                            ResultRow("بُعد القاعدة المربعة (مقرّب 5 سم)", "${format(roundedSide, 2)} × ${format(roundedSide, 2)}", "م", true),
                            ResultRow("الحمل الكلي مع الوزن الذاتي", format(pTotal, 1), "طن"),
                            ResultRow("الإجهاد الفعلي بعد التقريب", format(pTotal / (roundedSide * roundedSide), 2), "طن/م²")
                        ),
                        stepByStep = listOf(
                            "P_total = ${format(p)} × (1 + ${format(sw)}%) = ${format(pTotal, 1)} طن",
                            "A = ${format(pTotal, 1)} ÷ ${format(q)} = ${format(reqArea, 2)} م² ← طول الضلع = √A = ${format(side, 2)} م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_soil_stress",
            tradeId = TRADE_ID,
            title = "التحقق من إجهاد التربة (حمل + عزم)",
            shortDescription = "احسب أقصى وأقل إجهاد تحت قاعدة أو لبشة عليها حمل رأسي وعزم انحناء",
            equationDisplay = "q_max/min = (P ÷ (B × L)) ± (6 × M ÷ (B × L²))",
            variables = listOf(
                "B, L" to "عرض القاعدة وطولها في اتجاه العزم بالمتر",
                "M" to "العزم حول محور B (بوحدة طن·متر)"
            ),
            explanation = "لما العمود أو الجدار الاستنادي ينقل عزم مع الحمل، الإجهاد مابيبقاش منتظم. المعادلة بتتأكد إن q_max أقل من q_all وإن q_min مش بالسالب (شد).",
            practicalTip = "إذا كان اللامركزية e = M/P أكبر من L/6 يبدأ يظهر شد تحت القاعدة ويجب تعديل الأبعاد.",
            outputUnit = "طن/م²",
            keywords = listOf("إجهاد التربة", "عزم", "قاعدة", "لبشة", "لا مركزية", "bearing"),
            inputs = listOf(
                InputField(id = "p_ton", label = "الحمل الرأسي (P)", unit = "طن", defaultValue = "100"),
                InputField(id = "m_tm", label = "العزم المؤثر (M)", unit = "طن·م", defaultValue = "15", allowZero = true),
                InputField(id = "b_m", label = "عرض القاعدة (B)", unit = "متر", defaultValue = "2.5"),
                InputField(id = "l_m", label = "طول القاعدة باتجاه العزم (L)", unit = "متر", defaultValue = "3.0"),
                InputField(id = "q_all", label = "جهد التربة المسموح (اختياري)", unit = "طن/م²", defaultValue = "18", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val p = nums.req("p_ton")
                val m = nums.req("m_tm", 0.0)
                val b = nums.req("b_m")
                val l = nums.req("l_m")
                val qAll = nums.req("q_all", 0.0)
                val area = b * l
                val z = (b * l * l) / 6.0
                val qAvg = p / area
                val qBend = m / z
                val qMax = qAvg + qBend
                val qMin = qAvg - qBend
                val ecc = if (p > 0) m / p else 0.0
                val warning = when {
                    qMin < 0.0 -> "تحذير: يوجد شد (Tension) تحت القاعدة لأن اللامركزية أكبر من L/6!"
                    qAll > 0.0 && qMax > qAll -> "غير آمن: الإجهاد الأقصى (${format(qMax, 2)}) يتجاوز قدرة التربة (${format(qAll, 2)} طن/م²)!"
                    else -> null
                }
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أقصى إجهاد على التربة (q_max)",
                        primaryValue = format(qMax, 2),
                        primaryUnit = "طن/م²",
                        breakdown = listOf(
                            ResultRow("أقل إجهاد على التربة (q_min)", format(qMin, 2), "طن/م²", true),
                            ResultRow("الإجهاد المتوسط (P/A)", format(qAvg, 2), "طن/م²"),
                            ResultRow("اللامركزية (e = M/P)", format(ecc, 3), "متر (حد L/6 = ${format(l / 6.0, 3)})")
                        ),
                        stepByStep = listOf(
                            "P/A = ${format(p)} ÷ (${format(b)}×${format(l)}) = ${format(qAvg, 2)} طن/م²",
                            "M/Z = ${format(m)} ÷ ${format(z, 3)} = ${format(qBend, 2)} طن/م²",
                            "q_max = ${format(qMax, 2)} | q_min = ${format(qMin, 2)} طن/م²"
                        ),
                        warning = warning,
                        note = if (warning == null && qAll > 0.0) "آمن: الإجهاد ضمن قدرة تحمل التربة المسموح بها." else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_pile_count",
            tradeId = TRADE_ID,
            title = "عدد الخوازيق المطلوب للهامة (Pile Cap)",
            shortDescription = "احسب عدد الخوازيق اللازمة لنقل حمل العمود مع احتساب وزن الهامة",
            equationDisplay = "عدد الخوازيق = ⌈(P_working × 1.1) ÷ قدرة تحمل الخازوق الواحد⌉",
            variables = listOf(
                "قدرة الخازوق" to "تحدد من تقرير الجسات واختبار التحميل (مثلاً 40–100 طن)"
            ),
            explanation = "عند استخدام الأساسات العميقة، المعادلة بتحسب عدد الخوازيق والمسافة الدنيا الموصى بها بين مراكزها (2.5–3D).",
            practicalTip = "أقل مسافة شائعة بين مراكز الخوازيق في الكود هي 2.5 إلى 3 أضعاف قطر الخازوق (D).",
            outputUnit = "خازوق",
            keywords = listOf("خازوق", "خوازيق", "هامة", "أساسات عميقة", "pile"),
            inputs = listOf(
                InputField(id = "p_ton", label = "حمل العمود التشغيلي", unit = "طن", defaultValue = "240"),
                InputField(id = "pile_cap", label = "القدرة التشغيلية للخازوق", unit = "طن/خازوق", defaultValue = "60"),
                InputField(id = "pile_d_cm", label = "قطر الخازوق (D)", unit = "سم", defaultValue = "60")
            ),
            calculate = { nums, _ ->
                val p = nums.req("p_ton")
                val cap = nums.req("pile_cap")
                val dCm = nums.req("pile_d_cm")
                val pTot = p * 1.1
                val count = ceil(pTot / cap).toInt()
                val actualPerPile = pTot / count
                val spacingMin = (dCm * 2.5) / 100.0
                val spacingPref = (dCm * 3.0) / 100.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الخوازيق المطلوب",
                        primaryValue = "$count",
                        primaryUnit = "خازوق",
                        breakdown = listOf(
                            ResultRow("الحمل الفعلي لكل خازوق", format(actualPerPile, 1), "طن", true),
                            ResultRow("أقل مسافة بين المراكز (2.5D)", format(spacingMin, 2), "متر"),
                            ResultRow("المسافة المفضلة (3D)", format(spacingPref, 2), "متر")
                        ),
                        stepByStep = listOf(
                            "الحمل مع 10% لوزن الهامة = ${format(p)} × 1.1 = ${format(pTot, 1)} طن",
                            "العدد = ⌈${format(pTot, 1)} ÷ ${format(cap)}⌉ = $count خازوق"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_pc_projection",
            tradeId = TRADE_ID,
            title = "سمك ورفرفة القاعدة العادية (PC)",
            shortDescription = "احسب أبعاد الخرسانة العادية تحت القاعدة المسلحة بزاوية توزيع أحمال 45°",
            equationDisplay = "رفرفة العادية ≈ سمك العادية (بحد أدنى)   |   عرض العادية = عرض المسلحة + 2 × الرفرفة",
            variables = listOf(
                "الخرسانة العادية" to "إذا كان السمك ≥ 20 سم تُحسب ضمن توزيع الإجهادات، وأقل من ذلك تُعتبر فرشة نظافة (10 سم)"
            ),
            explanation = "مهندس التصميم والتنفيذ دايماً بيتأكد إن أبعاد العادية متطابقة مع زاوية انتشار الحمل (1:1 تقريباً).",
            practicalTip = "في التنفيذ الشائع لو سمك العادية 30 سم تبقى الرفرفة 30 سم من كل جهة.",
            outputUnit = "م",
            keywords = listOf("خرسانة عادية", "رفرفة", "فرشة نظافة", "قاعدة مسلحة"),
            inputs = listOf(
                InputField(id = "rc_b", label = "عرض القاعدة المسلحة (B_rc)", unit = "متر", defaultValue = "2.0"),
                InputField(id = "rc_l", label = "طول القاعدة المسلحة (L_rc)", unit = "متر", defaultValue = "2.5"),
                InputField(id = "pc_t_cm", label = "سمك القاعدة العادية", unit = "سم", defaultValue = "30")
            ),
            calculate = { nums, _ ->
                val b = nums.req("rc_b")
                val l = nums.req("rc_l")
                val tM = nums.req("pc_t_cm") / 100.0
                val pcB = b + 2.0 * tM
                val pcL = l + 2.0 * tM
                val vol = pcB * pcL * tM
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أبعاد الخرسانة العادية",
                        primaryValue = "${format(pcB, 2)} × ${format(pcL, 2)}",
                        primaryUnit = "متر",
                        breakdown = listOf(
                            ResultRow("حجم خرسانة القاعدة العادية", format(vol, 2), "م³", true),
                            ResultRow("المساحة السفلية", format(pcB * pcL, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "الرفرفة المقترحة = سمك العادية = ${format(tM, 2)} م من كل جانب",
                            "B_pc = ${format(b)} + 2×${format(tM, 2)} = ${format(pcB, 2)} م | L_pc = ${format(pcL, 2)} م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_earth_pressure",
            tradeId = TRADE_ID,
            title = "الضغط الجانبي للتربة (رانكن Ka / Kp)",
            shortDescription = "احسب معاملات الضغط الفعال والسلبي وقوة الدفع على الحوائط الساندة",
            equationDisplay = "Ka = (1 − sinφ) ÷ (1 + sinφ)  |  Pa = ½ × Ka × γ × H²",
            variables = listOf(
                "φ" to "زاوية الاحتكاك الداخلي للتربة (الرمل 30°–35°، الطين الخليط 20°–25°)",
                "γ" to "كثافة التربة (غالباً 1.7 إلى 1.9 طن/م³)",
                "H" to "ارتفاع الردم خلف الحائط الساند بالمتر"
            ),
            explanation = "أساسية لتصميم ومراجعة الحوائط الاستنادية (Retaining Walls) وسند جوانب الحفر.",
            practicalTip = "تأثير الضغط الفعال Pa يقع عند ثلث الارتفاع (H/3) من قاعدة الحائط.",
            outputUnit = "طن/م",
            keywords = listOf("ضغط تربة", "رانكن", "حائط ساند", "سند جوانب", "ka", "kp"),
            inputs = listOf(
                InputField(id = "phi_deg", label = "زاوية الاحتكاك الداخلي (φ)", unit = "درجة", defaultValue = "30"),
                InputField(id = "gamma", label = "كثافة التربة (γ)", unit = "طن/م³", defaultValue = "1.8"),
                InputField(id = "height", label = "ارتفاع التربة (H)", unit = "متر", defaultValue = "4.0")
            ),
            calculate = { nums, _ ->
                val phi = nums.req("phi_deg")
                val gamma = nums.req("gamma")
                val h = nums.req("height")
                val sinPhi = sin(Math.toRadians(phi))
                val ka = (1.0 - sinPhi) / (1.0 + sinPhi)
                val kp = 1.0 / ka
                val paMax = ka * gamma * h
                val forcePa = 0.5 * ka * gamma * h * h
                val momentBase = forcePa * (h / 3.0)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "قوة الدفع الجانبي (لكل متر طولي)",
                        primaryValue = format(forcePa, 2),
                        primaryUnit = "طن/م",
                        breakdown = listOf(
                            ResultRow("معامل الضغط الفعال (Ka)", format(ka, 3), "", true),
                            ResultRow("معامل الضغط السلبي (Kp)", format(kp, 3), ""),
                            ResultRow("الضغط الأقصى عند القاعدة", format(paMax, 2), "طن/م²"),
                            ResultRow("العزم عند القاعدة (Pa × H/3)", format(momentBase, 2), "طن·م/م")
                        ),
                        stepByStep = listOf(
                            "Ka = (1 − sin${format(phi, 0)}°) ÷ (1 + sin${format(phi, 0)}°) = ${format(ka, 3)}",
                            "Pa = 0.5 × ${format(ka, 3)} × ${format(gamma)} × ${format(h)}² = ${format(forcePa, 2)} طن/م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_elastic_settlement",
            tradeId = TRADE_ID,
            title = "تقدير الهبوط المرن للقاعدة (Elastic Settlement)",
            shortDescription = "احسب الهبوط الفوري التقريبي تحت قاعدة مربعة أو مستطيلة على تربة متجانسة",
            equationDisplay = "S = q × B × ((1 − ν²) ÷ Es) × If",
            variables = listOf(
                "q" to "صافي الإجهاد تحت القاعدة (طن/م² أو kPa)",
                "Es" to "معامل مرونة التربة (بنفس وحدة الإجهاد q)",
                "ν" to "نسبة بواسون للتربة (رمل 0.30، طين 0.40–0.50)",
                "If" to "معامل الشكل والصلابة (≈ 0.88 للقاعدة المربعة الجاسئة)"
            ),
            explanation = "يساعد مهندس الجوتقنية في التحقق من أن الهبوط تحت القاعدة ضمن الحدود المسموح بها (غالباً أقل من 25 مم للقواعد المنفصلة).",
            practicalTip = "تأكد أن وحدات q و Es متماثلة (كلاهما طن/م² أو كلاهما kPa).",
            outputUnit = "مم",
            keywords = listOf("هبوط", "تربة", "settlement", "جوتقنية", "قواعد"),
            inputs = listOf(
                InputField(id = "q_kpa", label = "الإجهاد تحت القاعدة (q)", unit = "kPa", defaultValue = "150", hint = "15 طن/م² ≈ 150 kPa"),
                InputField(id = "b_m", label = "عرض القاعدة (B)", unit = "متر", defaultValue = "2.5"),
                InputField(id = "es_kpa", label = "معامل مرونة التربة (Es)", unit = "kPa", defaultValue = "20000"),
                InputField(id = "nu", label = "نسبة بواسون (ν)", unit = "", defaultValue = "0.3"),
                InputField(id = "if_val", label = "معامل الشكل (If)", unit = "", defaultValue = "0.88")
            ),
            calculate = { nums, _ ->
                val q = nums.req("q_kpa")
                val b = nums.req("b_m")
                val es = nums.req("es_kpa")
                val nu = nums.req("nu")
                val ifVal = nums.req("if_val")
                val sM = q * b * ((1.0 - nu.pow(2)) / es) * ifVal
                val sMm = sM * 1000.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الهبوط المرن التقريبي (S)",
                        primaryValue = format(sMm, 2),
                        primaryUnit = "مم",
                        breakdown = listOf(
                            ResultRow("بالسنتيمتر", format(sMm / 10.0, 3), "سم", true)
                        ),
                        stepByStep = listOf(
                            "S = ${format(q)} × ${format(b)} × ((1 − ${format(nu)}²) ÷ ${format(es, 0)}) × ${format(ifVal)} = ${format(sM, 5)} م = ${format(sMm, 2)} مم"
                        ),
                        warning = if (sMm > 25.0) "تنبيه: الهبوط أكبر من الحد الشائع للقواعد المنفصلة (25 مم)؛ راجع تقرير التربة." else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_pile_concrete_volume",
            tradeId = TRADE_ID,
            title = "تكعيب الخازوق وكمية الخرسانة",
            shortDescription = "احسب حجم الخازوق الواحد ومجموعة خوازيق شامل نسبة الزيادة/التوسيع وعدد الخلاطات",
            equationDisplay = "حجم الخازوق = π × (D ÷ 2)² × L   |   1 م³ بيعمل (1 ÷ مساحة المقطع) متر طولي",
            variables = listOf(
                "D" to "قطر الخازوق بالمتر (يُدخل هنا بالسنتيمتر ويُحوّل تلقائياً)",
                "L" to "طول/عمق الخازوق الفعلي بالمتر",
                "نسبة الزيادة" to "توسيع الحفر بالبريمة/البنتونيت وهالك الصب (عادة من 5% إلى 15%)"
            ),
            explanation = "المعادلة الأساسية لمهندس الموقع في صب الخوازيق؛ بتحسب الخرسانة الهندسية والفعلية شامل نسبة التوسيع، وتوضحلك كل متر مكعب خرسانة بيصب كام متر طولي من الخازوق.",
            practicalTip = "لو التربة رملية ضعيفة أو بها مياه جوفية، ارفع نسبة الزيادة لـ 12–15%، واحسب طول الخازوق شاملاً الارتفاع الزائد لتكسير رأس الخازوق (Cut-off Level).",
            outputUnit = "م³",
            keywords = listOf("خازوق", "خوازيق", "تكعيب خازوق", "خرسانة خوازيق", "متر اسطواني", "خلاطة", "بريمة"),
            inputs = listOf(
                InputField(id = "diameter_cm", label = "قطر الخازوق (D)", unit = "سم", defaultValue = "60", hint = "40، 50، 60، 80، 100"),
                InputField(id = "length_m", label = "طول الخازوق (L)", unit = "متر", defaultValue = "18", hint = "مثال: 18"),
                InputField(id = "count", label = "عدد الخوازيق", unit = "خازوق", defaultValue = "1", isInteger = true),
                InputField(id = "overpour_pct", label = "نسبة الزيادة / التوسيع والهالك", unit = "%", defaultValue = "10", allowZero = true),
                InputField(id = "mixer_cap", label = "سعة عربية الخلاطة (اختياري)", unit = "م³", defaultValue = "9", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val dM = nums.req("diameter_cm") / 100.0
                val l = nums.req("length_m")
                val count = nums.req("count")
                val overPct = nums.req("overpour_pct", 0.0)
                val mixerCap = nums.req("mixer_cap", 0.0)

                val area = PI * (dM / 2.0).pow(2)
                val singleGeo = area * l
                val singleWithWaste = singleGeo * (1.0 + overPct / 100.0)
                val totalGeo = singleGeo * count
                val totalWithWaste = singleWithWaste * count
                val metersPerM3 = 1.0 / area
                val metersPerM3Waste = 1.0 / (area * (1.0 + overPct / 100.0))

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي الخرسانة المطلوبة",
                        primaryValue = format(totalWithWaste, 2),
                        primaryUnit = "م³",
                        breakdown = buildList {
                            add(ResultRow("التكعيب الهندسي الصافي (الكل)", format(totalGeo, 2), "م³"))
                            add(ResultRow("حجم الخازوق الواحد (بالزيادة)", format(singleWithWaste, 2), "م³", true))
                            add(ResultRow("خرسانة 1 متر طولي (هندسي)", format(area, 3), "م³/م.ط"))
                            add(ResultRow("الـ 1 م³ يعمل كام متر أسطواني (هندسي)", format(metersPerM3, 2), "متر", true))
                            add(ResultRow("الـ 1 م³ يعمل بعد الزيادة (${format(overPct, 0)}%)", format(metersPerM3Waste, 2), "متر"))
                            if (mixerCap > 0.0) {
                                val mixers = ceil(totalWithWaste / mixerCap).toInt()
                                add(ResultRow("عدد عربيات الخلاطة (${format(mixerCap, 0)} م³)", "$mixers", "عربية", true))
                            }
                        },
                        stepByStep = listOf(
                            "مساحة المقطع = π × (${format(dM / 2.0, 3)})² = ${format(area, 4)} م² (= ${format(area, 3)} م³/متر طولي)",
                            "1 م³ يعمل = 1 ÷ ${format(area, 4)} = ${format(metersPerM3, 2)} متر طولي أسطواني",
                            "الحجم الهندسي للخازوق = ${format(area, 4)} × ${format(l)} = ${format(singleGeo, 3)} م³",
                            "الإجمالي مع زيادة ${format(overPct, 0)}% = ${format(totalWithWaste, 2)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "fnd_cyl_meter_convert",
            tradeId = TRADE_ID,
            title = "تحويل المتر الأسطواني ↔ المتر المكعب",
            shortDescription = "حوّل بسرعة بين المتر الطولي الأسطواني والمتر المكعب لأي قطر خازوق أو عمود دائري",
            equationDisplay = "م³ = المتر الأسطواني × (π × (D ÷ 2)²)   |   متر أسطواني = م³ ÷ (π × (D ÷ 2)²)",
            variables = listOf(
                "المتر الأسطواني" to "المتر الطولي من جسم دائري (خازوق، عمود دائري، ماسورة خرسانية) بقطر D",
                "1 م³" to "مساحة المقطع تساوي حجم 1 متر طولي، ومقلوبها يعطي كام متر أسطواني يصنعهم 1 م³"
            ),
            explanation = "لما تستلم طلبية خرسانة للخوازيق أو الأعمدة الدائرية أو تحاسب المقاول بالمتر الأسطواني، المعادلة دي بتديك التحويل الفوري وتجاوبك فوراً: المتر المكعب بيعمل كام متر أسطواني لقطر شغلك!",
            practicalTip = "أرقام سريعة للحفظ: قطر 40 سم ← 1 م³ = 7.96 م | قطر 50 سم ← 5.09 م | قطر 60 سم ← 3.54 م | قطر 80 سم ← 1.99 م.",
            outputUnit = "",
            keywords = listOf("متر اسطواني", "متر مكعب", "تحويل", "خازوق", "خوازيق", "عمود دائري", "قطر"),
            inputs = listOf(
                InputField(
                    id = "mode", label = "اختر اتجاه التحويل", defaultValue = "m3_to_cyl",
                    options = listOf(
                        SelectOption("m3_to_cyl", "من م³ ← متر أسطواني"),
                        SelectOption("cyl_to_m3", "من متر أسطواني ← م³")
                    )
                ),
                InputField(id = "diameter_cm", label = "قطر الخازوق / الأسطوانة (D)", unit = "سم", defaultValue = "60", hint = "مثال: 60"),
                InputField(id = "value", label = "القيمة المطلوب تحويلها", unit = "م³ أو م.ط", defaultValue = "1", hint = "اكتب 1 لمعرفة المعامل")
            ),
            calculate = { nums, choices ->
                val dM = nums.req("diameter_cm") / 100.0
                val v = nums.req("value")
                val mode = choices.choice("mode", "m3_to_cyl")
                val area = PI * (dM / 2.0).pow(2) // m3 per 1 cylindrical meter
                val cylPer1M3 = 1.0 / area

                if (mode == "cyl_to_m3") {
                    val m3Total = v * area
                    CalculationOutput.Success(
                        CalculationResult(
                            primaryLabel = "الحجم بالمتر المكعب",
                            primaryValue = format(m3Total, 3),
                            primaryUnit = "م³",
                            breakdown = listOf(
                                ResultRow("1 متر أسطواني يساوي", format(area, 4), "م³", true),
                                ResultRow("1 م³ يعمل كام متر أسطواني", format(cylPer1M3, 2), "متر أسطواني", true),
                                ResultRow("مساحة المقطع الدائري", format(area, 4), "م²")
                            ),
                            stepByStep = listOf(
                                "مساحة المقطع = π × (${format(dM / 2.0, 3)})² = ${format(area, 4)} م²",
                                "${format(v)} م.ط × ${format(area, 4)} = ${format(m3Total, 3)} م³",
                                "المتر المكعب الواحد يعمل = 1 ÷ ${format(area, 4)} = ${format(cylPer1M3, 2)} م.ط"
                            )
                        )
                    )
                } else {
                    val cylTotal = v * cylPer1M3
                    CalculationOutput.Success(
                        CalculationResult(
                            primaryLabel = "الطول بالمتر الأسطواني",
                            primaryValue = format(cylTotal, 2),
                            primaryUnit = "متر أسطواني",
                            breakdown = listOf(
                                ResultRow("1 م³ يعمل كام متر أسطواني", format(cylPer1M3, 2), "متر أسطواني", true),
                                ResultRow("1 متر أسطواني يحتاج", format(area, 4), "م³", true),
                                ResultRow("مساحة المقطع الدائري", format(area, 4), "م²")
                            ),
                            stepByStep = listOf(
                                "مساحة المقطع = π × (${format(dM / 2.0, 3)})² = ${format(area, 4)} م²",
                                "معامل التحويل = 1 ÷ ${format(area, 4)} = ${format(cylPer1M3, 2)} م.ط لكل 1 م³",
                                "${format(v)} م³ × ${format(cylPer1M3, 2)} = ${format(cylTotal, 2)} متر أسطواني"
                            )
                        )
                    )
                }
            }
        )
    )
}
