package rs.digitaz.project.mbs.application.user.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class UpdateUser(
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("country") val country: String,
    @SerialName("age") val age: Int,
    @SerialName("userDefinedTags") val userDefinedTags: List<String>
)

