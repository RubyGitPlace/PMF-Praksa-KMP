package rs.digitaz.project.mbs.application.book.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Book(
    @SerialName("bookId") val bookId: Long? = null,
    @SerialName("isbn") val isbn: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("authors") val authors: List<String>? = null,
    @SerialName("summary") val summary: String? = null,
    @SerialName("thumbnailSmall") val thumbnailSmall: String? = null,
    @SerialName("thumbnail") val thumbnail: String? = null,
    @SerialName("passages") val passages: List<String>? = null,
    @SerialName("descriptions") val descriptions: List<String>? = null
) {

    val id: Long?
        get() = bookId

    val description: String?
        get() = summary
}

fun Book.matchesFavorite(favorite: Book): Boolean {
    return (bookId != null && favorite.bookId != null && favorite.bookId == bookId) ||
           (!isbn.isNullOrBlank() && !favorite.isbn.isNullOrBlank() && favorite.isbn == isbn)
}

