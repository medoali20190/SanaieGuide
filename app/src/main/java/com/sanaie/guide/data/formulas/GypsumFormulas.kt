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

object GypsumFormulas {
    const val TRADE_ID = "gypsum"

    val all: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            id = "gyp_boards_count",
            tradeId = TRADE_ID,
            title = "عدد ألواح الجبس بورد (سقف أو حائط)",
            shortDescription = "احسب كام لوح جبس بورد (1.2×2.4 أو 1.2×3) تحتاج شامل الهالك",
            equationDisplay = "عدد الألواح = ⌈(المساحة × (1 + الهالك)) ÷ مساحة اللوح⌉",
            variables = listOf(
                "اللوح القياسي" to "1.20 × 2.40 م (= 2.88 م²) أو 1.20 × 3.00 م (= 3.60 م²)",
                "وجهين للحائط" to "لو قاطع جبس بورد (بارتيشن) من وجهين اضرب المساحة × 2"
            ),
            explanation = "سواء بتشتغل سقف فلات أو بيت نور أو بارتيشن من وجهين، المعادلة بتطلع عدد الألواح المضبوطة مع الهالك.",
            practicalTip = "للأسقف ذات الديكورات والمنحنيات زود نسبة الهالك إلى 15–20%.",
            outputUnit = "لوح",
            keywords = listOf("جبس بورد", "ألواح", "سقف", "بارتيشن", "أخضر", "أحمر", "أبيض"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة السقف أو الحائط", unit = "م²", defaultValue = "25"),
                InputField(
                    id = "sides", label = "عدد أوجه التركيب", defaultValue = "1",
                    options = listOf(SelectOption("1", "وجه واحد (سقف)"), SelectOption("2", "وجهين (حائط/قاطع)"))
                ),
                InputField(
                    id = "board_size", label = "مقاس اللوح", defaultValue = "2.88",
                    options = listOf(
                        SelectOption("2.88", "1.2×2.4 م (2.88 م²)"),
                        SelectOption("3.6", "1.2×3.0 م (3.60 م²)")
                    )
                ),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "10", allowZero = true)
            ),
            calculate = { nums, choices ->
                val area = nums.req("area")
                val sides = choices.choice("sides", "1").toInt()
                val boardA = choices.choice("board_size", "2.88").toDouble()
                val waste = nums.req("waste", 0.0)
                val totalArea = area * sides * (1.0 + waste / 100.0)
                val boards = ceil(totalArea / boardA).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد ألواح الجبس بورد",
                        primaryValue = "$boards",
                        primaryUnit = "لوح",
                        breakdown = listOf(
                            ResultRow("المساحة الإجمالية مع الهالك", format(totalArea, 2), "م²", true),
                            ResultRow("إجمالي مساحة الألواح المشتراة", format(boards * boardA, 2), "م²")
                        ),
                        stepByStep = listOf(
                            "المساحة الكلية = ${format(area)} × $sides × (1 + ${format(waste)}%) = ${format(totalArea, 2)} م²",
                            "عدد الألواح = ⌈${format(totalArea, 2)} ÷ ${format(boardA, 2)}⌉ = $boards لوح"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gyp_framing_profiles",
            tradeId = TRADE_ID,
            title = "الأوميجا والسي تشانل والزوايا",
            shortDescription = "احسب كميات الأعواد المعدنية (شاسيه الجبس بورد) لأي سقف فلات",
            equationDisplay = "الأوميجا ≈ 0.85 عود/م² | السي تشانل ≈ 0.45 عود/م² | الزاوية = المحيط ÷ 3 م",
            variables = listOf(
                "الأوميجا (Omega)" to "كل 40–60 سم، طول العود 3 م",
                "السي تشانل (C-channel)" to "كل 100–120 سم، طول العود 3 م",
                "الزاوية (L-angle)" to "تثبّت على محيط الغرفة، طول العود 3 م"
            ),
            explanation = "المعادلة دي بتطلعلك طلبية الصاج (الأوميجا والسي والزاوية) كلها مع بعض عشان تشتريها في مشوار واحد.",
            practicalTip = "في الأسقف الثقيلة أو القريبة من رطوبة، قرّب المسافة بين الأوميجا لـ 40 سم بدل 60 سم.",
            outputUnit = "عود",
            keywords = listOf("أوميجا", "سي تشانل", "زاوية", "شاسيه", "صاج", "جبس"),
            inputs = listOf(
                InputField(id = "length", label = "طول الغرفة", unit = "متر", defaultValue = "5"),
                InputField(id = "width", label = "عرض الغرفة", unit = "متر", defaultValue = "4")
            ),
            calculate = { nums, _ ->
                val l = nums.req("length")
                val w = nums.req("width")
                val area = l * w
                val perimeter = 2.0 * (l + w)
                val omega = ceil(area * 0.85).toInt()
                val cChannel = ceil(area * 0.45).toInt()
                val lAngle = ceil((perimeter / 3.0) * 1.1).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "أعواد الأوميجا (3 م)",
                        primaryValue = "$omega",
                        primaryUnit = "عود",
                        breakdown = listOf(
                            ResultRow("أعواد السي تشانل (3 م)", "$cChannel", "عود", true),
                            ResultRow("أعواد الزاوية L (3 م)", "$lAngle", "عود", true),
                            ResultRow("مساحة السقف", format(area, 2), "م²"),
                            ResultRow("محيط الغرفة", format(perimeter, 2), "متر")
                        ),
                        stepByStep = listOf(
                            "المساحة = ${format(l)} × ${format(w)} = ${format(area, 2)} م² | المحيط = ${format(perimeter, 2)} م",
                            "الأوميجا ≈ ⌈${format(area)} × 0.85⌉ = $omega | السي ≈ $cChannel | الزاوية ≈ $lAngle"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gyp_screws_anchors",
            tradeId = TRADE_ID,
            title = "المسامير والتيش والفشار",
            shortDescription = "احسب عدد مسامير الجبس والفشار والتيش/الواير لتثبيت السقف",
            equationDisplay = "مسامير جبس ≈ 20/م² | تيش وفشار ≈ 1.2/م² | مسمار تك ≈ 6/م²",
            variables = listOf(
                "مسمار جبس 25 مم" to "لتثبيت اللوح في الأوميجا (حوالي 25–30 مسمار لكل لوح)",
                "مسمار تك (تكس)" to "لتثبيت الأوميجا في السي تشانل"
            ),
            explanation = "المسامير والاكسسوارات الصغيرة هي أكتر حاجة بتخلص وسط الشغل وتوقفك. احسبها بزيادة بسيطة عشان تخلص في وقتك.",
            practicalTip = "علبة مسامير الجبس غالباً فيها 1000 مسمار، وممكن تزود شوية لو فيه ديكورات.",
            outputUnit = "مسمار",
            keywords = listOf("مسامير", "تيش", "فشار", "تك", "جبس بورد", "اكسسوار"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة السقف", unit = "م²", defaultValue = "30")
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val gypScrews = ceil(area * 22.0).toInt()
                val tekScrews = ceil(area * 6.0).toInt()
                val anchors = ceil(area * 1.3).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "مسامير الجبس بورد",
                        primaryValue = "$gypScrews",
                        primaryUnit = "مسمار",
                        breakdown = listOf(
                            ResultRow("مسامير تك (صاج)", "$tekScrews", "مسمار"),
                            ResultRow("تيش / فشار / عصافير تعليق", "$anchors", "طقم", true)
                        ),
                        stepByStep = listOf(
                            "مسامير الجبس ≈ ${format(area)} × 22 = $gypScrews",
                            "التيش والفشار ≈ ${format(area)} × 1.3 = $anchors"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gyp_joint_tape",
            tradeId = TRADE_ID,
            title = "معجون الفواصل وشريط الفايبر",
            shortDescription = "احسب كمية شريط الجوينت ومعجون الفواصل لتسكير اللحامات",
            equationDisplay = "المعجون ≈ 0.4 كجم/م² | شريط الفايبر ≈ 1.4 متر طولي/م²",
            variables = listOf(
                "شريط الجوينت" to "لفة الفايبر غالباً 45 م أو 90 م"
            ),
            explanation = "لتفادي شروخ الفواصل بين ألواح الجبس، لازم شريط فايبر ومعجون مخصص للفواصل (بمعيار كافٍ من غير ما يخلص).",
            practicalTip = "ما تستخدمش معجون النقاشة العادي في الفواصل الأساسية للجبس بورد عشان بيشقق.",
            outputUnit = "كجم",
            keywords = listOf("جوينت", "شريط", "فايبر", "معجون فواصل", "لحامات"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة الجبس بورد", unit = "م²", defaultValue = "40")
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val puttyKg = area * 0.45
                val tapeM = area * 1.4
                val rolls45 = ceil(tapeM / 45.0).toInt()
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "معجون الفواصل المطلوب",
                        primaryValue = format(puttyKg, 1),
                        primaryUnit = "كجم",
                        breakdown = listOf(
                            ResultRow("طول شريط الفايبر", format(tapeM, 0), "متر"),
                            ResultRow("لفات الفايبر (لفة 45 م)", "$rolls45", "لفة", true)
                        ),
                        stepByStep = listOf(
                            "المعجون ≈ ${format(area)} × 0.45 = ${format(puttyKg, 1)} كجم",
                            "شريط الفايبر ≈ ${format(area)} × 1.4 = ${format(tapeM, 0)} م"
                        )
                    )
                )
            }
        ),

        FormulaDefinition(
            id = "gyp_tiles_60x60",
            tradeId = TRADE_ID,
            title = "بلاطات السقف المعلق 60×60",
            shortDescription = "احسب عدد بلاطات الأرمسترونج أو الجبس 60×60 والزوايا والتي",
            equationDisplay = "عدد البلاطات = ⌈المساحة ÷ 0.36 × (1 + الهالك)⌉",
            variables = listOf(
                "0.36 م²" to "مساحة البلاطة الواحدة (0.60 × 0.60 م)"
            ),
            explanation = "سريع للمكاتب والمحلات والمطابخ اللي بتركّب سقف معلق بلاطات قابلة للفك.",
            practicalTip = "اعمل حساب الكشافات 60×60 لأنها بتتحط مكان البلاطات وبتقلل عدد البلاطات المطلوب.",
            outputUnit = "بلاطة",
            keywords = listOf("60×60", "أرمسترونج", "سقف معلق", "بلاط سقف"),
            inputs = listOf(
                InputField(id = "area", label = "مساحة السقف", unit = "م²", defaultValue = "36"),
                InputField(id = "lights", label = "عدد كشافات 60×60 (تُخصم)", unit = "كشاف", defaultValue = "4", isOptional = true, allowZero = true, isInteger = true),
                InputField(id = "waste", label = "نسبة الهالك", unit = "%", defaultValue = "8", allowZero = true)
            ),
            calculate = { nums, _ ->
                val area = nums.req("area")
                val lights = nums.req("lights", 0.0).toInt()
                val waste = nums.req("waste", 0.0)
                val rawTiles = ceil((area / 0.36) * (1.0 + waste / 100.0)).toInt()
                val netTiles = maxOf(0, rawTiles - lights)
                CalculationOutput.Success(
                    CalculationResult(
                        primaryLabel = "عدد البلاطات المطلوب",
                        primaryValue = "$netTiles",
                        primaryUnit = "بلاطة (60×60)",
                        breakdown = listOf(
                            ResultRow("قبل خصم الكشافات", "$rawTiles", "بلاطة"),
                            ResultRow("التقريبي بالمتر المربع", format(netTiles * 0.36, 2), "م²", true)
                        ),
                        stepByStep = listOf(
                            "البلاطات مع الهالك = ⌈(${format(area)} ÷ 0.36) × (1 + ${format(waste)}%)⌉ = $rawTiles",
                            "بعد خصم $lights كشاف = $netTiles بلاطة"
                        )
                    )
                )
            }
        )
    )
}
