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

object TilingFormulas {
    const val TRADE_ID = "tiling"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "tile_count_boxes",
            tradeId = TRADE_ID,
            title = "عدد بلاط السيراميك والكراتين",
            shortDescription = "احسب كام بلاطة وكام كرتونة تحتاج للأرضية أو الحائط شامل نسبة الهالك",
            equationDisplay = "عدد البلاط = ⌈(المساحة × (1 + الهالك)) ÷ (طول البلاطة × عرضها بالمتر)⌉",
            variables = listOf(
                "طول وعرض البلاطة" to "بالسنتيمتر (مثلاً 60×60 أو 30×60)",
                "الهالك" to "10% للتركيب العادي (عدَل)، و15% للتركيب المائل (سمبوكسة) أو الغرف الضيقة"
            ),
            explanation = "بدل ما الكرتونة تخلص ويبقى باقي متر وتضطر تدور على نفس التشغيلة، المعادلة بتحسب الصافي والهالك وعدد الكراتين المطلوبة بدقة.",
            practicalTip = "اتأكد إن كل الكراتين من نفس «التون» (الدرجة) و«المقاس» (الكاليبر) قبل ما تبدأ اللصق.",
            outputUnit = "كرتونة",
            keywords = listOf("سيراميك", "بلاط", "بورسلين", "كراتين", "هالك", "رخام"),
            inputs = listOf(
                InputField(id = "room_area", label = "المساحة المطلوبة (م²)", unit = "م²", defaultValue = "25", hint = "مثال: 25"),
                InputField(id = "tile_l", label = "طول البلاطة", unit = "سم", defaultValue = "60"),
                InputField(id = "tile_w", label = "عرض البلاطة", unit = "سم", defaultValue = "60"),
                InputField(id = "box_coverage", label = "الكرتونة تغطي كام متر", unit = "م²/كرتونة", defaultValue = "1.44", hint = "مكتوب على الكرتونة"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "10", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("room_area")
                val tl = nums.req("tile_l") / 100.0
                val tw = nums.req("tile_w") / 100.0
                val boxArea = nums.req("box_coverage")
                val waste = nums.req("waste", 0.0)
                val tileArea = tl * tw
                val withWaste = area * (1.0 + waste / 100.0)
                val tiles = ceil(withWaste / tileArea).toInt()
                val boxes = ceil(withWaste / boxArea).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد الكراتين المطلوب",
                        primaryValue = "$boxes",
                        primaryUnit = "كرتونة",
                        breakdown = listOf(
                            ResultRow("المساحة مع الهالك", format(withWaste, 2), "م²", true),
                            ResultRow("عدد البلاطات المطلوب", "$tiles", "بلاطة"),
                            ResultRow("إجمالي الأمتار في الكراتين", format(boxes * boxArea, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "مساحة البلاطة = ${format(tl, 2)} × ${format(tw, 2)} = ${format(tileArea, 3)} م²",
                            "المساحة مع الهالك = ${format(area)} × (1 + ${format(waste)}%) = ${format(withWaste, 2)} م²",
                            "الكراتين = ⌈${format(withWaste, 2)} ÷ ${format(boxArea)}⌉ = $boxes كرتونة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "tile_adhesive",
            tradeId = TRADE_ID,
            title = "كمية غراء البورسلين أو مونة اللصق",
            shortDescription = "احسب عدد شكائر مادة اللصق (البورسلين/السيراميك) حسب المساحة",
            equationDisplay = "عدد الشكائر = ⌈(المساحة × معدل الاستهلاك كجم/م²) ÷ وزن الشكارة⌉",
            variables = listOf(
                "معدل الاستهلاك" to "بمالة 6 مم ≈ 3–4 كجم/م²، بمالة 8–10 مم ≈ 5–6 كجم/م²"
            ),
            explanation = "كل ما كبرت البلاطة (زي 60×120) تحتاج مالة أسنان أوسع عشان التغطية تحت البلاطة تكون كاملة ومايحصلش تطبيل.",
            practicalTip = "للبلاط البورسلين الكبير ادهن ضهر البلاطة «بشّة خفيفة» (Double Buttering) وزود الاستهلاك تقريباً 15%.",
            outputUnit = "شكارة",
            keywords = listOf("غراء", "لصق", "مادة", "بورسلين", "شكارة", "مونة"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة الأرضية أو الحائط", unit = "م²", defaultValue = "30"),
                InputField(
                    id = "rate", label = "مقاس البلاطة / المالة", defaultValue = "5",
                    options = listOf(
                        SelectOption("3.5", "صغير (3.5 كجم/م²)"),
                        SelectOption("5", "وسط 60×60 (5 كجم/م²)"),
                        SelectOption("6.5", "كبير بورسلين (6.5 كجم/م²)")
                    )
                ),
                InputField(id = "bag_kg", label = "وزن شكارة المادة", unit = "كجم", defaultValue = "20", hint = "غالباً 20 أو 25")
            ),
            calculate = { nums, choices ->
                val area = nums.req("area")
                val rate = choices.choice("rate", "5").toDouble()
                val bagKg = nums.req("bag_kg")
                val totalKg = area * rate
                val bags = ceil(totalKg / bagKg).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد شكائر مادة اللصق",
                        primaryValue = "$bags",
                        primaryUnit = "شكارة (${format(bagKg, 0)} كجم)",
                        breakdown = listOf(
                            ResultRow("الوزن المطلوب", format(totalKg, 0), "كجم", true),
                            ResultRow("معدل الاستهلاك", format(rate, 1), "كجم/م²")
                        ),
                        stepByStep = listOf(
                            "الوزن = ${format(area)} × ${format(rate, 1)} = ${format(totalKg, 0)} كجم",
                            "عدد الشكائر = ⌈${format(totalKg, 0)} ÷ ${format(bagKg, 0)}⌉ = $bags شكارة"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "tile_grout",
            tradeId = TRADE_ID,
            title = "كمية سقية الفواصل (الجروت / الترويبة)",
            shortDescription = "احسب كام كيلو سقية تحتاج لقفل عراميس البلاط",
            equationDisplay = "الاستهلاك (كجم/م²) = ((L + W) ÷ (L × W)) × عمق البلاطة × عرض العرموس × 1.6",
            variables = listOf(
                "L, W" to "طول وعرض البلاطة بالملليمتر (مثال: 600 × 600)",
                "عرض العرموس" to "سمك الصليبة (غالباً 1.5 إلى 3 مم)",
                "عمق البلاطة" to "سمك البلاطة (غالباً 8 إلى 10 مم)"
            ),
            explanation = "المعادلة الهندسية الرسمية لحساب الجروت، بتحسب طول العراميس الكلي في المتر وتضربه في عرض وعمق الفاصل وكثافة المادة.",
            practicalTip = "لو شغلك إيبوكسي أو سقية ملونة غالية، زود 10% عشان الفقد على البلاط أثناء المسح.",
            outputUnit = "كجم",
            keywords = listOf("سقية", "جروت", "ترويبة", "عرموس", "فواصل", "صليبة"),
            inputs = listOf(
                InputField(id = "area", label = "المساحة", unit = "م²", defaultValue = "25"),
                InputField(id = "tile_l_mm", label = "طول البلاطة", unit = "مم", defaultValue = "600"),
                InputField(id = "tile_w_mm", label = "عرض البلاطة", unit = "مم", defaultValue = "600"),
                InputField(id = "joint_mm", label = "عرض العرموس (الصليبة)", unit = "مم", defaultValue = "2"),
                InputField(id = "depth_mm", label = "سمك البلاطة", unit = "مم", defaultValue = "9")
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val l = nums.req("tile_l_mm")
                val w = nums.req("tile_w_mm")
                val j = nums.req("joint_mm")
                val d = nums.req("depth_mm")
                val perM2 = ((l + w) / (l * w)) * j * d * 1.6
                val totalKg = perM2 * area * 1.1
                val bags5 = ceil(totalKg / 5.0).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "كمية السقية المطلوبة (مع 10% هالك)",
                        primaryValue = format(totalKg, 1),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("استهلاك المتر المربع", format(perM2, 2), "كجم/م²"),
                            ResultRow("عدد عبوات 5 كجم", "$bags5", "عبوة", true)
                        ),
                        stepByStep = listOf(
                            "استهلاك المتر = ((${format(l, 0)} + ${format(w, 0)}) ÷ (${format(l, 0)} × ${format(w, 0)})) × ${format(j)} × ${format(d)} × 1.6 = ${format(perM2, 3)} كجم/م²",
                            "الإجمالي مع 10% = ${format(perM2, 3)} × ${format(area)} × 1.1 = ${format(totalKg, 1)} كجم"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "tile_skirting",
            tradeId = TRADE_ID,
            title = "أمتار الوزر (النعلات) وعدد البلاط لها",
            shortDescription = "احسب طول وزر السيراميك وكام بلاطة تتقطع عشان تطلعه",
            equationDisplay = "طول الوزر = المحيط − عرض الأبواب  |  البلاط المطلوب حسب ارتفاع الوزر",
            variables = listOf(
                "ارتفاع الوزر" to "غالباً من 8 إلى 12 سم (فمثلاً بلاطة 60 سم تطلع 5 أو 6 شرائط وزر)"
            ),
            explanation = "بدل ما تنسى الوزر وتشتريه بعد ما الشغل يخلص بتشغيلة مختلفة، احسبه مع السيراميك من أول مرة.",
            practicalTip = "القطع اليدوي للوزر أحياناً بيكسر قطعة أو اتنين، فزود بلاطتين احتياطي.",
            outputUnit = "متر طولي",
            keywords = listOf("وزر", "نعلة", "تقطيع", "سيراميك", "محيط"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "4.5"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "4"),
                InputField(id = "doors", label = "مجموع عرض الأبواب", unit = "متر", defaultValue = "0.9", allowZero = true),
                InputField(id = "tile_l_cm", label = "طول البلاطة", unit = "سم", defaultValue = "60"),
                InputField(id = "skirt_h_cm", label = "ارتفاع الوزر", unit = "سم", defaultValue = "10")
            ),
            calculate = { nums, _ ->
                val l = nums.req("length")
                val w = nums.req("width")
                val d = nums.req("doors", 0.0)
                val tl = nums.req("tile_l_cm")
                val sh = nums.req("skirt_h_cm")
                val netLen = maxOf(0.0, 2.0 * (l + w) - d)
                val stripsPerTile = maxOf(1, kotlin.math.floor(tl / sh).toInt())
                val metersPerTile = stripsPerTile * (tl / 100.0)
                val tilesNeeded = ceil((netLen * 1.1) / metersPerTile).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "طول الوزر الصافي",
                        primaryValue = format(netLen, 2),
                        primaryUnit = "متر طولي",
                        breakdown = listOf(
                            ResultRow("الشرائط من كل بلاطة (مربعة)", "$stripsPerTile", "شريط"),
                            ResultRow("عدد البلاط المطلوب للوزر (مع 10%)", "$tilesNeeded", "بلاطة", true)
                        ),
                        stepByStep = listOf(
                            "المحيط الصافي = 2 × (${format(l)} + ${format(w)}) − ${format(d)} = ${format(netLen, 2)} م",
                            "كل بلاطة تعطي تقريباً $stripsPerTile شريط × ${format(tl / 100.0, 2)} م = ${format(metersPerTile, 2)} م طولي"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "tile_hdf_parquet",
            tradeId = TRADE_ID,
            title = "كمية باركيه HDF والكراتين",
            shortDescription = "احسب مسطح الباركيه والكراتين والفوم تحت الأرضية",
            equationDisplay = "الكراتين = ⌈(المساحة × (1 + الهالك)) ÷ مساحة الكرتونة⌉",
            variables = listOf(
                "الفوم العازل" to "بيتفرش تحت الـ HDF بنفس المساحة الصافية تقريباً (رول 20 أو 50 م²)"
            ),
            explanation = "بتسهل عليك تجهيز طلبية الـ HDF شاملة كراتين الألواح ورول الفوم العازل للصوت والرطوبة.",
            practicalTip = "اترك فاصل تمدد 8–10 مم عند كل الحوائط (بيتغطى بعدين بالوزر).",
            outputUnit = "كرتونة",
            keywords = listOf("باركيه", "hdf", "خشب أرضية", "فوم", "كراتين"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة الأرضية", unit = "م²", defaultValue = "22"),
                InputField(id = "box_m2", label = "مساحة الكرتونة الواحدة", unit = "م²/كرتونة", defaultValue = "2.13"),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "8", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val box = nums.req("box_m2")
                val waste = nums.req("waste", 0.0)
                val withWaste = area * (1.0 + waste / 100.0)
                val boxes = ceil(withWaste / box).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد كراتين الباركيه / HDF",
                        primaryValue = "$boxes",
                        primaryUnit = "كرتونة",
                        breakdown = listOf(
                            ResultRow("المساحة مع الهالك", format(withWaste, 2), "م²", true),
                            ResultRow("رول الفوم العازل المطلوب", format(area * 1.05, 1), "م²")
                        ),
                        stepByStep = listOf(
                            "مع الهالك = ${format(area)} × (1 + ${format(waste)}%) = ${format(withWaste, 2)} م²",
                            "الكراتين = ⌈${format(withWaste, 2)} ÷ ${format(box)}⌉ = $boxes كرتونة"
                        )
                    )
                )
            }
        )
    )
}
