package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class MemoryRepository(
    private val context: Context,
    private val memoryDao: MemoryDao,
) {
    val allMemories: Flow<List<MemoryItem>> = memoryDao.observeAllMemories()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (memoryDao.getCount() == 0) {
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            val initialMemories = listOf(
                MemoryItem(
                    id = "seed_orbital_dawn",
                    title = "Orbital Dawn",
                    subtitle = "Low-Earth Horizon Deck · Sector 01",
                    tag = "ARCHIVE // ORBITAL",
                    mediaType = MediaType.PHOTO,
                    drawableResName = "img_memory_orbital_dawn",
                    capturedAtMillis = now - (1 * dayMs),
                    widthPx = 1920,
                    heightPx = 1080,
                    isFavorite = true,
                    source = MemorySource.BUNDLED,
                    sortOrder = now + 4000L,
                ),
                MemoryItem(
                    id = "seed_cyber_coast",
                    title = "Neo-Tokyo Coastline",
                    subtitle = "Twilight Seawall · Pacific Grid",
                    tag = "ARCHIVE // COASTAL",
                    mediaType = MediaType.PHOTO,
                    drawableResName = "img_memory_cyber_coast",
                    capturedAtMillis = now - (3 * dayMs),
                    widthPx = 1920,
                    heightPx = 1080,
                    isFavorite = false,
                    source = MemorySource.BUNDLED,
                    sortOrder = now + 3000L,
                ),
                MemoryItem(
                    id = "seed_arctic_lab",
                    title = "Aurora Relay Dome",
                    subtitle = "Basalt Icefield · Latitude 78°N",
                    tag = "ARCHIVE // POLAR",
                    mediaType = MediaType.PHOTO,
                    drawableResName = "img_memory_arctic_lab",
                    capturedAtMillis = now - (6 * dayMs),
                    widthPx = 1600,
                    heightPx = 1200,
                    isFavorite = true,
                    source = MemorySource.BUNDLED,
                    sortOrder = now + 2000L,
                ),
                MemoryItem(
                    id = "seed_monolith_atrium",
                    title = "Monolith Atrium",
                    subtitle = "Zenith Skylight · Concrete Vault",
                    tag = "ARCHIVE // STUDIO",
                    mediaType = MediaType.PHOTO,
                    drawableResName = "img_memory_monolith_atrium",
                    capturedAtMillis = now - (10 * dayMs),
                    widthPx = 1200,
                    heightPx = 1600,
                    isFavorite = false,
                    source = MemorySource.BUNDLED,
                    sortOrder = now + 1000L,
                ),
            )
            memoryDao.insertAll(initialMemories)
        }
    }

    suspend fun importMediaUris(uris: List<Uri>): String? = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext null
        val resolver = context.contentResolver
        val baseTime = System.currentTimeMillis()
        val imported = mutableListOf<MemoryItem>()

        uris.forEachIndexed { index, uri ->
            runCatching {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }

            val mimeType = resolver.getType(uri).orEmpty()
            val isVideo = mimeType.startsWith("video/")
            val mediaType = if (isVideo) MediaType.VIDEO else MediaType.PHOTO

            val rawName = queryDisplayName(uri) ?: if (isVideo) "Motion Clip" else "Captured Frame"
            val cleanTitle = rawName.substringBeforeLast('.').ifBlank { rawName }

            var width = 0
            var height = 0
            var duration = 0L

            if (isVideo) {
                val retriever = MediaMetadataRetriever()
                runCatching {
                    retriever.setDataSource(context, uri)
                    duration = retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_DURATION,
                    )?.toLongOrNull() ?: 0L
                    width = retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH,
                    )?.toIntOrNull() ?: 0
                    height = retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT,
                    )?.toIntOrNull() ?: 0
                }
                runCatching { retriever.release() }
            } else {
                runCatching {
                    resolver.openInputStream(uri)?.use { stream ->
                        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeStream(stream, null, opts)
                        width = opts.outWidth.coerceAtLeast(0)
                        height = opts.outHeight.coerceAtLeast(0)
                    }
                }
            }

            imported += MemoryItem(
                id = "device_${UUID.randomUUID()}",
                title = cleanTitle,
                subtitle = if (isVideo) "Device Motion Capture" else "Device Visual Capture",
                tag = if (isVideo) "VAULT // VIDEO" else "VAULT // PHOTO",
                mediaType = mediaType,
                uriString = uri.toString(),
                capturedAtMillis = baseTime + index,
                durationMillis = duration,
                widthPx = width,
                heightPx = height,
                isFavorite = false,
                source = MemorySource.DEVICE,
                sortOrder = baseTime + (uris.size - index) * 10L,
            )
        }

        if (imported.isNotEmpty()) {
            memoryDao.insertAll(imported)
        }
        imported.firstOrNull()?.id
    }

    suspend fun toggleFavorite(item: MemoryItem) = withContext(Dispatchers.IO) {
        memoryDao.updateFavorite(item.id, !item.isFavorite)
    }

    suspend fun renameMemory(id: String, newTitle: String) = withContext(Dispatchers.IO) {
        val trimmed = newTitle.trim()
        if (trimmed.isNotEmpty()) {
            memoryDao.updateTitle(id, trimmed)
        }
    }

    suspend fun deleteMemory(item: MemoryItem) = withContext(Dispatchers.IO) {
        memoryDao.deleteById(item.id)
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (col >= 0 && cursor.moveToFirst()) cursor.getString(col) else null
            }
        }.getOrNull()
    }
}
