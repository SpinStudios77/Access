package org.hlte.access.ui.component.uninstalldialog

import androidx.compose.runtime.Composable
import org.hlte.access.ui.LocalUiMode
import org.hlte.access.ui.UiMode

@Composable
fun UninstallDialog(
    show: Boolean,
    onDismissRequest: () -> Unit
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> UninstallDialogMiuix(show, onDismissRequest)
        UiMode.Material -> UninstallDialogMaterial(show, onDismissRequest)
    }
}
