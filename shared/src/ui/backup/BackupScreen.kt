package app.servicecalendar.ui.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.servicecalendar.backup.BackupPhase
import app.servicecalendar.backup.BackupUiState
import app.servicecalendar.backup.RestoreReport
import app.servicecalendar.resources.Res
import app.servicecalendar.resources.backup_account_label
import app.servicecalendar.resources.backup_back_up_now
import app.servicecalendar.resources.backup_choice_postponed
import app.servicecalendar.resources.backup_choice_text
import app.servicecalendar.resources.backup_choice_title
import app.servicecalendar.resources.backup_connect
import app.servicecalendar.resources.backup_decide_later
import app.servicecalendar.resources.backup_disconnect
import app.servicecalendar.resources.backup_disconnect_confirm
import app.servicecalendar.resources.backup_disconnect_text
import app.servicecalendar.resources.backup_disconnect_title
import app.servicecalendar.resources.backup_last_backup_label
import app.servicecalendar.resources.backup_not_connected
import app.servicecalendar.resources.backup_not_connected_hint
import app.servicecalendar.resources.backup_notice_replace_unavailable
import app.servicecalendar.resources.backup_notice_restored
import app.servicecalendar.resources.backup_notice_saved
import app.servicecalendar.resources.backup_notice_stale
import app.servicecalendar.resources.backup_operation_checking
import app.servicecalendar.resources.backup_replace_confirm
import app.servicecalendar.resources.backup_replace_copy
import app.servicecalendar.resources.backup_replace_text
import app.servicecalendar.resources.backup_replace_title
import app.servicecalendar.resources.backup_restore_access
import app.servicecalendar.resources.backup_restore_confirm
import app.servicecalendar.resources.backup_restore_copy
import app.servicecalendar.resources.backup_restore_currency_differs
import app.servicecalendar.resources.backup_restore_same
import app.servicecalendar.resources.backup_restore_title
import app.servicecalendar.resources.backup_restore_warning
import app.servicecalendar.resources.backup_restoring_hint
import app.servicecalendar.resources.backup_retry
import app.servicecalendar.resources.backup_retry_restore
import app.servicecalendar.resources.backup_retry_search
import app.servicecalendar.resources.backup_status_active
import app.servicecalendar.resources.backup_status_active_hint
import app.servicecalendar.resources.backup_status_search
import app.servicecalendar.resources.backup_status_search_failed
import app.servicecalendar.resources.backup_status_search_failed_hint
import app.servicecalendar.resources.backup_status_search_hint
import app.servicecalendar.resources.backup_unavailable
import app.servicecalendar.resources.backup_unavailable_hint
import app.servicecalendar.resources.common_cancel
import app.servicecalendar.resources.common_close
import app.servicecalendar.ui.asString
import org.jetbrains.compose.resources.stringResource

@Composable
fun BackupScreen() {
    val viewModel = viewModel { BackupViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val model = viewModel.model
    BackupContent(
        state = state,
        onConnect = model::connect,
        onBackUpNow = model::backUpNow,
        onDisconnect = model::requestDisconnect,
        onConfirmDisconnect = model::confirmDisconnect,
        onCancelDisconnect = model::cancelDisconnect,
        onRetry = model::retry,
        onPostpone = model::postpone,
        onChooseRestore = model::chooseRestore,
        onChooseReplace = model::chooseReplace,
        onDismissChoice = model::dismissChoice,
        onConfirmReplace = model::confirmReplace,
        onCancelReplace = model::cancelReplace,
        onConfirmRestore = model::confirmRestore,
        onCancelRestore = model::cancelRestore,
        onDismissNotice = model::dismissNotice,
    )
}

@Composable
fun BackupContent(
    state: BackupScreenState,
    onConnect: () -> Unit,
    onBackUpNow: () -> Unit,
    onDisconnect: () -> Unit,
    onConfirmDisconnect: () -> Unit,
    onCancelDisconnect: () -> Unit,
    onRetry: (BackupRetry) -> Unit,
    onPostpone: () -> Unit,
    onChooseRestore: () -> Unit,
    onChooseReplace: () -> Unit,
    onDismissChoice: () -> Unit,
    onConfirmReplace: () -> Unit,
    onCancelReplace: () -> Unit,
    onConfirmRestore: () -> Unit,
    onCancelRestore: () -> Unit,
    onDismissNotice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!state.available) {
                Unavailable()
            } else {
                Body(
                    state = state,
                    onConnect = onConnect,
                    onBackUpNow = onBackUpNow,
                    onDisconnect = onDisconnect,
                    onRetry = onRetry,
                    onPostpone = onPostpone,
                    onChooseRestore = onChooseRestore,
                    onChooseReplace = onChooseReplace,
                    onDismissNotice = onDismissNotice,
                )
            }
        }
    }

    when (val dialog = state.dialog) {
        BackupDialog.Choice -> ChoiceDialog(
            onRestore = onChooseRestore,
            onReplace = onChooseReplace,
            onPostpone = onPostpone,
            onDismiss = onDismissChoice,
        )

        is BackupDialog.ConfirmReplace -> ReplaceDialog(onConfirm = onConfirmReplace, onCancel = onCancelReplace)
        is BackupDialog.ConfirmRestore -> RestoreDialog(report = dialog.report, onConfirm = onConfirmRestore, onCancel = onCancelRestore)
        BackupDialog.ConfirmDisconnect -> DisconnectDialog(onConfirm = onConfirmDisconnect, onCancel = onCancelDisconnect)
        null -> Unit
    }
}

