package app.servicecalendar.ui.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.servicecalendar.data.PeriodReport
import app.servicecalendar.data.PlaceReportRow
import app.servicecalendar.data.ProcedureReportRow
import app.servicecalendar.money.NO_PERCENT
import app.servicecalendar.money.formatPercent
import app.servicecalendar.resources.*
import app.servicecalendar.ui.UiText
import app.servicecalendar.ui.asString
import app.servicecalendar.ui.calendar.dateText
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import app.servicecalendar.model.Place
import app.servicecalendar.money.MinorAmount
import app.servicecalendar.money.formatAmount
import app.servicecalendar.ui.catalog.ColorSwatch
import app.servicecalendar.ui.theme.ServiceCalendarTheme
import kotlinx.datetime.LocalDate

private enum class PickerTarget { From, To }

@Composable
fun ReportScreen() {
    val viewModel = viewModel { ReportViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReportContent(
        state = state,
        onFromChange = viewModel::setFrom,
        onToChange = viewModel::setTo,
    )
}

@Composable
fun ReportContent(
    state: ReportUiState,
    onFromChange: (LocalDate) -> Unit,
    onToChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var picker by rememberSaveable { mutableStateOf<PickerTarget?>(null) }

    Column(modifier.fillMaxSize()) {
        PeriodSelectors(
            from = state.from,
            to = state.to,
            onPickFrom = { picker = PickerTarget.From },
            onPickTo = { picker = PickerTarget.To },
        )
        when (state) {
            is ReportUiState.Loading -> InfoText(stringResource(Res.string.common_loading), null)
            is ReportUiState.Empty -> InfoText(stringResource(Res.string.report_empty), stringResource(Res.string.report_empty_hint))
            is ReportUiState.Error -> ErrorBanner(stringResource(state.reason.messageResource()))
            is ReportUiState.Data -> ReportData(state.report)
        }
    }

    when (picker) {
        PickerTarget.From -> DateDialog(
            title = stringResource(Res.string.report_pick_from_title),
            initial = state.from,
            onPicked = {
                onFromChange(it)
                picker = null
            },
            onDismiss = { picker = null },
        )

        PickerTarget.To -> DateDialog(
            title = stringResource(Res.string.report_pick_to_title),
            initial = state.to,
            onPicked = {
                onToChange(it)
                picker = null
            },
            onDismiss = { picker = null },
        )

        null -> Unit
    }
}

@Composable
private fun PeriodSelectors(
    from: LocalDate,
    to: LocalDate,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DateButton(
            label = stringResource(Res.string.report_from),
            date = from,
            description = stringResource(Res.string.report_from_description, dateText(from)),
            onClick = onPickFrom,
            modifier = Modifier.weight(1f),
        )
        DateButton(
            label = stringResource(Res.string.report_to),
            date = to,
            description = stringResource(Res.string.report_to_description, dateText(to)),
            onClick = onPickTo,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DateButton(
    label: String,
    date: LocalDate,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.heightIn(min = 64.dp).semantics { contentDescription = description },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(dateText(date), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(
    title: String,
    initial: LocalDate,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial.toPickerMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) onPicked(pickerMillisToDate(millis)) else onDismiss()
                },
            ) { Text(stringResource(Res.string.common_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) } },
    ) {
        DatePicker(
            state = pickerState,
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp),
                )
            },
        )
    }
}

@Composable
private fun ReportData(report: PeriodReport) {
    Column(Modifier.fillMaxSize()) {
        Text(
            text = stringResource(Res.string.report_period_heading, dateText(report.from), dateText(report.to)),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(report.places, key = { it.place.id }) { row -> PlaceRow(row) }
        }
        TotalBar(report)
    }
}

