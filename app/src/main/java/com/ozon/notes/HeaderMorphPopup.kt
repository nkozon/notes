package com.ozon.notes

import com.ozon.notes.RimSurface as Surface

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.*
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Stable
class HeaderMorphState internal constructor() {
    internal var bounds by mutableStateOf(Rect.Zero)
    internal var destination by mutableStateOf(Rect.Zero)
    internal var visible by mutableStateOf(false)
    internal var popupOwner by mutableStateOf<Any?>(null)
    internal var alignEnd = true
    internal val compact = Animatable(0f)
    internal val travel = Animatable(0f)
    internal val progress = Animatable(0f)
    internal val wide: Boolean
        get() = maxOf(bounds.width, bounds.height) > 1.15f * minOf(bounds.width, bounds.height)
    internal val surfaceAlpha: Float
        get() {
            val transfer = maxOf(if (wide) compact.value else travel.value * 0.35f, progress.value)
            return FastOutSlowInEasing.transform((transfer / 0.20f).coerceIn(0f, 1f))
        }
}

@Composable
fun rememberHeaderMorphState(expanded: Boolean, initialBounds: Rect = Rect.Zero): HeaderMorphState {
    val state = remember { HeaderMorphState().apply { bounds = initialBounds } }
    LaunchedEffect(expanded) {
        if (!expanded && !state.visible) return@LaunchedEffect
        state.visible = true
        coroutineScope {
            if (expanded) {
                launch {
                    if (state.wide && state.compact.value < 0.5f) delay(40)
                    state.travel.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = 500f))
                }
                launch {
                    if (state.wide) {
                        state.compact.animateTo(1f, tween(125, easing = FastOutSlowInEasing))
                    } else {
                        state.compact.snapTo(1f)
                        delay(32)
                    }
                    state.progress.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 550f, visibilityThreshold = 0.001f))
                }
            } else {
                launch { state.progress.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 750f, visibilityThreshold = 0.001f)) }
                launch { state.travel.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 650f, visibilityThreshold = 0.001f)) }
                launch {
                    snapshotFlow { state.progress.value }.first { it < 0.35f }
                    state.compact.animateTo(0f, spring(dampingRatio = 0.9f, stiffness = 850f, visibilityThreshold = 0.001f))
                }
            }
        }
        state.visible = expanded
    }
    return state
}

/** Retains the header's layout and hit target while its surface transfers into the popup. */
fun Modifier.headerMorphAnchor(state: HeaderMorphState): Modifier =
    onGloballyPositioned {
        if (!state.visible || state.bounds.isEmpty) {
            state.bounds = it.boundsInWindow()
        } else {
            val left = if (state.alignEnd) state.bounds.right - it.size.width else state.bounds.left
            state.bounds = Rect(left, state.bounds.top, left + it.size.width, state.bounds.top + it.size.height)
        }
    }.graphicsLayer {
        alpha = 1f - state.surfaceAlpha
        val bounds = state.bounds
        if (!bounds.isEmpty) {
            val compact = state.compact.value.coerceIn(0f, 1f)
            val diameter = minOf(bounds.width, bounds.height, 48.dp.toPx())
            scaleX = lerp(bounds.width, diameter, compact) / bounds.width
            scaleY = lerp(bounds.height, diameter, compact) / bounds.height
            val target = state.destination
            if (!target.isEmpty) {
                val travel = state.travel.value.coerceIn(0f, 1f)
                translationX = (target.center.x - bounds.center.x) * travel
                translationY = (target.center.y - bounds.center.y) * travel
            }
        }
    }

internal val LocalHeaderMorphSettled = compositionLocalOf { true }

@Composable
internal fun HeaderMorphDialog(
    expanded: Boolean,
    state: HeaderMorphState,
    onDismissRequest: () -> Unit,
    icon: @Composable () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
) {
    HeaderMorphPopup(expanded, state, onDismissRequest, width = 360.dp, contentPadding = PopupDialogContentPadding) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            icon()
            ProvideTextStyle(MaterialTheme.typography.headlineSmall, title)
            ProvideTextStyle(MaterialTheme.typography.bodyMedium, text)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { confirmButton() }
        }
    }
}

