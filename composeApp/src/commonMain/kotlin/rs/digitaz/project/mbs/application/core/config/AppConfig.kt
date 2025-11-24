package rs.digitaz.project.mbs.application.core.config

import rs.digitaz.project.mbs.application.core.data.encodeUrlPath

object AppConfig {

    private const val BASE_URL = "http://165.232.73.17:9897"


    private const val BOOKS_SEARCH_ENDPOINT = "/api/v1/books/find/book"
    private const val BOOKS_DICTIONARY_ENDPOINT = "/api/v1/books/find/dictionary"
    private const val BOOKS_MINE_ALL_ENDPOINT = "/api/v1/books/mine/all"
    private const val BOOKS_MINE_NEW_ENDPOINT = "/api/v1/books/mine/new"
    private const val BOOKS_MINE_DELETE_ENDPOINT = "/api/v1/books/mine/delete"
    private const val BOOKS_PASSAGES_FROM_ENDPOINT = "/api/v1/books/passages/from"
    private const val BOOKS_PASSAGES_NEW_ENDPOINT = "/api/v1/books/passages/new"
    private const val BOOKS_PASSAGES_DELETE_ENDPOINT = "/api/v1/books/passages/delete"

    val baseUrl: String = BASE_URL

    val booksMineAllUrl: String
        get() = "$baseUrl$BOOKS_MINE_ALL_ENDPOINT"

    val booksMineNewUrl: String
        get() = "$baseUrl$BOOKS_MINE_NEW_ENDPOINT"

    fun getBooksMineDeleteUrl(bookId: Long): String {
        return "$baseUrl$BOOKS_MINE_DELETE_ENDPOINT/$bookId"
    }

    fun getBooksPassagesFromUrl(bookId: Long): String {
        return "$baseUrl$BOOKS_PASSAGES_FROM_ENDPOINT/$bookId"
    }

    fun getBooksPassagesNewUrl(bookId: Long): String {
        return "$baseUrl$BOOKS_PASSAGES_NEW_ENDPOINT/$bookId"
    }

    fun getBooksPassagesDeleteUrl(passageId: Long): String {
        return "$baseUrl$BOOKS_PASSAGES_DELETE_ENDPOINT/$passageId"
    }

    fun getBooksDictionaryUrl(query: String): String {
        val encodedQuery = encodeUrlPath(query)
        return "$baseUrl$BOOKS_DICTIONARY_ENDPOINT/$encodedQuery"
    }


    private var currentCredentials: Pair<String, String>? = null

    fun setCredentials(email: String, password: String) {
        currentCredentials = Pair(email, password)
    }

    fun getCurrentCredentials(): Pair<String, String>? {
        return currentCredentials
    }

    fun clearCredentials() {
        currentCredentials = null
    }
}
