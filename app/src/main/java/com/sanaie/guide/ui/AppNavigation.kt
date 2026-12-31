package com.sanaie.guide.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.sanaie.guide.data.FormulaCatalog
import com.sanaie.guide.data.UserPreferences
import com.sanaie.guide.ui.components.UpdatesDialog
import com.sanaie.guide.ui.screens.FormulaCalculatorScreen
import com.sanaie.guide.ui.screens.HomeScreen
import com.sanaie.guide.ui.screens.TradeFormulasScreen
import com.sanaie.guide.ui.theme.SanaieGuideTheme
import com.sanaie.guide.update.AppUpdater
import com.sanaie.guide.update.UpdateCheckResult
import com.sanaie.guide.update.UpdateConfig
import com.sanaie.guide.update.UpdateManifest
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object Home : AppRoute
    data class Trade(val tradeId: String) : AppRoute
    data class Formula(val formulaId: String) : AppRoute
}

@Composable
fun SanaieGuideApp(hostActivity: androidx.activity.ComponentActivity? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { UserPreferences(context) }

    var darkTheme by remember { mutableStateOf(prefs.isDarkTheme()) }

    androidx.compose.runtime.SideEffect {
        hostActivity?.window?.let { window ->
            val controller = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
            // TopAppBar is dark (Navy in light mode, #141518 in dark mode), so always use white status bar icons.
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    var favoriteIds by remember { mutableStateOf(prefs.getFavorites()) }
    var recentIds by remember { mutableStateOf(prefs.getRecentIds()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedHomeTabIndex by remember { mutableIntStateOf(0) }
    val homeListState = rememberLazyListState()
    val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.Home) }
    val currentRoute = backStack.last()

    // Live updates & dynamic formulas state
    var manifestUrl by remember {
        val saved = prefs.getManifestUrl()
        val resolved = if (UpdateConfig.isConfiguredUrl(saved)) saved else UpdateConfig.DEFAULT_MANIFEST_URL
        if (saved != resolved && saved.contains(UpdateConfig.PLACEHOLDER_MARKER)) {
            prefs.setManifestUrl(resolved)
        }
        mutableStateOf(resolved)
    }
    var remoteFormulasVersion by remember { mutableIntStateOf(prefs.getRemoteFormulasVersion()) }
    var catalogRevision by remember { mutableIntStateOf(0) }
    var showUpdatesDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var updateStatusMessage by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<UpdateManifest?>(null) }

    // Load cached dynamic formulas immediately once (offline-first).
    LaunchedEffect(Unit) {
        val cached = AppUpdater.loadCachedFormulas(context)
        if (cached != null && cached.formulas.isNotEmpty()) {
            FormulaCatalog.applyDynamicFormulas(cached.formulas)
            remoteFormulasVersion = maxOf(remoteFormulasVersion, cached.version)
            catalogRevision++
        }
        // Silent background check on launch only if the user has configured a real URL.
        if (UpdateConfig.isConfiguredUrl(manifestUrl)) {
            when (val res = AppUpdater.checkForUpdates(context, manifestUrl, remoteFormulasVersion)) {
                is UpdateCheckResult.AppUpdateAvailable -> {
                    availableUpdate = res.manifest
                    if (res.updatedFormulasCount > 0) {
                        AppUpdater.loadCachedFormulas(context)?.let {
                            FormulaCatalog.applyDynamicFormulas(it.formulas)
                            remoteFormulasVersion = res.manifest.formulasVersion
                            prefs.setRemoteFormulasVersion(res.manifest.formulasVersion)
                            catalogRevision++
                        }
                    }
                    updateStatusMessage = "يتوفر إصدار جديد من التطبيق!"
                }
                is UpdateCheckResult.UpToDate -> {
                    if (res.updatedFormulasCount > 0) {
                        AppUpdater.loadCachedFormulas(context)?.let {
                            FormulaCatalog.applyDynamicFormulas(it.formulas)
                            remoteFormulasVersion = res.manifest.formulasVersion
                            prefs.setRemoteFormulasVersion(res.manifest.formulasVersion)
                            catalogRevision++
                        }
                        Toast.makeText(
                            context,
                            "تم تحديث ${res.updatedFormulasCount} معادلة تلقائياً!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                else -> Unit
            }
        }
    }

    val runManualUpdateCheck: (String) -> Unit = { urlToUse ->
        scope.launch {
            isCheckingUpdate = true
            updateStatusMessage = null
            when (val res = AppUpdater.checkForUpdates(context, urlToUse, remoteFormulasVersion)) {
                is UpdateCheckResult.UpToDate -> {
                    availableUpdate = null
                    if (res.updatedFormulasCount > 0) {
                        AppUpdater.loadCachedFormulas(context)?.let {
                            FormulaCatalog.applyDynamicFormulas(it.formulas)
                            remoteFormulasVersion = res.manifest.formulasVersion
                            prefs.setRemoteFormulasVersion(res.manifest.formulasVersion)
                            catalogRevision++
                        }
                        updateStatusMessage = "التطبيق محدّث وتم تنزيل ${res.updatedFormulasCount} معادلة جديدة مباشرة!"
                    } else {
                        updateStatusMessage = "التطبيق والمعادلات على أحدث إصدار."
                    }
                }
                is UpdateCheckResult.AppUpdateAvailable -> {
                    availableUpdate = res.manifest
                    if (res.updatedFormulasCount > 0) {
                        AppUpdater.loadCachedFormulas(context)?.let {
                            FormulaCatalog.applyDynamicFormulas(it.formulas)
                            remoteFormulasVersion = res.manifest.formulasVersion
                            prefs.setRemoteFormulasVersion(res.manifest.formulasVersion)
                            catalogRevision++
                        }
                    }
                    updateStatusMessage = if (res.updatedFormulasCount > 0) {
                        "تم تحديث ${res.updatedFormulasCount} معادلة ويتوفر أيضاً إصدار جديد للتطبيق!"
                    } else {
                        "يتوفر إصدار جديد جاهز للتحميل والتثبيت."
                    }
                }
                is UpdateCheckResult.NotConfigured -> updateStatusMessage = res.message
                is UpdateCheckResult.Failed -> updateStatusMessage = res.message
            }
            isCheckingUpdate = false
        }
    }

    val startApkUpdate: (UpdateManifest) -> Unit = { manifest ->
        if (!AppUpdater.canInstallPackages(context)) {
            updateStatusMessage = "من فضلك اسمح بتثبيت التحديثات من التطبيق، ثم اضغط «تحميل وتثبيت» مرة أخرى."
            AppUpdater.openInstallPermissionSettings(context)
        } else {
            scope.launch {
                isDownloadingUpdate = true
                downloadProgress = 0
                val result = AppUpdater.downloadApk(context, manifest.apkUrl) { pct ->
                    downloadProgress = pct
                }
                isDownloadingUpdate = false
                result.onSuccess { file ->
                    updateStatusMessage = "تم التحميل بنجاح — جاري فتح المثبّت..."
                    AppUpdater.launchApkInstaller(context, file)
                }.onFailure {
                    updateStatusMessage = "فشل تحميل ملف التحديث. تحقق من الرابط والإنترنت."
                }
            }
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        backStack.removeAt(backStack.lastIndex)
    }

    val openFormula = remember {
        { formulaId: String ->
            recentIds = prefs.recordRecent(formulaId)
            backStack.add(AppRoute.Formula(formulaId))
            Unit
        }
    }

    val toggleFavorite = remember {
        { formulaId: String ->
            favoriteIds = prefs.toggleFavorite(formulaId)
        }
    }

    val openTrade = remember {
        { tradeId: String ->
            backStack.add(AppRoute.Trade(tradeId))
            Unit
        }
    }

    val goBack = remember {
        {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        }
    }

    val toggleTheme = remember {
        {
            darkTheme = !darkTheme
            prefs.setDarkTheme(darkTheme)
        }
    }

    SanaieGuideTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            // Instant screen swap avoids Crossfade's double-composition and 300ms frame lag.
            key(currentRoute, catalogRevision) {
                when (val route = currentRoute) {
                    is AppRoute.Home -> HomeScreen(
                        listState = homeListState,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedTabIndex = selectedHomeTabIndex,
                        onSelectTabIndex = { selectedHomeTabIndex = it },
                        favoriteIds = favoriteIds,
                        recentIds = recentIds,
                        darkTheme = darkTheme,
                        hasUpdateBadge = availableUpdate != null,
                        onOpenUpdates = { showUpdatesDialog = true },
                        onToggleTheme = toggleTheme,
                        onSelectTrade = openTrade,
                        onSelectFormula = openFormula,
                        onToggleFavorite = toggleFavorite
                    )

                    is AppRoute.Trade -> {
                        val trade = FormulaCatalog.getTrade(route.tradeId)
                        if (trade != null) {
                            TradeFormulasScreen(
                                trade = trade,
                                favoriteIds = favoriteIds,
                                onBack = goBack,
                                onSelectFormula = openFormula,
                                onToggleFavorite = toggleFavorite
                            )
                        }
                    }

                    is AppRoute.Formula -> {
                        val formula = FormulaCatalog.getFormula(route.formulaId)
                        if (formula != null) {
                            FormulaCalculatorScreen(
                                formula = formula,
                                trade = FormulaCatalog.getTrade(formula.tradeId),
                                isFavorite = formula.id in favoriteIds,
                                onBack = goBack,
                                onToggleFavorite = { toggleFavorite(formula.id) }
                            )
                        }
                    }
                }
            }

            if (showUpdatesDialog) {
                UpdatesDialog(
                    manifestUrl = manifestUrl,
                    remoteFormulasVersion = remoteFormulasVersion,
                    remoteFormulasCount = FormulaCatalog.remoteFormulaCount,
                    totalFormulasCount = FormulaCatalog.allFormulas.size,
                    isChecking = isCheckingUpdate,
                    isDownloading = isDownloadingUpdate,
                    downloadProgress = downloadProgress,
                    statusMessage = updateStatusMessage,
                    availableUpdate = availableUpdate,
                    onSaveUrlAndCheck = { newUrl ->
                        manifestUrl = newUrl
                        prefs.setManifestUrl(newUrl)
                        runManualUpdateCheck(newUrl)
                    },
                    onCheckNow = { runManualUpdateCheck(manifestUrl) },
                    onDownloadAndInstall = startApkUpdate,
                    onResetRemoteFormulas = {
                        AppUpdater.clearCachedFormulas(context)
                        FormulaCatalog.resetToBuiltIn()
                        remoteFormulasVersion = 0
                        prefs.setRemoteFormulasVersion(0)
                        catalogRevision++
                        updateStatusMessage = "تم الرجوع إلى المعادلات المدمجة فقط."
                    },
                    onDismiss = { showUpdatesDialog = false }
                )
            }
        }
    }
}
