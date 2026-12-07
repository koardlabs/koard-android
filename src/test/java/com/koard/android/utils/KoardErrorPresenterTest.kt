package com.koard.android.utils

import com.koardlabs.merchant.sdk.domain.KoardError
import com.koardlabs.merchant.sdk.domain.KoardErrorType
import com.koardlabs.merchant.sdk.domain.exception.KoardException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.crypto.AEADBadTagException

class KoardErrorPresenterTest {

    @Test
    fun `presentThrowable maps nested AEADBadTagException to Keystore recovery`() {
        val wrapped = RuntimeException("outer", IllegalStateException("mid", AEADBadTagException("bad tag")))
        val uiError = presentThrowable(wrapped)

        assertEquals("Encrypted Storage Out of Sync", uiError.title)
        assertEquals(UiErrorAction.OPEN_APP_INFO, uiError.action)
    }

    @Test
    fun `presentThrowable maps network exceptions with retry when enabled`() {
        val unknownHost = presentThrowable(UnknownHostException("api.koard.io"), allowRetry = true)
        assertEquals("Network Connection Unavailable", unknownHost.title)
        assertEquals(UiErrorAction.RETRY, unknownHost.action)

        val timeout = presentThrowable(SocketTimeoutException("timed out"), allowRetry = true)
        assertEquals("Network Connection Unavailable", timeout.title)
        assertEquals(UiErrorAction.RETRY, timeout.action)

        val io = presentThrowable(IOException("reset by peer"), allowRetry = false)
        assertEquals("Network Connection Unavailable", io.title)
        assertEquals(UiErrorAction.NONE, io.action)
    }

    @Test
    fun `presentThrowable maps typed KoardException HttpError without em dashes`() {
        val ex401 = KoardException(
            cause = null,
            error = KoardError("Unauthorized", KoardErrorType.KoardServiceErrorType.HttpError(401)),
        )
        val ui401 = presentThrowable(ex401, allowRetry = true)
        assertEquals("Authentication Rejected (HTTP 401)", ui401.title)
        assertEquals(UiErrorAction.NONE, ui401.action)
        assertFalse(ui401.message.contains("—"))

        val ex503 = KoardException(
            cause = null,
            error = KoardError("Service unavailable", KoardErrorType.KoardServiceErrorType.HttpError(503)),
        )
        val ui503 = presentThrowable(ex503, allowRetry = true)
        assertEquals("Koard Service Unavailable (HTTP 503)", ui503.title)
        assertEquals(UiErrorAction.RETRY, ui503.action)
        assertFalse(ui503.message.contains("—"))
    }

    @Test
    fun `presentErrorMessage separates cardholder PIN errors from merchant credentials`() {
        val cardholderPin = presentErrorMessage("PIN entry timed out during contactless read")
        assertEquals("Cardholder PIN Verification Failed", cardholderPin.title)

        val pinIncorrect = presentErrorMessage("PIN incorrect")
        assertEquals("Cardholder PIN Verification Failed", pinIncorrect.title)

        val onlinePin = presentErrorMessage("Online PIN required")
        assertEquals("Cardholder PIN Verification Failed", onlinePin.title)

        val invalidPin = presentErrorMessage("Invalid PIN")
        assertEquals("Cardholder PIN Verification Failed", invalidPin.title)

        val merchantPin = presentErrorMessage("Invalid merchant PIN for code 1234")
        assertEquals("Invalid Credentials", merchantPin.title)
    }

    @Test
    fun `presentErrorMessage maps fallback and Play Protect messages cleanly`() {
        val playProtect = presentErrorMessage("Play Protect check failed")
        assertEquals("Google Play Protect Required", playProtect.title)

        val fallback = presentErrorMessage("Unexpected state", fallbackTitle = "Custom Title", allowRetry = true)
        assertEquals("Custom Title", fallback.title)
        assertEquals(UiErrorAction.RETRY, fallback.action)
        assertTrue(fallback.message.contains("Unexpected state"))
    }
}
