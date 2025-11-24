package rs.digitaz.project.mbs.application.auth.data.repository

import rs.digitaz.project.mbs.application.user.dto.RegisterUser
import rs.digitaz.project.mbs.application.user.dto.UpdateUser
import rs.digitaz.project.mbs.application.user.domain.User
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    suspend fun register(userPost: RegisterUser): Result<User, DataError.Remote>
    suspend fun login(email: String, password: String): Result<User, DataError.Remote>
    suspend fun getCurrentUser(): Result<User, DataError.Remote>
    suspend fun updateUser(updateUser: UpdateUser): Result<User, DataError.Remote>
    fun isLoggedIn(): Boolean
    fun logout()
    fun getCurrentCredentials(): Pair<String, String>?
    val isLoggedInFlow: StateFlow<Boolean>
}
