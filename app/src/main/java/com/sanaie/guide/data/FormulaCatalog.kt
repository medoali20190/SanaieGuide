package com.sanaie.guide.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Foundation
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Roofing
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Texture
import androidx.compose.material.icons.rounded.Window
import com.sanaie.guide.data.formulas.AluminumGlassFormulas
import com.sanaie.guide.data.formulas.CarpentryFormulas
import com.sanaie.guide.data.formulas.ElectricalFormulas
import com.sanaie.guide.data.formulas.EngineeringMgmtFormulas
import com.sanaie.guide.data.formulas.FoundationsGeoFormulas
import com.sanaie.guide.data.formulas.GypsumFormulas
import com.sanaie.guide.data.formulas.HvacFormulas
import com.sanaie.guide.data.formulas.InsulationGeneralFormulas
import com.sanaie.guide.data.formulas.MasonryFormulas
import com.sanaie.guide.data.formulas.MetalworkFormulas
import com.sanaie.guide.data.formulas.PaintingFormulas
import com.sanaie.guide.data.formulas.PlasteringFormulas
import com.sanaie.guide.data.formulas.PlumbingFormulas
import com.sanaie.guide.data.formulas.RebarDesignFormulas
import com.sanaie.guide.data.formulas.StructuralAnalysisFormulas
import com.sanaie.guide.data.formulas.SurveyingEarthworksFormulas
import com.sanaie.guide.data.formulas.TilingFormulas

object FormulaCatalog {

    val engineeringTrades: List<TradeCategory> = listOf(
        TradeCategory(
            id = SurveyingEarthworksFormulas.TRADE_ID,
            name = "المساحة وأعمال التربة",
            subtitle = "الحفر والردم والانتفاش والميول",
            description = "معادلات الحفر والردم ومعاملات الانتفاش والدمك والميزانية الشبكية وعدد النقلات ومساحة الأراضي غير المنتظمة.",
            icon = Icons.Rounded.Terrain,
            accentHex = 0xFF0F766E,
            softBgHex = 0xFFCCFBF1
        ),
        TradeCategory(
            id = FoundationsGeoFormulas.TRADE_ID,
            name = "الأساسات والجوتقنية",
            subtitle = "القواعد والتربة والخوازيق والضغط",
            description = "الأبعاد المبدئية للقواعد، التحقق من إجهاد التربة، الخوازيق وتكعيبها، تحويل المتر الأسطواني لمكعب، ضغط رانكن، والهبوط.",
            icon = Icons.Rounded.Foundation,
            accentHex = 0xFF9A3412,
            softBgHex = 0xFFFFEDD5
        ),
        TradeCategory(
            id = StructuralAnalysisFormulas.TRADE_ID,
            name = "التحليل الإنشائي والكمرات",
            subtitle = "العزوم والقص والأحمال والأعمدة",
            description = "تحليل الكمرات البسيطة والكابولي، تصعيد الأحمال القصوى (ECP/ACI)، خصائص القطاع، والعمود القصير.",
            icon = Icons.Rounded.AccountTree,
            accentHex = 0xFF1D4ED8,
            softBgHex = 0xFFDBEAFE
        ),
        TradeCategory(
            id = RebarDesignFormulas.TRADE_ID,
            name = "تسليح الخرسانة والكانات",
            subtitle = "As والتراكب والكانات وBBS",
            description = "حساب حديد الكمرات، طول التماسك والتراكب، تفريد الكانات BBS، نسبة التسليح، واستبدال الأقطار.",
            icon = Icons.Rounded.Engineering,
            accentHex = 0xFF4338CA,
            softBgHex = 0xFFE0E7FF
        ),
        TradeCategory(
            id = EngineeringMgmtFormulas.TRADE_ID,
            name = "إدارة المشاريع والجودة",
            subtitle = "المكعبات والشدات والزمن والمستخلص",
            description = "تكسير مكعبات الخرسانة، نسبة w/c، حصر الشدات الخشبية، مدة الأنشطة، المسار الحرج، EVM، والمستخلصات.",
            icon = Icons.Rounded.Assessment,
            accentHex = 0xFF047857,
            softBgHex = 0xFFD1FAE5
        )
    )

