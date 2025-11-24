package rs.digitaz.project.mbs.application.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.digitaz.project.mbs.application.app.Route
import rs.digitaz.project.mbs.application.app.LandingScreen
import rs.digitaz.project.mbs.application.auth.data.network.AuthDataSource
import rs.digitaz.project.mbs.application.auth.data.network.KtorAuthDataSource
import rs.digitaz.project.mbs.application.auth.data.repository.AuthRepository
import rs.digitaz.project.mbs.application.auth.data.repository.DefaultAuthRepository
import rs.digitaz.project.mbs.application.auth.presentation.AuthViewModel
import rs.digitaz.project.mbs.application.auth.presentation.CompatibleEnhancedLoginScreen
import rs.digitaz.project.mbs.application.book.data.network.KtorRemoteBookDataSource
import rs.digitaz.project.mbs.application.book.data.network.RemoteBookDataSource
import rs.digitaz.project.mbs.application.book.data.repository.DefaultBookRepository
import rs.digitaz.project.mbs.application.book.domain.BookRepository
import rs.digitaz.project.mbs.application.book.presentation.BookListScreen
import rs.digitaz.project.mbs.application.book.presentation.BookListViewModel
import rs.digitaz.project.mbs.application.core.data.HttpClientFactory
import rs.digitaz.project.mbs.application.core.data.createHttpClientEngine
import rs.digitaz.project.mbs.application.core.data.createImageLoader
import rs.digitaz.project.mbs.application.passages.data.network.KtorPassageDataSource
import rs.digitaz.project.mbs.application.passages.data.network.PassageDataSource
import rs.digitaz.project.mbs.application.passages.data.repository.DefaultPassageRepository
import rs.digitaz.project.mbs.application.passages.domain.PassageRepository

@Composable
@Preview
fun App() {
    MaterialTheme {
        val navController = rememberSimpleNavController(initialRoute = Route.Landing)

        val httpClient = remember {
            HttpClientFactory.create(createHttpClientEngine())
        }



        val imageLoader = createImageLoader(httpClient)

        val authDataSource: AuthDataSource = remember {
            KtorAuthDataSource(httpClient)
        }

        val authRepository: AuthRepository = remember {
            DefaultAuthRepository(authDataSource)
        }

        val authViewModel: AuthViewModel = remember {
            AuthViewModel(authRepository)
        }


        val remoteBookDataSource: RemoteBookDataSource = remember {
            KtorRemoteBookDataSource(httpClient)
        }

        val bookRepository: BookRepository = remember {
            DefaultBookRepository(remoteBookDataSource)
        }


        val passageDataSource: PassageDataSource = remember {
            KtorPassageDataSource(httpClient)
        }

        val passageRepository: PassageRepository = remember {
            DefaultPassageRepository(passageDataSource)
        }

        SimpleNavHost(navController = navController) { route ->
            when (route) {
                is Route.Landing -> {
                    LandingScreen(
                        onNavigateToLogin = {
                            navController.navigate(Route.Login)
                        }
                    )
                }

                is Route.Login -> {
                    CompatibleEnhancedLoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = {

                            navController.navigate(Route.BookList, clearBackStack = true)
                        }
                    )
                }

                is Route.BookList -> {
                    val bookListViewModel = remember {
                        BookListViewModel(bookRepository, passageRepository)
                    }
                    val authState by authViewModel.state.collectAsState()
                    BookListScreen(
                        viewModel = bookListViewModel,
                        currentUser = authState.currentUser,
                        imageLoader = imageLoader,
                        onUserNameClick = {
                            navController.navigate(Route.Profile)
                        }
                    )
                }

                is Route.Profile -> {
                    rs.digitaz.project.mbs.application.user.presentation.ProfileScreen(
                        viewModel = authViewModel,
                        onBackClick = {
                            navController.navigateBack()
                        }
                    )
                }
            }
        }
    }
}
