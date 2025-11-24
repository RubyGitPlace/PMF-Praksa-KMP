package rs.digitaz.project.mbs.application.core.data

import coil3.ImageLoader
import coil3.compose.LocalPlatformContext
import coil3.network.ktor3.Ktor3NetworkFetcherFactory
import io.ktor.client.HttpClient
import androidx.compose.runtime.Composable

@Composable
actual fun createImageLoader(httpClient: HttpClient): ImageLoader {
    val platformContext = LocalPlatformContext.current
    return ImageLoader.Builder(platformContext)
        .components {
            add(Ktor3NetworkFetcherFactory(httpClient))
        }
        .build()
}