    val craftsmanTrades: List<TradeCategory> = listOf(
        TradeCategory(
            id = ElectricalFormulas.TRADE_ID,
            name = "الكهربائي",
            subtitle = "الأسلاك والقواطع والأمبير والإضاءة",
            description = "معادلات حساب التيار ومقاطع الأسلاك وهبوط الجهد واختيار القواطع والاستهلاك والإضاءة.",
            icon = Icons.Rounded.Bolt,
            accentHex = 0xFFD97706,
            softBgHex = 0xFFFEF3C7
        ),
        TradeCategory(
            id = PlumbingFormulas.TRADE_ID,
            name = "السباك",
            subtitle = "الميول والخزانات والضغط والمواسير",
            description = "حسابات ميل الصرف وسعة الخزانات وضغط المياه ومعدل التدفق وكمية المواسير والسخان.",
            icon = Icons.Rounded.Plumbing,
            accentHex = 0xFF0284C7,
            softBgHex = 0xFFE0F2FE
        ),
        TradeCategory(
            id = CarpentryFormulas.TRADE_ID,
            name = "النجار",
            subtitle = "التكعيب والألواح والسلم والزوايا",
            description = "حساب تكعيب الخشب وعدد ألواح الكونتر وتقسيم درجات السلم وضبط الزاوية القائمة وزوايا المنشار.",
            icon = Icons.Rounded.Carpenter,
            accentHex = 0xFF92400E,
            softBgHex = 0xFFFDE68A
        ),
        TradeCategory(
            id = PaintingFormulas.TRADE_ID,
            name = "النقاش",
            subtitle = "الدهان والمعجون والسيلر والورق",
            description = "حساب مساحات الحوائط وكمية البلاستيك والزيت والمعجون والسيلر وورق الحائط ونسب التخفيف.",
            icon = Icons.Rounded.FormatPaint,
            accentHex = 0xFF7C3AED,
            softBgHex = 0xFFEDE9FE
        ),
        TradeCategory(
            id = PlasteringFormulas.TRADE_ID,
            name = "مبيض المحارة",
            subtitle = "المساحة والمونة والطرطشة والشكائر",
            description = "حساب مسطح المحارة الصافي وكميات الأسمنت والرمل والطرطشة والمونة الجاهزة وتكلفة الشغل.",
            icon = Icons.Rounded.Texture,
            accentHex = 0xFF475569,
            softBgHex = 0xFFE2E8F0
        ),
        TradeCategory(
            id = TilingFormulas.TRADE_ID,
            name = "السيراميك والبلاط",
            subtitle = "الكراتين والغراء والسقية والوزر",
            description = "حساب عدد البلاط والكراتين ومادة اللصق وسقية الفواصل والوزر وأرضيات HDF.",
            icon = Icons.Rounded.GridView,
            accentHex = 0xFF0D9488,
            softBgHex = 0xFFCCFBF1
        ),
        TradeCategory(
            id = MasonryFormulas.TRADE_ID,
            name = "البناء والخرسانة",
            subtitle = "الطوب والصبة والحديد والتكعيب",
            description = "حساب عدد الطوب ومكونات الخرسانة ووزن حديد التسليح والقواعد والأعمدة والسقف.",
            icon = Icons.Rounded.Layers,
            accentHex = 0xFFB91C1C,
            softBgHex = 0xFFFEE2E2
        ),
        TradeCategory(
            id = MetalworkFormulas.TRADE_ID,
            name = "الحداد واللحام",
            subtitle = "وزن الصاج والعلب والدرفلة واللحام",
            description = "حساب وزن الصاج والعلب والمواسير والخوص وطول القوس وأمبير ماكينة اللحام.",
            icon = Icons.Rounded.Build,
            accentHex = 0xFF334155,
            softBgHex = 0xFFE2E8F0
        ),
        TradeCategory(
            id = GypsumFormulas.TRADE_ID,
            name = "الجبس بورد",
            subtitle = "الألواح والأوميجا والمسامير والفواصل",
            description = "حساب ألواح الجبس بورد وأعواد الشاسيه والمسامير ومعجون الفواصل وبلاطات 60×60.",
            icon = Icons.Rounded.Roofing,
            accentHex = 0xFF2563EB,
            softBgHex = 0xFFDBEAFE
        ),
        TradeCategory(
            id = HvacFormulas.TRADE_ID,
            name = "التبريد والتكييف",
            subtitle = "القدرة والتحويل والشفاطات والفريون",
            description = "حساب قدرة التكييف والتحويل بين BTU والحصان وتدفق الهواء CFM ومقاس الدكت وإضافة الفريون.",
            icon = Icons.Rounded.AcUnit,
            accentHex = 0xFF0891B2,
            softBgHex = 0xFFCFFAFE
        ),
        TradeCategory(
            id = AluminumGlassFormulas.TRADE_ID,
            name = "الألوميتال والزجاج",
            subtitle = "وزن الزجاج والتقطيع والكاوتش والتسعير",
            description = "حساب وزن الزجاج وتقطيع ضلف الشباك الجرار والكاوتش والسيليكون والتكلفة بالمتر.",
            icon = Icons.Rounded.Window,
            accentHex = 0xFF4F46E5,
            softBgHex = 0xFFE0E7FF
        ),
        TradeCategory(
            id = InsulationGeneralFormulas.TRADE_ID,
            name = "العزل وحسابات عامة",
            subtitle = "الممبرين والأشكال والنسبة والتحويلات",
            description = "حساب لفات العزل والعزل الأسمنتي والمساحات والحجوم والنسبة المئوية ومحوّل الوحدات.",
            icon = Icons.Rounded.SquareFoot,
            accentHex = 0xFF059669,
            softBgHex = 0xFFD1FAE5
        )
    )

    val trades: List<TradeCategory> = craftsmanTrades + engineeringTrades

