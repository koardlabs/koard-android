package com.koard.android.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCardOff
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.KeyOff
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhonelinkErase
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.koardlabs.merchant.sdk.domain.KoardErrorType
import com.koardlabs.merchant.sdk.domain.exception.KoardException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.crypto.AEADBadTagException

enum class BannerSeverity { Error, Warning }

enum class UiErrorAction {
    NONE,
    OPEN_DEVELOPER_OPTIONS,
    INSTALL_VISA_KERNEL,
    OPEN_APP_INFO,
    RETRY,
}

data class UiError(
    val title: String,
    val message: String,
    val severity: BannerSeverity = BannerSeverity.Error,
    val icon: ImageVector = Icons.Default.ErrorOutline,
    val action: UiErrorAction = UiErrorAction.NONE,
    val actionLabel: String? = null,
)

/**
 * Translates exceptions from Koard SDK, Visa KiC, Android Keystore, and networking
 * into clear, non-generic [UiError] banners with specific icons and next-step actions.
 */
fun presentThrowable(
    throwable: Throwable?,
    fallbackTitle: String = "Unable to Complete Action",
    allowRetry: Boolean = false,
): UiError {
    if (throwable == null) {
        return UiError(
            title = fallbackTitle,
            message = "The operation did not complete. Please verify your connection and try again.",
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )
    }

    // 1. Check entire cause chain for Android Keystore / AEADBadTagException
    if (hasCause<AEADBadTagException>(throwable) ||
        throwable.message?.contains("AEADBadTagException", ignoreCase = true) == true
    ) {
        return UiError(
            title = "Encrypted Storage Out of Sync",
            message = "Android Keystore could not decrypt saved SDK credentials. Clear app storage in App Info and sign in again.",
            icon = Icons.Default.KeyOff,
            action = UiErrorAction.OPEN_APP_INFO,
            actionLabel = "Open App Info",
        )
    }

    // 2. Typed KoardException
    if (throwable is KoardException) {
        return presentKoardException(throwable, allowRetry)
    }

    // 3. Network & timeout exceptions
    if (hasCause<UnknownHostException>(throwable) || hasCause<SocketTimeoutException>(throwable) || throwable is IOException) {
        return UiError(
            title = "Network Connection Unavailable",
            message = "Could not reach Koard servers. Check Wi-Fi or cellular connectivity and try again.",
            icon = Icons.Default.WifiOff,
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )
    }

    // 4. Fallback to message-based classification so we never show bare generic text
    val msg = throwable.message?.takeIf { it.isNotBlank() }
        ?: "Unexpected ${throwable::class.simpleName ?: "exception"} occurred."
    return presentErrorMessage(msg, fallbackTitle, allowRetry)
}

