package com.koard.android.ui

import android.app.Application
import android.content.Intent
import android.provider.Settings
import com.koard.android.utils.diagnoseKernelApp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koard.android.BuildConfig
import com.koard.android.DemoApplication
import com.koard.android.MainActivity
import com.koard.android.R
import com.koard.android.ui.theme.BannerSeverity
import com.koard.android.ui.theme.BrandButtonSize
import com.koard.android.ui.theme.BrandCard
import com.koard.android.ui.theme.BrandConnectedButtonGroup
import com.koard.android.ui.theme.BrandContainedLoadingIndicator
import com.koard.android.ui.theme.BrandEyebrow
import com.koard.android.ui.theme.BrandOutlinedButton
import com.koard.android.ui.theme.BrandPrimaryButton
import com.koard.android.ui.theme.BrandTonalButton
import com.koard.android.ui.theme.ErrorBannerCard
import com.koard.android.ui.theme.PersistentStatusBanner
import com.koard.android.ui.theme.SectionHeaderRow
import com.koard.android.ui.theme.StatusBadge
import com.koard.android.ui.theme.ThemeMode
import com.koard.android.ui.theme.WhitelabelTheme
import com.koard.android.ui.theme.WhitelabelThemeController
import com.koard.android.utils.presentErrorMessage
import com.koardlabs.merchant.sdk.KoardMerchantSdk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