    val builtInFormulas: List<FormulaDefinition> = buildList {
        // Engineering stages
        addAll(SurveyingEarthworksFormulas.all)
        addAll(FoundationsGeoFormulas.all)
        addAll(StructuralAnalysisFormulas.all)
        addAll(RebarDesignFormulas.all)
        addAll(EngineeringMgmtFormulas.all)
        // Craftsmen trades
        addAll(ElectricalFormulas.all)
        addAll(PlumbingFormulas.all)
        addAll(CarpentryFormulas.all)
        addAll(PaintingFormulas.all)
        addAll(PlasteringFormulas.all)
        addAll(TilingFormulas.all)
        addAll(MasonryFormulas.all)
        addAll(MetalworkFormulas.all)
        addAll(GypsumFormulas.all)
        addAll(HvacFormulas.all)
        addAll(AluminumGlassFormulas.all)
        addAll(InsulationGeneralFormulas.all)
    }

    private val tradeMap = trades.associateBy { it.id }

    @Volatile
    var allFormulas: List<FormulaDefinition> = builtInFormulas
        private set

    @Volatile
    var remoteFormulaCount: Int = 0
        private set

    @Volatile
    private var formulaMap: Map<String, FormulaDefinition> = emptyMap()

    @Volatile
    private var formulasByTradeMap: Map<String, List<FormulaDefinition>> = emptyMap()

    @Volatile
    private var formulaCountMap: Map<String, Int> = emptyMap()

    @Volatile
    var engineeringFormulaCount: Int = 0
        private set

    @Volatile
    var craftsmanFormulaCount: Int = 0
        private set

    // Pre-normalized search index eliminates StringBuilder + regex/replace allocations per keystroke.
    @Volatile
    private var searchIndex: Map<String, String> = emptyMap()

    init {
        rebuildIndexes(builtInFormulas, 0)
    }

    /**
     * Merges remote formulas into the catalog (adds new IDs or overrides matching built-in IDs)
     * and atomically rebuilds lookup and search indexes.
     */
    @Synchronized
    fun applyDynamicFormulas(remoteFormulas: List<FormulaDefinition>) {
        if (remoteFormulas.isEmpty()) {
            rebuildIndexes(builtInFormulas, 0)
            return
        }
        val validRemote = remoteFormulas.filter { it.tradeId in tradeMap }
        val remoteById = validRemote.associateBy { it.id }
        val merged = buildList {
            builtInFormulas.forEach { builtin ->
                add(remoteById[builtin.id] ?: builtin)
            }
            val builtInIds = builtInFormulas.mapTo(mutableSetOf()) { it.id }
            validRemote.forEach { remote ->
                if (remote.id !in builtInIds) {
                    add(remote)
                }
            }
        }
        rebuildIndexes(merged, validRemote.size)
    }

    @Synchronized
    fun resetToBuiltIn() {
        rebuildIndexes(builtInFormulas, 0)
    }

    private fun rebuildIndexes(formulas: List<FormulaDefinition>, remoteCount: Int) {
        val fMap = formulas.associateBy { it.id }
        val byTrade = formulas.groupBy { it.tradeId }
        val counts = byTrade.mapValues { it.value.size }
        val index = formulas.associate { formula ->
            val trade = tradeMap[formula.tradeId]
            val raw = buildString {
                append(formula.title).append(' ')
                append(formula.shortDescription).append(' ')
                append(formula.outputUnit).append(' ')
                append(trade?.name.orEmpty()).append(' ')
                append(trade?.subtitle.orEmpty()).append(' ')
                append(formula.keywords.joinToString(" "))
            }
            formula.id to normalizeArabic(raw.lowercase())
        }
        allFormulas = formulas
        formulaMap = fMap
        formulasByTradeMap = byTrade
        formulaCountMap = counts
        engineeringFormulaCount = engineeringTrades.sumOf { counts[it.id] ?: 0 }
        craftsmanFormulaCount = craftsmanTrades.sumOf { counts[it.id] ?: 0 }
        searchIndex = index
        remoteFormulaCount = remoteCount
    }

    fun getTrade(tradeId: String): TradeCategory? = tradeMap[tradeId]

    fun getFormula(formulaId: String): FormulaDefinition? = formulaMap[formulaId]

    fun getFormulasForTrade(tradeId: String): List<FormulaDefinition> =
        formulasByTradeMap[tradeId].orEmpty()

    fun getFormulaCount(tradeId: String): Int = formulaCountMap[tradeId] ?: 0

    fun search(query: String, tradeId: String? = null): List<FormulaDefinition> {
        val base = if (tradeId != null) getFormulasForTrade(tradeId) else allFormulas
        val q = query.trim()
        if (q.isEmpty()) return base
        val normalizedQ = normalizeArabic(q.lowercase())
        return base.filter { formula ->
            searchIndex[formula.id]?.contains(normalizedQ) == true
        }
    }

    private fun normalizeArabic(text: String): String = text
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace("ؤ", "و")
        .replace("ئ", "ي")
}
