package rs.digitaz.project.mbs.application.book.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DictionaryDefinitionItem(
    @SerialName("definition") val definition: String,
    @SerialName("useCaseExample") val useCaseExample: String? = null
)

@Serializable
data class DictionaryLookup(
    @SerialName("word") val word: String,
    @SerialName("definitions") val definitions: List<DictionaryDefinitionItem>
)
