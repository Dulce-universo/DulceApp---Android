package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    accent: Color = ArtisticAccentPlum,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.fillMaxSize().liquidGlassBackground(accent), content = content)
}

fun Modifier.liquidGlassBackground(accent: Color): Modifier = drawBehind {
    drawRect(
        Brush.linearGradient(
            colors = listOf(Color(0xFF100B1C), Color(0xFF151027), Color(0xFF080912)),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.20f), accent.copy(alpha = 0.04f), Color.Transparent)),
        radius = size.minDimension * 0.72f,
        center = Offset(size.width * 0.92f, size.height * 0.16f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(ArtisticSoftLavender.copy(alpha = 0.13f), Color.Transparent)),
        radius = size.minDimension * 0.68f,
        center = Offset(size.width * 0.04f, size.height * 0.76f)
    )
}

fun Modifier.liquidGlassSurface(
    accent: Color,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 12.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val fill = Brush.linearGradient(
        listOf(Color.White.copy(alpha = 0.105f), accent.copy(alpha = 0.075f), Color.White.copy(alpha = 0.035f))
    )
    val edge = Brush.linearGradient(
        listOf(Color.White.copy(alpha = 0.42f), accent.copy(alpha = 0.34f), Color.White.copy(alpha = 0.10f))
    )
    return this
        .shadow(elevation, shape, clip = false)
        .clip(shape)
        .background(fill)
        .border(BorderStroke(1.dp, edge), shape)
}
