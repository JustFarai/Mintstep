package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

object PremiumMotion {
    // Standard cubic-bezier(0.4, 0, 0.2, 1) for a snappy, premium feel
    val SnappyEasing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)
    
    // 250-280ms duration matches Material 3 standard for fast, high-performance interactions
    const val SnappyDuration = 250

    fun <T> snappyTween(duration: Int = SnappyDuration) = tween<T>(
        durationMillis = duration,
        easing = SnappyEasing
    )
}

/**
 * Standardizes premium, snappy press action scale feedback with standard easing.
 * Can be applied to any clickable element.
 */
fun Modifier.snappyClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = PremiumMotion.snappyTween(120),
        label = "snappy_click_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.foundation.LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}
