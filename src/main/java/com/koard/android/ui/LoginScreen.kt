package com.koard.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koard.android.ui.theme.BrandCard
import com.koard.android.ui.theme.BrandEyebrow
import com.koard.android.ui.theme.BrandLoadingIndicator
import com.koard.android.ui.theme.BrandLogoMark
import com.koard.android.ui.theme.BrandPrimaryButton
import com.koard.android.ui.theme.ErrorBannerCard
import com.koard.android.ui.theme.KoardAndroidSDKTheme
import com.koard.android.ui.theme.KoardDiffusedBackdrop
import com.koard.android.ui.theme.WhitelabelTheme
import com.koard.android.utils.presentErrorMessage

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LoginContent(
        uiState = uiState,
        onMerchantCodeChange = viewModel::onMerchantCodeChange,
        onMerchantPinChange = viewModel::onMerchantPinChange,
        onLogin = { viewModel.login(onLoginSuccess) },
        modifier = modifier,
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onMerchantCodeChange: (String) -> Unit,
    onMerchantPinChange: (String) -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brand = WhitelabelTheme.brand
    val colors = WhitelabelTheme.colors

    KoardDiffusedBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandLogoMark(height = 28.dp)

            Spacer(modifier = Modifier.height(10.dp))

            BrandEyebrow(text = brand.tagline)

            Spacer(modifier = Modifier.height(28.dp))

            // Frosted Material 3 Expressive extraLarge (28dp) panel over green-diffused canvas
            BrandCard(
                shape = MaterialTheme.shapes.extraLarge,
                contentPadding = PaddingValues(24.dp),
            ) {
                Text(
                    text = "Merchant Sign In",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter your credentials to activate contactless acceptance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = uiState.merchantCode,
                    onValueChange = onMerchantCodeChange,
                    label = { Text("Merchant Code") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = uiState.merchantPin,
                    onValueChange = onMerchantPinChange,
                    label = { Text("Merchant PIN") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    shape = MaterialTheme.shapes.medium,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done,
                    ),
                )

                AnimatedVisibility(
                    visible = uiState.errorMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    uiState.errorMessage?.let { rawError ->
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            ErrorBannerCard(
                                error = presentErrorMessage(rawError, fallbackTitle = "Sign-In Failed"),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                BrandPrimaryButton(
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading,
                ) {
                    if (uiState.isLoading) {
                        BrandLoadingIndicator(
                            modifier = Modifier
                                .size(22.dp)
                                .padding(end = 6.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(
                        text = if (uiState.isLoading) "Signing in..." else "Sign in",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoginScreenPreview() {
    KoardAndroidSDKTheme {
        LoginContent(
            uiState = LoginUiState(merchantCode = "MERCH-01"),
            onMerchantCodeChange = {},
            onMerchantPinChange = {},
            onLogin = {},
        )
    }
}
