package com.example.ui

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MediaType
import com.example.data.MemoryItem
import com.example.ui.components.GalleryGridOverlay
import com.example.ui.components.ImportMediaSheet
import com.example.ui.components.LandscapeFullscreenViewer
import com.example.ui.components.MemoryInfoSheet
import com.example.ui.components.PortraitGalleryScreen
import com.example.ui.components.rememberFlikImageLoader
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun FlikApp(
    viewModel: FlikViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val imageLoader = rememberFlikImageLoader()
    val scope = rememberCoroutineScope()

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 25),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importMedia(uris)
            }
        },
    )

    val filesPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importMedia(uris)
            }
        },
    )

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { treeUri ->
            if (treeUri != null) {
                viewModel.importFolder(treeUri)
            }
        },
    )

    // Auto-dismiss status banner after a brief moment
    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(3200L)
            viewModel.clearStatusMessage()
        }
    }

    val memories = uiState.filteredMemories
    val pageCount = memories.size
    val initialPage = uiState.selectedIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))

    val heroPagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pageCount },
    )
    val bottomPagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pageCount },
    )

    // Mirror user swipes from hero stage -> bottom carousel in real time
    LaunchedEffect(heroPagerState, bottomPagerState, pageCount) {
        if (pageCount == 0) return@LaunchedEffect
        snapshotFlow {
            Triple(
                heroPagerState.isScrollInProgress,
                heroPagerState.currentPage,
                heroPagerState.currentPageOffsetFraction,
            )
        }.collect { (scrolling, page, offset) ->
            if (scrolling && !bottomPagerState.isScrollInProgress) {
                val safePage = page.coerceIn(0, pageCount - 1)
                bottomPagerState.scrollToPage(safePage, offset.coerceIn(-0.5f, 0.5f))
            }
        }
    }

    // Mirror user swipes from bottom carousel -> hero stage in real time
    LaunchedEffect(heroPagerState, bottomPagerState, pageCount) {
        if (pageCount == 0) return@LaunchedEffect
        snapshotFlow {
            Triple(
                bottomPagerState.isScrollInProgress,
                bottomPagerState.currentPage,
                bottomPagerState.currentPageOffsetFraction,
            )
        }.collect { (scrolling, page, offset) ->
            if (scrolling && !heroPagerState.isScrollInProgress) {
                val safePage = page.coerceIn(0, pageCount - 1)
                heroPagerState.scrollToPage(safePage, offset.coerceIn(-0.5f, 0.5f))
            }
        }
    }

    // Report settled page back to ViewModel
    LaunchedEffect(heroPagerState, pageCount) {
        if (pageCount == 0) return@LaunchedEffect
        snapshotFlow { heroPagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                viewModel.selectMemoryByIndex(settled)
            }
    }

    LaunchedEffect(bottomPagerState, pageCount) {
        if (pageCount == 0) return@LaunchedEffect
        snapshotFlow { bottomPagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                viewModel.selectMemoryByIndex(settled)
            }
    }

    // Keep pagers aligned when selection changes programmatically (filter, grid tap, import, slideshow)
    LaunchedEffect(uiState.selectedIndex, pageCount) {
        if (pageCount == 0) return@LaunchedEffect
        val target = uiState.selectedIndex.coerceIn(0, pageCount - 1)
        if (!heroPagerState.isScrollInProgress && heroPagerState.currentPage != target) {
            launch {
                heroPagerState.animateScrollToPage(
                    page = target,
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
        if (!bottomPagerState.isScrollInProgress && bottomPagerState.currentPage != target) {
            launch {
                bottomPagerState.animateScrollToPage(
                    page = target,
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    val openImportOptions = { viewModel.setImportSheetVisible(true) }

    val launchVideoPicker = {
        mediaPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
        )
    }

    val shareItem: (MemoryItem) -> Unit = { item ->
        scope.launch {
            shareMemory(context, item)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLandscape) {
            LandscapeFullscreenViewer(
                memories = memories,
                pagerState = heroPagerState,
                imageLoader = imageLoader,
                hudVisible = uiState.isFullscreenHudVisible,
                onToggleHud = { viewModel.toggleFullscreenHud() },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onShare = shareItem,
                onOpenInfo = { viewModel.setInfoSheetVisible(true) },
                onStepPrevious = {
                    val prev = (heroPagerState.currentPage - 1).coerceAtLeast(0)
                    viewModel.selectMemoryByIndex(prev)
                },
                onStepNext = {
                    val next = (heroPagerState.currentPage + 1).coerceAtMost((memories.size - 1).coerceAtLeast(0))
                    viewModel.selectMemoryByIndex(next)
                },
            )
        } else {
            PortraitGalleryScreen(
                uiState = uiState,
                heroPagerState = heroPagerState,
                bottomPagerState = bottomPagerState,
                imageLoader = imageLoader,
                onSelectFilter = { viewModel.setFilter(it) },
                onSelectCarouselIndex = { index ->
                    viewModel.stopSlideshow()
                    viewModel.selectMemoryByIndex(index)
                },
                onToggleGrid = { viewModel.toggleGridMode(true) },
                onImportMedia = openImportOptions,
                onImportVideosOnly = launchVideoPicker,
                onToggleSlideshow = { viewModel.toggleSlideshow() },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onShare = shareItem,
                onOpenInfo = { viewModel.setInfoSheetVisible(true) },
            )
        }

        AnimatedVisibility(
            visible = uiState.isGridOpen && !isLandscape,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 },
        ) {
            GalleryGridOverlay(
                memories = memories,
                selectedMemoryId = uiState.selectedMemoryId,
                activeFilter = uiState.activeFilter,
                imageLoader = imageLoader,
                onFilterChange = { viewModel.setFilter(it) },
                onSelectMemory = { viewModel.selectMemoryById(it) },
                onImportClick = openImportOptions,
                onClose = { viewModel.toggleGridMode(false) },
            )
        }

        // Futuristic importing or status feedback pill
        AnimatedVisibility(
            visible = uiState.isImporting || uiState.statusMessage != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 66.dp, start = 20.dp, end = 20.dp),
        ) {
            val shape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(CarbonSurface.copy(alpha = 0.94f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.8f), shape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (uiState.isImporting) {
                    CircularProgressIndicator(
                        color = ElectricCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "SCANNING & INDEXING MEDIA...",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                    )
                } else {
                    Text(
                        text = uiState.statusMessage.orEmpty().uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                    )
                }
            }
        }

        if (uiState.showImportSheet) {
            ImportMediaSheet(
                onDismiss = { viewModel.setImportSheetVisible(false) },
                onPickGallery = {
                    viewModel.setImportSheetVisible(false)
                    mediaPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                    )
                },
                onPickFiles = {
                    viewModel.setImportSheetVisible(false)
                    filesPickerLauncher.launch(arrayOf("image/*", "video/*"))
                },
                onPickFolder = {
                    viewModel.setImportSheetVisible(false)
                    folderPickerLauncher.launch(null)
                },
            )
        }

        if (uiState.showInfoSheet) {
            uiState.selectedMemory?.let { item ->
                MemoryInfoSheet(
                    item = item,
                    onDismiss = { viewModel.setInfoSheetVisible(false) },
                    onRename = { newTitle -> viewModel.renameMemory(item.id, newTitle) },
                    onToggleFavorite = { viewModel.toggleFavorite(item) },
                    onShare = { shareItem(item) },
                    onDelete = { viewModel.deleteMemory(item) },
                )
            }
        }
    }
}

private suspend fun shareMemory(context: Context, item: MemoryItem) {
    val shareUri: Uri? = withContext(Dispatchers.IO) {
        val drawableRes = item.resolvedDrawableRes()
        if (drawableRes != null) {
            runCatching {
                val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
                val outFile = File(sharedDir, "${item.id}.jpg")
                if (!outFile.exists()) {
                    val bitmap = BitmapFactory.decodeResource(context.resources, drawableRes)
                    FileOutputStream(outFile).use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
                    }
                }
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile,
                )
            }.getOrNull()
        } else {
            item.uriString?.let { Uri.parse(it) }
        }
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = if (item.mediaType == MediaType.VIDEO) "video/*" else "image/*"
        putExtra(Intent.EXTRA_SUBJECT, item.title)
        if (shareUri != null) {
            putExtra(Intent.EXTRA_STREAM, shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${item.title} — ${item.subtitle}")
        }
    }

    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share ${item.title}"))
    }
}
