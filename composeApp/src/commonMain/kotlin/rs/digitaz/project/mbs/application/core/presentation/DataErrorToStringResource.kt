package rs.digitaz.project.mbs.application.core.presentation

import rs.digitaz.project.mbs.application.core.domain.DataError

fun DataError.toUiText(): UiText {
        val message = when(this) {
            DataError.Local.UNKNOWN -> "Unknown local error"
            DataError.Remote.REQUEST_TIMEOUT -> "Request timeout"
            DataError.Remote.TOO_MANY_REQUESTS -> "Too many requests"
            DataError.Remote.NO_INTERNET -> "No internet connection"
            DataError.Remote.SERVER_SIDE_ERROR -> "Server error"
            DataError.Remote.SERIALIZATION_ERROR -> "Serialization error"
            DataError.Remote.UNAUTHORIZED -> "Invalid email or password"

            else -> "Unknown error"}

    return UiText.DynamicString(message)
}
