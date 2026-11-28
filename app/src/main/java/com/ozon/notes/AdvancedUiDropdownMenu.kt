package com.ozon.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp

/** Keeps popup contents sharp while applying the selected glass material to their backdrop. */
@Composable
fun AdvancedUiDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = PopupCornerShape(),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    morphState: HeaderMorphState? = null,
    morphWidth: Dp = 280.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val popupContent: @Composable ColumnScope.() -> Unit = {
        CompositionLocalProvider(
            LocalButtonLightRimSuppressed provides false,
            LocalButtonLightRimEnabled provides false,
        ) { content() }
    }
    if (morphState != null) {
        val owner = remember { Any() }
        if (expanded) SideEffect { morphState.popupOwner = owner }
        // Several buttons can share one pill. Only the active menu retains its exit animation.
        if (expanded || morphState.popupOwner === owner) {
            HeaderMorphPopup(expanded, morphState, onDismissRequest, width = morphWidth, containerColor = containerColor, content = popupContent)
        }
        return
    }
    val hazeState = LocalHazeState.current
    val useBlur = LocalAdvancedUiEnabled.current && hazeState != null
    LiveBlurSourceUpdates(hazeState, enabled = expanded && useBlur)
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = if (useBlur) {
            modifier.advancedUiBlur(
                hazeState = hazeState,
                shape = shape,
                backgroundColor = MaterialTheme.colorScheme.background,
                liquidGlass = true,
                dimAtLowFrosting = true,
            ).background(
                advancedUiSurfaceColor(originalColor = containerColor, liquidGlass = true),
                shape,
            )
        } else modifier,
        shape = shape,
        containerColor = if (useBlur) Color.Transparent else containerColor,
        tonalElevation = if (useBlur) 0.dp else 3.dp,
    ) {
        // Material's dropdown supplies the first 8 dp of vertical padding.
        Column(Modifier.padding(horizontal = PopupMenuInset, vertical = PopupMenuInset - 8.dp), content = popupContent)
    }
}
