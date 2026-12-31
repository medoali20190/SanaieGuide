package com.sanaie.guide.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sanaie.guide.BuildConfig
import com.sanaie.guide.update.UpdateManifest

@Composable
fun UpdatesDialog(
    manifestUrl: String,
    remoteFormulasVersion: Int,
    remoteFormulasCount: Int,
    totalFormulasCount: Int,
    isChecking: Boolean,
    isDownloading: Boolean,
    downloadProgress: Int,
    statusMessage: String?,
    availableUpdate: UpdateManifest?,
    onSaveUrlAndCheck: (String) -> Unit,
    onCheckNow: () -> Unit,
    onDownloadAndInstall: (UpdateManifest) -> Unit,
    onResetRemoteFormulas: () -> Unit,
    onDismiss: () -> Unit
) {
    var showSettings by remember { mutableStateOf(manifestUrl.isBlank()) }
    var urlDraft by remember(manifestUrl) { mutableStateOf(manifestUrl) }

    AlertDialog(
        onDismissRequest = {
            if (!isDownloading && availableUpdate?.forceUpdate != true) onDismiss()
        },
        icon = {
            Icon(
                imageVector = if (availableUpdate != null) Icons.Rounded.SystemUpdate else Icons.Rounded.CloudDownload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "تحديثات التطبيق والمعادلات",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "الإصدار الحالي: ${BuildConfig.VERSION_NAME} (بناء ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "إجمالي المعادلات: $totalFormulasCount" +
                                if (remoteFormulasCount > 0) " (منها $remoteFormulasCount مضافة/محدّثة عن بُعد v$remoteFormulasVersion)"
                                else " (مدمجة داخل التطبيق)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (availableUpdate != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "يتوفر إصدار جديد: ${availableUpdate.latestVersionName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (availableUpdate.releaseNotes.isNotBlank()) {
                                Text(
                                    text = availableUpdate.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            if (isDownloading) {
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { downloadProgress / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "جاري تحميل التحديث... $downloadProgress%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            } else {
                                Button(
                                    onClick = { onDownloadAndInstall(availableUpdate) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, null, Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تحميل وتثبيت التحديث")
                                }
                            }
                        }
                    }
                }

                if (isChecking) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "جاري التحقق من السيرفر...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else if (!statusMessage.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (availableUpdate == null && statusMessage.contains("محدّث")) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCheckNow,
                    enabled = !isChecking && !isDownloading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("التحقق من التحديثات الآن")
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                TextButton(
                    onClick = { showSettings = !showSettings },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(Icons.Rounded.Settings, null, Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showSettings) "إخفاء رابط السيرفر" else "إعداد رابط التحديث (manifest.json)")
                }

                if (showSettings) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                    ) {
                        OutlinedTextField(
                            value = urlDraft,
                            onValueChange = { urlDraft = it },
                            label = { Text("manifest.json (HTTPS)") },
                            placeholder = { Text("https://.../manifest.json") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    Button(
                        onClick = { onSaveUrlAndCheck(urlDraft.trim()) },
                        enabled = !isChecking && !isDownloading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("حفظ الرابط والتحقق الآن")
                    }
                    if (remoteFormulasCount > 0) {
                        TextButton(
                            onClick = onResetRemoteFormulas,
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Text("حذف المعادلات عن بُعد والرجوع للمدمجة فقط")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!isDownloading && availableUpdate?.forceUpdate != true) {
                TextButton(onClick = onDismiss) {
                    Text("إغلاق")
                }
            }
        }
    )
}
