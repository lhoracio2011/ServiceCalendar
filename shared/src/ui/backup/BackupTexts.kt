package app.servicecalendar.ui.backup

import app.servicecalendar.backup.BackupErrorKind
import app.servicecalendar.backup.BackupOperation
import app.servicecalendar.backup.DatasetCounts
import app.servicecalendar.backup.RestoreReport
import app.servicecalendar.resources.Res
import app.servicecalendar.resources.backup_copy_created_line
import app.servicecalendar.resources.backup_count_day_entries_one
import app.servicecalendar.resources.backup_count_day_entries_other
import app.servicecalendar.resources.backup_count_places_one
import app.servicecalendar.resources.backup_count_places_other
import app.servicecalendar.resources.backup_count_prices_one
import app.servicecalendar.resources.backup_count_prices_other
import app.servicecalendar.resources.backup_count_procedure_lines_one
import app.servicecalendar.resources.backup_count_procedure_lines_other
import app.servicecalendar.resources.backup_count_procedures_one
import app.servicecalendar.resources.backup_count_procedures_other
import app.servicecalendar.resources.backup_counts
import app.servicecalendar.resources.backup_error_auth_failed
import app.servicecalendar.resources.backup_error_copy_missing
import app.servicecalendar.resources.backup_error_drive_unavailable
import app.servicecalendar.resources.backup_error_forbidden
import app.servicecalendar.resources.backup_error_invalid_restore
import app.servicecalendar.resources.backup_error_invalid_restore_detail
import app.servicecalendar.resources.backup_error_invalid_upload
import app.servicecalendar.resources.backup_error_needs_user_action
import app.servicecalendar.resources.backup_error_network
import app.servicecalendar.resources.backup_error_storage_busy
import app.servicecalendar.resources.backup_error_storage_full
import app.servicecalendar.resources.backup_error_too_large
import app.servicecalendar.resources.backup_error_unexpected
import app.servicecalendar.resources.backup_error_sync_multiple_heads
import app.servicecalendar.resources.backup_error_sync_legacy_mismatch
import app.servicecalendar.resources.backup_error_sync_base_missing
import app.servicecalendar.resources.backup_error_sync_data_conflict
import app.servicecalendar.resources.backup_no_backup_yet
import app.servicecalendar.resources.backup_operation_checking
import app.servicecalendar.resources.backup_operation_preparing
import app.servicecalendar.resources.backup_operation_searching
import app.servicecalendar.resources.backup_operation_uploading
import app.servicecalendar.resources.backup_restore_copy_line
import app.servicecalendar.resources.backup_restore_local_line
import app.servicecalendar.resources.backup_restoring
import app.servicecalendar.ui.UiText
import app.servicecalendar.ui.calendar.dateText
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal fun backupErrorText(kind: BackupErrorKind, invalidDetail: UiText? = null, uploading: Boolean = false): UiText = when (kind) {
    BackupErrorKind.NETWORK -> UiText.res(Res.string.backup_error_network)
    BackupErrorKind.DRIVE_UNAVAILABLE -> UiText.res(Res.string.backup_error_drive_unavailable)
    BackupErrorKind.NEEDS_USER_ACTION -> UiText.res(Res.string.backup_error_needs_user_action)
    BackupErrorKind.AUTH_FAILED -> UiText.res(Res.string.backup_error_auth_failed)
    BackupErrorKind.FORBIDDEN -> UiText.res(Res.string.backup_error_forbidden)
    BackupErrorKind.STORAGE_FULL -> UiText.res(Res.string.backup_error_storage_full)
    BackupErrorKind.STORAGE_BUSY -> UiText.res(Res.string.backup_error_storage_busy)
    BackupErrorKind.INVALID_COPY ->
        if (uploading) {
            UiText.res(Res.string.backup_error_invalid_upload)
        } else if (invalidDetail != null) {
            UiText.res(Res.string.backup_error_invalid_restore_detail, invalidDetail)
        } else {
            UiText.res(Res.string.backup_error_invalid_restore)
        }
    BackupErrorKind.TOO_LARGE -> UiText.res(Res.string.backup_error_too_large)
    BackupErrorKind.COPY_MISSING -> UiText.res(Res.string.backup_error_copy_missing)
    BackupErrorKind.UNEXPECTED -> UiText.res(Res.string.backup_error_unexpected)
    BackupErrorKind.SYNC_MULTIPLE_HEADS -> UiText.res(Res.string.backup_error_sync_multiple_heads)
    BackupErrorKind.SYNC_LEGACY_MISMATCH -> UiText.res(Res.string.backup_error_sync_legacy_mismatch)
    BackupErrorKind.SYNC_BASE_MISSING -> UiText.res(Res.string.backup_error_sync_base_missing)
    BackupErrorKind.SYNC_DATA_CONFLICT -> UiText.res(Res.string.backup_error_sync_data_conflict)
}

internal fun backupOperationText(operation: BackupOperation): UiText = when (operation) {
    BackupOperation.CHECKING -> UiText.res(Res.string.backup_operation_checking)
    BackupOperation.SEARCHING -> UiText.res(Res.string.backup_operation_searching)
    BackupOperation.UPLOADING -> UiText.res(Res.string.backup_operation_uploading)
    BackupOperation.PREPARING_RESTORE -> UiText.res(Res.string.backup_operation_preparing)
    BackupOperation.RESTORING -> UiText.res(Res.string.backup_restoring)
}

internal fun dateTimeText(at: Instant, zone: TimeZone = TimeZone.currentSystemDefault()): String {
    val local = at.toLocalDateTime(zone)
    val hh = local.hour.toString().padStart(2, '0')
    val mm = local.minute.toString().padStart(2, '0')
    return "${dateText(local.date)}, $hh:$mm"
}

internal fun copyCreatedText(createdAt: String, zone: TimeZone = TimeZone.currentSystemDefault()): String =
    runCatching { dateTimeText(Instant.parse(createdAt), zone) }.getOrDefault(createdAt)

internal fun lastBackupText(at: Instant?, zone: TimeZone = TimeZone.currentSystemDefault()): UiText =
    if (at == null) UiText.res(Res.string.backup_no_backup_yet) else UiText.Raw(dateTimeText(at, zone))

internal fun copyCreatedLine(createdAt: String, zone: TimeZone = TimeZone.currentSystemDefault()): UiText =
    UiText.res(Res.string.backup_copy_created_line, copyCreatedText(createdAt, zone))

internal fun countsText(counts: DatasetCounts): UiText = UiText.res(
    Res.string.backup_counts,
    UiText.plural(Res.string.backup_count_procedures_one, Res.string.backup_count_procedures_other, counts.procedures),
    UiText.plural(Res.string.backup_count_places_one, Res.string.backup_count_places_other, counts.places),
    UiText.plural(Res.string.backup_count_prices_one, Res.string.backup_count_prices_other, counts.placeRates),
    UiText.plural(Res.string.backup_count_day_entries_one, Res.string.backup_count_day_entries_other, counts.workEntries),
    UiText.plural(Res.string.backup_count_procedure_lines_one, Res.string.backup_count_procedure_lines_other, counts.workLines),
)

internal fun restoreCopyLine(report: RestoreReport): UiText =
    UiText.res(Res.string.backup_restore_copy_line, countsText(report.backup))

internal fun restoreLocalLine(report: RestoreReport): UiText =
    UiText.res(Res.string.backup_restore_local_line, countsText(report.local))
