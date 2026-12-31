package com.sanaie.guide.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.sanaie.guide.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateManifest(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val forceUpdate: Boolean,
    val formulasVersion: Int,
    val formulasUrl: String
) {
    val hasAppUpdate: Boolean
        get() = latestVersionCode > BuildConfig.VERSION_CODE && apkUrl.isNotBlank()
}

sealed interface UpdateCheckResult {
    data class UpToDate(val manifest: UpdateManifest, val updatedFormulasCount: Int) : UpdateCheckResult
    data class AppUpdateAvailable(val manifest: UpdateManifest, val updatedFormulasCount: Int) : UpdateCheckResult
    data class NotConfigured(val message: String) : UpdateCheckResult
    data class Failed(val message: String) : UpdateCheckResult
}

object AppUpdater {
    private const val FORMULAS_CACHE_FILE = "remote_formulas.json"
    private const val UPDATES_CACHE_DIR = "updates"
    private const val APK_FILE_NAME = "sanaie-update.apk"

    fun parseManifest(jsonText: String): UpdateManifest {
        val obj = JSONObject(jsonText)
        return UpdateManifest(
            latestVersionCode = obj.optInt("latest_version_code", BuildConfig.VERSION_CODE),
            latestVersionName = obj.optString("latest_version_name", BuildConfig.VERSION_NAME),
            apkUrl = obj.optString("apk_url").trim(),
            releaseNotes = obj.optString("release_notes").trim(),
            forceUpdate = obj.optBoolean("force_update", false),
            formulasVersion = obj.optInt("formulas_version", 0),
            formulasUrl = obj.optString("formulas_url").trim()
        )
    }

    fun loadCachedFormulas(context: Context): DynamicFormulaBundle? {
        return runCatching {
            val file = File(context.filesDir, FORMULAS_CACHE_FILE)
            if (!file.exists()) return null
            DynamicFormulaEngine.parseBundle(file.readText(Charsets.UTF_8))
        }.getOrNull()
    }

    fun clearCachedFormulas(context: Context) {
        runCatching {
            val file = File(context.filesDir, FORMULAS_CACHE_FILE)
            if (file.exists()) file.delete()
        }
    }

    suspend fun checkForUpdates(
        context: Context,
        manifestUrl: String,
        currentFormulasVersion: Int
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        if (!UpdateConfig.isConfiguredUrl(manifestUrl)) {
            return@withContext UpdateCheckResult.NotConfigured(
                "لم يتم ضبط رابط التحديثات بعد. أضف رابط manifest.json من إعدادات التحديث."
            )
        }

        try {
            val manifestText = fetchText(manifestUrl.trim())
            val manifest = parseManifest(manifestText)

            var syncedCount = 0
            if (manifest.formulasUrl.isNotBlank() &&
                UpdateConfig.isConfiguredUrl(manifest.formulasUrl) &&
                manifest.formulasVersion > currentFormulasVersion
            ) {
                val formulasJson = fetchText(manifest.formulasUrl)
                val bundle = DynamicFormulaEngine.parseBundle(formulasJson)
                File(context.filesDir, FORMULAS_CACHE_FILE).writeText(formulasJson, Charsets.UTF_8)
                syncedCount = bundle.formulas.size
            }

            if (manifest.hasAppUpdate) {
                UpdateCheckResult.AppUpdateAvailable(manifest, syncedCount)
            } else {
                UpdateCheckResult.UpToDate(manifest, syncedCount)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Failed("تعذر الاتصال بسيرفر التحديثات. تأكد من الإنترنت وصحة الرابط.")
        }
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, UPDATES_CACHE_DIR).apply { mkdirs() }
            val outFile = File(dir, APK_FILE_NAME)
            val tmpFile = File(dir, "$APK_FILE_NAME.part")
            if (tmpFile.exists()) tmpFile.delete()

            val conn = openConnectionWithRedirects(apkUrl, UpdateConfig.APK_DOWNLOAD_TIMEOUT_MS)
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code")
                }
                val totalBytes = conn.contentLengthLong
                var downloaded = 0L
                var lastPct = -1

                conn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    withContext(Dispatchers.Main) { onProgress(pct) }
                                }
                            }
                        }
                    }
                }
                if (downloaded < 10_000L) {
                    throw IllegalStateException("Downloaded APK is invalid or empty")
                }
                if (outFile.exists()) outFile.delete()
                if (!tmpFile.renameTo(outFile)) {
                    tmpFile.copyTo(outFile, overwrite = true)
                    tmpFile.delete()
                }
                withContext(Dispatchers.Main) { onProgress(100) }
                outFile
            } finally {
                conn.disconnect()
            }
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun fetchText(urlString: String): String {
        val conn = openConnectionWithRedirects(urlString, UpdateConfig.READ_TIMEOUT_MS)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.use { input ->
                val baos = ByteArrayOutputStream()
                val buffer = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    total += read
                    if (total > UpdateConfig.MAX_JSON_BYTES) {
                        throw IllegalStateException("Remote JSON exceeded max allowed size")
                    }
                    baos.write(buffer, 0, read)
                }
                return baos.toString(Charsets.UTF_8.name())
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openConnectionWithRedirects(rawUrl: String, readTimeoutMs: Int): HttpURLConnection {
        var currentUrl = rawUrl
        var redirects = 0
        while (redirects < 5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = UpdateConfig.CONNECT_TIMEOUT_MS
                readTimeout = readTimeoutMs
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json, application/vnd.android.package-archive, */*")
                setRequestProperty("User-Agent", "SanaieGuide/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in 301..303 || code == 307 || code == 308) {
                val next = conn.getHeaderField("Location")
                conn.disconnect()
                if (next.isNullOrBlank()) throw IllegalStateException("Redirect missing Location")
                currentUrl = URL(URL(currentUrl), next).toString()
                redirects++
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects")
    }
}
