package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil.ImageLoader
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MediaType
import com.example.data.MemoryItem
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalGrey
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlatePanel
import kotlin.math.absoluteValue

@Composable
fun BottomMemoryCarousel(
    memories: List<MemoryItem>,
    pagerState: PagerState,
    imageLoader: ImageLoader,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (memories.isEmpty()) return

    val dockShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CarbonSurface.copy(alpha = 0.92f),
                            PitchBlack.copy(alpha = 0.96f),
                        ),
                    ),
                )
                .border(1.dp, GunmetalGrey, dockShape),
            contentAlignment = Alignment.Center,
        ) {
            val cardWidth = 48.dp
            val cardHeight = 48.dp
            val sidePadding = ((maxWidth - cardWidth) / 2f).coerceAtLeast(12.dp)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(cardWidth),
                contentPadding = PaddingValues(horizontal = sidePadding),
                pageSpacing = 8.dp,
                beyondViewportPageCount = 3,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("bottom_memory_carousel"),
            ) { page ->
                val item = memories[page]
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = pageOffset.absoluteValue
                val closeness = (1f - absOffset.coerceIn(0f, 1.5f) / 1.5f)
                val isCentered = absOffset < 0.35f

                CompactCarouselThumbnail(
                    item = item,
                    imageLoader = imageLoader,
                    isCentered = isCentered,
                    onClick = { onSelectIndex(page) },
                    modifier = Modifier
                        .width(cardWidth)
                        .height(cardHeight)
                        .graphicsLayer {
                            val scale = lerp(0.76f, 1.08f, closeness)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(0.45f, 1f, closeness)
                            translationY = (1f - closeness) * 5.dp.toPx()
                            rotationY = pageOffset.coerceIn(-1.5f, 1.5f) * -12f
                            cameraDistance = 12f * density
                        }
                        .testTag("carousel_item_${item.id}"),
                )
            }

            // Sleek center focal reticle hairline at bottom edge of the dock
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .width(28.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                ElectricCyan,
                                PureWhite,
                                ElectricCyan,
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun CompactCarouselThumbnail(
    item: MemoryItem,
    imageLoader: ImageLoader,
    isCentered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (isCentered) ElectricCyan else GunmetalGrey,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "compactCarouselBorder",
    )
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(SlatePanel)
            .border(
                width = if (isCentered) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = item.resolvedModel(),
            imageLoader = imageLoader,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        if (!isCentered) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PitchBlack.copy(alpha = 0.28f)),
            )
        }

        if (isCentered) {
            FuturisticCornerReticle(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp),
                color = ElectricCyan.copy(alpha = 0.9f),
                bracketLength = 5.dp,
                strokeWidth = 1.2.dp,
            )
        }

        if (item.mediaType == MediaType.VIDEO) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(PitchBlack.copy(alpha = 0.78f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_pause),
                    tint = ElectricCyan,
                    modifier = Modifier.size(11.dp),
                )
            }
        }

        if (item.isFavorite) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = stringResource(R.string.cd_favorite),
                tint = ElectricCyan,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(9.dp),
            )
        }
    }
}
