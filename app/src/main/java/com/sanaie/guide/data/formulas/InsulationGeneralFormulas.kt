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

object InsulationGeneralFormulas {
    const val TRADE_ID = "general"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "gen_membrane_rolls",
            tradeId = TRADE_ID,
            title = "رولات عزل الممبرين / البيتومين",
            shortDescription = "احسب كام لفة ممبرين (1×10 م) لعزل السطح أو الحمام مع حساب الركوب والوزرات",
            equationDisplay = "التغطية الفعلية للفة ≈ 8.5 م² (بعد خصم ركوب 10 سم بين اللفات)",
            variables = listOf(
                "الوزرة" to "ارتفاع اللف على الحوائط (غالباً 20 إلى 30 سم حول المحيط)"
            ),
            explanation = "أهم غلطة في العزل هي حساب اللفة كأنها 10 م² صافي ونسيان الركوب (الأوفرلاب) ووزرة الحائط.",
            practicalTip = "اعمل رقبة زجاجة في الأركان وادهن وش بيتومين على البارد (برايمر) الأول قبل اللصق بالبشبوري.",
            outputUnit = "لفة / رول",
            keywords = listOf("عزل", "ممبرين", "بيتومين", "سطح", "حمام", "رول", "لفة"),
            inputs = listOf(
                InputField(id = "length", label = "طول السطح / الحمام", unit = "متر", defaultValue = "10"),
                InputField(id = "width", label = "عرض السطح / الحمام", unit = "متر", defaultValue = "8"),
                InputField(id = "upstand_cm", label = "ارتفاع الوزرة على السور", unit = "سم", defaultValue = "25", allowZero = true),
                InputField(id = "roll_eff", label = "صافي تغطية اللفة الواحدة", unit = "م²", defaultValue = "8.5", hint = "لفة 10 م² بعد الركوب ≈ 8.5 م²")
            ),
            calculate = { nums, _ ->
                val l = nums.req("length")
                val w = nums.req("width")
                val up = nums.req("upstand_cm", 0.0) / 100.0
                val rollEff = nums.req("roll_eff")
                val floorA = l * w
                val upA = 2.0 * (l + w) * up
                val totalA = floorA + upA
                val rolls = ceil(totalA / rollEff).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد لفات الممبرين المطلوب",
                        primaryValue = "$rolls",
                        primaryUnit = "لفة (1×10 م)",
                        breakdown = listOf(
                            ResultRow("مساحة الأرضية", format(floorA, 2), "م²"),
                            ResultRow("مساحة الوزرات", format(upA, 2), "م²"),
                            ResultRow("إجمالي المساحة المطلوب عزلها", format(totalA, 2), "م²", true)
                        ),
                        stepByStep = listOf(
                            "المساحة = (${format(l)} × ${format(w)}) + (محيط × ${format(up, 2)}) = ${format(totalA, 2)} م²",
                            "عدد اللفات = ⌈${format(totalA, 2)} ÷ ${format(rollEff)}⌉ = $rolls لفة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gen_cement_insulation",
            tradeId = TRADE_ID,
            title = "كمية العزل الأسمنتي أو الأكريليك",
            shortDescription = "احسب كمية الكيلوجرامات والعبوات لعزل الحمامات أو الخزانات بالفرشاة",
            equationDisplay = "الوزن (كجم) = المساحة × استهلاك الوجه الواحد × عدد الأوجه",
            variables = listOf(
                "عدد الأوجه" to "الأفضل وجهين متعامدين (الأول عرضي والثاني طولي)"
            ),
            explanation = "للعزل الكيميائي الأسمنتي (مثل سيكا توب أو أديكريت) أو الأكريليك المطاطي فوق الأسطح.",
            practicalTip = "حط شريط فايبر عند الأركان وفتحة البيبة بين الوش الأول والتاني.",
            outputUnit = "كجم",
            keywords = listOf("عزل أسمنتي", "أكريليك", "سيكا", "رطوبة", "حمام", "خزان"),
            inputs = listOf(
                InputField(id = "area", label = "المساحة الكلية (شامل الوزرة)", unit = "م²", defaultValue = "20"),
                InputField(id = "rate", label = "استهلاك الوجه الواحد", unit = "كجم/م²", defaultValue = "1.5", hint = "عادة 1 إلى 2 كجم/م²"),
                InputField(id = "coats", label = "عدد الأوجه", unit = "وش", defaultValue = "2", isInteger = true),
                InputField(id = "pack_kg", label = "وزن العبوة الواحدة", unit = "كجم", defaultValue = "20", hint = "مثال: 15 أو 20 أو 25")
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val rate = nums.req("rate")
                val coats = nums.req("coats")
                val pack = nums.req("pack_kg")
                val totalKg = area * rate * coats
                val packs = ceil(totalKg / pack).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد العبوات المطلوب",
                        primaryValue = "$packs",
                        primaryUnit = "عبوة (${format(pack, 0)} كجم)",
                        breakdown = listOf(
                            ResultRow("الوزن الإجمالي المطلوب", format(totalKg, 1), "كجم", true)
                        ),
                        stepByStep = listOf(
                            "الوزن = ${format(area)} × ${format(rate)} × ${format(coats, 0)} = ${format(totalKg, 1)} كجم",
                            "العبوات = ⌈${format(totalKg, 1)} ÷ ${format(pack, 0)}⌉ = $packs عبوة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gen_shapes_area",
            tradeId = TRADE_ID,
            title = "حساب مساحة الأشكال الهندسية",
            shortDescription = "احسب مساحة ومحيط المستطيل أو المثلث أو الدائرة أو شبه المنحرف",
            equationDisplay = "مستطيل: L×W | مثلث: ½×b×h | دائرة: π×r² | شبه منحرف: ½×(a+b)×h",
            variables = listOf(
                "شبه المنحرف" to "مفيد جداً لحساب الغرف والأراضي غير المنتظمة (ضلعين متوازيين)"
            ),
            explanation = "كل الأشكال الهندسية اللي بتقابلك في أي شقة أو أرض أو واجهة في صفحة واحدة بسيطة.",
            practicalTip = "لو عندك شكل غريب أو غرفة بحوائط مائلة، اقسمها لمستطيل ومثلث واجمع مساحاتهم.",
            outputUnit = "م²",
            keywords = listOf("مساحة", "مستطيل", "مثلث", "دائرة", "شبه منحرف", "محيط"),
            inputs = listOf(
                InputField(
                    id = "shape", label = "اختر الشكل", defaultValue = "rect",
                    options = listOf(
                        SelectOption("rect", "مستطيل"),
                        SelectOption("tri", "مثلث"),
                        SelectOption("circle", "دائرة"),
                        SelectOption("trap", "شبه منحرف")
                    )
                ),
                InputField(id = "a", label = "الطول / القاعدة الكبرى / القطر", unit = "متر", defaultValue = "5"),
                InputField(id = "b", label = "العرض / القاعدة الصغرى", unit = "متر", defaultValue = "4", visibleWhen = { it["shape"] == "rect" || it["shape"] == "trap" }),
                InputField(id = "h", label = "الارتفاع", unit = "متر", defaultValue = "3", visibleWhen = { it["shape"] == "tri" || it["shape"] == "trap" })
            ),
            calculate = { nums, choices ->
                val shape = choices.choice("shape", "rect")
                val a = nums.req("a")
                when (shape) {
                    "tri" -> {
                        val h = nums.req("h")
                        val area = 0.5 * a * h
                        CalculationOutput.Success(
                            CalculationResult("مساحة المثلث", format(area, 2), "م²",
                                stepByStep = listOf("المساحة = 0.5 × ${format(a)} × ${format(h)} = ${format(area, 2)} م²"))
                        )
                    }
                    "circle" -> {
                        val r = a / 2.0
                        val area = PI * r.pow(2)
                        val perim = PI * a
                        CalculationOutput.Success(
                            CalculationResult("مساحة الدائرة", format(area, 2), "م²",
                                breakdown = listOf(ResultRow("محيط الدائرة", format(perim, 2), "متر", true)),
                                stepByStep = listOf("نصف القطر = ${format(r, 2)}", "المساحة = π × ${format(r, 2)}² = ${format(area, 2)} م²"))
                        )
                    }
                    "trap" -> {
                        val b = nums.req("b")
                        val h = nums.req("h")
                        val area = 0.5 * (a + b) * h
                        CalculationOutput.Success(
                            CalculationResult("مساحة شبه المنحرف", format(area, 2), "م²",
                                stepByStep = listOf("المساحة = 0.5 × (${format(a)} + ${format(b)}) × ${format(h)} = ${format(area, 2)} م²"))
                        )
                    }
                    else -> {
                        val b = nums.req("b")
                        val area = a * b
                        val perim = 2.0 * (a + b)
                        CalculationOutput.Success(
                            CalculationResult("مساحة المستطيل", format(area, 2), "م²",
                                breakdown = listOf(ResultRow("المحيط", format(perim, 2), "متر", true)),
                                stepByStep = listOf("المساحة = ${format(a)} × ${format(b)} = ${format(area, 2)} م²"))
                        )
                    }
                }
            }
        ),

        FormulaDefinition(
            id = "gen_volumes",
            tradeId = TRADE_ID,
            title = "حساب الحجوم (صندوق وأسطوانة)",
            shortDescription = "احسب الحجم بالمتر المكعب واللتر لأي حفر أو ردم أو خزان أو أسطوانة",
            equationDisplay = "متوازي: L×W×H  |  أسطوانة: π×r²×H",
            variables = listOf(
                "1 م³" to "يساوي 1000 لتر"
            ),
            explanation = "سواء بتحسب ردم، رمل، مية، أو حفر، تقدر تطلع الحجم باللتر والمتر المكعب في خطوة واحدة.",
            practicalTip = "في أعمال الحفر والردم التربة المنفوشة حجمها بيزيد 20–30% عن حجم الحفر الأصلي.",
            outputUnit = "م³",
            keywords = listOf("حجم", "أسطوانة", "مكعب", "حفر", "ردم", "لتر"),
            inputs = listOf(
                InputField(
                    id = "shape", label = "الشكل", defaultValue = "box",
                    options = listOf(SelectOption("box", "متوازي مستطيلات"), SelectOption("cyl", "أسطوانة"))
                ),
                InputField(id = "l", label = "الطول / القطر", unit = "متر", defaultValue = "3"),
                InputField(id = "w", label = "العرض", unit = "متر", defaultValue = "2", visibleWhen = { it["shape"] == "box" }),
                InputField(id = "h", label = "الارتفاع / العمق", unit = "متر", defaultValue = "1.5")
            ),
            calculate = { nums, choices ->
                val shape = choices.choice("shape", "box")
                val l = nums.req("l")
                val h = nums.req("h")
                val vol = if (shape == "cyl") PI * (l / 2.0).pow(2) * h else l * nums.req("w") * h
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "الحجم الكلي",
                        primaryValue = format(vol, 3),
                        primaryUnit = "م³",
                        breakdown = listOf(
                            ResultRow("باللتر", format(vol * 1000.0, 0), "لتر", true)
                        ),
                        stepByStep = listOf(
                            if (shape == "cyl") "الحجم = π × (${format(l / 2.0, 2)})² × ${format(h)} = ${format(vol, 3)} م³"
                            else "الحجم = ${format(l)} × ${format(nums.req("w"))} × ${format(h)} = ${format(vol, 3)} م³"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gen_percentage",
            tradeId = TRADE_ID,
            title = "حساب النسبة المئوية والخصم والهالك والزيادة",
            shortDescription = "احسب نسبة الخصم، الضريبة، الهامش، أو الزيادة لأي سعر أو كمية",
            equationDisplay = "قيمة النسبة = المبلغ × (النسبة ÷ 100)",
            variables = listOf(
                "المبلغ الأساسي" to "السعر أو الكمية قبل الخصم أو الزيادة"
            ),
            explanation = "سريعة جداً في الموقع عشان تحسب الخصم مع المورد أو تضيف نسبة الهالك أو أتعاب الإشراف.",
            practicalTip = "لو بتحسب عربون 30% من مقايسة، اكتب إجمالي المقايسة والنسبة 30.",
            outputUnit = "",
            keywords = listOf("نسبة", "مئوية", "خصم", "زيادة", "ضريبة", "هالك", "عربون"),
            inputs = listOf(
                InputField(id = "amount", label = "القيمة الأساسية (سعر أو كمية)", unit = "", defaultValue = "10000"),
                InputField(id = "pct", label = "النسبة المئوية", unit = "%", defaultValue = "15")
            ),
            calculate = { nums, _ ->
                val a = nums.req("amount")
                val p = nums.req("pct")
                val part = a * (p / 100.0)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "قيمة النسبة (${format(p, 1)}%)",
                        primaryValue = format(part, 2),
                        primaryUnit = "",
                        breakdown = listOf(
                            ResultRow("القيمة بعد الزيادة (+)", format(a + part, 2), "", true),
                            ResultRow("القيمة بعد الخصم (−)", format(a - part, 2), "", true)
                        ),
                        stepByStep = listOf(
                            "قيمة النسبة = ${format(a)} × (${format(p)} ÷ 100) = ${format(part, 2)}",
                            "بعد الزيادة = ${format(a + part, 2)} | بعد الخصم = ${format(a - part, 2)}"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gen_unit_converter",
            tradeId = TRADE_ID,
            title = "محوّل وحدات الموقع (طول، بوصة، قدم، لتر)",
            shortDescription = "حوّل بسرعة بين المتر والسنتيمتر والبوصة والقدم والمليمتر والجالون",
            equationDisplay = "1 بوصة = 2.54 سم  |  1 قدم = 30.48 سم  |  1 جالون أمريكي = 3.785 لتر",
            variables = listOf(
                "الاستخدام" to "مثالي عند قراءة مقاسات المواسير والخشب والكتالوجات المستوردة"
            ),
            explanation = "بدل ما تدور على تحويل البوصة والقدم والجالون في جوجل، حوّل القيمة فوراً بكل الوحدات المتقابلة.",
            practicalTip = "بوصة المواسير الاسمية في السباكة تختلف عن القياس الخارجي بالمسطرة، فخد بالك عند القياس.",
            outputUnit = "",
            keywords = listOf("تحويل", "وحدات", "بوصة", "قدم", "سنتيمتر", "متر", "جالون", "لتر"),
            inputs = listOf(
                InputField(
                    id = "unit", label = "الوحدة اللي عايز تحوّل منها", defaultValue = "inch",
                    options = listOf(
                        SelectOption("inch", "بوصة (inch)"),
                        SelectOption("ft", "قدم (ft)"),
                        SelectOption("cm", "سنتيمتر (cm)"),
                        SelectOption("m", "متر (m)"),
                        SelectOption("gal", "جالون أمريكي"),
                        SelectOption("liter", "لتر")
                    )
                ),
                InputField(id = "val", label = "القيمة", unit = "", defaultValue = "4")
            ),
            calculate = { nums, choices ->
                val v = nums.req("val")
                when (val u = choices.choice("unit", "inch")) {
                    "gal", "liter" -> {
                        val liters = if (u == "gal") v * 3.78541 else v
                        val gals = liters / 3.78541
                        CalculationOutput.Success(
                            CalculationResult(
                                primaryLabel = if (u == "gal") "باللتر" else "بالجالون الأمريكي",
                                primaryValue = format(if (u == "gal") liters else gals, 2),
                                primaryUnit = if (u == "gal") "لتر" else "جالون",
                                breakdown = listOf(
                                    ResultRow("بالمليلتر", format(liters * 1000.0, 0), "مل"),
                                    ResultRow("بالمتر المكعب", format(liters / 1000.0, 4), "م³")
                                ),
                                stepByStep = listOf("1 جالون أمريكي = 3.785 لتر")
                            )
                        )
                    }
                    else -> {
                        val meters = when (u) {
                            "inch" -> v * 0.0254
                            "ft" -> v * 0.3048
                            "cm" -> v / 100.0
                            else -> v
                        }
                        CalculationOutput.Success(
                            CalculationResult(
                                primaryLabel = "بالسنتيمتر (سم)",
                                primaryValue = format(meters * 100.0, 2),
                                primaryUnit = "سم",
                                breakdown = listOf(
                                    ResultRow("بالمتر", format(meters, 3), "متر", true),
                                    ResultRow("بالملليمتر", format(meters * 1000.0, 1), "مم"),
                                    ResultRow("بالبوصة", format(meters / 0.0254, 2), "inch"),
                                    ResultRow("بالقدم", format(meters / 0.3048, 2), "ft")
                                ),
                                stepByStep = listOf("1 بوصة = 2.54 سم = 0.0254 م | 1 قدم = 30.48 سم")
                            )
                        )
                    }
                }
            }
        )
    )
}
