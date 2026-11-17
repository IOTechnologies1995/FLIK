package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import com.example.R
import com.example.data.MediaType
import com.example.data.MemoryFilter
import com.example.data.MemoryItem
import com.example.ui.FlikUiState
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalGrey
import com.example.ui.theme.MistGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverGrey
import com.example.ui.theme.SlatePanel

@Composable
fun PortraitGalleryScreen(
    uiState: FlikUiState,
    heroPagerState: PagerState,
    bottomPagerState: PagerState,
    imageLoader: ImageLoader,
    onSelectFilter: (MemoryFilter) -> Unit,
    onSelectCarouselIndex: (Int) -> Unit,
    onToggleGrid: () -> Unit,
    onImportMedia: () -> Unit,
    onImportVideosOnly: () -> Unit,
    onToggleSlideshow: () -> Unit,
    onToggleFavorite: (MemoryItem) -> Unit,
    onShare: (MemoryItem) -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val memories = uiState.filteredMemories
    val activeMemory = memories.getOrNull(heroPagerState.currentPage.coerceIn(0, (memories.size - 1).coerceAtLeast(0)))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianBlack,
                        CarbonSurface,
                        PitchBlack,
                    ),
                ),
            ),
    ) {
        // Subtle futuristic ambient radial cyan glow behind stage
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.minDimension * 0.72f,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.minDimension * 0.72f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Futuristic HUD Bar
            TopFlikHeader(
                totalCount = uiState.allMemories.size,
                isSlideshowRunning = uiState.isSlideshowRunning,
                canSlideshow = memories.size > 1,
                onToggleSlideshow = onToggleSlideshow,
                onToggleGrid = onToggleGrid,
                onImportMedia = onImportMedia,
                modifier = Modifier.widthIn(max = 760.dp),
            )

            // Filter Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
            ) {
                items(MemoryFilter.entries) { filter ->
                    val isSelected = filter == uiState.activeFilter
                    val shape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .clip(shape)
                            .background(if (isSelected) ElectricCyan.copy(alpha = 0.14f) else SlatePanel.copy(alpha = 0.75f))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ElectricCyan else GunmetalGrey,
                                shape = shape,
                            )
                            .clickable { onSelectFilter(filter) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("filter_${filter.name.lowercase()}"),
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) ElectricCyan else SilverGrey,
                        )
                    }
                }
            }

            // Main Hero Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (memories.isEmpty()) {
                    EmptyFilterState(
                        activeFilter = uiState.activeFilter,
                        onImportVideos = onImportVideosOnly,
                        onShowAll = { onSelectFilter(MemoryFilter.ALL) },
                    )
                } else {
                    val stageShape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(stageShape)
                            .background(PitchBlack)
                            .border(1.dp, GunmetalGrey.copy(alpha = 0.9f), stageShape),
                    ) {
                        FuturisticStagePager(
                            memories = memories,
                            pagerState = heroPagerState,
                            imageLoader = imageLoader,
                            isFullscreen = false,
                            showVideoControls = true,
                            onStageTap = { },
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Corner HUD reticle frame
                        FuturisticCornerReticle(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            color = ElectricCyan.copy(alpha = 0.5f),
                            bracketLength = 16.dp,
                            strokeWidth = 1.5.dp,
                        )

                        // Top-left live telemetry badge on stage
                        activeMemory?.let { item ->
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(18.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TelemetryChip(
                                    text = "%02d/%02d".format(heroPagerState.currentPage + 1, memories.size),
                                    highlighted = true,
                                )
                                TelemetryChip(
                                    text = if (item.mediaType == MediaType.VIDEO) "VID · ${item.formattedDuration()}" else "IMG · ${item.resolutionLabel()}",
                                    highlighted = item.mediaType == MediaType.VIDEO,
                                )
                                if (uiState.isSlideshowRunning) {
                                    TelemetryChip(text = "AUTO", highlighted = true)
                                }
                            }
                        }

                        // Floating bottom-of-stage action & metadata dock (for photos; video puts transport there, so float metadata cleanly above or keep concise top-right actions)
                        activeMemory?.let { item ->
                            if (item.mediaType == MediaType.PHOTO) {
                                StageMetadataDock(
                                    item = item,
                                    onToggleFavorite = { onToggleFavorite(item) },
                                    onShare = { onShare(item) },
                                    onOpenInfo = onOpenInfo,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth(),
                                )
                            } else {
                                // Compact top-right quick actions when video controls occupy bottom of stage
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(PitchBlack.copy(alpha = 0.68f))
                                        .border(1.dp, GunmetalGrey, RoundedCornerShape(20.dp)),
                                ) {
                                    IconButton(
                                        onClick = { onToggleFavorite(item) },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = stringResource(R.string.cd_favorite),
                                            tint = if (item.isFavorite) ElectricCyan else MistGrey,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onShare(item) },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = stringResource(R.string.cd_share),
                                            tint = MistGrey,
                                        )
                                    }
                                    IconButton(
                                        onClick = onOpenInfo,
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = stringResource(R.string.cd_info),
                                            tint = MistGrey,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Signature Bottom Memory Carousel
            BottomMemoryCarousel(
                memories = memories,
                pagerState = bottomPagerState,
                imageLoader = imageLoader,
                onSelectIndex = onSelectCarouselIndex,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TopFlikHeader(
    totalCount: Int,
    isSlideshowRunning: Boolean,
    canSlideshow: Boolean,
    onToggleSlideshow: () -> Unit,
    onToggleGrid: () -> Unit,
    onImportMedia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FlikPrismMark(modifier = Modifier.size(28.dp))
            Column {
                Text(
                    text = "FLIK",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                )
                Text(
                    text = "OPTICAL VAULT · $totalCount ITEMS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (canSlideshow) {
                IconButton(
                    onClick = onToggleSlideshow,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(if (isSlideshowRunning) ElectricCyan.copy(alpha = 0.16f) else SlatePanel)
                        .border(
                            1.dp,
                            if (isSlideshowRunning) ElectricCyan else GunmetalGrey,
                            CircleShape,
                        )
                        .testTag("slideshow_button"),
                ) {
                    Icon(
                        imageVector = if (isSlideshowRunning) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = if (isSlideshowRunning) ElectricCyan else MistGrey,
                    )
                }
            }

            IconButton(
                onClick = onToggleGrid,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(SlatePanel)
                    .border(1.dp, GunmetalGrey, CircleShape)
                    .testTag("grid_toggle_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.GridView,
                    contentDescription = stringResource(R.string.cd_toggle_grid),
                    tint = PureWhite,
                )
            }

            IconButton(
                onClick = onImportMedia,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(ElectricCyan)
                    .testTag("import_media_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_add_media),
                    tint = PitchBlack,
                )
            }
        }
    }
}

@Composable
private fun StageMetadataDock(
    item: MemoryItem,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        PitchBlack.copy(alpha = 0.86f),
                    ),
                ),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AnimatedContent(
            targetState = item,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMedium)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMedium))
            },
            label = "stageMetadata",
            modifier = Modifier.weight(1f),
        ) { target ->
            Column {
                Text(
                    text = target.tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    maxLines = 1,
                )
                Text(
                    text = target.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = target.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("stage_favorite_button"),
            ) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (item.isFavorite) ElectricCyan else MistGrey,
                )
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("stage_share_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = stringResource(R.string.cd_share),
                    tint = MistGrey,
                )
            }
            IconButton(
                onClick = onOpenInfo,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("stage_info_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = stringResource(R.string.cd_info),
                    tint = MistGrey,
                )
            }
        }
    }
}

