package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.ArrayDeque
import java.util.UUID

data class ImportResult(
    val importedCount: Int,
    val skippedDuplicates: Int,
    val firstImportedId: String?,
    val folderName: String? = null,
)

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

    suspend fun importMediaUris(
        uris: List<Uri>,
        folderName: String? = null,
    ): ImportResult = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) {
            return@withContext ImportResult(0, 0, null, folderName)
        }
        val resolver = context.contentResolver
        val existingUris = memoryDao.getAllUriStrings().toHashSet()
        val baseTime = System.currentTimeMillis()
        val imported = mutableListOf<MemoryItem>()
        var skipped = 0

        uris.forEachIndexed { index, uri ->
            val uriStr = uri.toString()
            if (existingUris.contains(uriStr)) {
                skipped++
                return@forEachIndexed
            }

            runCatching {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }

            val rawName = queryDisplayName(uri)
            val mimeType = resolver.getType(uri).orEmpty()
            val mediaKind = classifyMedia(mimeType, rawName) ?: return@forEachIndexed
            val isVideo = mediaKind == MediaType.VIDEO

            val fallbackName = if (isVideo) "Motion Clip" else "Captured Frame"
            val displayName = rawName ?: fallbackName
            val cleanTitle = displayName.substringBeforeLast('.').ifBlank { displayName }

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

            val subtitle = when {
                !folderName.isNullOrBlank() -> "Folder · $folderName"
                isVideo -> "Device Motion Capture"
                else -> "Device Visual Capture"
            }
            val tag = when {
                !folderName.isNullOrBlank() -> "FOLDER // ${folderName.uppercase().take(18)}"
                isVideo -> "VAULT // VIDEO"
                else -> "VAULT // PHOTO"
            }

            existingUris.add(uriStr)
            imported += MemoryItem(
                id = "device_${UUID.randomUUID()}",
                title = cleanTitle,
                subtitle = subtitle,
                tag = tag,
                mediaType = mediaKind,
                uriString = uriStr,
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
        ImportResult(
            importedCount = imported.size,
            skippedDuplicates = skipped,
            firstImportedId = imported.firstOrNull()?.id,
            folderName = folderName,
        )
    }

    suspend fun importFolderTree(treeUri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        runCatching {
            resolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }

        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return@withContext ImportResult(0, 0, null, null)

        val rootDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId)
        val folderName = queryDisplayName(rootDocUri) ?: "Imported Folder"

        val collectedUris = mutableListOf<Uri>()
        val queue = ArrayDeque<Pair<String, Int>>()
        queue.add(rootDocId to 0)

        val maxFiles = 250
        val maxDepth = 5
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
        )

        while (queue.isNotEmpty() && collectedUris.size < maxFiles) {
            val (currentDocId, depth) = queue.removeFirst()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, currentDocId)

            runCatching {
                resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)

                    while (cursor.moveToNext() && collectedUris.size < maxFiles) {
                        val childId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                        val childName = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                        val childMime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""

                        if (childMime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            if (depth < maxDepth) {
                                queue.add(childId to (depth + 1))
                            }
                        } else if (classifyMedia(childMime, childName) != null) {
                            collectedUris.add(
                                DocumentsContract.buildDocumentUriUsingTree(treeUri, childId),
                            )
                        }
                    }
                }
            }
        }

        importMediaUris(collectedUris, folderName = folderName)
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

    private fun classifyMedia(mimeType: String, displayName: String?): MediaType? {
        if (mimeType.startsWith("image/")) return MediaType.PHOTO
        if (mimeType.startsWith("video/")) return MediaType.VIDEO

        val ext = displayName?.substringAfterLast('.', "")?.lowercase().orEmpty()
        return when (ext) {
            "jpg", "jpeg", "png", "webp", "heic", "heif", "bmp", "gif" -> MediaType.PHOTO
            "mp4", "mov", "mkv", "webm", "avi", "3gp", "m4v" -> MediaType.VIDEO
            else -> null
        }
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
