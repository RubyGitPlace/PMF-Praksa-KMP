package rs.digitaz.project.mbs.application.book.data.repository

import rs.digitaz.project.mbs.application.book.data.network.RemoteBookDataSource
import rs.digitaz.project.mbs.application.book.domain.BookRepository
import rs.digitaz.project.mbs.application.book.domain.DictionaryLookup
import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import rs.digitaz.project.mbs.application.core.domain.map

class DefaultBookRepository(
    private val remoteBookDataSource: RemoteBookDataSource
): BookRepository {
    override suspend fun searchBooks(query: String): Result<List<rs.digitaz.project.mbs.application.book.domain.Book>, DataError.Remote> {
        return remoteBookDataSource.searchBooks(query)
    }

    override suspend fun getBookDescription(bookId: Long?): Result<String?, DataError> {
        return remoteBookDataSource
            .getBookDetails(bookId)
            .map { it.summary }
    }

    override suspend fun getAllMyBooks(): Result<List<rs.digitaz.project.mbs.application.book.domain.Book>, DataError.Remote> {
        return remoteBookDataSource.getAllMyBooks()
    }

    override suspend fun getFavoriteBooks(): Result<List<rs.digitaz.project.mbs.application.book.domain.Book>, DataError.Remote> {

        return remoteBookDataSource.getAllMyBooks()
    }

    override suspend fun addFavoriteBook(book: rs.digitaz.project.mbs.application.book.domain.Book): Result<rs.digitaz.project.mbs.application.book.domain.Book, DataError.Remote> {
        return remoteBookDataSource.addFavoriteBook(book)
    }

    override suspend fun removeFavoriteBook(bookId: Long): Result<Unit, DataError.Remote> {
        return remoteBookDataSource.removeFavoriteBook(bookId)
    }

    override suspend fun searchDictionary(query: String): Result<DictionaryLookup, DataError.Remote> {
        val result = remoteBookDataSource.searchDictionary(query)
        return result
    }
}