/** One animated glass surface, moving and resizing from the actual header bounds. */
@Composable
fun HeaderMorphPopup(
    expanded: Boolean,
    state: HeaderMorphState,
    onDismissRequest: () -> Unit,
    width: Dp = 280.dp,
    alignEnd: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentPadding: PaddingValues = PaddingValues(PopupMenuInset),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded && !state.visible) return
    SideEffect { state.alignEnd = alignEnd }
    val haze = LocalHazeState.current
    val advanced = LocalAdvancedUiEnabled.current && haze != null
    LiveBlurSourceUpdates(haze, advanced)
    val interaction = remember { MutableInteractionSource() }
    val ime = WindowInsets.ime
    val navigation = WindowInsets.navigationBars
    val status = WindowInsets.statusBars
    Popup(
        popupPositionProvider = WindowOrigin,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = expanded, clippingEnabled = false),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.matchParentSize().clickable(interaction, indication = null, enabled = expanded, onClick = onDismissRequest))
            SubcomposeLayout(Modifier.fillMaxSize()) { constraints ->
                val margin = 16.dp.roundToPx()
                val topInset = status.getTop(this) + 8.dp.roundToPx()
                val bottomInset = maxOf(ime.getBottom(this), navigation.getBottom(this)) + margin
                val menuWidth = minOf(width.roundToPx(), constraints.maxWidth - margin * 2).coerceAtLeast(1)
                val menuHeightLimit = (constraints.maxHeight - topInset - bottomInset).coerceAtLeast(1)
                val progress = state.progress.value.coerceIn(0f, 1f)
                val menu = subcompose("content") {
                    val shadow = if (android.os.Build.VERSION.SDK_INT >= 33 && advanced &&
                        liquidGlassControlsEnabled() && effectiveGlassFrosting(LocalLiquidGlassFrosting.current) < 0.2f
                    ) Modifier.liquidGlassContentShadow(1f) else Modifier
                    CompositionLocalProvider(LocalHeaderMorphSettled provides (expanded && !state.progress.isRunning && !state.travel.isRunning && progress >= 0.99f)) {
                        Column(
                            Modifier.then(shadow).verticalScroll(rememberScrollState())
                                .clickable(interaction, indication = null) {}
                                .padding(contentPadding),
                            content = content,
                        )
                    }
                }.single().measure(Constraints(minWidth = menuWidth, maxWidth = menuWidth, maxHeight = menuHeightLimit))
                val anchor = state.bounds.takeUnless { it.isEmpty } ?: Rect(
                    margin.toFloat(), topInset.toFloat(), (margin + 48.dp.roundToPx()).toFloat(),
                    (topInset + 48.dp.roundToPx()).toFloat(),
                )
                val targetX = (if (alignEnd) anchor.right.roundToInt() - menuWidth else anchor.left.roundToInt())
                    .coerceIn(margin, (constraints.maxWidth - menuWidth - margin).coerceAtLeast(margin))
                val targetY = anchor.top.roundToInt()
                    .coerceIn(topInset, (constraints.maxHeight - bottomInset - menu.height).coerceAtLeast(topInset))
                val measuredTarget = Rect(targetX.toFloat(), targetY.toFloat(), (targetX + menuWidth).toFloat(), (targetY + menu.height).toFloat())
                if (expanded || state.destination.isEmpty) state.destination = measuredTarget
                val frame = state.frame(anchor, state.destination, PopupCornerRadius.toPx(), maxDiameter = 48.dp.toPx())
                val rawBounds = frame.bounds
                val bounds = Rect(
                    rawBounds.left.coerceAtLeast(margin.toFloat()),
                    rawBounds.top.coerceAtLeast(topInset.toFloat()),
                    rawBounds.right.coerceAtMost((constraints.maxWidth - margin).toFloat()),
                    rawBounds.bottom.coerceAtMost((constraints.maxHeight - bottomInset).toFloat()),
                )
                val radius = frame.radius
                val shape = PopupCornerShape(radius.toDp(), PopupCornerSmoothing * progress)
                val surfaceX = bounds.left.roundToInt()
                val surfaceY = bounds.top.roundToInt()
                val surfaceWidth = bounds.width.roundToInt().coerceAtLeast(1)
                val surfaceHeight = bounds.height.roundToInt().coerceAtLeast(1)
                val surface = subcompose("surface") {
                    Surface(
                        modifier = Modifier.shadow(8.dp, shape, clip = false)
                            .advancedUiBlur(
                                haze, shape = shape, enabled = advanced, liquidGlass = true,
                                dimAtLowFrosting = true,
                            ),
                        shape = shape,
                        color = advancedUiSurfaceColor(containerColor, enabled = advanced, liquidGlass = true),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {}
                }.single().measure(Constraints.fixed(surfaceWidth, surfaceHeight))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    surface.placeWithLayer(surfaceX, surfaceY) {
                        // Hand back to the actual pill before moving home. An opaque popup
                        // otherwise covers its icons until removal, causing the final snap.
                        alpha = state.surfaceAlpha
                    }
                    // Scale evenly so the contents follow the spring without stretching.
                    val contentScale = minOf(surfaceWidth.toFloat() / menu.width, surfaceHeight.toFloat() / menu.height.coerceAtLeast(1))
                    val reveal = FastOutSlowInEasing.transform(((progress - 0.15f) / 0.65f).coerceIn(0f, 1f))
                    val contentX = (surfaceWidth - menu.width) / 2f
                    val contentY = (surfaceHeight - menu.height) / 2f
                    val halfWidth = surfaceWidth / (2f * contentScale)
                    val halfHeight = surfaceHeight / (2f * contentScale)
                    val centerX = menu.width / 2f
                    val centerY = menu.height / 2f
                    val clipBounds = Rect(
                        centerX - halfWidth, centerY - halfHeight, centerX + halfWidth, centerY + halfHeight,
                    )
                    menu.placeWithLayer(surfaceX, surfaceY) {
                        translationX = contentX
                        translationY = contentY
                        scaleX = contentScale
                        scaleY = contentScale
                        alpha = reveal
                        clip = true
                        this.shape = shape.copy(radius = (radius / contentScale).toDp(), bounds = clipBounds)
                    }
                }
            }
        }
    }
}

