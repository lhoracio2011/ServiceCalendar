package app.servicecalendar.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

sealed interface UiText {
    data class Res(val resource: StringResource, val args: List<Any> = emptyList()) : UiText

    data class Plural(
        val one: StringResource,
        val other: StringResource,
        val count: Int,
        val args: List<Any> = listOf(count),
    ) : UiText {
        val chosen: StringResource get() = if (englishPluralIsOne(count)) one else other
    }

    data class Raw(val value: String) : UiText

    companion object {
        fun res(resource: StringResource, vararg args: Any): UiText = Res(resource, args.toList())

        fun plural(one: StringResource, other: StringResource, count: Int, vararg args: Any): UiText =
            Plural(one, other, count, if (args.isEmpty()) listOf(count) else args.toList())
    }
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Res -> stringResource(resource, *args.map { it.resolvedArg() }.toTypedArray())
    is UiText.Plural -> stringResource(chosen, *args.map { it.resolvedArg() }.toTypedArray())
    is UiText.Raw -> value
}

@Composable
private fun Any.resolvedArg(): Any = if (this is UiText) asString() else this

val UiText.key: String?
    get() = when (this) {
        is UiText.Res -> resource.key
        is UiText.Plural -> chosen.key
        is UiText.Raw -> null
    }

fun englishPluralIsOne(count: Int): Boolean = count == 1
