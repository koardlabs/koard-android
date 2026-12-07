package com.koard.android.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.visa.kic.sdk.common.status.ConnectorStatus
import com.visa.kic.sdk.connector.service.KiCThinClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class KernelAppDiagnosis(
    val packageFound: Boolean,
    val versionName: String?,
    val packageEnabled: Boolean?,
    val kicAppInstalled: Boolean?,
    val kicStatusCode: Int?,
    val kicStatusName: String?,
    val failureMessage: String,
)

private const val VISA_KERNEL_PACKAGE = "com.visa.kic.app.kernel"

suspend fun diagnoseKernelApp(
    context: Context,
    sdkError: Throwable? = null,
): KernelAppDiagnosis = withContext(Dispatchers.IO) {
    var packageFound = false
    var versionName: String? = null
    var packageEnabled: Boolean? = null
    var packageError: String? = null

    try {
        val pm = context.packageManager
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(VISA_KERNEL_PACKAGE, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(VISA_KERNEL_PACKAGE, 0)
        }
        packageFound = true
        versionName = pkgInfo.versionName
        packageEnabled = pkgInfo.applicationInfo?.enabled
    } catch (_: PackageManager.NameNotFoundException) {
        packageFound = false
    } catch (e: Exception) {
        packageError = "${e::class.simpleName}: ${e.message}"
    }

    var kicAppInstalled: Boolean? = null
    var kicStatusCode: Int? = null
    var kicStatusName: String? = null
    var kicError: String? = null

    try {
        val aboutDevice = KiCThinClient.getInstance().isKernelAppInstalled(context)
        kicAppInstalled = aboutDevice.appInstalled
        kicStatusCode = aboutDevice.statusCode
        kicStatusName = kicStatusCode?.let { code ->
            ConnectorStatus.entries.firstOrNull { it.code == code }?.name
        }
    } catch (e: Exception) {
        kicError = "${e::class.simpleName}: ${e.message}"
    }

    val versionLabel = versionName?.let { "v$it" } ?: "unknown version"
    val statusDetail = buildString {
        if (kicStatusCode != null) {
            append("status $kicStatusCode")
            if (kicStatusName != null) append(" ($kicStatusName)")
        }
    }

    val failureMessage = when {
        !packageFound && packageError != null ->
            "Unable to query Visa Kernel package ($VISA_KERNEL_PACKAGE): $packageError"
        !packageFound ->
            "Visa Kernel app ($VISA_KERNEL_PACKAGE) is not installed."
        packageEnabled == false ->
            "Visa Kernel app ($versionLabel) is installed but disabled. Enable it in Settings > Apps."
        kicStatusCode == ConnectorStatus.PlayProtectOrVerifyAppDisabled.code ->
            "Play Protect / Verify Apps check failed ($statusDetail). Visa Kernel $versionLabel is installed — enable Scan apps with Play Protect in Google Play Store."
        kicStatusCode != null && kicStatusCode != 0 ->
            "Visa Kernel verification failed ($statusDetail). Visa Kernel $versionLabel is installed (appInstalled=$kicAppInstalled)."
        kicError != null ->
            "Visa Kernel check failed: $kicError (Visa Kernel $versionLabel is installed)."
        kicAppInstalled == false ->
            "Visa KiC reported appInstalled=false (${statusDetail.ifEmpty { "no status code" }}) even though $VISA_KERNEL_PACKAGE $versionLabel is installed."
        sdkError != null ->
            "SDK kernel check threw ${sdkError::class.simpleName}: ${sdkError.message} (Visa Kernel $versionLabel, appInstalled=$kicAppInstalled, ${statusDetail.ifEmpty { "status=null" }})."
        else ->
            "Visa Kernel check failed (Visa Kernel $versionLabel, enabled=$packageEnabled, appInstalled=$kicAppInstalled, ${statusDetail.ifEmpty { "status=null" }})."
    }

    KernelAppDiagnosis(
        packageFound = packageFound,
        versionName = versionName,
        packageEnabled = packageEnabled,
        kicAppInstalled = kicAppInstalled,
        kicStatusCode = kicStatusCode,
        kicStatusName = kicStatusName,
        failureMessage = failureMessage,
    )
}
