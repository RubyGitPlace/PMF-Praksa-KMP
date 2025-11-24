package rs.digitaz.project.mbs.application.passages.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Passage(
    @SerialName("passageId") val passageId: Long? = null,
    @SerialName("page") val page: Int? = null,
    @SerialName("passageContent") val passageContent: String,
    @SerialName("userComment") val userComment: String? = null,
    @SerialName("idea") val idea: String,
    @SerialName("bookChapter") val bookChapter: String? = null,
    @SerialName("tags") val tags: List<String>? = null,
    @SerialName("bookName") val bookName: String? = null
)