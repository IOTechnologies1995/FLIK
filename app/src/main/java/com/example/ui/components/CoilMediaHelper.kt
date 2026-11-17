package com.example.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.decode.VideoFrameDecoder

@Composable
fun rememberFlikImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context.applicationContext) {
        buildFlikImageLoader(context.applicationContext)
    }
}

fun buildFlikImageLoader(context: Context): ImageLoader {
    return ImageLoader.Builder(context)
        .components {
            add(VideoFrameDecoder.Factory())
        }
        .crossfade(true)
        .build()
}
