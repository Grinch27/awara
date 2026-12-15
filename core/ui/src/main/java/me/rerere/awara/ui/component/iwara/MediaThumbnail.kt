// Requirements: one cover policy across feeds/search/history/downloads.
// Verify: blocked means no ImageRequest/AsyncImage; blur remains a separate post-load option.
// Adaptive covers use decoded thumbnail dimensions, not original gallery image metadata.
// Verify on device: extreme aspect ratios, placeholder reflow and request stability.
package me.rerere.awara.ui.component.iwara

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import me.rerere.compose_setting.preference.rememberBooleanPreference

private const val PLACEHOLDER_ASPECT_RATIO = 4f / 3f

private fun loadedAspectRatio(width: Int, height: Int): Float? =
    if (width > 0 && height > 0) width.toFloat() / height else null

@Composable
fun MediaThumbnail(
    id: String,
    url: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    preserveAspectRatio: Boolean = false,
) {
    val blocked by rememberBlockMediaThumbnailsPreference()
    val blurred by rememberBooleanPreference("setting.work_mode", false)
    val context = LocalContext.current
    val scope = LocalMediaCacheScope.current
    val request = remember(id, url, scope, blocked) {
        if (blocked || url.isNullOrBlank()) null else {
            val key = scope + ":" + id + ":" + url
            ImageRequest.Builder(context).data(url).memoryCacheKey(key).diskCacheKey(key).build()
        }
    }
    // Ratio belongs to this cover identity, not to a reused lazy-grid slot or another account.
    val ratio = if (preserveAspectRatio) {
        remember(id, url, scope, blocked) { mutableFloatStateOf(PLACEHOLDER_ASPECT_RATIO) }
    } else null
    val frame = if (ratio != null) modifier.aspectRatio(ratio.floatValue) else modifier
    Box(frame.background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (request != null) {
            // Dispose the previous image node on identity changes; never key it by measured ratio.
            key(id, url, scope, blocked, preserveAspectRatio) {
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    contentScale = if (preserveAspectRatio) ContentScale.Fit else contentScale,
                    onSuccess = if (ratio != null) { state ->
                        val image = state.result.image
                        ratio.floatValue = loadedAspectRatio(image.width, image.height) ?: PLACEHOLDER_ASPECT_RATIO
                    } else null,
                    onError = if (ratio != null) { _ ->
                        ratio.floatValue = PLACEHOLDER_ASPECT_RATIO
                    } else null,
                    modifier = Modifier.fillMaxSize().then(if (blurred) Modifier.blur(8.dp) else Modifier),
                )
            }
        }
    }
}
