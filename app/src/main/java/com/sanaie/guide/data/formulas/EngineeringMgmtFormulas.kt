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

object EngineeringMgmtFormulas {
    const val TRADE_ID = "engineering_mgmt"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "mgmt_cube_strength",
            tradeId = TRADE_ID,
            title = "اختبار تكسير مكعبات الخرسانة (fcu)",
            shortDescription = "احسب مقاومة الضغط للخرسانة من قراءة الماكينة (kN) وقارنها بالرتبة المطلوبة",
            equationDisplay = "f_cu (MPa) = حمل الكسر (نيوتن) ÷ مساحة المكعب (مم²)",
            variables = listOf(
                "المكعب القياسي" to "15×15×15 سم = مساحة 22,500 مم² (225 سم²)",
                "عمر 7 أيام" to "غالباً يجب أن تحقق 70–75% من رتبة 28 يوم"
            ),
            explanation = "أهم معادلة ضبط جودة (QC) في مرحلة الصب! بمجرد ما يطلع رقم الكسر على ماكينة المعمل، بتحوّله إلى MPa وkg/cm² وتعرف هل الصبة ناجحة ولا لأ.",
            practicalTip = "1 MPa (N/mm²) يساوي تقريباً 10.2 كجم/سم².",
            outputUnit = "MPa",
            keywords = listOf("مكعبات", "تكسير", "ضغط خرسانة", "fcu", "qc", "معمل", "جودة"),
            inputs = listOf(
                InputField(id = "load_kn", label = "حمل الكسر من الماكينة", unit = "kN", defaultValue = "720"),
                InputField(id = "side_cm", label = "طول ضلع المكعب", unit = "سم", defaultValue = "15", hint = "القياسي 15 سم"),
                InputField(id = "target_mpa", label = "الرتبة التصميمية (28 يوم)", unit = "MPa", defaultValue = "30"),
                InputField(
                    id = "age", label = "عمر المكعب", defaultValue = "28",
                    options = listOf(
                        SelectOption("7", "7 أيام (الهدف 75%)"),
                        SelectOption("28", "28 يوم (الهدف 100%)")
                    )
                )
            ),
            calculate = { nums, choices ->
                val loadKn = nums.req("load_kn")
                val sideMm = nums.req("side_cm") * 10.0
                val target = nums.req("target_mpa")
                val age = choices.choice("age", "28").toInt()
                val areaMm2 = sideMm * sideMm
                val mpa = (loadKn * 1000.0) / areaMm2
                val kgCm2 = mpa * 10.197
                val pct = (mpa / target) * 100.0
                val expectedPct = if (age == 7) 75.0 else 100.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مقاومة الضغط المحققة (fcu)",
                        primaryValue = format(mpa, 2),
                        primaryUnit = "MPa (N/mm²)",
                        breakdown = listOf(
                            ResultRow("بوحدة كجم/سم²", format(kgCm2, 1), "كجم/سم²", true),
                            ResultRow("النسبة من الرتبة المطلوبة", "${format(pct, 1)}%", "(المطلوب $expectedPct%)", true),
                            ResultRow("مساحة سطح المكعب", format(areaMm2 / 100.0, 0), "سم²")
                        ),
                        stepByStep = listOf(
                            "المساحة = ${format(sideMm, 0)} × ${format(sideMm, 0)} = ${format(areaMm2, 0)} مم²",
                            "f_cu = (${format(loadKn, 0)} × 1000) ÷ ${format(areaMm2, 0)} = ${format(mpa, 2)} MPa"
                        ),
                        warning = if (pct < expectedPct) "تنبيه: النتيجة أقل من النسبة المطلوبة عند عمر $age يوم! راجع تقرير المعمل ومهندس الجودة." else null,
                        note = if (pct >= expectedPct) "مطابق: نتيجة المكعب تحقق النسبة المطلوبة عند عمر $age يوم." else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mgmt_wc_ratio",
            tradeId = TRADE_ID,
            title = "نسبة الماء للأسمنت (w/c Ratio)",
            shortDescription = "احسب كمية الماء المثالية للخلطة أو راجع النسبة الفعلية للخرسانة",
            equationDisplay = "w/c = وزن الماء (كجم أو لتر) ÷ وزن الأسمنت (كجم)",
            variables = listOf(
                "النسبة المثالية" to "الخرسانة العادية 0.50–0.55، المسلحة المعرّضة للرطوبة 0.40–0.45"
            ),
            explanation = "نسبة الماء للأسمنت هي العامل الأول في قوة وديمومة الخرسانة؛ كل ما زادت عن 0.55 بتضعف المقاومة وتزيد الانكماش والشروخ.",
            practicalTip = "لتحسين التشغيلية بدون زيادة الماء، استخدم المضافات الملدّنة (Superplasticizers).",
            outputUnit = "لتر",
            keywords = listOf("نسبة ماء", "اسمنت", "wc", "خلطة", "مقاومة", "جودة"),
            inputs = listOf(
                InputField(id = "cement_kg", label = "وزن الأسمنت في المتر³", unit = "كجم", defaultValue = "350", hint = "7 شكائر = 350 كجم"),
                InputField(id = "wc", label = "نسبة الماء للأسمنت المطلوبة", unit = "", defaultValue = "0.45", hint = "عادة من 0.40 إلى 0.55")
            ),
            calculate = { nums, _ ->
                val cement = nums.req("cement_kg")
                val wc = nums.req("wc")
                val waterL = cement * wc
                val perBag = 50.0 * wc
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "كمية الماء المطلوبة لكل م³",
                        primaryValue = format(waterL, 1),
                        primaryUnit = "لتر / م³",
                        breakdown = listOf(
                            ResultRow("كمية الماء لكل شكارة (50 كجم)", format(perBag, 1), "لتر/شكارة", true)
                        ),
                        stepByStep = listOf(
                            "الماء = ${format(cement, 0)} × ${format(wc, 2)} = ${format(waterL, 1)} لتر"
                        ),
                        warning = if (wc > 0.55) "تحذير: نسبة w/c عالية جداً وتُضعف مقاومة وديمومة الخرسانة!" else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mgmt_formwork_area",
            tradeId = TRADE_ID,
            title = "حصر مساحة الشدات الخشبية (النجارة المسلحة)",
            shortDescription = "احسب أمتار الشدة المسطحة (m²) لقاعدة أو عمود أو كمرة لأعمال المستخلص",
            equationDisplay = "عمود: 2×(b+t)×H  |  كمرة: (b + 2×(h−t_slab))×L  |  قاعدة: 2×(B+L)×h",
            variables = listOf(
                "b, t, L" to "أبعاد القطاع بالمتر",
                "h − t_slab" to "سقوط الكمرة أسفل البلاطة"
            ),
            explanation = "مهندس المكتب الفني بيحتاج حصر النجارة المسلحة بدقة لتسعير البند أو مراجعة مقاول الباطن في المستخلص.",
            practicalTip = "في بعض العقود يتم حصر النجارة بالمتر المكعب خرسانة وليس بالمتر المربع شدة، راجع توصيف البند.",
            outputUnit = "م²",
            keywords = listOf("شدة", "نجارة مسلحة", "قوالب", "formwork", "حصر", "مكتب فني"),
            inputs = listOf(
                InputField(
                    id = "member", label = "نوع العنصر الإنشائي", defaultValue = "column",
                    options = listOf(
                        SelectOption("column", "عمود"),
                        SelectOption("beam", "كمرة (قاع + جانبين)"),
                        SelectOption("footing", "قاعدة منفصلة (جوانب)")
                    )
                ),
                InputField(id = "b_cm", label = "العرض (b أو B)", unit = "سم", defaultValue = "30"),
                InputField(id = "h_cm", label = "الطول أو السقوط (t أو h)", unit = "سم", defaultValue = "60"),
                InputField(id = "len_m", label = "الارتفاع أو طول العنصر", unit = "متر", defaultValue = "3.0"),
                InputField(id = "count", label = "عدد العناصر المتماثلة", unit = "عنصر", defaultValue = "10", isInteger = true)
            ),
            calculate = { nums, choices ->
                val b = nums.req("b_cm") / 100.0
                val h = nums.req("h_cm") / 100.0
                val len = nums.req("len_m")
                val c = nums.req("count")
                val member = choices.choice("member", "column")
                val singleArea = when (member) {
                    "beam" -> (b + 2.0 * h) * len
                    "footing" -> 2.0 * (b + len) * h
                    else -> 2.0 * (b + h) * len
                }
                val total = singleArea * c
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي مساحة الشدات الخشبية",
                        primaryValue = format(total, 2),
                        primaryUnit = "م²",
                        breakdown = listOf(
                            ResultRow("مساحة العنصر الواحد", format(singleArea, 2), "م²", true)
                        ),
                        stepByStep = listOf(
                            when (member) {
                                "beam" -> "مساحة الكمرة = (${format(b, 2)} + 2×${format(h, 2)}) × ${format(len)} = ${format(singleArea, 2)} م²"
                                "footing" -> "جوانب القاعدة = 2×(${format(b, 2)} + ${format(len)}) × ${format(h, 2)} = ${format(singleArea, 2)} م²"
                                else -> "محيط العمود × الارتفاع = 2×(${format(b, 2)} + ${format(h, 2)}) × ${format(len)} = ${format(singleArea, 2)} م²"
                            },
                            "الإجمالي = ${format(singleArea, 2)} × ${format(c, 0)} = ${format(total, 2)} م²"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mgmt_activity_duration",
            tradeId = TRADE_ID,
            title = "مدة تنفيذ النشاط وعدد الفِرَق (الجدول الزمني)",
            shortDescription = "احسب عدد أيام العمل المطلوبة لإنهاء بند حسب الكمية ومعدل الإنتاجية",
            equationDisplay = "المدة (يوم) = ⌈إجمالي الكمية ÷ (عدد الفرق × إنتاجية الفرقة يومياً)⌉",
            variables = listOf(
                "إنتاجية الفرقة" to "مثلاً: فرقة محارة 25–35 م²/يوم، فرقة مباني 10–15 م²/يوم، فرقة سيراميك 20–30 م²/يوم"
            ),
            explanation = "أساسية لمهندس التخطيط (Planning) لإعداد البرنامج الزمني أو حساب عدد العمال المطلوب لضغط مدة البند.",
            practicalTip = "راعِ أيام الإجازات والطقس وفترة شك/فك الشدات عند وضع المدة في جدول Primavera أو MS Project.",
            outputUnit = "يوم",
            keywords = listOf("مدة", "جدول زمني", "إنتاجية", "عمالة", "planning", "تخطيط"),
            inputs = listOf(
                InputField(id = "qty", label = "إجمالي كمية البند", unit = "وحدة", defaultValue = "600"),
                InputField(id = "crews", label = "عدد الفرق / المعدات", unit = "فرقة", defaultValue = "3"),
                InputField(id = "prod", label = "إنتاجية الفرقة في اليوم", unit = "وحدة/يوم", defaultValue = "25")
            ),
            calculate = { nums, _ ->
                val qty = nums.req("qty")
                val crews = nums.req("crews")
                val prod = nums.req("prod")
                val exact = qty / (crews * prod)
                val days = ceil(exact).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مدة التنفيذ المطلوبة",
                        primaryValue = "$days",
                        primaryUnit = "يوم عمل",
                        breakdown = listOf(
                            ResultRow("الإنتاجية اليومية الكلية", format(crews * prod, 1), "وحدة/يوم", true),
                            ResultRow("المدة الحسابية الدقيقة", format(exact, 2), "يوم")
                        ),
                        stepByStep = listOf(
                            "المدة = ${format(qty)} ÷ (${format(crews)} × ${format(prod)}) = ${format(exact, 2)} ← نقرّب للأعلى: $days يوم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mgmt_cpm_float",
            tradeId = TRADE_ID,
            title = "المسار الحرج والسماحية الكلية (CPM Float)",
            shortDescription = "احسب مدة النشاط والسماحية (Total Float) لمعرفة إن كان النشاط حرجاً",
            equationDisplay = "TF = LS − ES = LF − EF   (إذا كان TF = 0 فالنشاط على المسار الحرج)",
            variables = listOf(
                "ES / EF" to "البداية والنهاية المبكرة (Early Start / Finish)",
                "LS / LF" to "البداية والنهاية المتأخرة (Late Start / Finish)"
            ),
            explanation = "يساعد مهندس التخطيط على تحديد الأنشطة التي لا تقبل أي تأخير حتى لا يتأخر موعد تسليم المشروع بالكامل.",
            practicalTip = "أي نشاط له Total Float ≤ 0 يُعتبر نشاطاً حرجاً (Critical Activity) ويجب متابعته يومياً.",
            outputUnit = "يوم",
            keywords = listOf("مسار حرج", "سماحية", "cpm", "float", "تخطيط", "جدول زمني"),
            inputs = listOf(
                InputField(id = "es", label = "البداية المبكرة (ES)", unit = "يوم", defaultValue = "10", allowZero = true),
                InputField(id = "dur", label = "مدة النشاط (Duration)", unit = "يوم", defaultValue = "6"),
                InputField(id = "lf", label = "النهاية المتأخرة (LF)", unit = "يوم", defaultValue = "20", allowZero = true)
            ),
            calculate = { nums, _ ->
                val es = nums.req("es", 0.0)
                val dur = nums.req("dur")
                val lf = nums.req("lf", 0.0)
                val ef = es + dur
                val ls = lf - dur
                val tf = lf - ef
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "السماحية الكلية (Total Float)",
                        primaryValue = format(tf, 0),
                        primaryUnit = "يوم",
                        breakdown = listOf(
                            ResultRow("النهاية المبكرة (EF)", format(ef, 0), "يوم"),
                            ResultRow("البداية المتأخرة (LS)", format(ls, 0), "يوم"),
                            ResultRow("الحالة", if (tf <= 0.0) "نشاط حرج (Critical)" else "نشاط غير حرج", "", true)
                        ),
                        stepByStep = listOf(
                            "EF = ES + Dur = ${format(es, 0)} + ${format(dur, 0)} = ${format(ef, 0)}",
                            "LS = LF − Dur = ${format(lf, 0)} − ${format(dur, 0)} = ${format(ls, 0)}",
                            "TF = LF − EF = ${format(lf, 0)} − ${format(ef, 0)} = ${format(tf, 0)} يوم"
                        ),
                        warning = if (tf < 0.0) "النشاط متأخر عن الجدول الزمني بمقدار ${format(-tf, 0)} يوم!" else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mgmt_evm",
            tradeId = TRADE_ID,
            title = "تحليل القيمة المكتسبة (EVM: CPI, SPI, EAC)",
            shortDescription = "قيّم أداء المشروع من حيث التكلفة والزمن وتوقع التكلفة النهائية عند الإنجاز",
            equationDisplay = "CPI = EV ÷ AC  |  SPI = EV ÷ PV  |  EAC = BAC ÷ CPI",
            variables = listOf(
                "PV" to "القيمة المخططة حتى اليوم (Planned Value)",
                "EV" to "القيمة المكتسبة للأعمال المنفذة فعلياً (Earned Value)",
                "AC" to "التكلفة الفعلية المصروفة (Actual Cost)",
                "BAC" to "الميزانية الكلية للمشروع (Budget at Completion)"
            ),
            explanation = "المعادلة العالمية لإدارة المشاريع (PMP) لمعرفة في لحظة: هل المشروع سابق ولا متأخر؟ وداخل الميزانية ولا متعدّيها؟",
            practicalTip = "إذا كان CPI أو SPI أكبر من 1.0 فالأداء ممتاز، وإذا كان أقل من 1.0 فهناك تجاوز تكلفة أو تأخير زمني.",
            outputUnit = "",
            keywords = listOf("evm", "cpi", "spi", "eac", "إدارة مشاريع", "تكلفة", "pmp"),
            inputs = listOf(
                InputField(id = "pv", label = "القيمة المخططة (PV)", unit = "ألف/عملة", defaultValue = "500"),
                InputField(id = "ev", label = "القيمة المكتسبة (EV)", unit = "ألف/عملة", defaultValue = "450"),
                InputField(id = "ac", label = "التكلفة الفعلية (AC)", unit = "ألف/عملة", defaultValue = "480"),
                InputField(id = "bac", label = "الميزانية الكلية (BAC)", unit = "ألف/عملة", defaultValue = "1000")
            ),
            calculate = { nums, _ ->
                val pv = nums.req("pv")
                val ev = nums.req("ev")
                val ac = nums.req("ac")
                val bac = nums.req("bac")
                val cpi = ev / ac
                val spi = ev / pv
                val cv = ev - ac
                val sv = ev - pv
                val eac = bac / cpi
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مؤشر كفاءة التكلفة (CPI)",
                        primaryValue = format(cpi, 2),
                        primaryUnit = if (cpi >= 1.0) "(ضمن الميزانية)" else "(تجاوز تكلفة)",
                        breakdown = listOf(
                            ResultRow("مؤشر الجدول الزمني (SPI)", format(spi, 2), if (spi >= 1.0) "سابق/مطابق" else "متأخر", true),
                            ResultRow("التكلفة المتوقعة عند الإنجاز (EAC)", format(eac, 1), "", true),
                            ResultRow("انحراف التكلفة (CV = EV−AC)", format(cv, 1), ""),
                            ResultRow("انحراف الزمن (SV = EV−PV)", format(sv, 1), "")
                        ),
                        stepByStep = listOf(
                            "CPI = ${format(ev)} ÷ ${format(ac)} = ${format(cpi, 2)} | SPI = ${format(ev)} ÷ ${format(pv)} = ${format(spi, 2)}",
                            "EAC = ${format(bac)} ÷ ${format(cpi, 2)} = ${format(eac, 1)}"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "mgmt_ipc_billing",
            tradeId = TRADE_ID,
            title = "حساب المستخلص وصافي الدفع (IPC)",
            shortDescription = "احسب صافي قيمة المستخلص بعد خصم ضمان الأعمال والدفعة المقدمة والضرائب",
            equationDisplay = "الصافي = الإجمالي − ضمان الأعمال − استرداد الدفعة المقدمة − الخصومات + الضريبة",
            variables = listOf(
                "ضمان الأعمال (Retention)" to "غالباً 5% أو 10% تُحتجز حتى الاستلام الابتدائي والنهائي",
                "الدفعة المقدمة" to "تُسترد بنفس نسبة الدفعة المقدمة من كل مستخلص"
            ),
            explanation = "معادلة المكتب الفني الأساسية لمراجعة المستخلصات الجارية والختامية بدقة قبل اعتمادها للصرف.",
            practicalTip = "تأكد من عدم خصم الدفعة المقدمة بأكملها إذا لم تصل قيمة الأعمال المنفذة بعد إلى إجمالي العقد.",
            outputUnit = "جنيه",
            keywords = listOf("مستخلص", "مكتب فني", "صافي", "ضمان أعمال", "ضريبة", "ipc"),
            inputs = listOf(
                InputField(id = "gross", label = "إجمالي قيمة الأعمال بالمستخلص", unit = "جنيه", defaultValue = "500000"),
                InputField(id = "retention_pct", label = "نسبة ضمان الأعمال (Retention)", unit = "%", defaultValue = "5", allowZero = true),
                InputField(id = "advance_pct", label = "نسبة استرداد الدفعة المقدمة", unit = "%", defaultValue = "10", allowZero = true),
                InputField(id = "wht_pct", label = "ضريبة خصم وإضافة / استقطاعات", unit = "%", defaultValue = "1", allowZero = true),
                InputField(id = "prev_paid", label = "سابق صرفه (اختياري)", unit = "جنيه", defaultValue = "0", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val gross = nums.req("gross")
                val ret = gross * (nums.req("retention_pct", 0.0) / 100.0)
                val adv = gross * (nums.req("advance_pct", 0.0) / 100.0)
                val wht = gross * (nums.req("wht_pct", 0.0) / 100.0)
                val prev = nums.req("prev_paid", 0.0)
                val net = gross - ret - adv - wht - prev
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "صافي المستحق للصرف",
                        primaryValue = format(net, 0),
                        primaryUnit = "جنيه",
                        breakdown = listOf(
                            ResultRow("استقطاع ضمان الأعمال", "−${format(ret, 0)}", "جنيه"),
                            ResultRow("استرداد الدفعة المقدمة", "−${format(adv, 0)}", "جنيه"),
                            ResultRow("خصم ضرائب / استقطاعات", "−${format(wht, 0)}", "جنيه"),
                            ResultRow("سابق صرفه", "−${format(prev, 0)}", "جنيه")
                        ),
                        stepByStep = listOf(
                            "إجمالي الاستقطاعات = ${format(ret + adv + wht + prev, 0)}",
                            "الصافي = ${format(gross, 0)} − ${format(ret + adv + wht + prev, 0)} = ${format(net, 0)}"
                        )
                    )
                )
            }
        )
    )
}
