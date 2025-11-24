package rs.digitaz.project.mbs.application.user.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class RegisterUser(
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
    @SerialName("country") val country: String,
    @SerialName("age") val age: Int
)

