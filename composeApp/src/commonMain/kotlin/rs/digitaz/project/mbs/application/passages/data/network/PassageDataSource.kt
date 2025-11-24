package rs.digitaz.project.mbs.application.passages.data.network

import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import rs.digitaz.project.mbs.application.passages.domain.Passage

interface PassageDataSource {
    suspend fun getPassagesFromBook(bookId: Long): Result<List<Passage>, DataError.Remote>
    suspend fun createPassage(bookId: Long, passage: Passage): Result<Passage, DataError.Remote>
    suspend fun deletePassage(passageId: Long): Result<Unit, DataError.Remote>
}

