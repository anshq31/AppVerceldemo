package com.ansh.appvercel.tooltip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun Modifier.tooltipTarget(key: String, targets: SnapshotStateMap<String, Rect>): Modifier =
    this.onGloballyPositioned { targets[key] = it.boundsInRoot() }

@Composable
fun TooltipOverlay(step: TooltipStep, targetRect: Rect?, onCta: () -> Unit) {
    if (targetRect == null) return
    val density = LocalDensity.current
    val s = step.styling

    val padPx = with(density) { s.highlightPadding.toPx() }
    val radiusPx = with(density) { s.highlightRadius.toPx() }
    val arrowWidthPx = with(density) { s.arrowWidth.toPx() }
    val arrowHeightPx = with(density) { s.arrowHeight.toPx() }

    val arrowLeftPx = (targetRect.left + targetRect.right) / 2f - arrowWidthPx / 2f
    val arrowTopPx = targetRect.bottom + padPx
    val cardTopPx = arrowTopPx + arrowHeightPx
    val cardLeftPx = targetRect.left

    Box(
        Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
    ) {
        if (step.enableBackdrop) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            ) {
                drawRect(s.backdropColor.copy(alpha = s.backdropOpacity / 100f))
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(targetRect.left - padPx, targetRect.top - padPx),
                    size = Size(targetRect.width + padPx * 2, targetRect.height + padPx * 2),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    blendMode = BlendMode.Clear
                )
            }
        }

        Canvas(
            modifier = Modifier
                .offset { IntOffset(arrowLeftPx.toInt(), arrowTopPx.toInt()) }
                .size(s.arrowWidth, s.arrowHeight)
        ) {
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, size.height)
                lineTo(size.width / 2f, 0f)
                close()
            }
            drawPath(path, color = s.arrowColor)
        }

        Column(
            modifier = Modifier
                .offset { IntOffset(cardLeftPx.toInt(), cardTopPx.toInt()) }
                .let { if (s.width != null) it.width(s.width) else it.fillMaxWidth(0.75f) }
                .clip(RoundedCornerShape(s.cornerRadius))
                .background(s.tooltipColor)
                .padding(s.contentPadding)
        ) {
            Text(
                text = step.titleText,
                color = s.titleColor,
                fontSize = s.titleFontSize.sp,
                textAlign = s.titleTextAlign,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = step.subtitleText,
                color = s.subtitleColor,
                fontSize = s.subtitleFontSize.sp,
                textAlign = s.subtitleTextAlign,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onCta,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .let { if (s.ctaFullWidth) it.fillMaxWidth() else it.width(s.ctaWidth) }
                    .height(s.ctaHeight),
                shape = RoundedCornerShape(s.ctaCornerRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.ctaBackgroundColor,
                    contentColor = s.ctaTextColor
                ),
                border = BorderStroke(s.ctaBorderWidth, s.ctaBorderColor)
            ) {
                Text(text = step.ctaText, color = s.ctaTextColor, fontSize = s.ctaFontSize.sp)
            }
        }
    }
}
