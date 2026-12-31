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
import kotlin.math.pow
import kotlin.math.sqrt

object StructuralAnalysisFormulas {
    const val TRADE_ID = "structural"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "str_simple_udl",
            tradeId = TRADE_ID,
            title = "كمرة بسيطة عليها حمل موزع (M, V, Δ)",
            shortDescription = "احسب أقصى عزم انحناء وقص والترخيم التقريبي لكمرة بسيطة محمّلة بانتظام",
            equationDisplay = "M = wL² ÷ 8  |  V = wL ÷ 2  |  Δ = (5 × w × L⁴) ÷ (384 × E × I)",
            variables = listOf(
                "w" to "الحمل الموزع بالطن لكل متر طولي (أو kN/m)",
                "L" to "البحر الفعّال للكمرة بالمتر"
            ),
            explanation = "أهم معادلة في التحليل الإنشائي للكمرات والشرائح! بتطلعلك عزم الانحناء في المنتصف والقص عند الركائز في لحظة.",
            practicalTip = "للتحقق من الترخيم أدخل معامل مرونة الخرسانة E وعزم القصور I (يمكن حسابه من معادلة خصائص القطاع).",
            outputUnit = "طن·م",
            keywords = listOf("عزم", "قص", "كمرة", "بسيطة", "حمل موزع", "ترخيم", "udl"),
            inputs = listOf(
                InputField(id = "w_load", label = "الحمل الموزع (w)", unit = "طن/م", defaultValue = "3.5"),
                InputField(id = "span_l", label = "بحر الكمرة (L)", unit = "متر", defaultValue = "5.0")
            ),
            calculate = { nums, _ ->
                val w = nums.req("w_load")
                val l = nums.req("span_l")
                val m = (w * l * l) / 8.0
                val v = (w * l) / 2.0
                val mKn = m * 9.81
                val vKn = v * 9.81
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أقصى عزم انحناء (M_max)",
                        primaryValue = format(m, 2),
                        primaryUnit = "طن·م",
                        breakdown = listOf(
                            ResultRow("أقصى قوة قص (V_max)", format(v, 2), "طن", true),
                            ResultRow("العزم بالكيلونيوتن·متر", format(mKn, 1), "kN·m"),
                            ResultRow("القص بالكيلونيوتن", format(vKn, 1), "kN"),
                            ResultRow("رد الفعل عند كل ركيزة", format(v, 2), "طن")
                        ),
                        stepByStep = listOf(
                            "M = (${format(w)} × ${format(l)}²) ÷ 8 = ${format(m, 2)} طن·م",
                            "V = (${format(w)} × ${format(l)}) ÷ 2 = ${format(v, 2)} طن"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "str_simple_point",
            tradeId = TRADE_ID,
            title = "كمرة بسيطة عليها حمل مركز في المنتصف",
            shortDescription = "احسب العزم وقوة القص ورد الفعل عند وجود عمود مزروع أو حمل مركز",
            equationDisplay = "M_max = (P × L) ÷ 4   |   V_max = P ÷ 2",
            variables = listOf(
                "P" to "الحمل المركز بالطن",
                "L" to "بحر الكمرة بالمتر"
            ),
            explanation = "مفيدة جداً عند دراسة كمرة حاملة لكمرة ثانوية أو حمل عمود مزروع أو معدة ثقيلة في منتصف البحر.",
            practicalTip = "إذا لم يكن الحمل في المنتصف بالضبط (a و b)، يصبح أقصى عزم M = P×a×b ÷ L.",
            outputUnit = "طن·م",
            keywords = listOf("حمل مركز", "كمرة", "عزم", "قص", "point load"),
            inputs = listOf(
                InputField(id = "p_load", label = "الحمل المركز (P)", unit = "طن", defaultValue = "8.0"),
                InputField(id = "span_l", label = "بحر الكمرة (L)", unit = "متر", defaultValue = "4.0")
            ),
            calculate = { nums, _ ->
                val p = nums.req("p_load")
                val l = nums.req("span_l")
                val m = (p * l) / 4.0
                val v = p / 2.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أقصى عزم انحناء (M_max)",
                        primaryValue = format(m, 2),
                        primaryUnit = "طن·م",
                        breakdown = listOf(
                            ResultRow("أقصى قص / رد فعل (V)", format(v, 2), "طن", true),
                            ResultRow("العزم بـ kN·m", format(m * 9.81, 1), "kN·m")
                        ),
                        stepByStep = listOf(
                            "M = (${format(p)} × ${format(l)}) ÷ 4 = ${format(m, 2)} طن·م",
                            "V = ${format(p)} ÷ 2 = ${format(v, 2)} طن"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "str_cantilever",
            tradeId = TRADE_ID,
            title = "تحليل الكابولي (Cantilever) للبلكونات والكمرات",
            shortDescription = "احسب أقصى عزم سالب وقص عند الركيزة لكابولي بحمل موزع أو طرفي",
            equationDisplay = "حمل موزع: M = wL²/2 , V = wL  |  حمل طرفي: M = P×L , V = P",
            variables = listOf(
                "L" to "طول بروز الكابولي من وش الركيزة بالمتر"
            ),
            explanation = "في الكابولي يكون التسليح الرئيسي علوياً لمقاومة العزم السالب، وأي خطأ في طول الكابولي بيضاعف العزم بتربيع الطول!",
            practicalTip = "يمتد حديد الشوكة العلوي للداخل بطول لا يقل عن 1.5 إلى 2 مرة طول الكابولي.",
            outputUnit = "طن·م",
            keywords = listOf("كابولي", "بلكونة", "شوكة", "عزم سالب", "cantilever"),
            inputs = listOf(
                InputField(
                    id = "load_type", label = "نوع الحمل", defaultValue = "udl",
                    options = listOf(
                        SelectOption("udl", "حمل موزع (طن/م)"),
                        SelectOption("point", "حمل مركز طرفي (طن)")
                    )
                ),
                InputField(id = "load", label = "قيمة الحمل (w أو P)", unit = "طن/م أو طن", defaultValue = "2.5"),
                InputField(id = "length", label = "طول بروز الكابولي (L)", unit = "متر", defaultValue = "1.8")
            ),
            calculate = { nums, choices ->
                val load = nums.req("load")
                val l = nums.req("length")
                val isUdl = choices.choice("load_type", "udl") == "udl"
                val m = if (isUdl) (load * l * l) / 2.0 else load * l
                val v = if (isUdl) load * l else load
                val backSpan = l * 1.5
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أقصى عزم سالب عند الركيزة",
                        primaryValue = format(m, 2),
                        primaryUnit = "طن·م",
                        breakdown = listOf(
                            ResultRow("أقصى قوة قص عند الركيزة (V)", format(v, 2), "طن", true),
                            ResultRow("أقل امتداد خلفي لحديد الشوكة (1.5L)", format(backSpan, 2), "متر")
                        ),
                        stepByStep = listOf(
                            if (isUdl) "M = (${format(load)} × ${format(l)}²) ÷ 2 = ${format(m, 2)} طن·م | V = ${format(v, 2)} طن"
                            else "M = ${format(load)} × ${format(l)} = ${format(m, 2)} طن·م | V = ${format(v, 2)} طن"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "str_ultimate_load",
            tradeId = TRADE_ID,
            title = "تصعيد الأحمال التصميمية (ECP / ACI)",
            shortDescription = "احسب الحمل التصميمي الأقصى (Ultimate) من الحمل الميت والحي",
            equationDisplay = "الكود المصري (ECP): U = 1.4 DL + 1.6 LL  |  الأمريكي (ACI): U = 1.2 DL + 1.6 LL",
            variables = listOf(
                "DL" to "الحمل الميت (وزن البلاطة + التشطيبات + الحوائط)",
                "LL" to "الحمل الحي (سكني 200، مكاتب 250–300، مخازن 500+ كجم/م²)"
            ),
            explanation = "المعادلة الأساسية عند تصميم أي عنصر خرساني بطريقة حالات الحدود القصوى (Ultimate Limit State).",
            practicalTip = "إذا كان الحمل الحي أكبر من 75% من الحمل الميت في الكود المصري، تحقق من حالات التحميل كاملة حسب الكود.",
            outputUnit = "كجم/م²",
            keywords = listOf("تصعيد أحمال", "حمل ميت", "حمل حي", "ultimate", "ecp", "aci"),
            inputs = listOf(
                InputField(
                    id = "code", label = "الكود المستخدم", defaultValue = "ecp",
                    options = listOf(
                        SelectOption("ecp", "المصري (1.4DL+1.6LL)"),
                        SelectOption("aci", "الأمريكي (1.2DL+1.6LL)")
                    )
                ),
                InputField(id = "dl", label = "الحمل الميت (DL)", unit = "كجم/م²", defaultValue = "550"),
                InputField(id = "ll", label = "الحمل الحي (LL)", unit = "كجم/م²", defaultValue = "200")
            ),
            calculate = { nums, choices ->
                val dl = nums.req("dl")
                val ll = nums.req("ll")
                val isEcp = choices.choice("code", "ecp") == "ecp"
                val dlFactor = if (isEcp) 1.4 else 1.2
                val u = dlFactor * dl + 1.6 * ll
                val working = dl + ll
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الحمل التصميمي الأقصى (W_u)",
                        primaryValue = format(u, 0),
                        primaryUnit = "كجم/م²",
                        breakdown = listOf(
                            ResultRow("بالطن / م²", format(u / 1000.0, 3), "طن/م²", true),
                            ResultRow("بـ kN/m²", format(u * 0.00981, 2), "kN/m²"),
                            ResultRow("الحمل التشغيلي (DL + LL)", format(working, 0), "كجم/م²")
                        ),
                        stepByStep = listOf(
                            "W_u = ($dlFactor × ${format(dl, 0)}) + (1.6 × ${format(ll, 0)}) = ${format(u, 0)} كجم/م²"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "str_section_properties",
            tradeId = TRADE_ID,
            title = "خصائص القطاع المستطيل (A, I, S, r)",
            shortDescription = "احسب المساحة وعزم القصور الذاتي ومعامل القطاع لكمرة أو عمود مستطيل",
            equationDisplay = "I = (b × h³) ÷ 12   |   S = (b × h²) ÷ 6   |   r = h ÷ √12",
            variables = listOf(
                "b" to "عرض القطاع بالسنتيمتر",
                "h" to "العمق / الارتفاع في اتجاه العزم بالسنتيمتر"
            ),
            explanation = "أساسية لحساب الترخيم (Deflection)، النحافة للأعمدة (Slenderness)، وإجهادات الانحناء (σ = M / S).",
            practicalTip = "مضاعفة عمق الكمرة (h) يضاعف عزم القصور الذاتي (I) 8 مرات، لأن التأثير تكعيبي!",
            outputUnit = "سم⁴",
            keywords = listOf("عزم القصور", "inertia", "قطاع", "معامل قطاع", "نحافة"),
            inputs = listOf(
                InputField(id = "b_cm", label = "عرض القطاع (b)", unit = "سم", defaultValue = "25"),
                InputField(id = "h_cm", label = "عمق القطاع (h)", unit = "سم", defaultValue = "60")
            ),
            calculate = { nums, _ ->
                val b = nums.req("b_cm")
                val h = nums.req("h_cm")
                val area = b * h
                val ix = (b * h.pow(3)) / 12.0
                val iy = (h * b.pow(3)) / 12.0
                val sx = (b * h.pow(2)) / 6.0
                val rx = h / sqrt(12.0)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عزم القصور الذاتي (Ix)",
                        primaryValue = format(ix, 0),
                        primaryUnit = "سم⁴",
                        breakdown = listOf(
                            ResultRow("مساحة القطاع (A)", format(area, 0), "سم²"),
                            ResultRow("معامل القطاع (Sx = I/y)", format(sx, 0), "سم³", true),
                            ResultRow("عزم القصور الضعيف (Iy)", format(iy, 0), "سم⁴"),
                            ResultRow("نصف قطر القصور (rx)", format(rx, 2), "سم")
                        ),
                        stepByStep = listOf(
                            "Ix = (${format(b)} × ${format(h)}³) ÷ 12 = ${format(ix, 0)} سم⁴",
                            "Sx = (${format(b)} × ${format(h)}²) ÷ 6 = ${format(sx, 0)} سم³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "str_min_depth",
            tradeId = TRADE_ID,
            title = "العمق المبدئي للكمرات والبلاطات (Span/Depth)",
            shortDescription = "قدّر أقل سمك أو عمق مبدئي لمقاومة الترخيم حسب نوع العنصر والارتكاز",
            equationDisplay = "أقل عمق t ≈ البحر L ÷ معامل الكود (ECP)",
            variables = listOf(
                "كمرة بسيطة" to "L/10 | مستمرة طرف: L/12 | مستمرة طرفين: L/14 | كابولي: L/5",
                "بلاطة فلات" to "L/32 بدون دروب بانل أو L/36 بدروب بانل (للحديد عالي المقاومة)"
            ),
            explanation = "قبل البدء في النمذجة على SAP/ETABS، المعادلة دي بتعطيك القطاعات المبدئية الصحيحة لتفادي الترخيم الزائد.",
            practicalTip = "دائماً قرّب سمك الكمرة لأقرب 5 أو 10 سم (مثلاً 50، 60، 70 سم) والبلاطة لأقرب 1 أو 2 سم.",
            outputUnit = "سم",
            keywords = listOf("سمك بلاطة", "عمق كمرة", "ترخيم", "مبدئي", "span depth"),
            inputs = listOf(
                InputField(
                    id = "member", label = "نوع العنصر والاستمرارية", defaultValue = "beam_simple",
                    options = listOf(
                        SelectOption("beam_simple", "كمرة بسيطة (L/10)"),
                        SelectOption("beam_one", "كمرة مستمرة طرف (L/12)"),
                        SelectOption("beam_both", "كمرة مستمرة طرفين (L/14)"),
                        SelectOption("cantilever", "كابولي (L/5)"),
                        SelectOption("slab_flat", "فلات سلاب (L/32)")
                    )
                ),
                InputField(id = "span_m", label = "البحر الصافي / الفعّال (L)", unit = "متر", defaultValue = "5.5")
            ),
            calculate = { nums, choices ->
                val lCm = nums.req("span_m") * 100.0
                val divisor = when (choices.choice("member", "beam_simple")) {
                    "beam_one" -> 12.0
                    "beam_both" -> 14.0
                    "cantilever" -> 5.0
                    "slab_flat" -> 32.0
                    else -> 10.0
                }
                val minCm = lCm / divisor
                val practical = if (divisor == 32.0) kotlin.math.ceil(minCm / 2.0) * 2.0 else kotlin.math.ceil(minCm / 5.0) * 5.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أقل عمق / سمك مقترح",
                        primaryValue = format(practical, 0),
                        primaryUnit = "سم",
                        breakdown = listOf(
                            ResultRow("القيمة الحسابية الدقيقة", format(minCm, 1), "سم", true),
                            ResultRow("المعامل المستخدم", "L / ${format(divisor, 0)}", "")
                        ),
                        stepByStep = listOf(
                            "t_min = ${format(lCm, 0)} سم ÷ ${format(divisor, 0)} = ${format(minCm, 1)} سم ← نقرّب للأعلى: ${format(practical, 0)} سم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "str_short_column",
            tradeId = TRADE_ID,
            title = "قدرة تحمّل العمود القصير (ECP)",
            shortDescription = "احسب أقصى حمل أقصى (Pu) يتحمله عمود خرساني قصير حسب أبعاده وتسليحه",
            equationDisplay = "P_u = 0.35 × f_cu × A_c + 0.67 × f_y × A_s  (النتيجة بالنيوتن ثم تُحوّل للطن)",
            variables = listOf(
                "f_cu" to "مقاومة مكعب الخرسانة (25، 30، 35 MPa أو N/mm²)",
                "f_y" to "إجهاد خضوع الحديد (360 أو 400/420 MPa)",
                "نسبة التسليح" to "الأكثر شيوعاً في الأعمدة 1% إلى 2% من مساحة القطاع"
            ),
            explanation = "المعادلة الرسمية للكود المصري للأعمدة القصيرة المعرضة لضغط محوري تقريبي لتقييم أو اختيار قطاع العمود بسرعة.",
            practicalTip = "هذه المعادلة للأعمدة القصيرة فقط بدون عزوم كبيرة؛ يجب التحقق من النحافة (λ) واللامركزية في التصميم النهائي.",
            outputUnit = "طن",
            keywords = listOf("عمود", "قدرة عمود", "خرسانة", "ecp", "pu", "short column"),
            inputs = listOf(
                InputField(id = "b_cm", label = "عرض العمود (b)", unit = "سم", defaultValue = "30"),
                InputField(id = "t_cm", label = "طول العمود (t)", unit = "سم", defaultValue = "60"),
                InputField(id = "fcu", label = "مقاومة الخرسانة (fcu)", unit = "MPa", defaultValue = "30"),
                InputField(id = "fy", label = "إجهاد الحديد (fy)", unit = "MPa", defaultValue = "400"),
                InputField(id = "rho_pct", label = "نسبة التسليح (%)", unit = "%", defaultValue = "1.0")
            ),
            calculate = { nums, _ ->
                val bMm = nums.req("b_cm") * 10.0
                val tMm = nums.req("t_cm") * 10.0
                val fcu = nums.req("fcu")
                val fy = nums.req("fy")
                val rho = nums.req("rho_pct") / 100.0
                val ac = bMm * tMm
                val aSteel = ac * rho
                val puN = 0.35 * fcu * (ac - aSteel) + 0.67 * fy * aSteel
                val puKn = puN / 1000.0
                val puTon = puKn / 9.81
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أقصى حمل تصميمي للعمود (Pu)",
                        primaryValue = format(puTon, 1),
                        primaryUnit = "طن",
                        breakdown = listOf(
                            ResultRow("بالكيلونيوتن", format(puKn, 0), "kN", true),
                            ResultRow("مساحة الخرسانة (Ac)", format(ac / 100.0, 0), "سم²"),
                            ResultRow("مساحة الحديد (As)", format(aSteel / 100.0, 2), "سم²")
                        ),
                        stepByStep = listOf(
                            "Ac = ${format(ac, 0)} مم² | As = ${format(aSteel, 0)} مم²",
                            "Pu = (0.35 × ${format(fcu)} × ${format(ac - aSteel, 0)}) + (0.67 × ${format(fy)} × ${format(aSteel, 0)}) = ${format(puKn, 0)} kN"
                        ),
                        note = "الحمل التشغيلي التقريبي (Working) ≈ ${format(puTon / 1.5, 1)} طن."
                    )
                )
            }
        )
    )
}
