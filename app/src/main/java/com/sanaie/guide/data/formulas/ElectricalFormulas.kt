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
import kotlin.math.sqrt

object ElectricalFormulas {
    const val TRADE_ID = "electrical"

    private val standardSizes = listOf(1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0, 35.0, 50.0, 70.0, 95.0, 120.0)
    private val ampCapacityCopper = mapOf(
        1.5 to 15.0, 2.5 to 21.0, 4.0 to 28.0, 6.0 to 36.0, 10.0 to 50.0,
        16.0 to 68.0, 25.0 to 89.0, 35.0 to 110.0, 50.0 to 134.0,
        70.0 to 171.0, 95.0 to 207.0, 120.0 to 239.0
    )
    private val standardBreakers = listOf(6, 10, 16, 20, 25, 32, 40, 50, 63, 80, 100, 125, 160, 200, 250)

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "elec_ohm_law",
            tradeId = TRADE_ID,
            title = "قانون أوم (الفولت والأمبير والمقاومة)",
            shortDescription = "احسب الجهد أو التيار أو المقاومة والقدرة لأي دائرة كهربائية",
            equationDisplay = "V = I × R  |  I = V ÷ R  |  R = V ÷ I  |  P = V × I",
            variables = listOf(
                "V" to "الجهد الكهربائي بوحدة الفولت (V)",
                "I" to "شدة التيار بوحدة الأمبير (A)",
                "R" to "المقاومة الكهربائية بوحدة الأوم (Ω)",
                "P" to "القدرة الكهربائية بوحدة الوات (W)"
            ),
            explanation = "قانون أوم هو أساس كل شغل الكهرباء؛ لو عرفت أي قيمتين من الجهد أو التيار أو المقاومة تقدر تحسب القيمة التالتة ومعاها القدرة بالوات مباشرة.",
            practicalTip = "في البيوت بمصر الجهد السنجل فاز غالباً 220 فولت، ولو الجهد نزل عن 200 فولت بتسخن المواتير والكمبروسور بسرعة.",
            outputUnit = "",
            keywords = listOf("أوم", "فولت", "أمبير", "مقاومة", "جهد", "تيار", "ohm"),
            inputs = listOf(
                InputField(
                    id = "mode",
                    label = "عايز تحسب إيه؟",
                    defaultValue = "current",
                    options = listOf(
                        SelectOption("current", "التيار (A)"),
                        SelectOption("voltage", "الجهد (V)"),
                        SelectOption("resistance", "المقاومة (Ω)")
                    )
                ),
                InputField(
                    id = "voltage", label = "الجهد (V)", unit = "فولت",
                    defaultValue = "220", hint = "مثال: 220",
                    visibleWhen = { it["mode"] != "voltage" }
                ),
                InputField(
                    id = "current", label = "شدة التيار (I)", unit = "أمبير",
                    defaultValue = "10", hint = "مثال: 10",
                    visibleWhen = { it["mode"] != "current" }
                ),
                InputField(
                    id = "resistance", label = "المقاومة (R)", unit = "أوم",
                    defaultValue = "22", hint = "مثال: 22",
                    visibleWhen = { it["mode"] != "resistance" }
                )
            ),
            calculate = { nums, choices ->
                when (choices.choice("mode", "current")) {
                    "voltage" -> {
                        val i = nums.req("current")
                        val r = nums.req("resistance")
                        val v = i * r
                        val p = v * i
                        CalculationOutput.Success(
                            CalculationResult(
                                primaryLabel = "الجهد الكهربائي (V)",
                                primaryValue = format(v),
                                primaryUnit = "فولت",
                                breakdown = listOf(
                                    ResultRow("القدرة (P = V × I)", format(p), "وات", true),
                                    ResultRow("القدرة بالكيلووات", format(p / 1000.0, 3), "kW")
                                ),
                                stepByStep = listOf(
                                    "V = I × R = ${format(i)} × ${format(r)} = ${format(v)} فولت",
                                    "P = V × I = ${format(v)} × ${format(i)} = ${format(p)} وات"
                                )
                            )
                        )
                    }
                    "resistance" -> {
                        val v = nums.req("voltage")
                        val i = nums.req("current")
                        if (i == 0.0) return@FormulaDefinition CalculationOutput.Error("شدة التيار لا يمكن أن تساوي صفر.")
                        val r = v / i
                        val p = v * i
                        CalculationOutput.Success(
                            CalculationResult(
                                primaryLabel = "المقاومة الكهربائية (R)",
                                primaryValue = format(r),
                                primaryUnit = "أوم (Ω)",
                                breakdown = listOf(
                                    ResultRow("القدرة (P = V × I)", format(p), "وات", true),
                                    ResultRow("القدرة بالكيلووات", format(p / 1000.0, 3), "kW")
                                ),
                                stepByStep = listOf(
                                    "R = V ÷ I = ${format(v)} ÷ ${format(i)} = ${format(r)} أوم",
                                    "P = V × I = ${format(v)} × ${format(i)} = ${format(p)} وات"
                                )
                            )
                        )
                    }
                    else -> {
                        val v = nums.req("voltage")
                        val r = nums.req("resistance")
                        if (r == 0.0) return@FormulaDefinition CalculationOutput.Error("المقاومة لا يمكن أن تساوي صفر.")
                        val i = v / r
                        val p = v * i
                        CalculationOutput.Success(
                            CalculationResult(
                                primaryLabel = "شدة التيار (I)",
                                primaryValue = format(i),
                                primaryUnit = "أمبير",
                                breakdown = listOf(
                                    ResultRow("القدرة (P = V × I)", format(p), "وات", true),
                                    ResultRow("القدرة بالكيلووات", format(p / 1000.0, 3), "kW")
                                ),
                                stepByStep = listOf(
                                    "I = V ÷ R = ${format(v)} ÷ ${format(r)} = ${format(i)} أمبير",
                                    "P = V × I = ${format(v)} × ${format(i)} = ${format(p)} وات"
                                )
                            )
                        )
                    }
                }
            }
        ),

        FormulaDefinition(
            id = "elec_power_amp",
            tradeId = TRADE_ID,
            title = "حساب الأمبير من القدرة (سنجل و3 فاز)",
            shortDescription = "حوّل قدرة الجهاز أو اللوحة من وات/كيلووات إلى أمبير فعلي",
            equationDisplay = "سنجل فاز: I = P ÷ (V × cosφ)  |  3 فاز: I = P ÷ (√3 × V × cosφ)",
            variables = listOf(
                "P" to "القدرة بالوات (الكيلووات × 1000)",
                "V" to "الجهد (220V للسنجل أو 380V للـ 3 فاز)",
                "cosφ" to "معامل القدرة (0.8 للمواتير والتكييفات، و1 للسخانات والمقاومات)"
            ),
            explanation = "دي أهم معادلة للكهربائي عشان تعرف الحمل بيسحب كام أمبير قبل ما تختار السلك والمفتاح الأوتوماتيك. في الـ 3 فاز بنقسم على جذر 3 (1.732) لأن الحمل بيتوزع على تلات فازات.",
            practicalTip = "السخانات والدفايات معامل قدرتها 1.0، لكن المواتير والتكييفات استخدم 0.8 أو 0.85 علشان تبقى في الأمان.",
            outputUnit = "أمبير",
            keywords = listOf("أمبير", "قدرة", "وات", "كيلووات", "سنجل فاز", "3 فاز", "معامل قدرة"),
            inputs = listOf(
                InputField(
                    id = "phase", label = "نوع التغذية", defaultValue = "1",
                    options = listOf(
                        SelectOption("1", "سنجل فاز (220V)"),
                        SelectOption("3", "3 فاز (380V)")
                    )
                ),
                InputField(id = "power_w", label = "القدرة الكهربائية", unit = "وات", defaultValue = "3500", hint = "مثال: 3500"),
                InputField(id = "voltage", label = "الجهد الكهربائي", unit = "فولت", defaultValue = "220", hint = "220 أو 380"),
                InputField(id = "pf", label = "معامل القدرة (cosφ)", unit = "", defaultValue = "0.85", hint = "من 0.5 إلى 1.0")
            ),
            calculate = { nums, choices ->
                val phase = choices.choice("phase", "1")
                val p = nums.req("power_w")
                val v = nums.req("voltage")
                val pf = nums.req("pf")
                if (pf <= 0.0 || pf > 1.0) return@FormulaDefinition CalculationOutput.Error("معامل القدرة يجب أن يكون بين 0.1 و 1.0")
                val factor = if (phase == "3") sqrt(3.0) else 1.0
                val amp = p / (factor * v * pf)
                val recommendedBreaker = standardBreakers.firstOrNull { it >= amp * 1.25 } ?: standardBreakers.last()
                val recommendedWire = standardSizes.firstOrNull { (ampCapacityCopper[it] ?: 0.0) >= recommendedBreaker } ?: standardSizes.last()

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "شدة التيار المسحوب",
                        primaryValue = format(amp),
                        primaryUnit = "أمبير",
                        breakdown = listOf(
                            ResultRow("القدرة الظاهرية", format(p / pf), "VA"),
                            ResultRow("القدرة بالكيلووات", format(p / 1000.0, 2), "kW"),
                            ResultRow("المفتاح الأوتوماتيك المقترح", "$recommendedBreaker", "أمبير", true),
                            ResultRow("مقطع سلك النحاس التقريبي", format(recommendedWire, 1), "مم²")
                        ),
                        stepByStep = listOf(
                            if (phase == "3") "معامل 3 فاز = √3 = 1.732" else "نظام سنجل فاز: معامل = 1",
                            "I = ${format(p)} ÷ (${format(factor, 3)} × ${format(v)} × ${format(pf)}) = ${format(amp)} أمبير",
                            "مع هامش أمان 25%: ${format(amp * 1.25)} أمبير ← أقرب قاطع قياسي $recommendedBreaker أمبير"
                        ),
                        note = "اختيار السلك النهائي يتأثر بطول الخط ودرجة الحرارة وطريقة التمديد (مواسير/حامل كابلات)."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "elec_wire_vdrop",
            tradeId = TRADE_ID,
            title = "حساب مقطع السلك وهبوط الجهد",
            shortDescription = "اختيار مقطع سلك نحاس أو ألمنيوم والتأكد من إن هبوط الجهد في الحد المسموح",
            equationDisplay = "ΔV = (k × I × L × ρ) ÷ A   (ρ نحاس = 0.0175، ألمنيوم = 0.0285)",
            variables = listOf(
                "ΔV" to "هبوط الجهد بالفولت",
                "I" to "شدة التيار بالأمبير",
                "L" to "طول المسار من اللوحة للحمل بالمتر (اتجاه واحد)",
                "A" to "مساحة مقطع السلك بالمم²",
                "k" to "2 للسنجل فاز (ذهاب وعودة)، √3 للـ 3 فاز"
            ),
            explanation = "كل ما طول السلك زاد أو الحمل كبر، الجهد بيقل في آخر الخط. الكود الكهربائي بيوصي إن هبوط الجهد مايزيدش عن 3% للإضاءة و5% لباقي الأحمال عشان الأجهزة ماتسخنش.",
            practicalTip = "لو طلع هبوط الجهد أعلى من 3%، كبّر السلك درجة واحدة وراجع النتيجة تاني خصوصاً مع الطلمبات والتكييفات البعيدة عن اللوحة.",
            outputUnit = "مم²",
            keywords = listOf("سلك", "أسلاك", "كابل", "مقطع", "هبوط جهد", "فولت دروب", "نحاس", "ألمنيوم"),
            inputs = listOf(
                InputField(
                    id = "phase", label = "نوع التغذية", defaultValue = "1",
                    options = listOf(SelectOption("1", "سنجل فاز"), SelectOption("3", "3 فاز"))
                ),
                InputField(
                    id = "material", label = "نوع المعدن", defaultValue = "copper",
                    options = listOf(SelectOption("copper", "نحاس"), SelectOption("aluminum", "ألمنيوم"))
                ),
                InputField(id = "current", label = "التيار (الأمبير)", unit = "أمبير", defaultValue = "16", hint = "مثال: 16"),
                InputField(id = "length", label = "طول الخط (اتجاه واحد)", unit = "متر", defaultValue = "25", hint = "مثال: 25"),
                InputField(id = "voltage", label = "جهد الشبكة", unit = "فولت", defaultValue = "220", hint = "220 أو 380"),
                InputField(id = "max_drop_pct", label = "أقصى هبوط جهد مسموح", unit = "%", defaultValue = "3", hint = "عادة 3% أو 5%")
            ),
            calculate = { nums, choices ->
                val phase = choices.choice("phase", "1")
                val material = choices.choice("material", "copper")
                val current = nums.req("current")
                val length = nums.req("length")
                val voltage = nums.req("voltage")
                val maxPct = nums.req("max_drop_pct")

                val rho = if (material == "copper") 0.0175 else 0.0285
                val k = if (phase == "3") sqrt(3.0) else 2.0
                val maxDropV = voltage * (maxPct / 100.0)
                val minArea = (k * current * length * rho) / maxDropV

                val byAmpacity = if (material == "copper") {
                    standardSizes.firstOrNull { (ampCapacityCopper[it] ?: 0.0) >= current } ?: standardSizes.last()
                } else {
                    standardSizes.firstOrNull { (ampCapacityCopper[it] ?: 0.0) * 0.78 >= current } ?: standardSizes.last()
                }
                val selectedByDrop = standardSizes.firstOrNull { it >= minArea } ?: standardSizes.last()
                val recommended = maxOf(selectedByDrop, byAmpacity)
                val actualDropV = (k * current * length * rho) / recommended
                val actualDropPct = (actualDropV / voltage) * 100.0
                val endVoltage = voltage - actualDropV

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مقطع السلك القياسي المناسب",
                        primaryValue = format(recommended, 1),
                        primaryUnit = "مم²",
                        breakdown = listOf(
                            ResultRow("أقل مقطع لهبوط الجهد", format(minArea, 2), "مم²"),
                            ResultRow("هبوط الجهد الفعلي", "${format(actualDropV, 2)} V (${format(actualDropPct, 2)}%)", "", true),
                            ResultRow("الجهد الواصل للحمل", format(endVoltage, 1), "فولت"),
                            ResultRow("المقطع المطلوب لتحمّل التيار", format(byAmpacity, 1), "مم²")
                        ),
                        stepByStep = listOf(
                            "أقصى هبوط جهد مسموح = ${format(voltage)} × ${format(maxPct)}% = ${format(maxDropV)} فولت",
                            "المقطع النظري A = (${format(k, 3)} × ${format(current)} × ${format(length)} × $rho) ÷ ${format(maxDropV)} = ${format(minArea, 2)} مم²",
                            "بعد مقارنة التحمل الحراري للتيار وهبوط الجهد نختار: ${format(recommended, 1)} مم²"
                        ),
                        warning = if (actualDropPct > 5.0) "تحذير: هبوط الجهد أعلى من 5% حتى مع أكبر مقطع قياسي هنا، قلّل طول الكابل أو استخدم تغذية أقرب." else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "elec_breaker_size",
            tradeId = TRADE_ID,
            title = "اختيار القاطع الأوتوماتيك (المفتاح)",
            shortDescription = "احسب الأمبير المناسب للقاطع مع معامل الأمان للأحمال المستمرة",
            equationDisplay = "قاطع الحمل = تيار الحمل × 1.25  (أو من الوات ÷ الفولت × 1.25)",
            variables = listOf(
                "تيار الحمل" to "شدة التيار بالأمبير أثناء التشغيل الطبيعي",
                "1.25" to "معامل أمان 25% لمنع فصل القاطع بسبب السخونة"
            ),
            explanation = "القاطع الأوتوماتيك وظيفته يحمي السلك مش الجهاز بس. بنضرب تيار الحمل الفعلي في 1.25 ونختار أقرب قيمة قياسية متوفرة في السوق (6، 10، 16، 20، 25، 32، 40، 50، 63 أمبير).",
            practicalTip = "ماينفعش تركّب قاطع أكبر من تحمل السلك نفسه؛ مثلاً سلك 2.5 مم نحاس أقصى قاطع آمن معاه غالباً 16 أو 20 أمبير.",
            outputUnit = "أمبير",
            keywords = listOf("قاطع", "أوتوماتيك", "مفتاح", "بريكر", "حماية", "لوحة"),
            inputs = listOf(
                InputField(id = "power_w", label = "إجمالي قدرة الأحمال", unit = "وات", defaultValue = "2800", hint = "مثال: 2800"),
                InputField(id = "voltage", label = "الجهد الكهربائي", unit = "فولت", defaultValue = "220", hint = "220 أو 380"),
                InputField(id = "safety", label = "معامل الأمان", unit = "", defaultValue = "1.25", hint = "عادة 1.25")
            ),
            calculate = { nums, _ ->
                val p = nums.req("power_w")
                val v = nums.req("voltage")
                val safety = nums.req("safety")
                val loadAmp = p / v
                val requiredAmp = loadAmp * safety
                val breaker = standardBreakers.firstOrNull { it >= requiredAmp } ?: standardBreakers.last()
                val suggestedWire = standardSizes.firstOrNull { (ampCapacityCopper[it] ?: 0.0) >= breaker } ?: standardSizes.last()

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "القاطع القياسي المقترح",
                        primaryValue = "$breaker",
                        primaryUnit = "أمبير",
                        breakdown = listOf(
                            ResultRow("تيار الحمل الفعلي", format(loadAmp, 2), "أمبير"),
                            ResultRow("بعد معامل الأمان", format(requiredAmp, 2), "أمبير"),
                            ResultRow("أقل سلك نحاس متوافق", format(suggestedWire, 1), "مم²", true)
                        ),
                        stepByStep = listOf(
                            "تيار الحمل = ${format(p)} ÷ ${format(v)} = ${format(loadAmp)} أمبير",
                            "التيار مع الأمان = ${format(loadAmp)} × ${format(safety)} = ${format(requiredAmp)} أمبير",
                            "أقرب قاطع قياسي أعلى = $breaker أمبير"
                        ),
                        note = "للأحمال الحثية (مواتير ذات تيار بدء عالي) يُفضّل منحنى فصل Type C."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "elec_consumption_cost",
            tradeId = TRADE_ID,
            title = "حساب استهلاك الكهرباء والتكلفة الشهرية",
            shortDescription = "احسب الجهاز بيستهلك كام كيلووات ساعة في اليوم والشهر وكام جنيه",
            equationDisplay = "kWh = (القدرة بالوات × ساعات التشغيل × الأيام) ÷ 1000",
            variables = listOf(
                "القدرة بالوات" to "مكتوبة على استيكر الجهاز (أو الأمبير × 220)",
                "ساعات التشغيل" to "متوسط ساعات تشغيل الجهاز يومياً",
                "سعر الكيلووات" to "سعر الشريحة اللي العميل عليها"
            ),
            explanation = "المعادلة دي بتفيدك لما العميل يسألك السخان أو التكييف أو الكشافات هتسحب كهرباء كام في الشهر، عشان تقسمها بالضبط وتدي له رقم حقيقي.",
            practicalTip = "التكييف الإنفرتر أو الثلاجة مش شغالين بكامل قدرتهم طول الوقت؛ اضرب ساعات التشغيل في 0.6 إلى 0.7 للتقريب العملي.",
            outputUnit = "kWh",
            keywords = listOf("استهلاك", "فاتورة", "كيلووات", "تكلفة", "سعر", "عداد"),
            inputs = listOf(
                InputField(id = "power_w", label = "قدرة الجهاز", unit = "وات", defaultValue = "1500", hint = "مثال: 1500"),
                InputField(id = "hours", label = "ساعات التشغيل اليومي", unit = "ساعة", defaultValue = "4", hint = "مثال: 4"),
                InputField(id = "days", label = "عدد الأيام", unit = "يوم", defaultValue = "30", hint = "عادة 30", isInteger = true),
                InputField(id = "price", label = "سعر الكيلووات (اختياري)", unit = "جنيه/عملة", defaultValue = "1.5", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val p = nums.req("power_w")
                val h = nums.req("hours")
                val days = nums.req("days")
                val price = nums.req("price", 0.0)
                val dailyKwh = (p * h) / 1000.0
                val totalKwh = dailyKwh * days
                val totalCost = totalKwh * price

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي الاستهلاك",
                        primaryValue = format(totalKwh, 2),
                        primaryUnit = "كيلووات ساعة (kWh)",
                        breakdown = buildList {
                            add(ResultRow("الاستهلاك اليومي", format(dailyKwh, 2), "kWh/يوم"))
                            if (price > 0.0) {
                                add(ResultRow("التكلفة اليومية", format(dailyKwh * price, 2), "جنيه"))
                                add(ResultRow("التكلفة الإجمالية", format(totalCost, 2), "جنيه", true))
                            }
                        },
                        stepByStep = listOf(
                            "الاستهلاك اليومي = (${format(p)} × ${format(h)}) ÷ 1000 = ${format(dailyKwh)} kWh",
                            "الاستهلاك في ${format(days, 0)} يوم = ${format(dailyKwh)} × ${format(days, 0)} = ${format(totalKwh)} kWh",
                            if (price > 0.0) "التكلفة = ${format(totalKwh)} × ${format(price)} = ${format(totalCost)}" else "أدخل سعر الكيلووات لحساب التكلفة."
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "elec_lighting_lumens",
            tradeId = TRADE_ID,
            title = "حساب عدد كشافات أو لمبات الغرفة",
            shortDescription = "احسب شدة الإضاءة المطلوبة وعدد السبوتات أو البانل ليد لأي غرفة",
            equationDisplay = "عدد اللمبات = (المساحة × اللوكس المطلوب) ÷ (لومن اللمبة × 0.8)",
            variables = listOf(
                "اللوكس (Lux)" to "غرف نوم 150، صالات 250، مطابخ ومكاتب 400، محلات 500",
                "لومن اللمبة" to "لمبة الليد تقريباً 90–100 لومن لكل 1 وات",
                "0.8" to "معامل صيانة وفقد انعكاس الجدران"
            ),
            explanation = "بدل ما تحط سبوتات بالتخمين وتطلع الغرفة ضلمة أو زيادة عن اللزوم، المعادلة دي بتحسب عدد الكشافات المضبوط حسب المساحة ووظيفة المكان.",
            practicalTip = "الألوان الغامقة في الحوائط بتمتص الضوء؛ لو الدهان غامق زوّد عدد الكشافات بنسبة 15–20%.",
            outputUnit = "كشاف / لمبة",
            keywords = listOf("إضاءة", "سبوت", "كشاف", "لمبة", "لومن", "لوكس", "ليد"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "4", hint = "مثال: 4"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "5", hint = "مثال: 5"),
                InputField(
                    id = "room_lux", label = "نوع المكان (شدة الإضاءة)", defaultValue = "250",
                    options = listOf(
                        SelectOption("150", "غرفة نوم (150)"),
                        SelectOption("250", "ريسبشن (250)"),
                        SelectOption("400", "مطبخ/مكتب (400)"),
                        SelectOption("550", "محل/ورشة (550)")
                    )
                ),
                InputField(id = "lumen_per_lamp", label = "قوة اللمبة الواحدة", unit = "لومن", defaultValue = "1200", hint = "12 وات ليد ≈ 1200 لومن")
            ),
            calculate = { nums, choices ->
                val l = nums.req("length")
                val w = nums.req("width")
                val lux = choices.choice("room_lux", "250").toDouble()
                val lampLumen = nums.req("lumen_per_lamp")
                val area = l * w
                val totalLumens = (area * lux) / 0.8
                val exactCount = totalLumens / lampLumen
                val count = ceil(exactCount).toInt()

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد اللمبات / الكشافات المطلوب",
                        primaryValue = "$count",
                        primaryUnit = "لمبة / كشاف",
                        breakdown = listOf(
                            ResultRow("مساحة الغرفة", format(area), "م²"),
                            ResultRow("إجمالي اللومن المطلوب", format(totalLumens, 0), "لومن"),
                            ResultRow("العدد الحسابي الدقيق", format(exactCount, 2), "لمبة")
                        ),
                        stepByStep = listOf(
                            "المساحة = ${format(l)} × ${format(w)} = ${format(area)} م²",
                            "اللومن المطلوب (مع معامل الفقد 0.8) = (${format(area)} × ${format(lux, 0)}) ÷ 0.8 = ${format(totalLumens, 0)} لومن",
                            "عدد اللمبات = ${format(totalLumens, 0)} ÷ ${format(lampLumen, 0)} = ${format(exactCount, 2)} ← نقرّب للأعلى: $count"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "elec_ac_wiring",
            tradeId = TRADE_ID,
            title = "سلك ومفتاح التكييف حسب الحصان",
            shortDescription = "احسب الأمبير ومقطع السلك والمفتاح المناسب لأي جهاز تكييف",
            equationDisplay = "الأمبير التقريبي ≈ (القدرة بالحصان × 746) ÷ (220 × 0.85 × 0.85)",
            variables = listOf(
                "746" to "قيمة 1 حصان بالوات (تبريد فعلي يعادل حوالي 900–1000 وات كهرباء)",
                "معامل الكفاءة" to "كفاءة التكييف ومعامل القدرة في التشغيل المستمر"
            ),
            explanation = "لما تأسس خط تكييف جديد، لازم يكون ليه خط مستقل من اللوحة بمقطع سلك مناسب وقاطع حراري مظبوط يتحمل لحظة قومة الكمبروسور.",
            practicalTip = "لتكييف 1.5 و2.25 حصان استخدم سلك 4 مم نحاس، ولـ 3 حصان فأكثر يفضّل 6 مم نحاس خصوصاً لو الخط أطول من 15 متر.",
            outputUnit = "أمبير",
            keywords = listOf("تكييف", "حصان", "سلك تكييف", "مفتاح تكييف", "باتشينو"),
            inputs = listOf(
                InputField(
                    id = "hp", label = "قدرة التكييف بالحصان", defaultValue = "1.5",
                    options = listOf(
                        SelectOption("1.5", "1.5 حصان"),
                        SelectOption("2.25", "2.25 حصان"),
                        SelectOption("3", "3 حصان"),
                        SelectOption("4", "4 حصان"),
                        SelectOption("5", "5 حصان")
                    )
                ),
                InputField(id = "length", label = "طول الخط من اللوحة للتكييف", unit = "متر", defaultValue = "15", hint = "مثال: 15")
            ),
            calculate = { nums, choices ->
                val hp = choices.choice("hp", "1.5").toDouble()
                val length = nums.req("length")
                val inputWatts = hp * 950.0
                val amp = inputWatts / (220.0 * 0.85)
                val breaker = standardBreakers.firstOrNull { it >= amp * 1.6 } ?: 63
                val wireByLoad = when {
                    hp <= 1.5 -> 4.0
                    hp <= 2.25 -> 4.0
                    hp <= 3.0 -> 6.0
                    hp <= 4.0 -> 6.0
                    else -> 10.0
                }
                val wireByLen = if (length > 25.0) standardSizes.firstOrNull { it > wireByLoad } ?: wireByLoad else wireByLoad

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مقطع السلك المقترح (نحاس)",
                        primaryValue = format(wireByLen, 1),
                        primaryUnit = "مم²",
                        breakdown = listOf(
                            ResultRow("تيار التشغيل التقريبي", format(amp, 1), "أمبير"),
                            ResultRow("القدرة الكهربائية التقريبية", format(inputWatts, 0), "وات"),
                            ResultRow("مفتاح الفصل / البريكر", "$breaker", "أمبير", true)
                        ),
                        stepByStep = listOf(
                            "القدرة الكهربائية التقريبية لـ ${format(hp, 2)} حصان ≈ ${format(inputWatts, 0)} وات",
                            "التيار = ${format(inputWatts, 0)} ÷ (220 × 0.85) ≈ ${format(amp, 1)} أمبير",
                            "مع مراعاة تيار البدء وطول الخط (${format(length)} م) ← سلك ${format(wireByLen, 1)} مم² وقاطع $breaker أمبير"
                        ),
                        note = "أفضل توصيل يكون بخط مستقل مباشر من لوحة التوزيع إلى مفتاح التكييف (باتشينو/فصل)."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "elec_resistors",
            tradeId = TRADE_ID,
            title = "المقاومات على التوالي والتوازي",
            shortDescription = "احسب المقاومة المكافئة لمقاومتين سواء توالي أو توازي",
            equationDisplay = "توالي: R = R1 + R2   |   توازي: R = (R1 × R2) ÷ (R1 + R2)",
            variables = listOf(
                "R1, R2" to "قيمتا المقاومتين أو السخانات بوحدة الأوم (Ω)"
            ),
            explanation = "في التوصيل على التوالي المقاومة الكلية بتكبر والتيار ثابت، أما في التوصيل على التوازي المقاومة الكلية بتقل وتبقى أصغر من أصغر مقاومة فيهم.",
            practicalTip = "ينطبق نفس القانون على عناصر التسخين (هيتر) لما توصلها مع بعض للتحكم في درجة الحرارة.",
            outputUnit = "أوم (Ω)",
            keywords = listOf("توالي", "توازي", "مقاومة مكافئة", "هيتر", "سخان"),
            inputs = listOf(
                InputField(
                    id = "connection", label = "طريقة التوصيل", defaultValue = "parallel",
                    options = listOf(
                        SelectOption("series", "توالي"),
                        SelectOption("parallel", "توازي")
                    )
                ),
                InputField(id = "r1", label = "المقاومة الأولى (R1)", unit = "أوم", defaultValue = "10", hint = "مثال: 10"),
                InputField(id = "r2", label = "المقاومة الثانية (R2)", unit = "أوم", defaultValue = "15", hint = "مثال: 15")
            ),
            calculate = { nums, choices ->
                val r1 = nums.req("r1")
                val r2 = nums.req("r2")
                val mode = choices.choice("connection", "parallel")
                val total = if (mode == "series") r1 + r2 else (r1 * r2) / (r1 + r2)
                val other = if (mode == "series") (r1 * r2) / (r1 + r2) else r1 + r2
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = if (mode == "series") "المقاومة المكافئة (توالي)" else "المقاومة المكافئة (توازي)",
                        primaryValue = format(total, 3),
                        primaryUnit = "أوم (Ω)",
                        breakdown = listOf(
                            ResultRow(
                                if (mode == "series") "لو كان التوصيل توازي" else "لو كان التوصيل توالي",
                                format(other, 3), "أوم"
                            )
                        ),
                        stepByStep = listOf(
                            if (mode == "series")
                                "R = ${format(r1)} + ${format(r2)} = ${format(total, 3)} أوم"
                            else
                                "R = (${format(r1)} × ${format(r2)}) ÷ (${format(r1)} + ${format(r2)}) = ${format(total, 3)} أوم"
                        )
                    )
                )
            }
        )
    )
}
