package rs.digitaz.project.mbs.application.core.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import rs.digitaz.project.mbs.application.core.config.AppConfig

object HttpClientFactory {

    fun create(engine: HttpClientEngine): HttpClient {
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(
                    json = Json {
                        ignoreUnknownKeys = true
                    }
                )
            }
            install(HttpTimeout) {
                socketTimeoutMillis = 20_000L
                requestTimeoutMillis = 20_000L
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                    }
                }
                level = LogLevel.ALL
            }
            install(Auth) {
                basic {

                    credentials {
                        val creds = AppConfig.getCurrentCredentials()
                        if (creds != null) {
                            BasicAuthCredentials(creds.first, creds.second)
                        } else {
                            null
                        }
                    }


                    sendWithoutRequest { request ->
                        val url = request.url.toString()


                        url.contains("/api/v1/user/register")
                    }
                    realm = "My Book Recaps API"
                }
            }
            defaultRequest {
                contentType(ContentType.Application.Json)
            }
        }
    }
}
