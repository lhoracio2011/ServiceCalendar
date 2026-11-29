package app.servicecalendar.domain

import app.servicecalendar.resources.*
import app.servicecalendar.ui.UiText

sealed class DomainException(message: String) : Exception(message)

class ValidationError(
    val field: String,
    val reason: String,
) : DomainException("$field: $reason")

class AmountOutOfRange : DomainException("Amount is out of the supported range")

class StaleGeneration : DomainException("The local data changed after the editor was opened")

class StorageBusy : DomainException("Storage is busy")

class LimitExceeded(val what: String, val max: Int) : DomainException("Limit reached: no more than $max $what")

fun DomainException.toUserMessage(): UiText = when (this) {
    is ValidationError -> UiText.res(Res.string.error_validation_field, field)
    is LimitExceeded -> when (what) {
        "procedures" -> UiText.res(Res.string.error_limit_procedures, max)
        "places" -> UiText.res(Res.string.error_limit_places, max)
        "prices" -> UiText.res(Res.string.error_limit_prices, max)
        "day entries" -> UiText.res(Res.string.error_limit_day_entries, max)
        "entry lines" -> UiText.res(Res.string.error_limit_entry_lines, max)
        else -> UiText.res(Res.string.error_limit_generic, max, what)
    }
    is AmountOutOfRange -> UiText.res(Res.string.error_amount_out_of_range)
    is StaleGeneration -> UiText.res(Res.string.error_stale_generation)
    is StorageBusy -> UiText.res(Res.string.error_storage_busy)
}
