package rs.digitaz.project.mbs.application.passages.data.repository

import rs.digitaz.project.mbs.application.core.domain.DataError
import rs.digitaz.project.mbs.application.core.domain.Result
import rs.digitaz.project.mbs.application.passages.data.network.PassageDataSource
import rs.digitaz.project.mbs.application.passages.domain.Passage
import rs.digitaz.project.mbs.application.passages.domain.PassageRepository

class DefaultPassageRepository(
    private val passageDataSource: PassageDataSource
) : PassageRepository {

    override suspend fun getPassagesFromBook(bookId: Long): Result<List<Passage>, DataError.Remote> {
        try {
            val result = passageDataSource.getPassagesFromBook(bookId)
            return result
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun createPassage(bookId: Long, passage: Passage): Result<Passage, DataError.Remote> {
        return passageDataSource.createPassage(bookId, passage)
    }

    override suspend fun deletePassage(passageId: Long): Result<Unit, DataError.Remote> {
        return passageDataSource.deletePassage(passageId)
    }
}

