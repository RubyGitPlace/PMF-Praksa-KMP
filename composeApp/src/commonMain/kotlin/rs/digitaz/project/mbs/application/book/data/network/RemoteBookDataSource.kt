package rs.digitaz.project.mbs.application.book.data.network

import rs.digitaz.project.mbs.application.book.domain.Book
import rs.digitaz.project.mbs.application.book.domain.DictionaryLookup
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result

interface RemoteBookDataSource {
    suspend fun searchBooks(
        query: String,
        resultLimit: Int? = null
    ): Result<List<Book>, DataError.Remote>

    suspend fun getBookDetails(bookId: Long?): Result<Book, DataError.Remote>

    suspend fun getAllMyBooks(): Result<List<Book>, DataError.Remote>

    suspend fun getFavoriteBooks(): Result<List<Book>, DataError.Remote>

    suspend fun addFavoriteBook(book: Book): Result<Book, DataError.Remote>

    suspend fun removeFavoriteBook(bookId: Long): Result<Unit, DataError.Remote>

    suspend fun searchDictionary(query: String): Result<DictionaryLookup, DataError.Remote>
}

