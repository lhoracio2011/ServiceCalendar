package app.servicecalendar.ui.entry

import app.servicecalendar.resources.*
import app.servicecalendar.ui.UiText
/** Result of parsing a whole-number text field (quantity or scheduled count). */
internal sealed interface CountInput {
    /** Blank input. */
    data object Empty : CountInput

    class Ok(val value: Int) : CountInput

    class Invalid(val message: UiText) : CountInput
}

/** Blank is [CountInput.Empty]; otherwise digits only and no Int overflow. */
internal fun parseCountInput(text: String): CountInput {
    val input = text.trim()
    if (input.isEmpty()) return CountInput.Empty
    if (input.startsWith('-')) return CountInput.Invalid(UiText.res(Res.string.entry_error_negative))
    if (!input.all { it in '0'..'9' }) return CountInput.Invalid(UiText.res(Res.string.entry_error_not_integer))
    val value = input.toIntOrNull() ?: return CountInput.Invalid(UiText.res(Res.string.entry_error_quantity_too_large))
    return CountInput.Ok(value)
}
