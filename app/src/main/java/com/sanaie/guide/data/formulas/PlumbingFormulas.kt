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

object PlumbingFormulas {
    const val TRADE_ID = "plumbing"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "plumb_pipe_slope",
            tradeId = TRADE_ID,
            title = "ميل (انحدار) مواسير الصرف الصحي",
            shortDescription = "احسب فرق المنسوب بالسنتيمتر بين بداية الماسورة ونهايتها",
            equationDisplay = "فرق المنسوب (سم) = طول الماسورة (م) × نسبة الميل (سم/متر)",
            variables = listOf(
                "طول الماسورة" to "المسافة الأفقية بالمتر من الجهاز لحد العمود أو الغرفة",
                "نسبة الميل" to "عادة 1 سم لكل متر لمواسير 4 بوصة، و1.5–2 سم لكل متر لمواسير 2 و3 بوصة"
            ),
            explanation = "لو الميل قليل أوي المية هتقف وتترسب الفضلات وتسد الماسورة، ولو الميل زيادة عن اللزوم المية هتجري بسرعة وتسيب الفضلات وراها. المعادلة دي بتديك الارتفاع المضبوط بالميزان.",
            practicalTip = "دايماً ثبّت الماسورة كل 1 إلى 1.5 متر عشان ماتعملش «بطن» (ترخيم) تجمع فيها المية.",
            outputUnit = "سم",
            keywords = listOf("ميل", "انحدار", "صرف", "ماسورة", "منسوب", "ميزان"),
            inputs = listOf(
                InputField(id = "length", label = "طول خط الصرف", unit = "متر", defaultValue = "6", hint = "مثال: 6"),
                InputField(id = "slope_cm", label = "الميل المطلوب لكل متر", unit = "سم/متر", defaultValue = "1.5", hint = "من 1 إلى 2 سم/متر"),
                InputField(id = "start_level", label = "ارتفاع بداية الماسورة (اختياري)", unit = "سم", defaultValue = "15", isOptional = true, allowZero = true)
            ),
            calculate = { nums, _ ->
                val len = nums.req("length")
                val slope = nums.req("slope_cm")
                val startLevel = nums.req("start_level", 0.0)
                val dropCm = len * slope
                val percent = slope

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "إجمالي هبوط المنسوب",
                        primaryValue = format(dropCm, 1),
                        primaryUnit = "سم",
                        breakdown = buildList {
                            add(ResultRow("نسبة الميل المئوية", format(percent, 2), "%"))
                            add(ResultRow("هبوط الماسورة (بالمم)", format(dropCm * 10.0, 0), "مم"))
                            if (startLevel > 0.0) {
                                add(ResultRow("منسوب نهاية الماسورة", format(startLevel - dropCm, 1), "سم", true))
                            }
                        },
                        stepByStep = listOf(
                            "فرق المنسوب = ${format(len)} م × ${format(slope)} سم/م = ${format(dropCm, 1)} سم",
                            if (startLevel > 0.0) "لو البداية على ارتفاع ${format(startLevel)} سم، يبقى النهاية على ${format(startLevel - dropCm, 1)} سم" else "الميل يعادل ${format(percent, 2)}%."
                        ),
                        warning = if (slope < 1.0) "تنبيه: ميل أقل من 1% ممكن يسبب بطء تصريف وترسيب." else if (slope > 3.0) "تنبيه: ميل كبير جداً قد يفصل المياه عن المواد الصلبة." else null
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plumb_tank_volume",
            tradeId = TRADE_ID,
            title = "سعة خزان المياه (مستطيل أو أسطواني)",
            shortDescription = "احسب الخزان بيشيل كام لتر مية ومتر مكعب وكام يوم يكفي الأسرة",
            equationDisplay = "مستطيل: L × W × H × 1000  |  أسطواني: π × r² × H × 1000",
            variables = listOf(
                "L, W, H" to "الطول والعرض والارتفاع الداخلي للخزان بالمتر",
                "D" to "قطر الخزان الأسطواني بالمتر (r = D ÷ 2)",
                "1000" to "لأن 1 متر مكعب = 1000 لتر مياه"
            ),
            explanation = "سواء بتحسب خزان خرسانة أرضي أو خزان بولي إيثيلين فوق السطح، المعادلة دي بتديك السعة باللتر والوزن بالكيلوجرام عشان تطمن على تحمّل السقف.",
            practicalTip = "كل 1000 لتر مية = 1 طن وزن على السقف، فاعمل حسابك إن خزان 2000 لتر وزنه مليان 2 طن تقريباً.",
            outputUnit = "لتر",
            keywords = listOf("خزان", "سعة", "لتر", "مية", "أسطواني", "مستطيل", "مكعب"),
            inputs = listOf(
                InputField(
                    id = "shape", label = "شكل الخزان", defaultValue = "rect",
                    options = listOf(
                        SelectOption("rect", "مستطيل / مكعب"),
                        SelectOption("cyl", "أسطواني (دائري)")
                    )
                ),
                InputField(id = "length", label = "الطول الداخلي", unit = "متر", defaultValue = "2", visibleWhen = { it["shape"] == "rect" }),
                InputField(id = "width", label = "العرض الداخلي", unit = "متر", defaultValue = "1.5", visibleWhen = { it["shape"] == "rect" }),
                InputField(id = "diameter", label = "القطر الداخلي", unit = "متر", defaultValue = "1.2", visibleWhen = { it["shape"] == "cyl" }),
                InputField(id = "height", label = "ارتفاع المياه الفعلي", unit = "متر", defaultValue = "1.5", hint = "اترك 15 سم للعوامة")
            ),
            calculate = { nums, choices ->
                val shape = choices.choice("shape", "rect")
                val h = nums.req("height")
                val volM3: Double
                val formulaStep: String
                if (shape == "cyl") {
                    val d = nums.req("diameter")
                    val r = d / 2.0
                    volM3 = PI * r.pow(2) * h
                    formulaStep = "الحجم = 3.1416 × (${format(r)})² × ${format(h)} = ${format(volM3, 3)} م³"
                } else {
                    val l = nums.req("length")
                    val w = nums.req("width")
                    volM3 = l * w * h
                    formulaStep = "الحجم = ${format(l)} × ${format(w)} × ${format(h)} = ${format(volM3, 3)} م³"
                }
                val liters = volM3 * 1000.0
                val gallons = liters / 3.78541
                val daysFor4 = liters / (4.0 * 150.0)

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "سعة الخزان الصافية",
                        primaryValue = format(liters, 0),
                        primaryUnit = "لتر",
                        breakdown = listOf(
                            ResultRow("الحجم بالمتر المكعب", format(volM3, 3), "م³"),
                            ResultRow("السعة بالجالون الأمريكي", format(gallons, 0), "جالون"),
                            ResultRow("وزن المياه تقريباً", format(volM3, 2), "طن", true),
                            ResultRow("يكفي أسرة من 4 أفراد (150ل/فرد)", format(daysFor4, 1), "يوم")
                        ),
                        stepByStep = listOf(
                            formulaStep,
                            "السعة باللتر = ${format(volM3, 3)} × 1000 = ${format(liters, 0)} لتر"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plumb_water_pressure",
            tradeId = TRADE_ID,
            title = "ضغط المياه حسب ارتفاع الخزان (بار)",
            shortDescription = "اعرف ضغط المياه الواصل للحنفية حسب فرق الارتفاع بين الخزان والشقة",
            equationDisplay = "الضغط (بار) = فرق الارتفاع (متر) ÷ 10.2   (1 بار ≈ 10 متر عمود ماء)",
            variables = listOf(
                "فرق الارتفاع" to "المسافة الرأسية بالمتر من منسوب مية الخزان لحد الحنفية أو الدش",
                "بار (bar)" to "وحدة قياس ضغط المياه الشائعة للسخانات والفلاتر والمحابس"
            ),
            explanation = "كل 10 متر ارتفاع تقريباً بتدي 1 بار ضغط مية طبيعي. المعادلة دي بتساعدك تعرف هل الدور الأخير محتاج موتور رفع (بوستر) ولا الضغط كفاية لتشغيل السخان الغاز.",
            practicalTip = "السخان الغاز والفلتر 7 مراحل بيشتغلوا كويس لما الضغط يكون فوق 1 إلى 1.5 بار (يعني أقل دور تحت الخزان بحوالي 10–15 متر).",
            outputUnit = "بار",
            keywords = listOf("ضغط", "بار", "خزان", "ارتفاع", "موتور", "سخان غاز"),
            inputs = listOf(
                InputField(id = "height", label = "فرق الارتفاع الرأسي", unit = "متر", defaultValue = "12", hint = "مثال: 12")
            ),
            calculate = { nums, _ ->
                val h = nums.req("height")
                val bar = h / 10.197
                val psi = bar * 14.5038
                val kpa = bar * 100.0
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "ضغط المياه الساكن",
                        primaryValue = format(bar, 2),
                        primaryUnit = "بار (bar)",
                        breakdown = listOf(
                            ResultRow("الضغط بوحدة PSI", format(psi, 1), "psi"),
                            ResultRow("الضغط بوحدة كيلوباسكال", format(kpa, 1), "kPa")
                        ),
                        stepByStep = listOf(
                            "الضغط = ${format(h)} ÷ 10.2 = ${format(bar, 2)} بار",
                            "التحويل إلى PSI = ${format(bar, 2)} × 14.5 = ${format(psi, 1)} psi"
                        ),
                        note = if (bar < 0.8) "الضغط ضعيف نسبياً؛ يُنصح بتركيب مضخة تقوية (بوستر) للأدوار العليا."
                        else if (bar > 4.0) "الضغط عالي؛ يُنصح بتركيب محبس خافض ضغط لحماية الخلاطات والسخان."
                        else "الضغط ممتاز لمعظم الخلاطات والسخانات."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plumb_pipe_quantity",
            tradeId = TRADE_ID,
            title = "كمية مواسير التغذية أو الصرف (مع الهالك)",
            shortDescription = "احسب كام عود/ماسورة مطلوب لشغل الحمام أو المطبخ شامل نسبة الفاقد",
            equationDisplay = "عدد المواسير = ⌈(إجمالي الأمتار × (1 + نسبة الهالك)) ÷ طول العود⌉",
            variables = listOf(
                "إجمالي الأمتار" to "مجموع أطوال الخطوط الأفقية والرأسية بالمتر",
                "طول العود القياسي" to "مواسير التغذية البولي غالباً 4 متر، والصرف 3 أو 4 أو 6 متر"
            ),
            explanation = "لما تكتب قائمة خامات للعميل، ماينفعش تحسب الأمتار الصافية بس لأن التقطيع بيعمل فضلات وهالك. المعادلة بتضيف نسبة الفاقد وتقرب للأعلى لعدد أعواد صحيح.",
            practicalTip = "في التغذية البولي حط هالك 10% على الأقل، وفي الصرف حط 10–15% عشان الوصلات والقطوعات.",
            outputUnit = "عود / ماسورة",
            keywords = listOf("كمية", "مواسير", "عود", "بولي", "هالك", "فاقد", "خامات"),
            inputs = listOf(
                InputField(id = "total_m", label = "إجمالي طول الخطوط", unit = "متر", defaultValue = "34", hint = "مثال: 34"),
                InputField(id = "pipe_len", label = "طول العود الواحد", unit = "متر", defaultValue = "4", hint = "غالباً 3 أو 4 أو 6"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "10", allowZero = true)
            ),
            calculate = { nums, _ ->
                val total = nums.req("total_m")
                val len = nums.req("pipe_len")
                val waste = nums.req("waste", 0.0)
                val withWaste = total * (1.0 + waste / 100.0)
                val count = ceil(withWaste / len).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الأعواد / المواسير المطلوب",
                        primaryValue = "$count",
                        primaryUnit = "عود",
                        breakdown = listOf(
                            ResultRow("الطول الصافي", format(total), "متر"),
                            ResultRow("الطول بعد الهالك (${format(waste, 0)}%)", format(withWaste), "متر", true),
                            ResultRow("إجمالي طول الأعواد المشتراة", format(count * len), "متر"),
                            ResultRow("المتبقي تقريباً", format(count * len - withWaste), "متر")
                        ),
                        stepByStep = listOf(
                            "الطول مع الهالك = ${format(total)} × (1 + ${format(waste)}% ) = ${format(withWaste)} متر",
                            "عدد الأعواد = ${format(withWaste)} ÷ ${format(len)} = ${format(withWaste / len, 2)} ← نقرّب للأعلى: $count عود"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plumb_flow_rate",
            tradeId = TRADE_ID,
            title = "معدل التدفق وقطر الماسورة المناسب",
            shortDescription = "احسب كمية المية اللي بتمشي في الدقيقة حسب قطر الماسورة وسرعة المياه",
            equationDisplay = "Q (لتر/دقيقة) = (π × (D/2000)²) × V × 60,000",
            variables = listOf(
                "D" to "القطر الداخلي للماسورة بالملليمتر (مم)",
                "V" to "سرعة المياه داخل الماسورة بالمتر/ثانية (مناسب 1.0–1.8 م/ث)"
            ),
            explanation = "كل ما السرعة تزيد جوه الماسورة الصغيرة بيحصل صوت صفير وتآكل وضغط يفقد في الطريق. المعادلة بتحسب كام لتر في الدقيقة بتمشي في الماسورة بأمان.",
            practicalTip = "خلي سرعة المياه جوه الشقة بين 1.2 و1.5 م/ث؛ لو احتجت تدفق أعلى، كبّر قطر الماسورة بدل ما تضغط الموتور.",
            outputUnit = "لتر/دقيقة",
            keywords = listOf("تدفق", "قطر", "ماسورة", "سرعة", "موتور", "لتر في الدقيقة"),
            inputs = listOf(
                InputField(id = "diameter_mm", label = "القطر الداخلي للماسورة", unit = "مم", defaultValue = "20", hint = "20 مم ≈ 3/4 بوصة بولي"),
                InputField(id = "velocity", label = "سرعة المياه", unit = "م/ثانية", defaultValue = "1.5", hint = "عادة من 1 إلى 2")
            ),
            calculate = { nums, _ ->
                val dMm = nums.req("diameter_mm")
                val v = nums.req("velocity")
                val dM = dMm / 1000.0
                val area = PI * (dM / 2.0).pow(2)
                val qM3s = area * v
                val lpm = qM3s * 60_000.0
                val m3h = qM3s * 3600.0
                val gpm = lpm / 3.78541

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "معدل التدفق (التصرف)",
                        primaryValue = format(lpm, 1),
                        primaryUnit = "لتر / دقيقة",
                        breakdown = listOf(
                            ResultRow("بالمتر المكعب / ساعة", format(m3h, 2), "م³/ساعة", true),
                            ResultRow("بالجالون / دقيقة (GPM)", format(gpm, 1), "GPM"),
                            ResultRow("مساحة مقطع الماسورة", format(area * 10_000.0, 2), "سم²")
                        ),
                        stepByStep = listOf(
                            "القطر بالمتر = ${format(dMm)} ÷ 1000 = ${format(dM, 4)} م",
                            "المساحة A = π × r² = ${format(area, 6)} م²",
                            "التدفق = ${format(area, 6)} × ${format(v)} × 60,000 = ${format(lpm, 1)} لتر/دقيقة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plumb_heater_time",
            tradeId = TRADE_ID,
            title = "وقت تسخين المياه في السخان الكهربائي",
            shortDescription = "احسب السخان هياخد كام دقيقة لتسخين المية للدرجة المطلوبة",
            equationDisplay = "الزمن (دقيقة) = (حجم السخان × (الحرارة النهائية − الابتدائية) × 4.186) ÷ (القدرة بالكيلووات × 60 × 0.9)",
            variables = listOf(
                "حجم السخان" to "سعة السخان باللتر (30، 50، 80 لتر...)",
                "4.186" to "الحرارة النوعية للمياه (كيلوجول لكل لتر لكل درجة)",
                "0.9" to "كفاءة التسخين التقريبية للسخان"
            ),
            explanation = "لما العميل يقولك السخان بيطوّل أو عايز يركب سخان مناسب لعدد أفراد البيت، المعادلة بتحسب الوقت الفعلي للوصول لدرجة السخونة المطلوبة.",
            practicalTip = "في الشتا مية الحنفية بتبقى حوالي 15°م، ودرجة الحرارة المريحة للاستحمام الآمن حوالي 55–60°م عشان تقلل ترسيب الأملاح.",
            outputUnit = "دقيقة",
            keywords = listOf("سخان", "تسخين", "وقت", "لتر", "حرارة", "دقيقة"),
            inputs = listOf(
                InputField(id = "liters", label = "سعة السخان", unit = "لتر", defaultValue = "50", hint = "مثال: 50"),
                InputField(id = "t_start", label = "درجة حرارة المياه الداخلة", unit = "°م", defaultValue = "18", hint = "صيف 25 / شتاء 15"),
                InputField(id = "t_end", label = "درجة الحرارة المطلوبة", unit = "°م", defaultValue = "60", hint = "مثال: 60"),
                InputField(id = "power_w", label = "قدرة هيتر السخان", unit = "وات", defaultValue = "1500", hint = "عادة 1500 أو 2000")
            ),
            calculate = { nums, _ ->
                val l = nums.req("liters")
                val t1 = nums.req("t_start")
                val t2 = nums.req("t_end")
                val w = nums.req("power_w")
                if (t2 <= t1) return@FormulaDefinition CalculationOutput.Error("درجة الحرارة المطلوبة يجب أن تكون أكبر من الداخلة.")
                val energyKj = l * (t2 - t1) * 4.186
                val kw = w / 1000.0
                val minutes = energyKj / (kw * 60.0 * 0.9)
                val kwh = energyKj / (3600.0 * 0.9)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الوقت التقريبي للتسخين",
                        primaryValue = format(minutes, 0),
                        primaryUnit = "دقيقة",
                        breakdown = listOf(
                            ResultRow("بالساعات", format(minutes / 60.0, 2), "ساعة"),
                            ResultRow("فرق الحرارة (ΔT)", format(t2 - t1, 0), "°م"),
                            ResultRow("الكهرباء المستهلكة لدورة التسخين", format(kwh, 2), "kWh", true)
                        ),
                        stepByStep = listOf(
                            "الطاقة المطلوبة = ${format(l)} × (${format(t2)} − ${format(t1)}) × 4.186 = ${format(energyKj, 0)} كيلوجول",
                            "الزمن = ${format(energyKj, 0)} ÷ (${format(kw, 2)} × 60 × 0.9) = ${format(minutes, 1)} دقيقة"
                        )
                    )
                )
            }
        )
    )
}
