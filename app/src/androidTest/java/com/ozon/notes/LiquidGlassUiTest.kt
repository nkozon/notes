package com.ozon.notes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.ozon.notes.drawing.ui.DrawingControlsTheme
import com.ozon.notes.drawing.ui.ToolbarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs
import kotlin.math.roundToInt

class LiquidGlassUiTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun buttonsSelectExactlyOneEffectAndSliderUpdatesFrosting() {
        var style by mutableStateOf(AdvancedUiStyle.SIMPLE_BLUR)
        var frosting by mutableFloatStateOf(DefaultLiquidGlassFrosting)
        compose.setContent {
            MaterialTheme {
                AdvancedUiEffectSettings(true, style, frosting, { style = it }, { frosting = it })
            }
        }
        compose.onNodeWithText("Simple blur").assertIsSelected()
        compose.onNodeWithText("Liquid glass").assertIsNotSelected().performClick()
        compose.onNodeWithText("Simple blur").assertIsNotSelected()
        compose.onNodeWithText("Liquid glass").assertIsSelected()
        compose.onNodeWithContentDescription("Glass frosting strength")
            .performSemanticsAction(SemanticsActions.SetProgress) { it(0.37f) }
        compose.runOnIdle { assertEquals(0.4f, frosting, 0.01f) }
        compose.onNodeWithContentDescription("Glass frosting strength")
            .assertRangeInfoEquals(ProgressBarRangeInfo(0.4f, 0f..0.7f, 6))
        compose.onNodeWithText("Glass frosting strength").assertExists()
        // Selecting the active button keeps it selected, just like the theme buttons.
        compose.onNodeWithText("Liquid glass").performClick()
        compose.onNodeWithText("Liquid glass").assertIsSelected()
        compose.onNodeWithText("Simple blur").performClick()
        compose.onNodeWithText("Simple blur").assertIsSelected()
        compose.onNodeWithText("Liquid glass").assertIsNotSelected()
    }

    @Test
    fun effectAndFrostingSurviveRepositoryRecreation() = runBlocking {
        RepositoryTestEnvironment().use { environment ->
            val repository = environment.repository
            assertEquals(AdvancedUiStyle.SIMPLE_BLUR, repository.getAdvancedUiStyle().first())
            repository.setAdvancedUi(true)
            repository.setAdvancedUiStyle(AdvancedUiStyle.LIQUID_GLASS)
            repository.setLiquidGlassFrosting(0.4f)
            val reopened = RoomNoteRepository(environment.context, environment.database)
            try {
                assertEquals(true, reopened.getAdvancedUi().first())
                assertEquals(AdvancedUiStyle.LIQUID_GLASS, reopened.getAdvancedUiStyle().first())
                assertEquals(0.4f, reopened.getLiquidGlassFrosting().first(), 0.001f)
                reopened.setAdvancedUi(false)
                // Turning the master switch off preserves the chosen material and frosting.
                assertEquals(AdvancedUiStyle.LIQUID_GLASS, reopened.getAdvancedUiStyle().first())
                assertEquals(0.4f, reopened.getLiquidGlassFrosting().first(), 0.001f)
            } finally {
                reopened.getDropboxSyncEngine().close()
            }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun lensRefractsBackdropFrostingSoftensItAndForegroundStaysSharp() {
        var strength by mutableFloatStateOf(0f)
        var frosting by mutableFloatStateOf(0f)
        compose.setContent {
            MaterialTheme {
                val haze = rememberHazeState()
                CompositionLocalProvider(LocalLiquidGlassFrosting provides frosting) {
                    Box(Modifier.size(240.dp, 130.dp)) {
                        Canvas(Modifier.fillMaxSize().advancedUiSource(haze, true)) {
                            drawRect(Color.Cyan)
                            val stripe = 3.dp.toPx()
                            for (i in 0..(size.width / stripe).toInt() step 2) {
                                drawRect(Color.Red, Offset(i * stripe, 0f), Size(stripe, size.height))
                            }
                        }
                        Box(
                            Modifier.offset(30.dp, 30.dp).size(180.dp, 72.dp).testTag("glass")
                                .liquidGlassBackdrop(haze, RoundedCornerShape(24.dp), Color.White, strength),
                        ) {
                            Box(Modifier.align(Alignment.Center).size(12.dp).background(Color.Magenta))
                        }
                    }
                }
            }
        }
        val reference = compose.onNodeWithTag("glass").captureToImage().toPixelMap()
        compose.runOnIdle { strength = 1f }
        val clear = compose.onNodeWithTag("glass").captureToImage().toPixelMap()
        val scale = clear.width / 180f
        var changed = 0
        var samples = 0
        // Sample inside the straight edge, away from the rounded corners.
        for (y in (30 * scale).toInt()..(42 * scale).toInt()) {
            for (x in (3 * scale).toInt()..(9 * scale).toInt()) {
                if (abs(reference[x, y].red - clear[x, y].red) > 0.15f) changed++
                samples++
            }
        }
        assertTrue("The lens must distort captured stripes near the edge", changed > samples / 5)
        assertEquals(Color.Magenta, clear[clear.width / 2, clear.height / 2])
        compose.runOnIdle { frosting = MaxLiquidGlassFrosting }
        val frosted = compose.onNodeWithTag("glass").captureToImage().toPixelMap()
        assertTrue("Frosting must reduce backdrop contrast", contrast(frosted) < contrast(clear) * 0.5f)
        assertEquals(Color.Magenta, frosted[frosted.width / 2, frosted.height / 2])
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun lowestTwoFrostingStepsDimPopupBackdropsButLeaveOtherGlassClear() {
        var frosting by mutableFloatStateOf(0f)
        compose.setContent {
            val haze = rememberHazeState()
            CompositionLocalProvider(
                LocalAdvancedUiStyle provides AdvancedUiStyle.LIQUID_GLASS,
                LocalLiquidGlassFrosting provides frosting,
            ) {
                Box(Modifier.size(240.dp, 100.dp).testTag("scene")) {
                    Box(Modifier.fillMaxSize().advancedUiSource(haze).background(Color.White))
                    Row(
                        Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        for (isPopup in listOf(true, false)) {
                            Box(
                                Modifier.size(100.dp, 60.dp).advancedUiBlur(
                                    haze, shape = RoundedCornerShape(24.dp), backgroundColor = Color.White,
                                    liquidGlass = true, dimAtLowFrosting = isPopup,
                                ),
                            ) {
                                Box(Modifier.align(Alignment.Center).size(12.dp).background(Color.Magenta))
                            }
                        }
                    }
                }
            }
        }

        for ((level, brightness) in listOf(0f to 0.7f, 0.1f to 0.7f, 0.2f to 1f)) {
            compose.runOnIdle { frosting = level }
            val pixels = compose.onNodeWithTag("scene").captureToImage().toPixelMap()
            val popupX = pixels.width / 4
            val controlX = pixels.width * 3 / 4
            val backdropY = pixels.height * 2 / 5
            assertEquals("Popup backdrop brightness at $level", brightness, pixels[popupX, backdropY].red, 0.015f)
            assertEquals(Color.White, pixels[controlX, backdropY])
            assertEquals(Color.Magenta, pixels[popupX, pixels.height / 2])
            assertEquals(Color.White, pixels[popupX, pixels.height / 10])
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun nearbyObjectsCastLightAndColorOntoTheGlass() {
        val dark = Color(0xFF121318)
        var outsideColor by mutableStateOf(dark)
        compose.setContent {
            val haze = rememberHazeState()
            CompositionLocalProvider(LocalLiquidGlassFrosting provides 0f) {
                Box(Modifier.size(220.dp, 150.dp)) {
                    val stripeColor = outsideColor
                    Canvas(Modifier.fillMaxSize().advancedUiSource(haze)) {
                        drawRect(dark)
                        // End the stripe 11 dp before the glass begins.
                        drawRect(stripeColor, Offset(0f, 26.dp.toPx()), Size(size.width, 14.dp.toPx()))
                    }
                    Box(
                        Modifier.align(Alignment.Center).size(144.dp, 48.dp).testTag("glass")
                            .liquidGlassBackdrop(haze, RoundedCornerShape(50), dark, 1f),
                    )
                }
            }
        }
        val lens = compose.onNodeWithTag("glass")
        val unlit = lens.captureToImage().toPixelMap()
        compose.runOnIdle { outsideColor = Color.Red }
        val red = lens.captureToImage().toPixelMap()
        compose.runOnIdle { outsideColor = Color.Blue }
        val blue = lens.captureToImage().toPixelMap()
        compose.runOnIdle { outsideColor = Color.White }
        val white = lens.captureToImage().toPixelMap()

        val x = unlit.width / 2
        val y = (unlit.height * 8f / 48f).roundToInt()
        assertTrue("The cast should track the nearby object's color",
            red[x, y].red > blue[x, y].red + 0.07f && blue[x, y].blue > red[x, y].blue + 0.07f)
        val glow = white[x, y].red - unlit[x, y].red
        assertTrue("A nearby white object should cast a soft glow ($glow)", glow in 0.065f..0.16f)
        val center = unlit.height / 2
        assertTrue("The cast should fade toward the center", colorDifference(unlit[x, center], white[x, center]) < 0.03f)
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun pillRefractsASmoothBackdropContinuouslyAcrossItsCenter() {
        var strength by mutableFloatStateOf(0f)
        compose.setContent {
            val haze = rememberHazeState()
            CompositionLocalProvider(LocalLiquidGlassFrosting provides 0.3f) {
                Box(Modifier.size(220.dp, 128.dp)) {
                    Canvas(Modifier.fillMaxSize().advancedUiSource(haze)) {
                        drawRect(Brush.verticalGradient(
                            colors = listOf(Color.Black, Color.White),
                            startY = 44.dp.toPx(), endY = 84.dp.toPx()
                        ))
                    }
                    Box(Modifier.align(Alignment.Center).size(144.dp, 48.dp).testTag("pill")
                        .liquidGlassBackdrop(haze, RoundedCornerShape(50), Color.Black, strength))
                }
            }
        }
        // A nearest-edge normal reverses abruptly here, repeating a strip of the ramp.
        fun centerRise(pixels: PixelMap): Float {
            val y = pixels.height / 2
            val radius = (pixels.height / 48f).roundToInt().coerceAtLeast(1)
            return pixels[pixels.width / 2, y + radius].red - pixels[pixels.width / 2, y - radius].red
        }
        val undistorted = centerRise(compose.onNodeWithTag("pill").captureToImage().toPixelMap())
        compose.runOnIdle { strength = 1f }
        val refracted = centerRise(compose.onNodeWithTag("pill").captureToImage().toPixelMap())
        assertTrue("Center gradient flattened: $refracted (reference $undistorted)",
            undistorted > 0.02f && refracted > undistorted * 0.65f)
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun paddedBackdropIsAlignedAndCannotSpillOutsideThePill() {
        var showGlass by mutableStateOf(false)
        var frosting by mutableFloatStateOf(0f)
        var strength by mutableFloatStateOf(0f)
        compose.setContent {
            MaterialTheme {
                val haze = rememberHazeState()
                CompositionLocalProvider(LocalLiquidGlassFrosting provides frosting) {
                    Box(Modifier.size(260.dp, 160.dp).testTag("scene")) {
                        Canvas(Modifier.fillMaxSize().advancedUiSource(haze, true)) {
                            drawRect(Color(0xFF102030))
                            // Unequal two-dimensional features expose capture translation errors.
                            drawRect(Color.Red, Offset(41.dp.toPx(), 12.dp.toPx()), Size(23.dp.toPx(), 130.dp.toPx()))
                            drawRect(Color.Cyan, Offset(90.dp.toPx(), 39.dp.toPx()), Size(115.dp.toPx(), 13.dp.toPx()))
                            drawRect(Color.Green, Offset(11.dp.toPx(), 88.dp.toPx()), Size(220.dp.toPx(), 17.dp.toPx()))
                        }
                        Box(
                            Modifier.offset(30.dp, 30.dp).size(180.dp, 72.dp).then(
                                if (showGlass) Modifier.liquidGlassBackdrop(
                                    haze, RoundedCornerShape(36.dp), Color.White, strength,
                                ) else Modifier,
                            ),
                        )
                    }
                }
            }
        }
        val reference = compose.onNodeWithTag("scene").captureToImage().toPixelMap()
        compose.runOnIdle { showGlass = true }
        val aligned = compose.onNodeWithTag("scene").captureToImage().toPixelMap()
        val scale = reference.width / 260f
        // An unfrosted lens at zero strength must be exactly the backdrop under this location.
        for (y in 45..85 step 4) {
            for (x in 65..175 step 4) {
                val px = (x * scale).toInt()
                val py = (y * scale).toInt()
                assertTrue("Backdrop shifted at ($x,$y)", colorDifference(reference[px, py], aligned[px, py]) < 0.03f)
            }
        }
        compose.runOnIdle { frosting = MaxLiquidGlassFrosting; strength = 1f }
        val frosted = compose.onNodeWithTag("scene").captureToImage().toPixelMap()
        for (y in 5..150 step 3) {
            for (x in 5..250 step 3) {
                // Include the area inside the bounding box but outside its rounded corners.
                val outside = x < 28 || x > 212 || y < 28 || y > 104 ||
                    (x < 38 && y < 38) || (x > 202 && y < 38)
                if (outside) {
                    val px = (x * scale).toInt()
                    val py = (y * scale).toInt()
                    assertTrue("Glass leaked at ($x,$y)", colorDifference(reference[px, py], frosted[px, py]) < 0.03f)
                }
            }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun headerPopupFormsABallThenBouncesIntoItsExpandedSize() {
        var expanded by mutableStateOf(false)
        val anchor = Rect(20f, 72f, 180f, 120f)
        val target = Rect(20f, 72f, 300f, 280f)
        lateinit var state: HeaderMorphState
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme {
                val morph = rememberHeaderMorphState(expanded, anchor)
                state = morph
                HeaderMorphPopup(expanded, morph, onDismissRequest = { expanded = false }, alignEnd = false) {
                    Text("Expanded menu", Modifier.padding(16.dp))
                    Spacer(Modifier.height(140.dp))
                }
            }
        }

        fun boundsOverFrames(): List<Rect> = List(54) {
            compose.mainClock.advanceTimeByFrame()
            compose.runOnIdle { state.frame(anchor, target, targetRadius = 36f).bounds }
        }

        compose.runOnIdle { expanded = true }
        val opening = boundsOverFrames()
        val ball = opening.indexOfFirst { abs(it.width - it.height) < 3f && it.width < 65f }
        val bounce = opening.indexOfFirst { it.width > target.width + 3f }
        assertTrue("The header should form a small ball before the popup expands", ball >= 0 && bounce > ball)
        assertEquals(target.width, opening.last().width, 0.1f)
        compose.onNodeWithText("Expanded menu").assertExists()

        compose.runOnIdle { expanded = false }
        val closing = boundsOverFrames()
        assertEquals(anchor.width, closing.last().width, 0.1f)
        compose.onNodeWithText("Expanded menu").assertDoesNotExist()
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun roundedSortOptionsRemainSelectable() {
        var order by mutableStateOf(ListSortOrder.ALPHABETICAL)
        compose.setContent {
            MaterialTheme {
                SortDropdown(selectedOrder = order, onOrderSelected = { order = it }, iconOnly = true)
            }
        }
        compose.onNodeWithContentDescription("Sort:", substring = true).performClick()
        compose.onNodeWithText("Reverse alphabetical").performClick()
        compose.runOnIdle { assertEquals(ListSortOrder.REVERSE_ALPHABETICAL, order) }
        compose.onNodeWithText("Reverse alphabetical").assertDoesNotExist()
    }

    @Test
    @SdkSuppress(minSdkVersion = 33)
    fun popupGlassSamplesAndRefreshesTheScreenBehindItsWindow() {
        var backdropColor by mutableStateOf(Color.Red)
        var frosting by mutableFloatStateOf(0.3f)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme {
                val haze = rememberHazeState()
                CompositionLocalProvider(
                    LocalHazeState provides haze,
                    LocalAdvancedUiEnabled provides true,
                    LocalAdvancedUiStyle provides AdvancedUiStyle.LIQUID_GLASS,
                    LocalLiquidGlassFrosting provides frosting,
                ) {
                    Box(Modifier.size(360.dp, 260.dp)) {
                        Canvas(Modifier.fillMaxSize().advancedUiSource(haze, true)) {
                            drawRect(backdropColor)
                        }
                        Box(Modifier.offset(30.dp, 30.dp).size(1.dp)) {
                            AdvancedUiDropdownMenu(
                                expanded = true,
                                onDismissRequest = {},
                                modifier = Modifier.width(180.dp).testTag("popup"),
                                containerColor = Color.Transparent,
                            ) {
                                Text("Glass menu", Modifier.testTag("popupLabel").padding(16.dp))
                                Spacer(Modifier.height(80.dp))
                            }
                        }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(500)
        val popup = compose.onNodeWithTag("popup")
        val red = popup.captureToImage().toPixelMap()
        val popupBounds = popup.fetchSemanticsNode().boundsInRoot
        val labelBounds = compose.onNodeWithTag("popupLabel").fetchSemanticsNode().boundsInRoot
        val pixelsPerDp = red.width / 180f
        assertEquals(14f, (labelBounds.left - popupBounds.left) / pixelsPerDp, 1f)
        assertEquals(14f, (labelBounds.top - popupBounds.top) / pixelsPerDp, 1f)
        compose.runOnIdle { backdropColor = Color.Blue }
        compose.mainClock.advanceTimeBy(500)
        val blue = compose.onNodeWithTag("popup").captureToImage().toPixelMap()
        val redSample = red[red.width / 2, red.height * 3 / 4]
        val blueSample = blue[blue.width / 2, blue.height * 3 / 4]
        assertTrue("The popup must capture the red screen", redSample.red > blueSample.red + 0.3f)
        assertTrue("The popup must refresh after background changes", blueSample.blue > redSample.blue + 0.3f)
        compose.runOnIdle { frosting = 0.1f }
        compose.mainClock.advanceTimeBy(500)
        val dimmed = popup.captureToImage().toPixelMap()
        assertEquals(blueSample.blue * 0.7f, dimmed[dimmed.width / 2, dimmed.height * 3 / 4].blue, 0.025f)
    }

    @Test
    fun drawingToolbarHasDarkUnselectedIconsAndPrimarySelectionInDarkAppTheme() {
        var expectedPrimary = Color.Unspecified
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                expectedPrimary = MaterialTheme.colorScheme.primary
                Surface(color = Color.Black) {
                    DrawingControlsTheme {
                        // A custom translucent surface used to inherit the dark app's pale content.
                        Surface(color = Color(0xFFE9EEE9)) {
                            Row {
                                Box(Modifier.size(48.dp).testTag("selected-tool"), contentAlignment = Alignment.Center) {
                                    ToolbarItem(DrawingTool.PEN, rememberVectorPainter(Icons.Rounded.Edit), true) {}
                                }
                                Box(Modifier.size(48.dp).testTag("unselected-tool"), contentAlignment = Alignment.Center) {
                                    ToolbarItem(DrawingTool.PEN, rememberVectorPainter(Icons.Rounded.Edit), false) {}
                                }
                            }
                        }
                    }
                }
            }
        }
        val selected = compose.onNodeWithTag("selected-tool").captureToImage().toPixelMap()
        val unselected = compose.onNodeWithTag("unselected-tool").captureToImage().toPixelMap()
        val scale = selected.width / 48f
        // Below the 18 dp glyph but inside the 30 dp circular selection surface.
        val selectionFill = selected[selected.width / 2, selected.height / 2 + (12 * scale).toInt()]
        assertTrue("Selected tool must use the primary fill", colorDifference(expectedPrimary, selectionFill) < 0.03f)
        var darkPixels = 0
        for (y in 0 until unselected.height) {
            for (x in 0 until unselected.width) {
                val color = unselected[x, y]
                if (color.red < 0.3f && color.green < 0.3f && color.blue < 0.3f) darkPixels++
            }
        }
        assertTrue("Unselected glyph must remain visibly dark", darkPixels > unselected.width * unselected.height / 100)
    }

    private fun colorDifference(a: Color, b: Color): Float =
        abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)

    private fun contrast(pixels: PixelMap): Float {
        val scale = pixels.width / 180f
        val y = (24 * scale).toInt()
        val values = ((35 * scale).toInt()..(145 * scale).toInt()).map { pixels[it, y].red }
        val mean = values.average().toFloat()
        return values.sumOf { abs(it - mean).toDouble() }.toFloat() / values.size
    }
}
