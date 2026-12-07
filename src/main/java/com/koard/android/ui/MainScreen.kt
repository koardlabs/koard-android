package com.koard.android.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koard.android.ui.theme.BannerSeverity
import com.koard.android.ui.theme.BrandButtonSize
import com.koard.android.ui.theme.BrandCard
import com.koard.android.ui.theme.BrandConnectedButtonGroup
import com.koard.android.ui.theme.BrandContainedLoadingIndicator
import com.koard.android.ui.theme.BrandEyebrow
import com.koard.android.ui.theme.BrandLoadingIndicator
import com.koard.android.ui.theme.BrandOutlinedButton
import com.koard.android.ui.theme.BrandPrimaryButton
import com.koard.android.ui.theme.BrandTonalButton
import com.koard.android.ui.theme.ErrorBannerCard
import com.koard.android.ui.theme.MaterialMotion
import com.koard.android.ui.theme.PersistentStatusBanner
import com.koard.android.ui.theme.SectionHeaderRow
import com.koard.android.ui.theme.StatusBadge
import com.koard.android.ui.theme.TonalIconContainer
import com.koard.android.ui.theme.WhitelabelTheme
import com.koard.android.utils.diagnoseKernelApp
import com.koard.android.utils.presentErrorMessage
import com.koardlabs.merchant.sdk.domain.AmountType
import com.koardlabs.merchant.sdk.domain.KoardLocation
import com.koardlabs.merchant.sdk.domain.KoardReaderStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val sdkReadiness by viewModel.sdkReadiness.collectAsState()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var showLocationSheet by remember { mutableStateOf(false) }
    var availableLocations by remember { mutableStateOf<List<KoardLocation>>(emptyList()) }
    var kernelBannerDetail by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sdkReadiness.kernelAppInstalled) {
        kernelBannerDetail = if (!sdkReadiness.kernelAppInstalled) {
            diagnoseKernelApp(context).failureMessage
        } else {
            null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is MainScreenEffect.ShowLocationSheet -> {
                    availableLocations = effect.locations
                    showLocationSheet = true
                }
            }
        }
    }

    // If user navigates away (tabs) while transaction sheet is showing, cancel the SDK
    // flow so the thin client doesn't keep running, then dismiss the UI sheet.
    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.uiState.value.showTransactionSheet) {
                viewModel.cancelTransaction()
                viewModel.onDispatch(MainScreenIntent.DismissTransactionResult)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact location selector & reader status row
            LocationAndStatusRow(
                selectedLocation = uiState.selectedLocation,
                isLoadingLocation = uiState.isLoadingLocations,
                readerStatus = uiState.currentReaderStatus ?: deriveReaderStatusFromSdk(sdkReadiness),
                onLocationClick = { viewModel.onDispatch(MainScreenIntent.OnSelectLocation) }
            )

            // Persistent failed-check banners (always visible when prerequisites fail)
            AnimatedVisibility(
                visible = sdkReadiness.isDeveloperModeEnabled || !sdkReadiness.kernelAppInstalled || uiState.locationError != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (sdkReadiness.isDeveloperModeEnabled) {
                        PersistentStatusBanner(
                            title = "Developer Mode Enabled",
                            message = "Tap to Pay transactions are blocked while Developer Options is turned on.",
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

                    if (!sdkReadiness.kernelAppInstalled) {
                        val detail = kernelBannerDetail ?: "Visa Tap to Pay Ready app verification failed."
                        ErrorBannerCard(
                            error = presentErrorMessage(detail, fallbackTitle = "Visa Kernel Check Failed"),
                        )
                    }

                    uiState.locationError?.let { error ->
                        ErrorBannerCard(
                            error = presentErrorMessage(error, fallbackTitle = "Location Unavailable", allowRetry = true),
                            onRetry = { viewModel.onDispatch(MainScreenIntent.OnSelectLocation) },
                        )
                    }
                }
            }

            // Main content area with smooth M3 state transition
            AnimatedContent(
                targetState = uiState.isDeviceEnrolled,
                transitionSpec = { MaterialMotion.stateTransition() },
                modifier = Modifier.weight(1f),
                label = "enrollment_or_form",
            ) { isEnrolled ->
                if (!isEnrolled) {
                    EnrollmentSection(
                        selectedLocation = uiState.selectedLocation,
                        isEnrolling = uiState.isEnrollingDevice,
                        enrollmentError = uiState.enrollmentError,
                        onEnroll = { viewModel.onDispatch(MainScreenIntent.EnrollDevice) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    TransactionForm(
                        uiState = uiState,
                        isProcessingDisabled = uiState.isLoadingLocations || uiState.selectedLocation == null,
                        onAmountChanged = { viewModel.onDispatch(MainScreenIntent.OnAmountChanged(it)) },
                        onTaxAmountChanged = { viewModel.onDispatch(MainScreenIntent.OnTaxAmountChanged(it)) },
                        onTaxTypeToggled = { viewModel.onDispatch(MainScreenIntent.OnTaxTypeToggled) },
                        onTipAmountChanged = { viewModel.onDispatch(MainScreenIntent.OnTipAmountChanged(it)) },
                        onTipTypeToggled = { viewModel.onDispatch(MainScreenIntent.OnTipTypeToggled) },
                        onSurchargeStateChanged = { viewModel.onDispatch(MainScreenIntent.OnSurchargeStateChanged(it)) },
                        onSurchargeAmountChanged = { viewModel.onDispatch(MainScreenIntent.OnSurchargeAmountChanged(it)) },
                        onSurchargeTypeToggled = { viewModel.onDispatch(MainScreenIntent.OnSurchargeTypeToggled) },
                        onStartPreauth = {
                            val activity = context.findActivity()
                            if (activity != null) {
                                viewModel.onDispatch(MainScreenIntent.StartPreauth(activity))
                            }
                        },
                        onStartTransaction = {
                            val activity = context.findActivity()
                            if (activity != null) {
                                viewModel.onDispatch(MainScreenIntent.StartTransaction(activity))
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Transaction processing sheet — shown when showTransactionSheet is true
        if (uiState.showTransactionSheet) {
            TransactionProcessingSheet(
                title = uiState.activeTransactionTitle,
                amountLabel = uiState.activeTransactionAmountLabel,
                operationType = when (uiState.activeTransactionTitle) {
                    "Preauthorization" -> TransactionSheetOperationType.PREAUTH
                    "Sale" -> TransactionSheetOperationType.SALE
                    "Complete Authorization" -> TransactionSheetOperationType.PARTIAL_AUTH_COMPLETION
                    else -> TransactionSheetOperationType.UNKNOWN
                },
                transactionFlow = uiState.activeTransactionFlow,
                onClose = { viewModel.onDispatch(MainScreenIntent.DismissTransactionResult) },
                onCancel = { viewModel.cancelTransaction() },
                onTapAnotherCard = { txnId, remaining ->
                    val activity = context.findActivity()
                    if (activity != null) {
                        viewModel.onDispatch(MainScreenIntent.TapAnotherCard(activity, txnId, remaining))
                    }
                },
                onDismissPartialApproval = {
                    viewModel.onDispatch(MainScreenIntent.DismissPartialApproval)
                    viewModel.onDispatch(MainScreenIntent.DismissTransactionResult)
                },
                onCancelButtonMetrics = { x, y, width, height ->
                    viewModel.onDispatch(
                        MainScreenIntent.UpdateCancelButtonMetrics(
                            xDp = x,
                            yDp = y,
                            widthDp = width,
                            heightDp = height
                        )
                    )
                }
            )
        }

        // Surcharge confirmation modal
        if (uiState.showSurchargeConfirmation) {
            SurchargeConfirmationModal(
                uiState = uiState,
                onOverrideAmountChanged = { viewModel.onDispatch(MainScreenIntent.OnSurchargeOverrideAmountChanged(it)) },
                onOverrideTypeToggled = { viewModel.onDispatch(MainScreenIntent.OnSurchargeOverrideTypeToggled) },
                onConfirm = { viewModel.onDispatch(MainScreenIntent.ConfirmSurcharge(true)) },
                onDecline = { viewModel.onDispatch(MainScreenIntent.ConfirmSurcharge(false)) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    if (showLocationSheet) {
        LocationSelectionSheet(
            locations = availableLocations,
            selectedLocation = uiState.selectedLocation,
            onLocationSelected = { location ->
                showLocationSheet = false
                viewModel.onDispatch(MainScreenIntent.OnLocationSelected(location))
            },
            onDismiss = { showLocationSheet = false }
        )
    }
}

@Composable
private fun LocationAndStatusRow(
    selectedLocation: KoardLocation?,
    isLoadingLocation: Boolean,
    readerStatus: KoardReaderStatus,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WhitelabelTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val locationLabel = selectedLocation?.let {
            if (it.name.isNotBlank()) it.name else it.id
        } ?: "Select Location"

        Surface(
            modifier = Modifier
                .weight(1f, fill = false)
                .clickable(enabled = !isLoadingLocation, onClick = onLocationClick),
            shape = WhitelabelTheme.brand.cornerStyle.badgeShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, colors.border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (isLoadingLocation) {
                    BrandLoadingIndicator(
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Text(
                    text = locationLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(15.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        ReaderStatusChip(readerStatus = readerStatus)
    }
}

@Composable
private fun ReaderStatusChip(readerStatus: KoardReaderStatus) {
    val colors = WhitelabelTheme.colors
    val statusText: String
    val containerColor: androidx.compose.ui.graphics.Color
    val contentColor: androidx.compose.ui.graphics.Color
    val icon: androidx.compose.ui.graphics.vector.ImageVector

    when (readerStatus) {
        KoardReaderStatus.readyForTap -> {
            statusText = "Ready for Tap"
            containerColor = colors.successContainer
            contentColor = colors.success
            icon = Icons.Default.Contactless
        }
        KoardReaderStatus.complete -> {
            statusText = "Complete"
            containerColor = colors.successContainer
            contentColor = colors.success
            icon = Icons.Default.CheckCircle
        }
        KoardReaderStatus.preparing, KoardReaderStatus.processing,
        KoardReaderStatus.cardDetected -> {
            statusText = "Processing"
            containerColor = colors.warningContainer
            contentColor = colors.warning
            icon = Icons.Default.Sync
        }
        KoardReaderStatus.developerModeEnabled -> {
            statusText = "Dev Mode"
            containerColor = colors.devModeContainer
            contentColor = colors.devMode
            icon = Icons.Default.DeveloperMode
        }
        KoardReaderStatus.readNotCompleted, KoardReaderStatus.readCancelled -> {
            statusText = "Error"
            containerColor = MaterialTheme.colorScheme.errorContainer
            contentColor = MaterialTheme.colorScheme.error
            icon = Icons.Default.ErrorOutline
        }
        else -> {
            statusText = "Not Ready"
            containerColor = MaterialTheme.colorScheme.surfaceVariant
            contentColor = colors.textMuted
            icon = Icons.Default.SensorsOff
        }
    }

    StatusBadge(
        text = statusText,
        containerColor = containerColor,
        contentColor = contentColor,
        leadingIcon = icon,
    )
}

@Composable
private fun EnrollmentSection(
    selectedLocation: KoardLocation?,
    isEnrolling: Boolean,
    enrollmentError: String?,
    onEnroll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playStoreUrl = "https://play.google.com/store/apps/details?id=com.visa.kic.app.kernel"
    val brand = WhitelabelTheme.brand
    val colors = WhitelabelTheme.colors

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandCard(contentPadding = PaddingValues(24.dp)) {
            BrandEyebrow(text = "${brand.brandName} Terminal Setup")
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (selectedLocation == null) "Select a Location" else "Enroll This Device",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (selectedLocation == null) {
                    "Choose a merchant location above before activating Tap to Pay on this device."
                } else {
                    "Enroll this device for ${selectedLocation.name.ifBlank { selectedLocation.id }} to accept contactless payments."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMuted,
            )

            if (selectedLocation != null) {
                Spacer(modifier = Modifier.height(20.dp))

                BrandPrimaryButton(
                    onClick = onEnroll,
                    enabled = !isEnrolling,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isEnrolling) {
                        BrandLoadingIndicator(
                            modifier = Modifier
                                .size(22.dp)
                                .padding(end = 6.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text("ENROLLING...", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enroll Device", style = MaterialTheme.typography.titleSmall)
                    }
                }

                if (enrollmentError != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    ErrorBannerCard(
                        error = presentErrorMessage(
                            enrollmentError,
                            fallbackTitle = "Device Enrollment Failed",
                            allowRetry = true,
                        ),
                        onRetry = onEnroll,
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionForm(
    uiState: MainScreenUiState,
    isProcessingDisabled: Boolean,
    onAmountChanged: (String) -> Unit,
    onTaxAmountChanged: (String) -> Unit,
    onTaxTypeToggled: () -> Unit,
    onTipAmountChanged: (String) -> Unit,
    onTipTypeToggled: () -> Unit,
    onSurchargeStateChanged: (SurchargeState) -> Unit,
    onSurchargeAmountChanged: (String) -> Unit,
    onSurchargeTypeToggled: () -> Unit,
    onStartPreauth: () -> Unit,
    onStartTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WhitelabelTheme.colors

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Total summary display card — compact M3 Expressive frosted panel (no overflow)
        BrandCard(
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    BrandEyebrow(text = "Total Due")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.computedTotalCents?.let { formatCentsToUSD(it) } ?: "$0.00",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                TonalIconContainer(
                    icon = Icons.Default.Store,
                    contentDescription = null,
                    size = 40.dp,
                )
            }
        }

        // Amount, Tip & Tax (2-column compact row), and Surcharge
        BrandCard(
            shape = MaterialTheme.shapes.extraLarge,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        ) {
            SectionHeaderRow(title = "Amount & Breakdown", icon = Icons.Default.Payments)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.amount,
                onValueChange = { onAmountChanged(filterDecimalInput(it)) },
                label = { Text("Subtotal") },
                placeholder = { Text("0.00") },
                leadingIcon = { Text("$", style = MaterialTheme.typography.titleMedium) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Side-by-side Tip & Tax inputs with inline $/%% toggle chips to prevent vertical overflow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.tipAmount,
                    onValueChange = { onTipAmountChanged(filterDecimalInput(it)) },
                    label = { Text("Tip") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    trailingIcon = {
                        Surface(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clickable(onClick = onTipTypeToggled),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Text(
                                text = if (uiState.tipType == AmountType.PERCENTAGE) "%" else "$",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = uiState.taxAmount,
                    onValueChange = { onTaxAmountChanged(filterDecimalInput(it)) },
                    label = { Text("Tax") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    trailingIcon = {
                        Surface(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clickable(onClick = onTaxTypeToggled),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Text(
                                text = if (uiState.taxType == AmountType.PERCENTAGE) "%" else "$",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Surcharge", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            Spacer(modifier = Modifier.height(6.dp))

            val surchargeOptions = listOf(
                SurchargeState.OFF to "Default",
                SurchargeState.BYPASS to "Bypass",
                SurchargeState.ENABLE to "Override",
            )
            BrandConnectedButtonGroup(
                options = surchargeOptions,
                selected = uiState.surchargeState,
                onSelect = onSurchargeStateChanged,
            )

            AnimatedVisibility(
                visible = uiState.surchargeState == SurchargeState.ENABLE,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.surchargeAmount,
                            onValueChange = { onSurchargeAmountChanged(filterDecimalInput(it)) },
                            label = { Text("Surcharge") },
                            placeholder = { Text("0.00") },
                            leadingIcon = { Text(if (uiState.surchargeType == AmountType.PERCENTAGE) "%" else "$") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onSurchargeTypeToggled,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.borderStrong),
                        ) {
                            Text(if (uiState.surchargeType == AmountType.PERCENTAGE) "%" else "$")
                        }
                    }
                }
            }
        }

        // Action CTAs — M3 Filled Tonal (secondary) + Filled Primary (hero)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrandTonalButton(
                onClick = onStartPreauth,
                enabled = uiState.amount.isNotBlank() && !uiState.isProcessing && !isProcessingDisabled,
                size = BrandButtonSize.Medium,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Default.LockClock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preauth", style = MaterialTheme.typography.titleSmall)
            }
            BrandPrimaryButton(
                onClick = onStartTransaction,
                enabled = uiState.amount.isNotBlank() && !uiState.isProcessing && !isProcessingDisabled,
                size = BrandButtonSize.Medium,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Default.Contactless,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sale", style = MaterialTheme.typography.titleSmall)
            }
        }

        // Show structured error banner
        AnimatedVisibility(
            visible = !uiState.isProcessing && uiState.finalStatus == null && uiState.errorMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            uiState.errorMessage?.let { error ->
                ErrorBannerCard(
                    error = presentErrorMessage(error, fallbackTitle = "Cannot Start Transaction"),
                )
            }
        }
    }
}

@Composable
private fun SurchargeConfirmationModal(
    uiState: MainScreenUiState,
    onOverrideAmountChanged: (String) -> Unit,
    onOverrideTypeToggled: () -> Unit,
    onConfirm: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transaction = uiState.transaction ?: return
    val colors = WhitelabelTheme.colors
    val originalTotal = transaction.totalAmount
    val surchargeAmountInCents = (transaction.surchargeAmount / 100 * 100).toInt()
    val totalMinusSurcharge = originalTotal - surchargeAmountInCents

    val overrideAmount = uiState.surchargeOverrideAmount.trim()
    val newTotal = if (overrideAmount.isNotBlank()) {
        val overrideValue = overrideAmount.toDoubleOrNull() ?: 0.0
        val newSurcharge = if (uiState.surchargeOverrideType == AmountType.PERCENTAGE) {
            ((totalMinusSurcharge.toDouble() * overrideValue) / 100.0).toInt()
        } else {
            (overrideValue * 100).toInt()
        }
        totalMinusSurcharge + newSurcharge
    } else {
        originalTotal
    }

    Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            BrandEyebrow(text = "Surcharge Disclosure")
            Text(
                text = "Surcharge Confirmation Required",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            BrandCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Original Total", color = colors.textMuted)
                        Text("$%.2f".format(totalMinusSurcharge / 100.0))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Surcharge", color = colors.textMuted)
                        Text("$%.2f".format(surchargeAmountInCents / 100.0))
                    }
                    HorizontalDivider(color = colors.border)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("New Total", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$%.2f".format(newTotal / 100.0),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Text(
                "Override Surcharge (Optional)",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textMuted,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.surchargeOverrideAmount,
                    onValueChange = onOverrideAmountChanged,
                    label = { Text("Override Amount") },
                    placeholder = { Text("Leave blank to keep original") },
                    leadingIcon = { Text(if (uiState.surchargeOverrideType == AmountType.PERCENTAGE) "%" else "$") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onOverrideTypeToggled) {
                    Text(if (uiState.surchargeOverrideType == AmountType.PERCENTAGE) "%" else "$")
                }
            }

            uiState.errorMessage?.let { error ->
                ErrorBannerCard(
                    error = presentErrorMessage(error, fallbackTitle = "Surcharge Confirmation Failed"),
                )
            }

            if (uiState.isConfirmingSurcharge) {
                BrandContainedLoadingIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BrandPrimaryButton(
                        onClick = onConfirm,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("ACCEPT SURCHARGE", style = MaterialTheme.typography.labelLarge)
                    }
                    BrandOutlinedButton(
                        onClick = onDecline,
                        modifier = Modifier.fillMaxWidth(),
                        contentColor = MaterialTheme.colorScheme.error,
                        borderColor = MaterialTheme.colorScheme.error,
                    ) {
                        Text("DECLINE SURCHARGE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocationSelectionSheet(
    locations: List<KoardLocation>,
    selectedLocation: KoardLocation?,
    onLocationSelected: (KoardLocation) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            BrandEyebrow(text = "Merchant Locations")
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn {
                items(locations) { location ->
                    LocationItem(
                        location = location,
                        isSelected = location.id == selectedLocation?.id,
                        onLocationClick = { onLocationSelected(location) },
                        isLast = location == locations.last()
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LocationItem(
    location: KoardLocation,
    isSelected: Boolean,
    onLocationClick: () -> Unit,
    isLast: Boolean
) {
    val colors = WhitelabelTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLocationClick() }
            .padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = location.name.ifBlank { "Location ${location.id}" },
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (location.name.isNotBlank()) {
                Text(
                    text = location.id,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1
                )
            }
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
    if (!isLast) {
        HorizontalDivider(color = colors.border)
    }
}

internal fun deriveReaderStatusFromSdk(sdkReadiness: com.koardlabs.merchant.sdk.domain.KoardSdkReadiness): KoardReaderStatus {
    return when {
        sdkReadiness.isDeveloperModeEnabled -> KoardReaderStatus.developerModeEnabled
        sdkReadiness.isReadyForTransactions -> KoardReaderStatus.readyForTap
        else -> KoardReaderStatus.unknown
    }
}

private fun filterDecimalInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == '.' }
    val parts = filtered.split(".")
    return when {
        parts.size <= 1 -> filtered
        else -> parts[0] + "." + parts[1].take(2)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
