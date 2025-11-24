package rs.digitaz.project.mbs.application.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import rs.digitaz.project.mbs.application.auth.data.repository.AuthRepository
import rs.digitaz.project.mbs.application.core.domain.Result
import rs.digitaz.project.mbs.application.core.presentation.toUiText
import rs.digitaz.project.mbs.application.core.presentation.UiText
import rs.digitaz.project.mbs.application.user.dto.RegisterUser
import rs.digitaz.project.mbs.application.user.dto.UpdateUser
import rs.digitaz.project.mbs.application.user.domain.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val errorMessage: UiText? = null,
    val isRegisterMode: Boolean = false
)

sealed class AuthAction {
    data class Login(val email: String, val password: String) : AuthAction()
    data class Register(val userPost: RegisterUser) : AuthAction()
    data class UpdateProfile(val updateUser: UpdateUser) : AuthAction()
    object ToggleMode : AuthAction()
    object ClearError : AuthAction()
    object Logout : AuthAction()
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        _state.value = _state.value.copy(isLoggedIn = authRepository.isLoggedIn())
    }

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.Login -> login(action.email, action.password)
            is AuthAction.Register -> register(action.userPost)
            is AuthAction.UpdateProfile -> updateProfile(action.updateUser)
            is AuthAction.ToggleMode -> toggleMode()
            is AuthAction.ClearError -> clearError()
            is AuthAction.Logout -> logout()
        }
    }

    private fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            when (val result = authRepository.login(email, password)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = result.data,
                        errorMessage = null
                    )
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = false,
                        currentUser = null,
                        errorMessage = result.error.toUiText()
                    )
                }
            }
        }
    }

    private fun register(userPost: RegisterUser) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            when (val registerResult = authRepository.register(userPost)) {
                is Result.Success -> {

                    when (val loginResult = authRepository.login(userPost.email, userPost.password)) {
                        is Result.Success -> {
                            _state.value = _state.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                currentUser = loginResult.data,
                                errorMessage = null,
                                isRegisterMode = false
                            )
                        }
                        is Result.Error -> {
                            _state.value = _state.value.copy(
                                isLoading = false,
                                isLoggedIn = false,
                                currentUser = null,
                                errorMessage = loginResult.error.toUiText()
                            )
                        }
                    }
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = false,
                        currentUser = null,
                        errorMessage = registerResult.error.toUiText()
                    )
                }
            }
        }
    }

    private fun toggleMode() {
        _state.value = _state.value.copy(
            isRegisterMode = !_state.value.isRegisterMode,
            errorMessage = null
        )
    }

    private fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun updateProfile(updateUser: UpdateUser) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            when (val result = authRepository.updateUser(updateUser)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        currentUser = result.data,
                        errorMessage = null
                    )
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = result.error.toUiText()
                    )
                }
            }
        }
    }

    private fun logout() {
        authRepository.logout()
        _state.value = _state.value.copy(
            isLoggedIn = false,
            currentUser = null,
            errorMessage = null
        )
    }
}
