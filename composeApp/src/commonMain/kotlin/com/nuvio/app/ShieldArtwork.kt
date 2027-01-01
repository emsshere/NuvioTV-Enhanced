package com.nuvio.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Scale
import coil3.size.Size
import com.nuvio.app.core.ui.LocalScreenActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Keep display and prefetch requests identical. FIT caps the decoded size even
// when the only artwork available for a wide banner is a portrait poster.
private fun bannerRequest(context: PlatformContext, url: String): ImageRequest =
    ImageRequest.Builder(context)
        .data(url)
        .size(Size(960, 540))
        .scale(Scale.FIT)
        .build()

@Composable
internal fun ShieldNeighborArtwork(id: String, urls: () -> List<String?>) {
    if (!LocalScreenActive.current) return
    val context = LocalPlatformContext.current
    val latest by androidx.compose.runtime.rememberUpdatedState(urls)
    LaunchedEffect(context, id) {
        delay(285)
        val loader = SingletonImageLoader.get(context)
        // execute stays attached to this tile. Losing focus cancels speculative work.
        latest().filterNotNull().filter { it.isNotBlank() }.distinct().take(2).forEach { url ->
            launch { loader.execute(bannerRequest(context, url)) }
        }
    }
}

@Composable
internal fun ShieldBackdrop(url: String?, scale: ContentScale = ContentScale.Crop) {
    if (url.isNullOrBlank() || !LocalScreenActive.current) return
    val context = LocalPlatformContext.current
    val request = remember(context, url) { bannerRequest(context, url) }
    AsyncImage(
        model = request,
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = scale,
    )
}

@Composable
internal fun ShieldTitle(title: String, logo: String?, ink:Color=Color.White, factor:Float=1f) {
    key(logo, title) {
        var ready by remember { mutableStateOf(false) }
        Box {
            if (!ready) Text(
                title, color = ink, fontSize = (29*factor).sp, lineHeight = (32*factor).sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (!logo.isNullOrBlank()) AsyncImage(
                model = logo,
                contentDescription = title,
                modifier = Modifier.width((190*factor).dp).height((58*factor).dp).alpha(if (ready) 1f else 0f),
                contentScale = ContentScale.Fit,
                onSuccess = { ready = true },
                onError = { ready = false },
            )
        }
    }
}
