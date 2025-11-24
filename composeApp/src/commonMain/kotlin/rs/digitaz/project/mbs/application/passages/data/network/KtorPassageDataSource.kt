package rs.digitaz.project.mbs.application.passages.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.client.statement.HttpResponse
import rs.digitaz.project.mbs.application.core.config.AppConfig
import rs.digitaz.project.mbs.application.core.data.addBasicAuth
import rs.digitaz.project.mbs.application.core.data.safeCall
import rs.digitaz.project.mbs.application.core.data.responseToResult
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import rs.digitaz.project.mbs.application.passages.domain.Passage

class KtorPassageDataSource(
    private val httpClient: HttpClient
) : PassageDataSource {

    override suspend fun getPassagesFromBook(bookId: Long): Result<List<Passage>, DataError.Remote> {

        val url = AppConfig.getBooksPassagesFromUrl(bookId)
        val creds = AppConfig.getCurrentCredentials()


        return try {
            safeCall<List<Passage>> {
                val response = httpClient.get(urlString = url) {
                    addBasicAuth(creds)
                }
                response
            }.also {
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun createPassage(bookId: Long, passage: Passage): Result<Passage, DataError.Remote> {
        val url = AppConfig.getBooksPassagesNewUrl(bookId)

        val creds = AppConfig.getCurrentCredentials()
        if (creds == null) {
        } else {
        }


        val requestPassage = Passage(
            passageId = null,
            page = passage.page,
            passageContent = passage.passageContent,
            userComment = passage.userComment,
            idea = passage.idea,
            bookChapter = passage.bookChapter,
            tags = passage.tags ?: emptyList(),
            bookName = null
        )

        val response = try {
            httpClient.put(
                urlString = url
            ) {
                contentType(ContentType.Application.Json)
                setBody(requestPassage)
                addBasicAuth(creds)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.Error(DataError.Remote.UNKNOWN)
        }

        val statusCode = response.status.value


        return rs.digitaz.project.mbs.application.core.data.responseToResult<Passage>(response).also { result ->
            when (result) {
                is Result.Success -> {
                }
                is Result.Error -> {
                }
            }
        }
    }

    override suspend fun deletePassage(passageId: Long): Result<Unit, DataError.Remote> {
        val url = AppConfig.getBooksPassagesDeleteUrl(passageId)
        val creds = AppConfig.getCurrentCredentials()

        return safeCall<Unit> {
            httpClient.delete(urlString = url) {
                addBasicAuth(creds)
            }
        }
    }
}

