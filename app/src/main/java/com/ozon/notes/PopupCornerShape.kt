package com.ozon.notes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import androidx.graphics.shapes.toPath

internal val PopupCornerRadius = 36.dp
internal const val PopupCornerSmoothing = 0.6f
internal val PopupMenuInset = 14.dp
internal val PopupDialogContentPadding = PaddingValues(24.dp)
internal val PopupOptionShape = PopupCornerShape(20.dp)

internal data class PopupCornerShape(
    val radius: Dp = PopupCornerRadius,
    val smoothing: Float = PopupCornerSmoothing,
    val bounds: Rect? = null,
) : Shape {
    fun circularRadius(size: Size, density: Density): Float =
        with(density) { radius.toPx().coerceIn(0f, (bounds?.size ?: size).minDimension.coerceAtLeast(0f) / 2f) }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val rect = bounds ?: Rect(0f, 0f, size.width, size.height)
        val corner = circularRadius(size, density)
        if (rect.isEmpty || corner <= 0f) return Outline.Rectangle(rect)
        if (smoothing <= 0f) return Outline.Rounded(RoundRect(rect, CornerRadius(corner)))
        val polygon = RoundedPolygon.rectangle(
            width = rect.width,
            height = rect.height,
            rounding = CornerRounding(corner, smoothing),
            centerX = rect.center.x,
            centerY = rect.center.y,
        )
        return Outline.Generic(polygon.toPath().asComposePath())
    }
}
