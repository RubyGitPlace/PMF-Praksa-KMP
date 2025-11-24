package rs.digitaz.project.mbs.application.auth.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import rs.digitaz.project.mbs.application.user.dto.RegisterUser
import rs.digitaz.project.mbs.application.user.dto.UpdateUser
import rs.digitaz.project.mbs.application.user.domain.User
import rs.digitaz.project.mbs.application.core.config.AppConfig
import rs.digitaz.project.mbs.application.core.data.addBasicAuth
import rs.digitaz.project.mbs.application.core.data.safeCall
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result

class KtorAuthDataSource(
    private val httpClient: HttpClient
) : AuthDataSource {

    private fun Result<User, DataError.Remote>.withPassword(password: String): Result<User, DataError.Remote> {
        return when (this) {
            is Result.Success -> Result.Success(this.data.copy(password = password))
            is Result.Error -> this
        }
    }

    override suspend fun register(userPost: RegisterUser): Result<User, DataError.Remote> {
        val result = safeCall<User> {

            httpClient.post("${AppConfig.baseUrl}/api/v1/user/register") {
                contentType(ContentType.Application.Json)
                setBody(userPost)

            }
        }

        return result.withPassword(userPost.password)
    }

    override suspend fun login(email: String, password: String): Result<User, DataError.Remote> {
        val result = safeCall<User> {
            val response = httpClient.get("${AppConfig.baseUrl}/api/v1/user/me") {
                addBasicAuth(Pair(email, password))
            }

            AppConfig.setCredentials(email, password)
            response
        }

        return result.withPassword(password)
    }

    override suspend fun getCurrentUser(): Result<User, DataError.Remote> {
        val credentials = AppConfig.getCurrentCredentials()
        return if (credentials != null) {
            val result = safeCall<User> {
                httpClient.get("${AppConfig.baseUrl}/api/v1/user/me") {

                }
            }

            result.withPassword(credentials.second)
        } else {
            Result.Error(DataError.Remote.SERVER_SIDE_ERROR)
        }
    }

    override suspend fun updateUser(updateUser: UpdateUser): Result<User, DataError.Remote> {
        val credentials = AppConfig.getCurrentCredentials()
        return if (credentials != null) {
            val result = safeCall<User> {
                httpClient.patch("${AppConfig.baseUrl}/api/v1/user/me/update") {
                    contentType(ContentType.Application.Json)
                    addBasicAuth(credentials)
                    setBody(updateUser)
                }
            }
            result.withPassword(credentials.second)
        } else {
            Result.Error(DataError.Remote.SERVER_SIDE_ERROR)
        }
    }
}
