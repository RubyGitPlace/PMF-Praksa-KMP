package rs.digitaz.project.mbs.application.book.domain

import rs.digitaz.project.mbs.application.book.domain.DictionaryLookup
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result

interface BookRepository {
    suspend fun searchBooks(query: String): Result<List<Book>, DataError.Remote>
    suspend fun getBookDescription(bookId: Long?): Result<String?, DataError>
    suspend fun getAllMyBooks(): Result<List<Book>, DataError.Remote>
    suspend fun getFavoriteBooks(): Result<List<Book>, DataError.Remote>
    suspend fun addFavoriteBook(book: Book): Result<Book, DataError.Remote>
    suspend fun removeFavoriteBook(bookId: Long): Result<Unit, DataError.Remote>
    suspend fun searchDictionary(query: String): Result<DictionaryLookup, DataError.Remote>
}

