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

object PlasteringFormulas {
    const val TRADE_ID = "plastering"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "plast_area",
            tradeId = TRADE_ID,
            title = "مساحة المحارة (حوائط وأسقف)",
            shortDescription = "احسب أمتار المحارة الصافية بعد خصم فتحات الأبواب والشبابيك",
            equationDisplay = "المساحة الصافية = 2 × (الطول + العرض) × الارتفاع + السقف − الفتحات",
            variables = listOf(
                "الفتحات" to "الأبواب والشبابيك (بعض الاتفاقات تخصم ما زاد عن 2 م² فقط — تقدر تعدل الرقم حسب اتفاقك)"
            ),
            explanation = "المعادلة دي بتمسح لك الشك في حساب الأمتار سواء بتحاسب العميل أو بتطلب خامات. تقدر تختار تحسب السقف أو الحوائط بس.",
            practicalTip = "اتفق مع العميل من الأول على طريقة خصم الفتحات (خصم كامل ولا نص ولا حسب العرف) عشان الحساب يخلص بدون خلاف.",
            outputUnit = "م²",
            keywords = listOf("مساحة", "محارة", "بياض", "لياسة", "خصم فتحات", "مبيض"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "4"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "5"),
                InputField(id = "height", label = "ارتفاع الحائط", unit = "متر", defaultValue = "3"),
                InputField(id = "openings", label = "مساحة الأبواب والشبابيك المخصومة", unit = "م²", defaultValue = "3", isOptional = true, allowZero = true),
                InputField(
                    id = "ceil_mode", label = "السقف", defaultValue = "yes",
                    options = listOf(SelectOption("yes", "شامل السقف"), SelectOption("no", "حوائط فقط"))
                )
            ),
            calculate = { nums, choices ->
                val l = nums.req("length")
                val w = nums.req("width")
                val h = nums.req("height")
                val open = nums.req("openings", 0.0)
                val includeCeil = choices.choice("ceil_mode", "yes") == "yes"
                val walls = 2.0 * (l + w) * h
                val netWalls = maxOf(0.0, walls - open)
                val ceilA = if (includeCeil) l * w else 0.0
                val total = netWalls + ceilA
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مساحة المحارة الصافية",
                        primaryValue = format(total, 2),
                        primaryUnit = "م²",
                        breakdown = listOf(
                            ResultRow("الحوائط قبل الخصم", format(walls, 2), "م²"),
                            ResultRow("الحوائط بعد الخصم", format(netWalls, 2), "م²", true),
                            ResultRow("السقف", format(ceilA, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "الحوائط = 2 × (${format(l)} + ${format(w)}) × ${format(h)} = ${format(walls, 2)} م²",
                            "الصافي = ${format(walls, 2)} − ${format(open)} + ${format(ceilA, 2)} = ${format(total, 2)} م²"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plast_mortar_materials",
            tradeId = TRADE_ID,
            title = "كمية الأسمنت والرمل لطبقة المحارة",
            shortDescription = "احسب عدد شكائر الأسمنت ومكعب الرمل لمساحة محددة مع سمك التلبيش",
            equationDisplay = "حجم المونة الرطب = المساحة × السماكة(سم)/100  |  الجاف = الرطب × 1.33",
            variables = listOf(
                "سمك المحارة" to "عادة من 2 إلى 2.5 سم للحوائط، و1.5 إلى 2 سم للأسقف",
                "1.33" to "معامل تحويل الحجم الرطب إلى خامات جافة (رمل + أسمنت)",
                "شكارة الأسمنت" to "وزن 50 كجم (حجمها الظاهري تقريباً 0.035 م³)"
            ),
            explanation = "دي أدق طريقة لمعرفة كام شكارة أسمنت وكام متر رمل تطلب للعميل بدون ما توقف الصنايعي نص يوم عشان نقص مونة.",
            practicalTip = "على الطوب الأحمر المتبهدل أو غير المستوي، متوسط السماكة الفعلي بيوصل لـ 2.5–3 سم (حساب البؤج والأوتار).",
            outputUnit = "شكارة",
            keywords = listOf("أسمنت", "رمل", "محارة", "مونة", "شكارة", "سمك", "لياسة"),
            inputs = listOf(
                InputField(id = "area", label = "المساحة الصافية للمحارة", unit = "م²", defaultValue = "100"),
                InputField(id = "thickness_cm", label = "متوسط سمك المحارة", unit = "سم", defaultValue = "2.5", hint = "عادة 2 إلى 3 سم"),
                InputField(
                    id = "mix_ratio", label = "نسبة الخلطة (أسمنت : رمل)", defaultValue = "4",
                    options = listOf(
                        SelectOption("3", "قوية 1:3"),
                        SelectOption("4", "قياسية 1:4"),
                        SelectOption("5", "عادية 1:5"),
                        SelectOption("6", "خفيفة 1:6")
                    )
                )
            ),
            calculate = { nums, choices ->
                val area = nums.req("area")
                val thickCm = nums.req("thickness_cm")
                val sandPart = choices.choice("mix_ratio", "4").toDouble()
                val wetVol = area * (thickCm / 100.0)
                val dryVol = wetVol * 1.33
                val totalParts = 1.0 + sandPart
                val cementM3 = dryVol * (1.0 / totalParts)
                val sandM3 = dryVol * (sandPart / totalParts)
                val cementBags = ceil(cementM3 / 0.035).toInt()
                val waterLiters = cementBags * 25.0

                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد شكائر الأسمنت (50 كجم)",
                        primaryValue = "$cementBags",
                        primaryUnit = "شكارة",
                        breakdown = listOf(
                            ResultRow("كمية الرمل المطلوبة", format(sandM3, 2), "م³", true),
                            ResultRow("حجم المونة الرطب", format(wetVol, 2), "م³"),
                            ResultRow("كمية المياه التقريبية", format(waterLiters, 0), "لتر")
                        ),
                        stepByStep = listOf(
                            "الحجم الرطب = ${format(area)} × (${format(thickCm)} ÷ 100) = ${format(wetVol, 2)} م³",
                            "الحجم الجاف = ${format(wetVol, 2)} × 1.33 = ${format(dryVol, 2)} م³",
                            "الرمل = ${format(sandM3, 2)} م³ | الأسمنت = ${format(cementM3, 3)} م³ ÷ 0.035 ≈ $cementBags شكارة"
                        ),
                        note = "أضف 5–10% احتياطي لو فيه هالك أو تساقط أثناء الطرطشة والدراع."
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plast_spatter_dash",
            tradeId = TRADE_ID,
            title = "خامات الطرطشة المسمارية (البطانة)",
            shortDescription = "احسب شكائر الأسمنت والرمل لمرحلة الطرطشة قبل البؤج والمحارة",
            equationDisplay = "أسمنت الطرطشة ≈ 1 شكارة لكل 25 م² (أو ≈ 0.005 م³/م² بسمك 5 مم)",
            variables = listOf(
                "الخلطة القياسية" to "450 كجم أسمنت لكل 1 م³ رمل حُرَش (حوالي 9 شكائر للمتر رمل)"
            ),
            explanation = "الطرطشة لازم تكون غنية بالأسمنت ورملها حرش عشان تمسك كويس في الطوب والخرسانة وما تطبلّش المحارة بعد كده.",
            practicalTip = "رش الحائط بالمية كويس قبل الطرطشة، وخلي الطرطشة تترش بالمية لمدة 3 أيام قبل التلبيش.",
            outputUnit = "شكارة",
            keywords = listOf("طرطشة", "مسمارية", "بطانة", "أسمنت", "رمل حرش"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة الحوائط والأسقف", unit = "م²", defaultValue = "100"),
                InputField(id = "thickness_mm", label = "متوسط سمك الطرطشة", unit = "مم", defaultValue = "5", hint = "عادة 5 مم")
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val mm = nums.req("thickness_mm")
                val sandM3 = area * (mm / 1000.0) * 1.15
                val bags = ceil(sandM3 * 9.0).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أسمنت الطرطشة (50 كجم)",
                        primaryValue = "$bags",
                        primaryUnit = "شكارة",
                        breakdown = listOf(
                            ResultRow("كمية الرمل الحرش", format(sandM3, 2), "م³", true),
                            ResultRow("نسبة الخلط", "9 شكائر / م³ رمل", "")
                        ),
                        stepByStep = listOf(
                            "حجم الرمل (مع 15% هالك) = ${format(area)} × (${format(mm)} ÷ 1000) × 1.15 = ${format(sandM3, 2)} م³",
                            "عدد شكائر الأسمنت = ${format(sandM3, 2)} × 9 ≈ $bags شكارة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plast_waste_bags",
            tradeId = TRADE_ID,
            title = "تحويل المونة الجاهزة إلى شكائر (مع الهالك)",
            shortDescription = "احسب كام شكارة مونة محارة جاهزة (25 أو 50 كجم) للمساحة",
            equationDisplay = "الوزن (كجم) = المساحة × السماكة(مم) × 1.8 × (1 + الهالك)",
            variables = listOf(
                "1.8 كجم" to "متوسط استهلاك المونة الجاهزة للمتر المربع بسمك 1 مم"
            ),
            explanation = "في المشاريع الحديثة أو الواجهات بتتستخدم شكائر مونة جاهزة (سافيتو أو مشابه). المعادلة بتطلع عدد الشكائر بدقة حسب وزن الشكارة.",
            practicalTip = "راجع معدل الاستهلاك المكتوب على شكارة الشركة اللي هتشتغل بيها لأنه بيتراوح من 1.6 إلى 2.0 كجم/م² لكل مم.",
            outputUnit = "شكارة",
            keywords = listOf("مونة جاهزة", "سافيتو", "شكارة", "هالك", "مبيض"),
            inputs = listOf(
                InputField(id = "area", label = "المساحة", unit = "م²", defaultValue = "60"),
                InputField(id = "thick_mm", label = "سمك الطبقة", unit = "مم", defaultValue = "15", hint = "مثال: 15 مم = 1.5 سم"),
                InputField(id = "bag_kg", label = "وزن الشكارة الواحدة", unit = "كجم", defaultValue = "25", hint = "25 أو 40 أو 50"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "8", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val mm = nums.req("thick_mm")
                val bagKg = nums.req("bag_kg")
                val waste = nums.req("waste", 0.0)
                val totalKg = area * mm * 1.8 * (1.0 + waste / 100.0)
                val bags = ceil(totalKg / bagKg).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الشكائر المطلوب",
                        primaryValue = "$bags",
                        primaryUnit = "شكارة (${format(bagKg, 0)} كجم)",
                        breakdown = listOf(
                            ResultRow("إجمالي الوزن المطلوب", format(totalKg, 0), "كجم", true),
                            ResultRow("الوزن بالطن", format(totalKg / 1000.0, 2), "طن")
                        ),
                        stepByStep = listOf(
                            "الوزن = ${format(area)} × ${format(mm)} × 1.8 × (1 + ${format(waste)}%) = ${format(totalKg, 0)} كجم",
                            "عدد الشكائر = ⌈${format(totalKg, 0)} ÷ ${format(bagKg, 0)}⌉ = $bags شكارة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "plast_total_cost",
            tradeId = TRADE_ID,
            title = "تكلفة المحارة (مصنعية + خامات)",
            shortDescription = "احسب تكلفة المقاولة بالمتر المربع شامل الخامات والأجرة",
            equationDisplay = "الإجمالي = المساحة × سعر المصنعية + (الشكائر × سعر الشكارة) + (الرمل × سعر المتر)",
            variables = listOf(
                "المصنعية" to "أجر مبيض المحارة للمتر المربع",
                "الخامات" to "أسمنت ورمل (تقدر تحسبهم من معادلة المونة الأول)"
            ),
            explanation = "بتطلع لك تكلفة إجمالية واضحة ومفصّلة للمشروع أو الشقة تبعتها لصاحب الشغل في ثواني.",
            practicalTip = "ما تنساش تضيف تكلفة التشوين والتعتيق لو الشقة في دور عالي من غير أسانسير.",
            outputUnit = "جنيه",
            keywords = listOf("تكلفة", "محارة", "مصنعية", "مقايسة", "أسمنت"),
            inputs = listOf(
                InputField(id = "area", label = "إجمالي مساحة المحارة", unit = "م²", defaultValue = "200"),
                InputField(id = "labor_m2", label = "مصنعية المتر المربع", unit = "جنيه/م²", defaultValue = "45", allowZero = true),
                InputField(id = "bags", label = "عدد شكائر الأسمنت", unit = "شكارة", defaultValue = "32", allowZero = true),
                InputField(id = "bag_price", label = "سعر شكارة الأسمنت", unit = "جنيه", defaultValue = "140", allowZero = true),
                InputField(id = "sand_m3", label = "مكعب الرمل", unit = "م³", defaultValue = "5", allowZero = true),
                InputField(id = "sand_price", label = "سعر متر الرمل", unit = "جنيه/م³", defaultValue = "180", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val labor = area * nums.req("labor_m2", 0.0)
                val cement = nums.req("bags", 0.0) * nums.req("bag_price", 0.0)
                val sand = nums.req("sand_m3", 0.0) * nums.req("sand_price", 0.0)
                val total = labor + cement + sand
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "التكلفة الإجمالية للمحارة",
                        primaryValue = format(total, 0),
                        primaryUnit = "جنيه",
                        breakdown = listOf(
                            ResultRow("المصنعية", format(labor, 0), "جنيه"),
                            ResultRow("الأسمنت", format(cement, 0), "جنيه"),
                            ResultRow("الرمل", format(sand, 0), "جنيه"),
                            ResultRow("متوسط تكلفة المتر", format(total / area, 1), "جنيه/م²", true)
                        ),
                        stepByStep = listOf(
                            "الإجمالي = ${format(labor, 0)} + ${format(cement, 0)} + ${format(sand, 0)} = ${format(total, 0)}"
                        )
                    )
                )
            }
        )
    )
}