@Composable
private fun EmptyFilterState(
    activeFilter: MemoryFilter,
    onImportVideos: () -> Unit,
    onShowAll: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SlatePanel)
            .border(1.dp, GunmetalGrey, RoundedCornerShape(20.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = when (activeFilter) {
                MemoryFilter.VIDEOS -> "NO MOTION CLIPS IMPORTED"
                MemoryFilter.FAVORITES -> "NO FAVORED MEMORIES YET"
                else -> "NO MEMORIES AVAILABLE"
            },
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Text(
            text = when (activeFilter) {
                MemoryFilter.VIDEOS -> "Import videos from your device to play them in the FLIK holographic deck."
                MemoryFilter.FAVORITES -> "Tap the star icon on any memory to pin it to your favored stream."
                else -> "Tap the + button to import photos and videos."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = SilverGrey,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (activeFilter == MemoryFilter.VIDEOS) {
                Button(
                    onClick = onImportVideos,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = PitchBlack,
                    ),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text("IMPORT VIDEOS", style = MaterialTheme.typography.labelMedium)
                }
            }
            OutlinedButton(
                onClick = onShowAll,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text("VIEW ALL", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun FlikPrismMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.92f, h * 0.5f)
            lineTo(w * 0.5f, h * 0.92f)
            lineTo(w * 0.08f, h * 0.5f)
            close()
        }
        drawPath(
            path = path,
            color = ElectricCyan,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
        drawCircle(
            color = PureWhite,
            radius = w * 0.14f,
            center = Offset(w * 0.5f, h * 0.5f),
        )
    }
}