@Composable
fun SettingsScreen(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val presets by WhitelabelThemeController.presets.collectAsState()
    val activeBrand by WhitelabelThemeController.brand.collectAsState()
    val themeMode by WhitelabelThemeController.themeMode.collectAsState()
    val colors = WhitelabelTheme.colors
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val activity = context as? MainActivity

    var showCreatePresetSheet by remember { mutableStateOf(false) }

    if (showCreatePresetSheet) {
        CreateBrandPresetSheet(
            themeMode = themeMode,
            onDismiss = { showCreatePresetSheet = false },
            onCreated = { showCreatePresetSheet = false },
        )
    }

    // Keep navigation and transaction controls inaccessible during teardown.
    if (uiState.isResetting) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            shape = MaterialTheme.shapes.medium,
            title = { Text("Resetting SDK") },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    BrandContainedLoadingIndicator(modifier = Modifier.size(40.dp))
                    Text("Clearing session and reinitializing...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        )
    }

    // Refresh settings every time the screen is displayed
    LaunchedEffect(Unit) {
        viewModel.refreshSettings()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                BrandEyebrow(text = activeBrand.brandName)
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Persistent failed-check banners
        AnimatedVisibility(
            visible = uiState.isDeveloperModeEnabled || !uiState.isKernelInstalled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.isDeveloperModeEnabled) {
                    PersistentStatusBanner(
                        title = "Developer Mode Enabled",
                        message = "Turn off Developer Options before accepting Tap to Pay transactions.",
                        severity = BannerSeverity.Warning,
                        icon = Icons.Default.DeveloperMode,
                        actionLabel = "Open Developer Options",
                        onActionClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                    )
                }
                if (!uiState.isKernelInstalled) {
                    val detail = uiState.kernelStatusDetail ?: "Visa Tap to Pay Ready app verification failed."
                    ErrorBannerCard(
                        error = presentErrorMessage(detail, fallbackTitle = "Visa Kernel Check Failed"),
                    )
                }
            }
        }

        // Appearance & Whitelabel Branding
        BrandCard(contentPadding = PaddingValues(16.dp)) {
            SectionHeaderRow(title = "Branding & Whitelabel", icon = Icons.Default.Palette)
            Spacer(modifier = Modifier.height(12.dp))

            // Theme mode
            Text("Theme", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            Spacer(modifier = Modifier.height(6.dp))
            BrandConnectedButtonGroup(
                options = ThemeMode.entries.map { it to it.displayName },
                selected = themeMode,
                onSelect = { WhitelabelThemeController.setThemeMode(context, it) },
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.border)
            Spacer(modifier = Modifier.height(14.dp))

            // Brand presets list
            Text("Brand Presets", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    val isSelected = activeBrand.id == preset.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { WhitelabelThemeController.selectPreset(context, preset) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else colors.border,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(preset.lightColorScheme.primary)
                                    .border(1.dp, colors.borderStrong, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Active preset",
                                        tint = preset.lightColorScheme.onPrimary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.brandName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${preset.tagline} • ${preset.cornerStyle.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                )
                            }
                            if (preset.isCustom) {
                                IconButton(
                                    onClick = {
                                        WhitelabelThemeController.deleteCustomPreset(context, preset.id)
                                    },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete ${preset.brandName}",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            BrandTonalButton(
                onClick = { showCreatePresetSheet = true },
                size = BrandButtonSize.Small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create New Preset", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Merchant & Device Status
        BrandCard(contentPadding = PaddingValues(16.dp)) {
            SectionHeaderRow(title = "Terminal & SDK Status", icon = Icons.Default.Nfc)
            Spacer(modifier = Modifier.height(12.dp))

            uiState.merchantName?.let { name ->
                StatusRow("Merchant", name)
                HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 8.dp))
            }
            uiState.merchantId?.let { id ->
                StatusRow("Merchant ID", id)
                HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 8.dp))
            }

            if (!uiState.isKernelInstalled) {
                KernelStatusRow(uiState.isKernelInstalled, uiState.kernelStatusDetail)
                HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 8.dp))
            }

            if (uiState.isDeveloperModeEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Developer Mode", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                    StatusBadge(
                        text = "Enabled — Disable for Tap",
                        containerColor = colors.warningContainer,
                        contentColor = colors.warning,
                    )
                }
                HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 8.dp))
            }

            StatusRow("SDK Status", uiState.sdkStatusMessage)
            HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 8.dp))
            StatusRow("SDK Initialized", if (uiState.isInitialized) "Yes" else "No")
            HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 8.dp))
            StatusRow("Device Enrolled", if (uiState.isDeviceEnrolled) "Yes" else "No")
        }

        // Timeouts
        BrandCard(contentPadding = PaddingValues(16.dp)) {
            SectionHeaderRow(title = "Timeouts", icon = Icons.Default.Timer)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.tapTimeoutSeconds,
                onValueChange = { viewModel.onTapTimeoutChanged(it) },
                label = { Text("Tap Timeout (seconds)") },
                placeholder = { Text("No auto-cancel") },
                supportingText = { Text("Auto-cancels tap after this duration. Leave empty to disable.") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Session & Device Controls
        BrandCard(contentPadding = PaddingValues(16.dp)) {
            SectionHeaderRow(title = "Session & Enrollment", icon = Icons.Default.Security)
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.canUnenroll) {
                BrandPrimaryButton(
                    onClick = { viewModel.unenrollDevice() },
                    enabled = !uiState.isUnenrolling && !uiState.isSessionBusy && uiState.isInitialized,
                    size = BrandButtonSize.Small,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (uiState.isUnenrolling) "Unenrolling..." else "Unenroll Device",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                if (uiState.unenrollError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    ErrorBannerCard(
                        error = presentErrorMessage(
                            uiState.unenrollError!!,
                            fallbackTitle = "Unenrollment Failed",
                            allowRetry = true,
                        ),
                        onRetry = { viewModel.unenrollDevice() },
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            BrandTonalButton(
                onClick = { viewModel.logout(onLogout) },
                enabled = !uiState.isSessionBusy && !uiState.isUnenrolling && uiState.isInitialized,
                size = BrandButtonSize.Small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Log Out", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Reset clears the merchant session and reader enrollment, then initializes a fresh SDK instance. Log in and enroll again afterward.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
            )
            Spacer(modifier = Modifier.height(10.dp))

            BrandOutlinedButton(
                onClick = {
                    viewModel.resetSdk {
                        activity?.refreshNfcRegistration()
                        onLogout()
                    }
                },
                enabled = !uiState.isSessionBusy && !uiState.isUnenrolling,
                size = BrandButtonSize.Small,
                contentColor = MaterialTheme.colorScheme.error,
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Reset SDK and Sign Out", style = MaterialTheme.typography.labelLarge)
            }

            uiState.sessionError?.let { error ->
                Spacer(modifier = Modifier.height(10.dp))
                ErrorBannerCard(
                    error = presentErrorMessage(error, fallbackTitle = "Session Action Blocked"),
                )
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    val colors = WhitelabelTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun KernelStatusRow(isInstalled: Boolean, detail: String?) {
    val playStoreUrl = "https://play.google.com/store/apps/details?id=com.visa.kic.app.kernel"

    if (isInstalled) {
        Text(
            text = "Kernel App is installed",
            style = MaterialTheme.typography.bodyMedium,
            color = WhitelabelTheme.colors.success,
        )
    } else if (detail != null && !detail.contains("not installed", ignoreCase = true)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.errorContainer,
        ) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    } else {
        val annotatedString = buildAnnotatedString {
            append(detail?.let { "$it " } ?: "Kernel app needs to be installed: ")
            withLink(
                LinkAnnotation.Url(
                    url = playStoreUrl,
                    styles = TextLinkStyles(
                        style = SpanStyle(color = MaterialTheme.colorScheme.primary)
                    ),
                )
            ) {
                append("Install")
            }
        }
        Text(
            text = annotatedString,
            style = MaterialTheme.typography.bodySmall,
            color = WhitelabelTheme.colors.textMuted,
        )
    }
}



class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val sdk get() = KoardMerchantSdk.getInstance()
    private val readinessState = sdk.readinessState
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
        loadAccountInfo()

        // Observe readiness state changes to update UI dynamically
        viewModelScope.launch {
            readinessState.collect { readiness ->
                val canUnenroll = readiness.enrollmentState == com.koardlabs.merchant.sdk.domain.EnrollmentState.Enrolled ||
                    readiness.enrollmentState is com.koardlabs.merchant.sdk.domain.EnrollmentState.Failed ||
                    readiness.certificateState == com.koardlabs.merchant.sdk.domain.CertificateState.Generated
                _uiState.update { currentState ->
                    currentState.copy(
                        isKernelInstalled = readiness.kernelAppInstalled,
                        kernelStatusDetail = if (readiness.kernelAppInstalled) null else currentState.kernelStatusDetail,
                        isDeveloperModeEnabled = readiness.isDeveloperModeEnabled,
                        sdkStatusMessage = readiness.getStatusMessage(),
                        isDeviceEnrolled = readiness.enrollmentState == com.koardlabs.merchant.sdk.domain.EnrollmentState.Enrolled,
                        canUnenroll = canUnenroll,
                    )
                }
            }
        }
    }

    private fun loadSettings() {
        if (!KoardMerchantSdk.isInitialized()) {
            _uiState.update { it.copy(isInitialized = false, sdkStatusMessage = "Not initialized") }
            return
        }
        val isDeveloperMode = sdk.isDeveloperModeEnabled()
        val readiness = readinessState.value
        val readinessMessage = readiness.getStatusMessage()
        val isEnrolled = sdk.isDeviceEnrolled
        val deviceId = sdk.getStoredDeviceId()
        val vacDeviceId = sdk.getVacDeviceId()
        val canUnenroll = readiness.enrollmentState == com.koardlabs.merchant.sdk.domain.EnrollmentState.Enrolled ||
            readiness.enrollmentState is com.koardlabs.merchant.sdk.domain.EnrollmentState.Failed ||
            readiness.certificateState == com.koardlabs.merchant.sdk.domain.CertificateState.Generated

        _uiState.update {
            it.copy(
                isInitialized = true,
                isKernelInstalled = sdk.isKernelAppInstalled,
                isDeveloperModeEnabled = isDeveloperMode,
                sdkStatusMessage = readinessMessage,
                isDeviceEnrolled = isEnrolled,
                deviceId = deviceId,
                vacDeviceId = vacDeviceId,
                canUnenroll = canUnenroll,
                tapTimeoutSeconds = TimeoutSettings.tapTimeoutSeconds,
            )
        }
        if (!sdk.isKernelAppInstalled) {
            refreshKernelDiagnosis()
        }
    }

    private fun refreshKernelDiagnosis() {
        viewModelScope.launch {
            val diagnosis = diagnoseKernelApp(getApplication())
            _uiState.update { current ->
                if (current.isKernelInstalled) current
                else current.copy(kernelStatusDetail = diagnosis.failureMessage)
            }
        }
    }



    private fun loadAccountInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = sdk.getMerchantAccount()
                val account = result.getOrNull()
                if (account != null) {
                    _uiState.update {
                        it.copy(
                            merchantName = account.name,
                            merchantId = account.merchantId ?: account.id
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.w(e, "Failed to load account info")
            }
        }
    }

    fun refreshSettings() {
        loadSettings()
    }

    fun refreshAll() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                sdk.refreshDeviceCertificates()
            } catch (e: Exception) {
                // Ignore errors
            }
            // Reload settings after refresh
            loadSettings()
        }
    }

    fun unenrollDevice() {
        if (_uiState.value.isSessionBusy || _uiState.value.isUnenrolling) return
        _uiState.update { it.copy(isUnenrolling = true, unenrollError = null) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.update { it.copy(isUnenrolling = true, unenrollError = null) }
                val result = sdk.unenrollDevice()
                Timber.d("Unenroll result: $result")
                if (result.contains("failed", ignoreCase = true) || result.contains("Unable", ignoreCase = true)) {
                    _uiState.update { it.copy(isUnenrolling = false, unenrollError = result) }
                } else {
                    _uiState.update { it.copy(isUnenrolling = false, unenrollError = null) }
                }
                loadSettings()
            } catch (e: Exception) {
                Timber.w(e, "Failed to unenroll device")
                _uiState.update { it.copy(isUnenrolling = false, unenrollError = e.message) }
            }
        }
    }

    fun onTapTimeoutChanged(value: String) {
        TimeoutSettings.tapTimeoutSeconds = value
        _uiState.update { it.copy(tapTimeoutSeconds = value) }
    }

    fun logout(onSuccess: () -> Unit) {
        if (_uiState.value.isSessionBusy || _uiState.value.isUnenrolling) return
        _uiState.update { it.copy(isSessionBusy = true, sessionError = null) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { sdk.logout() }
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.w(e, "Failed to logout")
                _uiState.update { it.copy(sessionError = e.message ?: "Logout failed") }
            } finally {
                _uiState.update { it.copy(isSessionBusy = false) }
            }
        }
    }

    fun resetSdk(onSuccess: () -> Unit) {
        if (_uiState.value.isSessionBusy || _uiState.value.isUnenrolling) return
        _uiState.update { it.copy(isSessionBusy = true, isResetting = true, sessionError = null) }
        viewModelScope.launch {
            try {
                getApplication<DemoApplication>().resetSdk()
                // Navigation pops the authenticated graph and its ViewModels;
                // the next session collects readiness from the new SDK instance.
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "SDK reset failed")
                _uiState.update { it.copy(sessionError = e.message ?: "SDK reset failed") }
            } finally {
                _uiState.update {
                    it.copy(
                        isSessionBusy = false,
                        isResetting = false,
                        isInitialized = KoardMerchantSdk.isInitialized()
                    )
                }
            }
        }
    }
}

data class SettingsUiState(
    val isInitialized: Boolean = KoardMerchantSdk.isInitialized(),
    val isSessionBusy: Boolean = false,
    val isResetting: Boolean = false,
    val sessionError: String? = null,
    val isKernelInstalled: Boolean = false,
    val kernelStatusDetail: String? = null,
    val isDeveloperModeEnabled: Boolean = false,
    val sdkStatusMessage: String = "Unknown",
    val isDeviceEnrolled: Boolean = false,
    val deviceId: String? = null,
    val vacDeviceId: String? = null,
    val canUnenroll: Boolean = false,
    val isUnenrolling: Boolean = false,
    val unenrollError: String? = null,
    val tapTimeoutSeconds: String = "",
    val merchantName: String? = null,
    val merchantId: String? = null,
)

/**
 * Shared timeout settings accessible across ViewModels.
 * Tap timeout is in-memory only (resets each app session).
 */
object TimeoutSettings {
    var tapTimeoutSeconds: String = ""

    val tapTimeoutMs: Long?
        get() = tapTimeoutSeconds.toLongOrNull()?.let { it * 1000L }
}
