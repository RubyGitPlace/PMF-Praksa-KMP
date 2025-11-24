package rs.digitaz.project.mbs.application.core.data

import coil3.ImageLoader
import coil3.compose.LocalPlatformContext
import io.ktor.client.HttpClient
import androidx.compose.runtime.Composable


@Composable
actual fun createImageLoader(httpClient: HttpClient): ImageLoader {
    val platformContext = LocalPlatformContext.current
    return ImageLoader.Builder(platformContext)
        .build()
}
