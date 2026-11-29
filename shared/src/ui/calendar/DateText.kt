package app.servicecalendar.ui.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

internal fun monthTitle(month: YearMonth): String = "${localMonthName(month.month)} ${month.year}"

internal fun dateText(date: LocalDate): String = localMediumDate(date)

internal fun dayHeading(date: LocalDate): String = localWeekdayFull(date.dayOfWeek) + ", " + dateText(date)

internal fun cardDate(date: LocalDate): String =
    "(" + date.day.toString().padStart(2, '0') + "/" + (date.month.ordinal + 1).toString().padStart(2, '0') + ")"
