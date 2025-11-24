package rs.digitaz.project.mbs.application.book.data.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import rs.digitaz.project.mbs.application.book.domain.Book
import rs.digitaz.project.mbs.application.book.domain.DictionaryLookup
import rs.digitaz.project.mbs.application.core.config.AppConfig
import rs.digitaz.project.mbs.application.core.data.addBasicAuth
import rs.digitaz.project.mbs.application.core.data.encodeUrlPath
import rs.digitaz.project.mbs.application.core.data.safeCall
import rs.digitaz.project.mbs.application.core.data.responseToResult
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.HttpHeaders

class KtorRemoteBookDataSource(
    private val httpClient: HttpClient
): RemoteBookDataSource {

    override suspend fun searchBooks(
        query: String,
        resultLimit: Int?
    ): Result<List<Book>, DataError.Remote> {



        val encodedBookTitle = encodeUrlPath(query)
        val searchUrl = "${AppConfig.baseUrl}/api/v1/books/find/book/$encodedBookTitle"

        val creds = AppConfig.getCurrentCredentials()
        if (creds == null) {
        } else {
        }

        return safeCall<List<Book>> {
            httpClient.get(
                urlString = searchUrl
            ) {
                resultLimit?.let { parameter("limit", it) }


                header(HttpHeaders.AcceptLanguage, "en")
                addBasicAuth(creds)
            }
        }.also { result ->
            if (result is rs.digitaz.project.mbs.application.core.domain.Result.Success) {
            }
        }
    }

    override suspend fun getBookDetails(bookId: Long?): Result<Book, DataError.Remote> {
        return if (bookId != null) {
            safeCall<Book> {
                httpClient.get(
                    urlString = "${AppConfig.baseUrl}/api/v1/books/$bookId"
                )
            }
        } else {
            Result.Error(DataError.Remote.BAD_REQUEST)
        }
    }

    override suspend fun getAllMyBooks(): Result<List<Book>, DataError.Remote> {
        val creds = AppConfig.getCurrentCredentials()
        if (creds == null) {
        }

        return safeCall<List<Book>> {
            httpClient.get(
                urlString = AppConfig.booksMineAllUrl
            ) {
                addBasicAuth(creds)
            }
        }.also { result ->
            if (result is rs.digitaz.project.mbs.application.core.domain.Result.Success) {
            }
        }
    }

    override suspend fun getFavoriteBooks(): Result<List<Book>, DataError.Remote> {

        return getAllMyBooks()
    }

    override suspend fun addFavoriteBook(book: Book): Result<Book, DataError.Remote> {


        val bookWithoutId = book.copy(bookId = null)

        val creds = AppConfig.getCurrentCredentials()
        if (creds == null) {
        } else {
        }

        return safeCall<Book> {
            httpClient.put(
                urlString = AppConfig.booksMineNewUrl
            ) {
                contentType(ContentType.Application.Json)
                setBody(bookWithoutId)
                addBasicAuth(creds)
            }
        }.also { result ->
            when (result) {
                is rs.digitaz.project.mbs.application.core.domain.Result.Success -> {
                }
                is rs.digitaz.project.mbs.application.core.domain.Result.Error -> {
                }
            }
        }
    }

    override suspend fun removeFavoriteBook(bookId: Long): Result<Unit, DataError.Remote> {
        val deleteUrl = AppConfig.getBooksMineDeleteUrl(bookId)

        val creds = AppConfig.getCurrentCredentials()
        if (creds == null) {
        } else {
        }

        val response = try {
            httpClient.delete(
                urlString = deleteUrl
            ) {
                addBasicAuth(creds)
            }
        } catch(e: Exception) {
            e.printStackTrace()
            return Result.Error(DataError.Remote.UNKNOWN)
        }

        val statusCode = response.status.value

        return when (statusCode) {
            in 200..299 -> {
                Result.Success(Unit)
            }
            410 -> {
                Result.Success(Unit)
            }
            else -> {
                responseToResult<Unit>(response)
            }
        }
    }

    override suspend fun searchDictionary(query: String): Result<DictionaryLookup, DataError.Remote> {
        val dictionaryUrl = AppConfig.getBooksDictionaryUrl(query)

        val creds = AppConfig.getCurrentCredentials()

        return try {
            val response = httpClient.get(urlString = dictionaryUrl) {
                header(HttpHeaders.AcceptLanguage, "en")
                addBasicAuth(creds)
            }

            val statusCode = response.status.value

            if (statusCode in 200..299) {

                val rawJson = try {
                    response.body<String>()
                } catch (e: Exception) {
                    return rs.digitaz.project.mbs.application.core.domain.Result.Error(DataError.Remote.SERIALIZATION_ERROR)
                }



                val parsedResult = try {
                    val json = Json { ignoreUnknownKeys = true }
                    val lookup = json.decodeFromString<DictionaryLookup>(rawJson)
                    lookup.definitions.forEachIndexed { index, def ->
                        if (!def.useCaseExample.isNullOrBlank()) {
                        }
                    }
                    rs.digitaz.project.mbs.application.core.domain.Result.Success(lookup)
                } catch (e: Exception) {
                    e.printStackTrace()
                    rs.digitaz.project.mbs.application.core.domain.Result.Error(DataError.Remote.SERIALIZATION_ERROR)
                }
                parsedResult
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (e: Exception) {
                    "Unable to read error response"
                }

                val error = when (statusCode) {
                    400 -> DataError.Remote.BAD_REQUEST
                    401 -> DataError.Remote.UNAUTHORIZED
                    408 -> DataError.Remote.REQUEST_TIMEOUT
                    429 -> DataError.Remote.TOO_MANY_REQUESTS
                    in 500..599 -> DataError.Remote.SERVER_SIDE_ERROR
                    else -> DataError.Remote.UNKNOWN
                }
                rs.digitaz.project.mbs.application.core.domain.Result.Error(error)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            rs.digitaz.project.mbs.application.core.domain.Result.Error(DataError.Remote.UNKNOWN)
        }
    }
}

