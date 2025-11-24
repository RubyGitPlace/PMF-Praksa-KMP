package rs.digitaz.project.mbs.application.user.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Transient

@Serializable
data class User(
    @SerialName("userId") val userId: Long? = null,
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("country") val country: String,
    @SerialName("age") val age: Int,
    @SerialName("userDefinedTags") val userDefinedTags: List<String> = emptyList(),
    @Transient val password: String = ""
)

