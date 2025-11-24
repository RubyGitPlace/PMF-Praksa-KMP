package rs.digitaz.project.mbs.application.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class SimpleNavController(initialRoute: Route) {
    var currentRoute by mutableStateOf(initialRoute)
        private set

    private val backStack = mutableListOf<Route>()

    fun navigate(route: Route, clearBackStack: Boolean = false) {
        if (clearBackStack) {
            backStack.clear()
        } else {
            backStack.add(currentRoute)
        }
        currentRoute = route
    }

    fun navigateBack(): Boolean {
        return if (backStack.isNotEmpty()) {
            currentRoute = backStack.removeAt(backStack.size - 1)
            true
        } else {
            false
        }
    }

    fun clearBackStack() {
        backStack.clear()
    }
}

@Composable
fun rememberSimpleNavController(initialRoute: Route = Route.Landing): SimpleNavController {
    return remember { SimpleNavController(initialRoute) }
}

@Composable
fun SimpleNavHost(
    navController: SimpleNavController,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    content: @Composable (Route) -> Unit
) {
    AnimatedContent(
        targetState = navController.currentRoute,
        modifier = modifier,
        transitionSpec = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            ) togetherWith slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(300)
            )
        },
        label = "navigation"
    ) { route ->
        content(route)
    }
}

