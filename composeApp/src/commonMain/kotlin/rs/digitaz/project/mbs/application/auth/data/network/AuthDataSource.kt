package rs.digitaz.project.mbs.application.auth.data.network

import rs.digitaz.project.mbs.application.user.dto.RegisterUser
import rs.digitaz.project.mbs.application.user.dto.UpdateUser
import rs.digitaz.project.mbs.application.user.domain.User
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result


interface AuthDataSource {
    suspend fun register(userPost: RegisterUser): Result<User, DataError.Remote>
    suspend fun login(email: String, password: String): Result<User, DataError.Remote>
    suspend fun getCurrentUser(): Result<User, DataError.Remote>
    suspend fun updateUser(updateUser: UpdateUser): Result<User, DataError.Remote>
}
