package dev.tyfino.foundation.ui.preview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.tyfino.foundation.licensing.LicensingUiState
import dev.tyfino.foundation.ui.screen.LicensingScreen
import dev.tyfino.foundation.ui.screen.SettingsScreen
import dev.tyfino.foundation.ui.screen.XtreamLoginScreen
import dev.tyfino.foundation.ui.theme.TyfinoTheme
import dev.tyfino.foundation.xtream.XtreamUiState

/** Debug-only preview fixtures for the TYFINO Light Glass visual review; no data or network. */
@Preview(name = "licensing-choice-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun LicensingChoiceArabicPreview() {
    PreviewFrame {
        LicensingScreen(
            state = LicensingUiState.Choice,
            onStartTrial = {},
            onShowActivation = {},
            onBack = {},
            onActivate = {},
            onRetry = {},
            onOpenPurchase = { false },
        )
    }
}

@Preview(name = "licensing-activation-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun LicensingActivationArabicPreview() {
    PreviewFrame {
        LicensingScreen(
            state = LicensingUiState.ActivationEntry,
            onStartTrial = {},
            onShowActivation = {},
            onBack = {},
            onActivate = {},
            onRetry = {},
            onOpenPurchase = { false },
            onCancelActivation = {},
        )
    }
}

@Preview(name = "xtream-login-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun XtreamLoginArabicPreview() {
    PreviewFrame {
        XtreamLoginScreen(
            state = XtreamUiState.SignedOut(),
            onSignIn = {},
            onConfirmCleartext = {},
            onCancelCleartext = {},
        )
    }
}

@Preview(name = "settings-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 1200)
@Composable
internal fun SettingsArabicPreview() {
    PreviewFrame {
        SettingsScreen(
            onOpenAccountSwitcher = {},
            onManageAccounts = {},
        )
    }
}

@Preview(name = "licensing-choice-dark-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun LicensingChoiceDarkArabicPreview() {
    PreviewFrame(darkTheme = true) {
        LicensingScreen(
            state = LicensingUiState.Choice,
            onStartTrial = {},
            onShowActivation = {},
            onBack = {},
            onActivate = {},
            onRetry = {},
            onOpenPurchase = { false },
        )
    }
}

@Preview(name = "xtream-login-dark-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun XtreamLoginDarkArabicPreview() {
    PreviewFrame(darkTheme = true) {
        XtreamLoginScreen(
            state = XtreamUiState.SignedOut(),
            onSignIn = {},
            onConfirmCleartext = {},
            onCancelCleartext = {},
        )
    }
}

@Composable
private fun PreviewFrame(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    TyfinoTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                content()
            }
        }
    }
}