@Composable
private fun PlaceRow(row: PlaceReportRow) {
    val total = formatAmount(row.total)
    val name = if (row.place.archived) stringResource(Res.string.common_archived_name, row.place.name) else row.place.name
    val percent = row.percent?.let { formatPercent(it) }
    val rowDescription = stringResource(
        Res.string.report_row_description,
        name,
        total,
        daysCountText(row.entryDays).asString(),
        statsDescription(row.scheduled, row.completed, percent),
    ) + row.procedures.map {
        ". " + stringResource(
            Res.string.report_procedure_description,
            procedureName(it.name, it.archived),
            it.quantity,
            formatAmount(it.total),
        )
    }.joinToString("")
    val statsText = statsLine(row.scheduled, row.completed, formatPercent(row.percent))
    Surface(
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .clearAndSetSemantics {
                    contentDescription = rowDescription
                },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorSwatch(row.place.color, size = 28.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(Res.string.report_entry_days, row.entryDays),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(text = total, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.padding(start = 40.dp, top = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                row.procedures.forEach { procedure ->
                    val procedureLine = stringResource(
                        Res.string.common_name_times_quantity,
                        procedureName(procedure.name, procedure.archived),
                        procedure.quantity,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = procedureLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                        )
                        Text(
                            text = formatAmount(procedure.total),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                Text(
                    text = statsText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun TotalBar(report: PeriodReport) {
    val text = formatAmount(report.total)
    val percent = report.percent?.let { formatPercent(it) }
    val totalDescription = stringResource(
        Res.string.report_total_description,
        text,
        statsDescription(report.scheduled, report.completed, percent),
    )
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clearAndSetSemantics {
                    contentDescription = totalDescription
                },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.report_total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(
                text = statsLine(report.scheduled, report.completed, formatPercent(report.percent)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

private fun ReportError.messageResource(): StringResource = when (this) {
    ReportError.InvalidPeriod -> Res.string.report_error_period
    ReportError.AmountTooLarge -> Res.string.report_error_amount
    ReportError.Unavailable -> Res.string.report_error_unavailable
}

@Composable
private fun procedureName(name: String, archived: Boolean): String =
    if (archived) stringResource(Res.string.common_archived_name, name) else name

@Composable
private fun statsLine(scheduled: Long?, completed: Long, percent: String): String =
    stringResource(Res.string.report_stats_line, scheduled?.toString() ?: NO_PERCENT, completed, percent)

@Composable
private fun statsDescription(scheduled: Long?, completed: Long, percent: String?): String =
    stringResource(
        Res.string.report_stats_description,
        scheduled?.toString() ?: stringResource(Res.string.calendar_not_entered),
        completed,
        percent ?: stringResource(Res.string.calendar_not_available),
    )

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun InfoText(title: String, hint: String?) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (hint != null) {
            Text(
                hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

private val previewFrom = LocalDate(2026, 11, 1)
private val previewTo = LocalDate(2026, 11, 2)
private val previewPlaceA = Place(1, "West Clinic", null, 0xFF22B14CL)
private val previewPlaceB = Place(2, "East Center", null, 0xFFFF7F27L, archived = true)

@Preview
@Composable
private fun ReportDataPreview() = ServiceCalendarTheme {
    ReportContent(
        state = ReportUiState.Data(
            PeriodReport(
                previewFrom,
                previewTo,
                listOf(
                    PlaceReportRow(
                        previewPlaceA, MinorAmount(5000), 2,
                        listOf(ProcedureReportRow(1, "Checkup", false, 4, MinorAmount(5000))),
                        scheduled = 110, completed = 67, percent = 60.9,
                    ),
                    PlaceReportRow(previewPlaceB, MinorAmount(4000), 1),
                ),
                MinorAmount(9000),
                scheduled = 110,
                completed = 71,
                percent = 64.5,
            ),
        ),
        onFromChange = {},
        onToChange = {},
    )
}

@Preview
@Composable
private fun ReportEmptyPreview() = ServiceCalendarTheme {
    ReportContent(ReportUiState.Empty(previewFrom, previewTo), {}, {})
}

@Preview
@Composable
private fun ReportErrorPreview() = ServiceCalendarTheme {
    ReportContent(ReportUiState.Error(previewTo, previewFrom, ReportError.InvalidPeriod), {}, {})
}

internal fun daysCountText(count: Int): UiText =
    UiText.plural(Res.string.report_days_count_one, Res.string.report_days_count_other, count)