private fun presentKoardException(e: KoardException, allowRetry: Boolean): UiError {
    val shortMsg = e.error.shortMessage.takeIf { it.isNotBlank() }
    val causeMsg = e.cause?.message?.takeIf { it.isNotBlank() && it != shortMsg }
    val detailSuffix = causeMsg?.let { " ($it)" }.orEmpty()

    return when (val type = e.error.errorType) {
        is KoardErrorType.NotReady.DeveloperModeEnabled -> UiError(
            title = "Developer Mode Enabled",
            message = "Tap to Pay transactions are blocked while Developer Options is enabled.",
            severity = BannerSeverity.Warning,
            icon = Icons.Default.DeveloperMode,
            action = UiErrorAction.OPEN_DEVELOPER_OPTIONS,
            actionLabel = "Open Developer Options",
        )

        is KoardErrorType.NotReady.KernelAppNotInstalled,
        is KoardErrorType.KicConnectorError.KernelAppNotInstalled -> UiError(
            title = "Visa Tap to Pay App Required",
            message = "Install the Visa Tap to Pay Ready app from Google Play to accept contactless cards.",
            icon = Icons.Default.GppBad,
            action = UiErrorAction.INSTALL_VISA_KERNEL,
            actionLabel = "Install from Play Store",
        )

        is KoardErrorType.KicConnectorError.PlayProtectOrVerifyAppDisabled -> UiError(
            title = "Google Play Protect Disabled",
            message = "Visa requires Google Play Protect (Verify Apps) to be turned on in Play Store settings.",
            icon = Icons.Default.GppBad,
        )

        is KoardErrorType.KicConnectorError.KernelAppBusyWithAnotherMerchant -> UiError(
            title = "Enrolled Under Another Merchant",
            message = "This reader holds enrollment data for a different merchant. Use Settings → Reset SDK and Sign Out to re-enroll.",
            icon = Icons.Default.PhonelinkErase,
        )

        is KoardErrorType.KicGeneralError.TapToPayReadyAppUpdateRequired -> UiError(
            title = "Visa App Update Required",
            message = "Update the Visa Tap to Pay Ready app in Google Play before continuing.",
            icon = Icons.Default.GppBad,
            action = UiErrorAction.INSTALL_VISA_KERNEL,
            actionLabel = "Update in Play Store",
        )

        is KoardErrorType.KicGeneralError.UnsupportedAndroidVersion,
        is KoardErrorType.KicEligibilityError.UnsupportedOs -> UiError(
            title = "Unsupported Android Version",
            message = "Tap to Pay requires Android 13 (API 33) or newer.",
            icon = Icons.Default.PhonelinkErase,
        )

        is KoardErrorType.KicEligibilityError.NfcNotAvailable -> UiError(
            title = "NFC Not Available",
            message = "Enable NFC in device settings or use a device with contactless NFC hardware.",
            icon = Icons.Default.SensorsOff,
        )

        is KoardErrorType.NotReady.NotAuthenticated -> UiError(
            title = "Sign-In Required",
            message = "Your merchant session is not active. Sign in again to continue.",
            icon = Icons.Default.Lock,
        )

        is KoardErrorType.NotReady.NoActiveLocation -> UiError(
            title = "Location Required",
            message = "Select an active merchant location before starting a transaction.",
            severity = BannerSeverity.Warning,
            icon = Icons.Default.LocationOff,
        )

        is KoardErrorType.NotReady.NotEnrolled -> UiError(
            title = "Device Not Enrolled",
            message = "Complete device enrollment before accepting contactless payments.",
            severity = BannerSeverity.Warning,
            icon = Icons.Default.PhonelinkErase,
        )

        is KoardErrorType.NotReady.Preparing -> UiError(
            title = "Reader Is Preparing",
            message = "The contactless reader is still initializing. Wait a moment and try again.",
            severity = BannerSeverity.Warning,
            icon = Icons.Default.Sync,
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )

        is KoardErrorType.KoardServiceErrorType.HttpError -> {
            val code = type.errorCode
            val (title, hint) = when (code) {
                401, 403 -> "Authentication Rejected (HTTP $code)" to
                    "Verify your merchant code, PIN, and configured API key."
                404 -> "Not Found (HTTP 404)" to
                    "The requested merchant, location, or transaction could not be found."
                429 -> "Too Many Requests (HTTP 429)" to
                    "Rate limit reached. Wait a moment and retry."
                in 500..599 -> "Koard Service Unavailable (HTTP $code)" to
                    "The payment service returned a server error. Please try again shortly."
                else -> "Service Request Rejected (HTTP $code)" to
                    (shortMsg ?: "The server rejected this request.")
            }
            UiError(
                title = title,
                message = if (shortMsg != null && !hint.contains(shortMsg)) "$shortMsg: $hint" else hint,
                icon = if (code in 401..403) Icons.Default.Lock else Icons.Default.WifiOff,
                action = if (allowRetry && code !in 401..403) UiErrorAction.RETRY else UiErrorAction.NONE,
                actionLabel = if (allowRetry && code !in 401..403) "Retry" else null,
            )
        }

        is KoardErrorType.VACEnrollmentError -> UiError(
            title = "Device Enrollment Failed",
            message = (shortMsg ?: "Visa enrollment could not complete.") + detailSuffix,
            icon = Icons.Default.PhonelinkErase,
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )

        is KoardErrorType.NfcTransactionError -> UiError(
            title = "Contactless Tap Error",
            message = (shortMsg ?: "The contactless card read did not complete.") + detailSuffix,
            icon = Icons.Default.CreditCardOff,
        )

        is KoardErrorType.DeviceIntegrityError -> UiError(
            title = "Device Security Check Failed",
            message = (shortMsg ?: "This device did not pass Tap to Pay security integrity checks.") + detailSuffix,
            icon = Icons.Default.GppBad,
        )

        else -> UiError(
            title = shortMsg?.take(48) ?: "Payment SDK Error",
            message = (shortMsg ?: "The SDK reported an error.") + detailSuffix,
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )
    }
}

