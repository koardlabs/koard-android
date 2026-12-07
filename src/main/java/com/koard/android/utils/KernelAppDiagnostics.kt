package com.koard.android.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.crypto.AEADBadTagException

/**
 * Lightweight, SDK-decoupled diagnostic summary for Visa Kernel readiness failures.
 *
 * Intentionally avoids importing Visa KiC internal classes or hardcoding kernel package names
 * in the demo app; deeper kernel status inspection should be exposed by `KoardMerchantSdk`.
 */
data class KernelAppDiagnosis(
    val failureMessage: String,
)

suspend fun diagnoseKernelApp(
    @Suppress("UNUSED_PARAMETER") context: Context,
    sdkError: Throwable? = null,
): KernelAppDiagnosis = withContext(Dispatchers.IO) {
    val hasKeystoreError = sdkError != null && hasKeystoreFailureCause(sdkError)
    val rawMessage = sdkError?.message?.trim().orEmpty()
    val lower = rawMessage.lowercase()

    val failureMessage = when {
        hasKeystoreError || lower.contains("aeadbadtag") || lower.contains("keystore") ->
            "Android Keystore could not decrypt saved SDK credentials (AEADBadTagException). Clear app storage in App Info and sign in again."
        lower.contains("play protect") || lower.contains("verify apps") ->
            "Play Protect / Verify Apps check failed: enable Scan apps with Play Protect in Google Play Store."
        rawMessage.isNotBlank() ->
            "Visa Kernel verification failed: $rawMessage"
        else ->
            "Visa Kernel app is not installed or could not be verified. Install or enable the Visa Tap to Pay Ready app from Google Play Store."
    }

    KernelAppDiagnosis(failureMessage = failureMessage)
}

private fun hasKeystoreFailureCause(error: Throwable): Boolean {
    var current: Throwable? = error
    var depth = 0
    while (current != null && depth < 12) {
        if (current is AEADBadTagException) return true
        current = current.cause
        depth++
    }
    return false
}
