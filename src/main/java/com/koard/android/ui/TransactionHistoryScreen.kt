package com.koard.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koard.android.R
import com.koard.android.ui.theme.BrandCard
import com.koard.android.ui.theme.BrandContainedLoadingIndicator
import com.koard.android.ui.theme.ErrorBannerCard
import com.koard.android.ui.theme.KoardAndroidSDKTheme
import com.koard.android.ui.theme.StatusBadge
import com.koard.android.ui.theme.TonalIconContainer
import com.koard.android.ui.theme.WhitelabelTheme
import com.koard.android.utils.presentErrorMessage
import com.koardlabs.merchant.sdk.domain.KoardTransactionStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onNavigateBack: (() -> Unit)? = null,
    onTransactionClick: (String) -> Unit = {},
    viewModel: TransactionHistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onDispatch(TransactionHistoryIntent.LoadTransactions)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TransactionHistoryEffect.ShowError -> Unit
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            if (showBackButton && onNavigateBack != null) {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.transaction_history),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.back)
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.onDispatch(TransactionHistoryIntent.LoadTransactions) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.refresh)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                            navigationIconContentColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.primary,
                        )
                    )
                    HorizontalDivider(color = WhitelabelTheme.colors.border)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.transaction_history),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    IconButton(
                        onClick = { viewModel.onDispatch(TransactionHistoryIntent.LoadTransactions) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        TransactionHistoryContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onTransactionClick = onTransactionClick,
            onRetry = { viewModel.onDispatch(TransactionHistoryIntent.LoadTransactions) },
        )
    }
}

@Composable
private fun TransactionHistoryContent(
    modifier: Modifier = Modifier,
    uiState: TransactionHistoryUiState,
    onTransactionClick: (String) -> Unit,
    onRetry: () -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                BrandContainedLoadingIndicator()
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    ErrorBannerCard(
                        error = presentErrorMessage(
                            uiState.error,
                            fallbackTitle = "Unable to Load Transactions",
                            allowRetry = true,
                        ),
                        onRetry = onRetry,
                    )
                }
            }

            uiState.transactions.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    modifier = Modifier.padding(24.dp),
                ) {
                    TonalIconContainer(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        size = 56.dp,
                    )
                    Text(
                        text = stringResource(R.string.no_transactions),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.no_transaction_history_available),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhitelabelTheme.colors.textMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.transactions) { _, transaction ->
                        BrandCard(
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            TransactionItem(transaction, onTransactionClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(
    transaction: TransactionUI,
    onTransactionClick: (String) -> Unit
) {
    val colors = WhitelabelTheme.colors
    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm a", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(transaction.date))
    val formattedAmount = String.format(Locale.getDefault(), "%.2f", transaction.amount / 100.0)

    val (badgeContainer, badgeContent) = when (transaction.status) {
        KoardTransactionStatus.CAPTURED,
        KoardTransactionStatus.SETTLED -> colors.successContainer to colors.success
        KoardTransactionStatus.PENDING,
        KoardTransactionStatus.AUTHORIZED,
        KoardTransactionStatus.SURCHARGE_PENDING -> colors.warningContainer to colors.warning
        KoardTransactionStatus.REFUNDED,
        KoardTransactionStatus.REVERSED -> colors.infoContainer to colors.info
        KoardTransactionStatus.DECLINED,
        KoardTransactionStatus.ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        KoardTransactionStatus.CANCELED,
        KoardTransactionStatus.UNKNOWN -> MaterialTheme.colorScheme.surfaceVariant to colors.textMuted
    }

    val statusIcon = when (transaction.status) {
        KoardTransactionStatus.CAPTURED,
        KoardTransactionStatus.SETTLED -> Icons.Default.CheckCircle
        KoardTransactionStatus.PENDING,
        KoardTransactionStatus.AUTHORIZED,
        KoardTransactionStatus.SURCHARGE_PENDING -> Icons.Default.Schedule
        KoardTransactionStatus.REFUNDED,
        KoardTransactionStatus.REVERSED -> Icons.AutoMirrored.Filled.Undo
        KoardTransactionStatus.DECLINED,
        KoardTransactionStatus.ERROR -> Icons.Default.ErrorOutline
        KoardTransactionStatus.CANCELED,
        KoardTransactionStatus.UNKNOWN -> Icons.Default.Cancel
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTransactionClick(transaction.id) }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TonalIconContainer(
                    icon = Icons.Default.CreditCard,
                    contentDescription = null,
                    size = 40.dp,
                )
                Text(
                    text = transaction.card,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            StatusBadge(
                text = transaction.status.displayName,
                containerColor = badgeContainer,
                contentColor = badgeContent,
                leadingIcon = statusIcon,
            )
        }

        HorizontalDivider(color = colors.border)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )

            Text(
                text = stringResource(R.string.amount_label, formattedAmount),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private class TransactionHistoryUiStateProvider : PreviewParameterProvider<TransactionHistoryUiState> {
    override val values = sequenceOf(
        TransactionHistoryUiState(isLoading = true, transactions = emptyList(), error = null),
        TransactionHistoryUiState(
            isLoading = false,
            transactions = listOf(
                TransactionUI(
                    id = "TXN-001",
                    amount = 2750,
                    status = KoardTransactionStatus.CAPTURED,
                    merchant = "Coffee Shop",
                    card = "**** **** **** 1234",
                    date = System.currentTimeMillis() - 3600000
                ),
                TransactionUI(
                    id = "TXN-002",
                    amount = 5999,
                    status = KoardTransactionStatus.AUTHORIZED,
                    merchant = "Gas Station",
                    card = "**** **** **** 5678",
                    date = System.currentTimeMillis() - 7200000
                ),
                TransactionUI(
                    id = "TXN-003",
                    amount = 1250,
                    status = KoardTransactionStatus.DECLINED,
                    merchant = "Restaurant",
                    card = "**** **** **** 9012",
                    date = System.currentTimeMillis() - 10800000
                ),
            ),
            error = null
        ),
        TransactionHistoryUiState(isLoading = false, transactions = emptyList(), error = "Network error"),
        TransactionHistoryUiState(isLoading = false, transactions = emptyList(), error = null),
    )
}

@PreviewLightDark
@Composable
private fun TransactionHistoryContentPreview(
    @PreviewParameter(TransactionHistoryUiStateProvider::class) uiState: TransactionHistoryUiState
) {
    KoardAndroidSDKTheme {
        TransactionHistoryContent(uiState = uiState, onTransactionClick = {})
    }
}
