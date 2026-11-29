package app.servicecalendar.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.error
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import app.servicecalendar.money.formatPercent
import app.servicecalendar.resources.*
import app.servicecalendar.ui.UiText
import app.servicecalendar.ui.asString
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.servicecalendar.ui.theme.AppIcons
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.servicecalendar.data.DayCardLine
import app.servicecalendar.data.DayMark
import app.servicecalendar.data.DaySummary
import app.servicecalendar.data.PlaceDayCard
import app.servicecalendar.model.Place
import app.servicecalendar.money.MinorAmount
import app.servicecalendar.money.formatAmount
import app.servicecalendar.ui.theme.ServiceCalendarTheme
import app.servicecalendar.ui.theme.toComposeColor
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

@Composable
fun CalendarScreen(
    onAddEntry: (date: LocalDate) -> Unit,
    onOpenEntry: (date: LocalDate, placeId: Long) -> Unit,
) {
    val viewModel = viewModel { CalendarViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    CalendarContent(
        state = state,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onToday = viewModel::goToToday,
        onSelectDate = viewModel::select,
        onAddEntry = onAddEntry,
        onOpenEntry = onOpenEntry,
        onEditScheduled = { placeId, current -> viewModel.scheduledEdit.begin(state.selected, placeId, current) },
    )
    ScheduledDialogHost(viewModel.scheduledEdit)
}

@Composable
fun CalendarContent(
    state: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onAddEntry: (LocalDate) -> Unit,
    onOpenEntry: (LocalDate, Long) -> Unit,
    onEditScheduled: (placeId: Long, current: Int?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val addDescription = stringResource(Res.string.calendar_add)
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            MonthHeader(state, onPreviousMonth, onNextMonth, onToday)
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                item(key = "weekdays") { WeekdayHeader() }
                item(key = "grid") { MonthGridView(state, onSelectDate) }
                val summary = state.summary
                if (summary != null) {
                    items(summary.places, key = { it.entryId }) { card ->
                        PlaceCard(
                            card = card,
                            date = state.selected,
                            onClick = { onOpenEntry(state.selected, card.place.id) },
                            onEditScheduled = { onEditScheduled(card.place.id, card.scheduled) },
                        )
                    }
                }
                item(key = "fab-space") { Spacer(Modifier.height(88.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { onAddEntry(state.selected) },
            shape = CircleShape,
            containerColor = calendarCardColor(),
            contentColor = MaterialTheme.colorScheme.secondary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(48.dp)
                .semantics { contentDescription = addDescription },
        ) {
            Icon(AppIcons.Add, contentDescription = null, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun MonthHeader(
    state: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
) {
    val monthTitle = monthTitle(state.month)
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.fillMaxWidth().height(64.dp)) {
            IconButton(
                onClick = onPreviousMonth,
                enabled = state.canGoPrevious,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp),
            ) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = stringResource(Res.string.calendar_previous_month),
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = monthTitle.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.45.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).offset(x = (-24).dp).semantics {
                    heading()
                    contentDescription = monthTitle
                },
            )
            IconButton(
                onClick = onToday,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 92.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Today,
                    contentDescription = stringResource(Res.string.calendar_go_to_today),
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(
                onClick = onNextMonth,
                enabled = state.canGoNext,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
            ) {
                Icon(
                    imageVector = AppIcons.ArrowForward,
                    contentDescription = stringResource(Res.string.calendar_next_month),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun WeekdayHeader() {
    Surface(
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(54.dp), verticalAlignment = Alignment.CenterVertically) {
            weekdayOrder().forEach { day ->
                val weekdayName = localWeekdayFull(day)
                Text(
                    text = localWeekdayNarrow(day),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = weekdayName },
                )
            }
        }
    }
}

@Composable
private fun MonthGridView(state: CalendarUiState, onSelectDate: (LocalDate) -> Unit) {
    val grid = buildMonthGrid(state.month, minWeeks = 6)
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.5.dp, bottom = 13.dp)) {
        grid.weeks.forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { cell ->
                    DayCell(
                        cell = cell,
                        marks = if (cell.inMonth) state.marks[cell.date].orEmpty() else emptyList(),
                        isSelected = cell.date == state.selected,
                        isToday = cell.date == state.today,
                        onSelect = { onSelectDate(cell.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private const val MAX_DOTS = 4

private val TodayNumberColor = Color(0xFF388E3C)

@Composable
private fun calendarInk(): Color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.onSurface else Color.Black

@Composable
private fun calendarCardColor(): Color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surfaceVariant else Color.White

@Composable
private fun DayCell(
    cell: GridCell,
    marks: List<DayMark>,
    isSelected: Boolean,
    isToday: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val names = marks.map { it.placeName }
    val description = dayCellDescription(
        date = cell.date,
        recordCount = if (cell.inMonth) marks.size else null,
        placeNames = names,
        isToday = isToday,
        isSelected = isSelected,
    )
    val marksDescription = if (names.isEmpty()) {
        null
    } else {
        stringResource(Res.string.calendar_marks_description, names.joinToString(stringResource(Res.string.common_list_separator)))
    }
    val colors = MaterialTheme.colorScheme
    val ink = calendarInk()
    val numberColor = when {
        isSelected -> if (isSystemInDarkTheme()) colors.onSecondaryContainer else Color.Black
        isToday -> if (isSystemInDarkTheme()) colors.secondary else TodayNumberColor
        cell.inMonth -> ink
        else -> ink.copy(alpha = 0.22f)
    }
    Box(
        modifier = modifier
            .height(50.5.dp)
            .clickable(role = Role.Button, onClick = onSelect)
            .clearAndSetSemantics {
                contentDescription = description
                selected = isSelected
                role = Role.Button
                onClick(label = null) { onSelect(); true }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .then(if (isSelected) Modifier.background(colors.secondaryContainer, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = cell.date.day.toString(),
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = numberColor,
                maxLines = 1,
                softWrap = false,
            )
        }
        Row(
            modifier = Modifier
                .offset(y = 20.dp)
                .semantics { if (marksDescription != null) contentDescription = marksDescription },
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            marks.take(MAX_DOTS).forEach { mark ->
                Box(Modifier.size(6.dp).background(mark.color.toComposeColor(), CircleShape))
            }
        }
    }
}

@Composable
private fun dayCellDescription(
    date: LocalDate,
    recordCount: Int?,
    placeNames: List<String>,
    isToday: Boolean,
    isSelected: Boolean,
): String {
    val separator = stringResource(Res.string.common_list_separator)
    val parts = mutableListOf(dateText(date))
    if (isToday) parts += stringResource(Res.string.calendar_today_mark)
    if (isSelected) parts += stringResource(Res.string.calendar_selected_mark)
    if (recordCount != null) {
        val records = if (recordCount == 0) {
            stringResource(Res.string.calendar_records_none)
        } else {
            recordsCountText(recordCount).asString()
        }
        parts += if (placeNames.isNotEmpty()) {
            stringResource(Res.string.calendar_day_records_places, records, placeNames.joinToString(separator))
        } else {
            records
        }
    }
    return parts.joinToString(separator)
}

@Composable
private fun PlaceCard(card: PlaceDayCard, date: LocalDate, onClick: () -> Unit, onEditScheduled: () -> Unit) {
    val name = if (card.place.archived) stringResource(Res.string.common_archived_name, card.place.name) else card.place.name
    val total = formatAmount(card.placeTotal)
    val ink = calendarInk()
    val scheduledText = card.scheduled?.toString()
    val completedText = card.completed.toString()
    val percentText = formatPercent(card.percent)
    val scheduledDescription = stringResource(
        Res.string.calendar_scheduled_description,
        scheduledText ?: stringResource(Res.string.calendar_not_entered),
    )
    val completedDescription = stringResource(Res.string.calendar_completed_description, completedText)
    val percentDescription = stringResource(
        Res.string.calendar_percent_description,
        if (card.percent == null) stringResource(Res.string.calendar_not_available) else percentText,
    )
    val cardDescription = stringResource(Res.string.calendar_card_description, name, total)
    // The card itself is not one clickable node: that would swallow the semantics of the A box. The date area and the body
    // are separate tap targets, and only the body is announced.
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = calendarCardColor(),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(Modifier.heightIn(min = 91.dp).height(IntrinsicSize.Min)) {
            Box(Modifier.width(8.dp).fillMaxHeight().background(card.place.color.toComposeColor()))
            Column(Modifier.weight(1f).padding(start = 8.dp, end = 12.dp, top = 2.dp, bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clickable(onClick = onClick)
                            .clearAndSetSemantics {},
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = cardDate(date),
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 16.sp,
                            color = ink,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    StatBox(
                        label = stringResource(Res.string.calendar_label_scheduled),
                        value = scheduledText.orEmpty(),
                        description = scheduledDescription,
                        onClick = onEditScheduled,
                    )
                    StatBox(
                        label = stringResource(Res.string.calendar_label_completed),
                        value = completedText,
                        description = completedDescription,
                    )
                    StatBox(
                        label = stringResource(Res.string.calendar_label_percent),
                        value = percentText,
                        description = percentDescription,
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClick)
                        .clearAndSetSemantics { contentDescription = cardDescription },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                        )
                        Text(
                            text = total,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ink,
                        )
                    }
                    card.lines.forEach { line ->
                        Text(
                            text = stringResource(Res.string.common_name_times_quantity, line.procedureName, line.quantity),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

/** A small labelled value: "A [110]". With [onClick] the box is a button; without it the box is read-only. */
@Composable
private fun StatBox(label: String, value: String, description: String, onClick: (() -> Unit)? = null) {
    val outline = MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(6.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(start = 8.dp)
            .heightIn(min = 44.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .padding(start = 3.dp)
                .width(44.dp)
                .height(30.dp)
                .border(1.dp, outline.copy(alpha = if (onClick != null) 0.9f else 0.45f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = calendarInk(),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 3.dp),
            )
        }
    }
}

@Composable
private fun ScheduledDialogHost(model: ScheduledEditModel) {
    val edit = model.editing
    if (edit != null) {
        ScheduledDialog(
            edit = edit,
            error = model.error,
            saving = model.saving,
            onTextChange = model::clearError,
            onSave = model::save,
            onCancel = model::cancel,
        )
    }
    if (model.staleNotice) {
        AlertDialog(
            onDismissRequest = model::dismissStaleNotice,
            title = { Text(stringResource(Res.string.common_data_changed_title)) },
            text = { Text(stringResource(Res.string.calendar_scheduled_stale_text)) },
            confirmButton = { TextButton(onClick = model::dismissStaleNotice) { Text(stringResource(Res.string.common_ok)) } },
        )
    }
}

@Composable
private fun ScheduledDialog(
    edit: ScheduledEdit,
    error: UiText?,
    saving: Boolean,
    onTextChange: () -> Unit,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var text by remember(edit) { mutableStateOf(edit.initial?.toString().orEmpty()) }
    val errorText = error?.asString()
    val dialogTitle = stringResource(Res.string.calendar_scheduled_dialog_title)
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(edit) {
        focus.requestFocus()
        keyboard?.show()
    }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(dialogTitle) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    onTextChange()
                },
                singleLine = true,
                label = { Text(stringResource(Res.string.calendar_scheduled_field)) },
                isError = errorText != null,
                supportingText = errorText?.let { message -> { Text(message) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSave(text) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics {
                    contentDescription = dialogTitle
                    errorText?.let { message -> error(message) }
                },
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }, enabled = !saving) { Text(stringResource(Res.string.common_save)) }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !saving) { Text(stringResource(Res.string.common_cancel)) }
        },
    )
}

private val previewToday = LocalDate(2026, 11, 2)
private val previewPlaceA = Place(1, "West Clinic", null, 0xFF22B14CL)
private val previewPlaceB = Place(2, "East Center", null, 0xFFFF7F27L)

private fun previewState(withEntries: Boolean) = CalendarUiState(
    month = YearMonth(2026, 11),
    selected = previewToday,
    today = previewToday,
    canGoPrevious = true,
    canGoNext = true,
    marks = if (withEntries) {
        mapOf(
            previewToday to listOf(
                DayMark(previewPlaceA.id, previewPlaceA.name, previewPlaceA.color),
                DayMark(previewPlaceB.id, previewPlaceB.name, previewPlaceB.color),
            ),
        )
    } else {
        emptyMap()
    },
    summary = DaySummary(
        date = previewToday,
        places = if (withEntries) {
            listOf(
                PlaceDayCard(1, previewPlaceA, listOf(DayCardLine(1, "Checkup", false, 3, MinorAmount(1250), MinorAmount(3750))), MinorAmount(3750), scheduled = 5),
                PlaceDayCard(2, previewPlaceB, listOf(DayCardLine(1, "Checkup", false, 2, MinorAmount(2000), MinorAmount(4000))), MinorAmount(4000)),
            )
        } else {
            emptyList()
        },
        dayTotal = MinorAmount(if (withEntries) 7750 else 0),
    ),
)

@Preview
@Composable
private fun CalendarWithEntriesPreview() = ServiceCalendarTheme {
    CalendarContent(previewState(true), {}, {}, {}, {}, {}, { _, _ -> })
}

@Preview
@Composable
private fun CalendarEmptyDayPreview() = ServiceCalendarTheme {
    CalendarContent(previewState(false), {}, {}, {}, {}, {}, { _, _ -> })
}

internal fun recordsCountText(count: Int): UiText =
    UiText.plural(Res.string.calendar_records_count_one, Res.string.calendar_records_count_other, count)
