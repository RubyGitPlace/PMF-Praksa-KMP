package rs.digitaz.project.mbs.application.app

import kotlinx.serialization.Serializable

sealed interface Route {

    @Serializable
    data object Landing: Route

    @Serializable
    data object Login: Route

    @Serializable
    data object BookList: Route

    @Serializable
    data object Profile: Route
}

