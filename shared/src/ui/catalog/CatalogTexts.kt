package app.servicecalendar.ui.catalog

import app.servicecalendar.domain.CatalogLimits
import app.servicecalendar.money.localeDecimalSeparator
import app.servicecalendar.resources.*
import app.servicecalendar.ui.UiText

internal fun nameTooLongText(): UiText = UiText.res(Res.string.catalog_error_name_too_long, CatalogLimits.MAX_NAME_LENGTH)

internal fun addressTooLongText(): UiText = UiText.res(Res.string.catalog_error_address_too_long, CatalogLimits.MAX_ADDRESS_LENGTH)

internal fun priceInvalidText(decimalSeparator: Char = localeDecimalSeparator()): UiText =
    UiText.res(Res.string.catalog_error_price_invalid, decimalSeparator.toString())