internal data class HeaderMorphFrame(val bounds: Rect, val radius: Float)

internal fun HeaderMorphState.frame(
    anchor: Rect,
    target: Rect,
    targetRadius: Float,
    anchorRadius: Float = minOf(anchor.width, anchor.height) / 2f,
    maxDiameter: Float = minOf(anchor.width, anchor.height),
): HeaderMorphFrame {
    val progress = progress.value.coerceIn(0f, 1f)
    val growth = this.progress.value.coerceIn(0f, 1.12f)
    val compact = compact.value.coerceIn(0f, 1f)
    val travel = travel.value.coerceIn(0f, 1f)
    val diameter = minOf(anchor.width, anchor.height, maxDiameter).coerceAtLeast(1f)
    val ball = diameter * (1f + 0.28f * travel * (1f - progress))
    val width = lerp(lerp(anchor.width, ball, compact), target.width, growth)
    val height = lerp(lerp(anchor.height, ball, compact), target.height, growth)
    val center = anchor.center + (target.center - anchor.center) * travel
    val bounds = Rect(
        center.x - width / 2f, center.y - height / 2f,
        center.x + width / 2f, center.y + height / 2f,
    )
    return HeaderMorphFrame(bounds, lerp(lerp(anchorRadius, ball / 2f, compact), targetRadius, progress))
}

private object WindowOrigin : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize) = IntOffset.Zero
}
