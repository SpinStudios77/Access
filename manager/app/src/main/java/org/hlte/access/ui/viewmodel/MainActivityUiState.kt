package org.hlte.access.ui.viewmodel

import androidx.compose.runtime.Immutable
import org.hlte.access.ui.UiMode
import org.hlte.access.ui.theme.AppSettings

@Immutable
data class MainActivityUiState(
    val appSettings: AppSettings,
    val pageScale: Float,
    val enableBlur: Boolean,
    val enableFloatingBottomBar: Boolean,
    val enableFloatingBottomBarBlur: Boolean,
    val enableSmoothCorner: Boolean,
    val uiMode: UiMode,
)