/**
 * Classifies string-based error messages into structured [UiError] cards with contextual icons & actions.
 */
fun presentErrorMessage(
    rawMessage: String,
    fallbackTitle: String = "Action Could Not Complete",
    allowRetry: Boolean = false,
): UiError {
    val msg = rawMessage.trim()
    val lower = msg.lowercase()

    return when {
        lower.contains("aeadbadtag") || lower.contains("keystore") -> UiError(
            title = "Encrypted Storage Out of Sync",
            message = "Android Keystore could not decrypt saved SDK data. Clear app storage in App Info and sign in again.",
            icon = Icons.Default.KeyOff,
            action = UiErrorAction.OPEN_APP_INFO,
            actionLabel = "Open App Info",
        )

        lower.contains("play protect") || lower.contains("verify apps") -> UiError(
            title = "Google Play Protect Required",
            message = msg,
            icon = Icons.Default.GppBad,
        )

        lower.contains("not installed") && lower.contains("kernel") -> UiError(
            title = "Visa Kernel App Required",
            message = msg,
            icon = Icons.Default.GppBad,
            action = UiErrorAction.INSTALL_VISA_KERNEL,
            actionLabel = "Install from Play Store",
        )

        lower.contains("developer mode") || lower.contains("developer options") -> UiError(
            title = "Developer Mode Enabled",
            message = msg,
            severity = BannerSeverity.Warning,
            icon = Icons.Default.DeveloperMode,
            action = UiErrorAction.OPEN_DEVELOPER_OPTIONS,
            actionLabel = "Open Developer Options",
        )

        lower.contains("error 17") || lower.contains("enrolment") || lower.contains("config blobs") -> UiError(
            title = "Stale Device Enrollment",
            message = "Existing enrollment data conflicts with this merchant. Open Settings → Reset SDK and Sign Out, then enroll again.",
            icon = Icons.Default.PhonelinkErase,
        )

        lower.contains("declined") -> UiError(
            title = "Card Declined",
            message = msg.ifBlank { "The card issuer declined this transaction. Try another card or payment method." },
            icon = Icons.Default.CreditCardOff,
        )

        lower.contains("pin entry") ||
            lower.contains("pin incorrect") ||
            lower.contains("invalid pin") ||
            lower.contains("online pin") ||
            lower.contains("pin pad") ||
            lower.contains("pin cancelled") ||
            lower.contains("pin canceled") -> UiError(
            title = "Cardholder PIN Verification Failed",
            message = msg,
            icon = Icons.Default.CreditCardOff,
        )

        lower.contains("network") || lower.contains("timeout") || lower.contains("timed out") || lower.contains("unable to resolve host") -> UiError(
            title = "Network Timeout",
            message = msg,
            icon = Icons.Default.WifiOff,
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )

        lower.contains("credential") ||
            lower.contains("unauthorized") ||
            lower.contains("401") ||
            lower.contains("merchant pin") -> UiError(
            title = "Invalid Credentials",
            message = msg,
            icon = Icons.Default.Lock,
        )

        lower.contains("location") -> UiError(
            title = "Location Required",
            message = msg,
            severity = BannerSeverity.Warning,
            icon = Icons.Default.LocationOff,
        )

        lower.contains("active") && lower.contains("transaction") -> UiError(
            title = "Transaction In Progress",
            message = msg,
            severity = BannerSeverity.Warning,
            icon = Icons.Default.Sync,
        )

        else -> UiError(
            title = fallbackTitle,
            message = msg.ifBlank { "Please check the details above and try again." },
            action = if (allowRetry) UiErrorAction.RETRY else UiErrorAction.NONE,
            actionLabel = if (allowRetry) "Retry" else null,
        )
    }
}

private inline fun <reified T : Throwable> hasCause(t: Throwable): Boolean {
    var current: Throwable? = t
    var depth = 0
    while (current != null && depth < 12) {
        if (current is T) return true
        current = current.cause
        depth++
    }
    return false
}
