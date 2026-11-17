package com.example.data

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class MediaType {
    PHOTO,
    VIDEO,
}

enum class MemorySource {
    BUNDLED,
    DEVICE,
}

enum class MemoryFilter(val label: String) {
    ALL("ALL"),
    PHOTOS("PHOTOS"),
    VIDEOS("VIDEOS"),
    FAVORITES("FAVORED"),
}

@Entity(tableName = "memories")
data class MemoryItem(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val mediaType: MediaType,
    val uriString: String? = null,
    val drawableResName: String? = null,
    val capturedAtMillis: Long,
    val durationMillis: Long = 0L,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val isFavorite: Boolean = false,
    val source: MemorySource = MemorySource.BUNDLED,
    val sortOrder: Long = System.currentTimeMillis(),
) {
    @DrawableRes
    fun resolvedDrawableRes(): Int? = when (drawableResName) {
        "img_memory_orbital_dawn" -> R.drawable.img_memory_orbital_dawn
        "img_memory_cyber_coast" -> R.drawable.img_memory_cyber_coast
        "img_memory_arctic_lab" -> R.drawable.img_memory_arctic_lab
        "img_memory_monolith_atrium" -> R.drawable.img_memory_monolith_atrium
        else -> null
    }

    fun resolvedModel(): Any? = resolvedDrawableRes() ?: uriString?.let { Uri.parse(it) }

    fun resolutionLabel(): String =
        if (widthPx > 0 && heightPx > 0) "${widthPx}×${heightPx}" else "HD"

    fun formattedDuration(): String {
        if (durationMillis <= 0L) return "00:00"
        val totalSeconds = (durationMillis / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%02d:%02d".format(minutes, seconds)
    }
}
