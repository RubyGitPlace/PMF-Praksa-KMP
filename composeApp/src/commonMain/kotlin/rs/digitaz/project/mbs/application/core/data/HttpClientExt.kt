package rs.digitaz.project.mbs.application.core.data


import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.ensureActive
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import kotlin.coroutines.coroutineContext

@OptIn(ExperimentalEncodingApi::class)
fun HttpRequestBuilder.addBasicAuth(credentials: Pair<String, String>?) {
    credentials?.let {
        val encodedCredentials = Base64.encode("${it.first}:${it.second}".toByteArray())
        header(HttpHeaders.Authorization, "Basic $encodedCredentials")
    }
}

fun encodeUrlPath(query: String): String {
    return query.map { char ->
        when (char) {
            ' ' -> "%20"
            '/' -> "%2F"
            ',' -> "%2C"
            '-' -> "%2D"
            '&' -> "%26"
            '?' -> "%3F"
            '~' -> "%7E"
            else -> char.toString()
        }
    }.joinToString("")
}


suspend inline fun <reified T> safeCall(
    execute: () -> HttpResponse
): Result<T, DataError.Remote> {
    val response = try {
        execute()
    } catch(e: SocketTimeoutException) {
        return Result.Error(DataError.Remote.REQUEST_TIMEOUT)
    } catch(e: java.nio.channels.UnresolvedAddressException) {
        return Result.Error(DataError.Remote.NO_INTERNET)
    } catch (e: Exception) {
        e.printStackTrace()
        coroutineContext.ensureActive()
        return Result.Error(DataError.Remote.UNKNOWN)
    }

    return responseToResult(response)
}

suspend inline fun <reified T> responseToResult(
    response: HttpResponse
): Result<T, DataError.Remote> {
    val statusCode = response.status.value

    return when(statusCode) {
        in 200..299 -> {
            try {

                val body = response.body<T>()

                Result.Success(body)
            } catch(e: NoTransformationFoundException) {

                try {
                    val rawBody = response.body<String>()
                } catch (e2: Exception) {
                }
                Result.Error(DataError.Remote.SERIALIZATION_ERROR)
            } catch(e: Exception) {

                try {
                    val errorBody = response.body<String>()
                } catch (e2: Exception) {
                }
                e.printStackTrace()
                Result.Error(DataError.Remote.SERIALIZATION_ERROR)
            }
        }
        400 -> {

            try {
                val errorBody = response.body<String>()
            } catch (e: Exception) {
            }
            Result.Error(DataError.Remote.BAD_REQUEST)
        }
        401 -> {
            Result.Error(DataError.Remote.UNAUTHORIZED)
        }
        408 -> {
            Result.Error(DataError.Remote.REQUEST_TIMEOUT)
        }
        429 -> {
            Result.Error(DataError.Remote.TOO_MANY_REQUESTS)
        }
        in 500..599 -> {
            Result.Error(DataError.Remote.SERVER_SIDE_ERROR)
        }
        else -> {
            Result.Error(DataError.Remote.UNKNOWN)
        }
    }
}
