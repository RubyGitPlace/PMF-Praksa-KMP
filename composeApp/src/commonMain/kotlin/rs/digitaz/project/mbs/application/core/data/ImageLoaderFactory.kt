package rs.digitaz.project.mbs.application.core.data

import coil3.ImageLoader
import io.ktor.client.HttpClient
import androidx.compose.runtime.Composable

@Composable
expect fun createImageLoader(httpClient: HttpClient): ImageLoader
