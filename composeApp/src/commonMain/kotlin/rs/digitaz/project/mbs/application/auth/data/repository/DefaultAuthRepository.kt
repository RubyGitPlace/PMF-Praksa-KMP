package rs.digitaz.project.mbs.application.auth.data.repository

import rs.digitaz.project.mbs.application.user.dto.RegisterUser
import rs.digitaz.project.mbs.application.user.dto.UpdateUser
import rs.digitaz.project.mbs.application.user.domain.User
import rs.digitaz.project.mbs.application.auth.data.network.AuthDataSource
import rs.digitaz.project.mbs.application.core.config.AppConfig
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DefaultAuthRepository(
    private val authDataSource: AuthDataSource
) : AuthRepository {

    private val _isLoggedIn = MutableStateFlow(false)
    override val isLoggedInFlow: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private var currentCredentials: Pair<String, String>? = null

    override suspend fun register(userPost: RegisterUser): Result<User, DataError.Remote> {
        return authDataSource.register(userPost)
    }

    override suspend fun login(email: String, password: String): Result<User, DataError.Remote> {
        val result = authDataSource.login(email, password)
        if (result is Result.Success) {
            currentCredentials = Pair(email, password)
            AppConfig.setCredentials(email, password)
            _isLoggedIn.value = true
        }
        return result
    }

    override suspend fun getCurrentUser(): Result<User, DataError.Remote> {
        return authDataSource.getCurrentUser()
    }

    override suspend fun updateUser(updateUser: UpdateUser): Result<User, DataError.Remote> {
        return authDataSource.updateUser(updateUser)
    }

    override fun isLoggedIn(): Boolean {
        return _isLoggedIn.value
    }

    override fun logout() {
        currentCredentials = null
        AppConfig.clearCredentials()
        _isLoggedIn.value = false
    }

    override fun getCurrentCredentials(): Pair<String, String>? {
        return currentCredentials
    }
}
