package com.example

import android.content.Context
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.MediaType
import com.example.data.MemoryFilter
import com.example.data.MemoryItem
import com.example.data.MemorySource
import com.example.ui.FlikUiState
import com.example.ui.components.ImportMediaSheet
import com.example.ui.components.LandscapeFullscreenViewer
import com.example.ui.components.PortraitGalleryScreen
import com.example.ui.components.rememberFlikImageLoader
import com.example.ui.theme.FlikTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleMemories = listOf(
        MemoryItem(
            id = "seed_orbital_dawn",
            title = "Orbital Dawn",
            subtitle = "Low-Earth Horizon Deck · Sector 01",
            tag = "ARCHIVE // ORBITAL",
            mediaType = MediaType.PHOTO,
            drawableResName = "img_memory_orbital_dawn",
            capturedAtMillis = 1_700_000_000_000L,
            widthPx = 1920,
            heightPx = 1080,
            isFavorite = true,
            source = MemorySource.BUNDLED,
        ),
        MemoryItem(
            id = "seed_cyber_coast",
            title = "Neo-Tokyo Coastline",
            subtitle = "Twilight Seawall · Pacific Grid",
            tag = "ARCHIVE // COASTAL",
            mediaType = MediaType.PHOTO,
            drawableResName = "img_memory_cyber_coast",
            capturedAtMillis = 1_699_900_000_000L,
            widthPx = 1920,
            heightPx = 1080,
            isFavorite = false,
            source = MemorySource.BUNDLED,
        ),
    )

    @Test
    fun `app name is FLIK`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("FLIK", appName)
    }

    @Test
    fun `portrait gallery renders FLIK header hero stage and bottom carousel`() {
        var gridClicked = false
        composeTestRule.setContent {
            val heroPager = rememberPagerState(pageCount = { sampleMemories.size })
            val bottomPager = rememberPagerState(pageCount = { sampleMemories.size })
            val imageLoader = rememberFlikImageLoader()
            FlikTheme {
                PortraitGalleryScreen(
                    uiState = FlikUiState(
                        allMemories = sampleMemories,
                        filteredMemories = sampleMemories,
                        activeFilter = MemoryFilter.ALL,
                        selectedMemoryId = sampleMemories.first().id,
                        isLoaded = true,
                    ),
                    heroPagerState = heroPager,
                    bottomPagerState = bottomPager,
                    imageLoader = imageLoader,
                    onSelectFilter = {},
                    onSelectCarouselIndex = {},
                    onToggleGrid = { gridClicked = true },
                    onImportMedia = {},
                    onImportVideosOnly = {},
                    onToggleSlideshow = {},
                    onToggleFavorite = {},
                    onShare = {},
                    onOpenInfo = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("FLIK").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hero_stage_pager").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_memory_carousel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("grid_toggle_button").performClick()
        assertTrue(gridClicked)
    }

    @Test
    fun `landscape viewer renders fullscreen stage and HUD`() {
        composeTestRule.setContent {
            val pager = rememberPagerState(pageCount = { sampleMemories.size })
            val imageLoader = rememberFlikImageLoader()
            FlikTheme {
                LandscapeFullscreenViewer(
                    memories = sampleMemories,
                    pagerState = pager,
                    imageLoader = imageLoader,
                    hudVisible = true,
                    onToggleHud = {},
                    onToggleFavorite = {},
                    onShare = {},
                    onOpenInfo = {},
                    onStepPrevious = {},
                    onStepNext = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("landscape_fullscreen_viewer").assertIsDisplayed()
        composeTestRule.onNodeWithText("FLIK // FULLSCREEN").assertIsDisplayed()
    }

    @Test
    fun `import media sheet shows gallery files and folder options`() {
        var folderClicked = false
        composeTestRule.setContent {
            FlikTheme {
                ImportMediaSheet(
                    onDismiss = {},
                    onPickGallery = {},
                    onPickFiles = {},
                    onPickFolder = { folderClicked = true },
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("import_option_gallery").assertIsDisplayed()
        composeTestRule.onNodeWithTag("import_option_files").assertIsDisplayed()
        composeTestRule.onNodeWithTag("import_option_folder").assertIsDisplayed()
        composeTestRule.onNodeWithTag("import_option_folder").performClick()
        assertTrue(folderClicked)
    }
}