@Composable
private fun Unavailable() {
    Card {
        Text(stringResource(Res.string.backup_unavailable), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            stringResource(Res.string.backup_unavailable_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Body(
    state: BackupScreenState,
    onConnect: () -> Unit,
    onBackUpNow: () -> Unit,
    onDisconnect: () -> Unit,
    onRetry: (BackupRetry) -> Unit,
    onPostpone: () -> Unit,
    onChooseRestore: () -> Unit,
    onChooseReplace: () -> Unit,
    onDismissNotice: () -> Unit,
) {
    val backup = state.backup
    val idle = !state.blocked

    ProgressCard(state)
    backup.syncDiagnostic?.let { message ->
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium
        )
    }
    state.diagnostic?.let { message ->
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium
        )
    }
    state.notice?.let { Notice(it, onDismissNotice) }
    state.errorText?.let { text ->
        ErrorBanner(text.asString(), retry = state.retry, enabled = idle, onRetry = onRetry)
    }

    if (backup.phase == BackupPhase.NOT_CONNECTED) {
        Card {
            Text(stringResource(Res.string.backup_not_connected), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                stringResource(Res.string.backup_not_connected_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onConnect, enabled = idle, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(Res.string.backup_connect))
            }
        }
        return
    }

    Card {
        Text(stringResource(Res.string.backup_account_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(backup.accountLabel.orEmpty(), style = MaterialTheme.typography.titleMedium)
        StatusBlock(backup)
        state.searchRetry?.let { retry ->
            OutlinedButton(onClick = { onRetry(retry) }, enabled = idle, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(Res.string.backup_retry_search))
            }
        }
        Text(stringResource(Res.string.backup_last_backup_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(lastBackupText(backup.lastSuccessfulBackupAt).asString(), style = MaterialTheme.typography.bodyLarge)
        if (backup.phase == BackupPhase.ACTIVE) {
    Button(onClick = onBackUpNow, enabled = idle, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(Res.string.backup_back_up_now))
    }
    OutlinedButton(onClick = onChooseRestore, enabled = idle, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(Res.string.backup_restore_copy))
    }
}
        OutlinedButton(onClick = onDisconnect, enabled = idle, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(Res.string.backup_disconnect))
        }
    }

    if (backup.phase == BackupPhase.AWAITING_CHOICE) {
        Card {
            Text(stringResource(Res.string.backup_choice_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(Res.string.backup_choice_text), style = MaterialTheme.typography.bodyMedium)
            if (backup.choicePostponed) {
                Text(stringResource(Res.string.backup_choice_postponed), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ChoiceButtons(
                enabled = idle,
                showPostpone = !backup.choicePostponed,
                onRestore = onChooseRestore,
                onReplace = onChooseReplace,
                onPostpone = onPostpone,
            )
        }
    }
}

@Composable
private fun StatusBlock(backup: BackupUiState) {
    val (title, hint) = when (backup.phase) {
        BackupPhase.ACTIVE -> stringResource(Res.string.backup_status_active) to stringResource(Res.string.backup_status_active_hint)
        BackupPhase.SEARCH_REQUIRED -> stringResource(Res.string.backup_status_search) to stringResource(Res.string.backup_status_search_hint)
        BackupPhase.SEARCH_FAILED ->
            stringResource(Res.string.backup_status_search_failed) to stringResource(Res.string.backup_status_search_failed_hint)
        BackupPhase.AWAITING_CHOICE -> stringResource(Res.string.backup_choice_title) to stringResource(Res.string.backup_choice_text)
        BackupPhase.NOT_CONNECTED -> stringResource(Res.string.backup_not_connected) to ""
    }
    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    if (hint.isNotEmpty() && backup.phase != BackupPhase.AWAITING_CHOICE) {
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ChoiceButtons(
    enabled: Boolean,
    showPostpone: Boolean,
    onRestore: () -> Unit,
    onReplace: () -> Unit,
    onPostpone: () -> Unit,
) {
    Button(onClick = onRestore, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(Res.string.backup_restore_copy))
    }
    OutlinedButton(onClick = onReplace, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(Res.string.backup_replace_copy), textAlign = TextAlign.Center)
    }
    if (showPostpone) {
        TextButton(onClick = onPostpone, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(Res.string.backup_decide_later))
        }
    }
}

@Composable
private fun ProgressCard(state: BackupScreenState) {
    val operation = state.backup.busy
    if (operation == null && !state.working) return
    Card {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                Text(
                    text = operation?.let { backupOperationText(it).asString() } ?: stringResource(Res.string.backup_operation_checking),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (state.restoring) {
                    Text(stringResource(Res.string.backup_restoring_hint), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun Notice(notice: BackupNotice, onDismiss: () -> Unit) {
    val text = when (notice) {
        BackupNotice.Restored -> stringResource(Res.string.backup_notice_restored)
        BackupNotice.RestoreStale -> stringResource(Res.string.backup_notice_stale)
        BackupNotice.ReplaceUnavailable -> stringResource(Res.string.backup_notice_replace_unavailable)
        BackupNotice.BackupSaved -> stringResource(Res.string.backup_notice_saved)
    }
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_close)) }
        }
    }
}

@Composable
private fun ErrorBanner(message: String, retry: BackupRetry?, enabled: Boolean, onRetry: (BackupRetry) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (retry != null) {
                val label = when (retry) {
                    BackupRetry.Reconnect -> stringResource(Res.string.backup_restore_access)
                    BackupRetry.PrepareRestore -> stringResource(Res.string.backup_retry_restore)
                    BackupRetry.Sync -> stringResource(Res.string.backup_retry)
                }
                Button(onClick = { onRetry(retry) }, enabled = enabled, modifier = Modifier.heightIn(min = 48.dp)) { Text(label) }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
private fun ChoiceDialog(onRestore: () -> Unit, onReplace: () -> Unit, onPostpone: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.backup_choice_title)) },
        text = { Text(stringResource(Res.string.backup_choice_text)) },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onRestore) { Text(stringResource(Res.string.backup_restore_copy)) }
                TextButton(onClick = onReplace) { Text(stringResource(Res.string.backup_replace_copy)) }
                TextButton(onClick = onPostpone) { Text(stringResource(Res.string.backup_decide_later)) }
            }
        },
    )
}

@Composable
private fun ReplaceDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.backup_replace_title)) },
        text = { Text(stringResource(Res.string.backup_replace_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Res.string.backup_replace_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(Res.string.common_cancel)) } },
    )
}

@Composable
private fun DisconnectDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.backup_disconnect_title)) },
        text = { Text(stringResource(Res.string.backup_disconnect_text)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(Res.string.backup_disconnect_confirm)) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(Res.string.common_cancel)) } },
    )
}

@Composable
private fun RestoreDialog(report: RestoreReport, onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.backup_restore_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(copyCreatedLine(report.createdAt).asString())
                Text(restoreCopyLine(report).asString())
                Text(restoreLocalLine(report).asString())
                Text(stringResource(Res.string.backup_restore_warning), fontWeight = FontWeight.Bold)
                if (!report.differsFromLocal) Text(stringResource(Res.string.backup_restore_same))
                if (report.currencyCode != report.localCurrencyCode) Text(stringResource(Res.string.backup_restore_currency_differs))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Res.string.backup_restore_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(Res.string.common_cancel)) } },
    )
}
