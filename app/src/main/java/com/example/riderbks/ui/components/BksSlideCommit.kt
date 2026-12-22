package com.example.riderbks.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SlideCommitPhase {
    IDLE,
    PENDING,
    DONE,
    ERROR
}

/**
 * Native Jetpack Compose port of the React SlideCommit component:
 * - Expanding capsule fill inside rounded pill track
 * - Overshoot squash/stretch on drag
 * - Dual translucent ghost chevrons fading as thumb moves past 55%
 * - Bouncy spring return on early release (returnBounce = 0.38)
 * - Critically damped commit spring + landing dip scale pulse
 * - Spinner pending state + green Done tick morph + red Error shake
 */
@Composable
fun BksSlideCommit(
    label: String,
    doneLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    errorLabel: String = "Failed",
    trackColor: Color = Color(0xFF20252E),
    handleColor: Color = Color(0xFFFFC700),
    handleContentColor: Color = Color(0xFF0A0C0F),
    successColor: Color = Color(0xFF22C55E),
    successContentColor: Color = Color(0xFF0A0C0F),
    dangerColor: Color = Color(0xFFEF4444),
    height: Dp = 58.dp,
    pad: Dp = 4.dp,
    commitThreshold: Float = 0.88f,
    disabled: Boolean = false,
    icon: ImageVector = Icons.AutoMirrored.Rounded.ArrowForward,
    holdBeforeCallbackMs: Long = 220L
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var phase by remember { mutableStateOf(SlideCommitPhase.IDLE) }
    var isHeld by remember { mutableStateOf(false) }

    val dragX = remember { Animatable(0f) }
    val pulse = remember { Animatable(1f) }
    val shakeX = remember { Animatable(0f) }

    val spinAngle by rememberInfiniteTransition(label = "scSpin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "spinAngle"
    )

    val capsuleBg by animateColorAsState(
        targetValue = when (phase) {
            SlideCommitPhase.DONE -> successColor
            SlideCommitPhase.ERROR -> dangerColor
            else -> handleColor
        },
        animationSpec = tween(200),
        label = "capsuleBg"
    )
    val capsuleFg by animateColorAsState(
        targetValue = when (phase) {
            SlideCommitPhase.DONE -> successContentColor
            SlideCommitPhase.ERROR -> Color.White
            else -> handleContentColor
        },
        animationSpec = tween(200),
        label = "capsuleFg"
    )

    val outerRadius = height / 2
    val gripRadius = (height - pad * 2) / 2
    val gripDp = height - pad * 2

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (disabled) 0.55f else 1f)
            .graphicsLayer {
                translationX = shakeX.value
                scaleX = pulse.value
                scaleY = pulse.value
            }
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val padPx = with(density) { pad.toPx() }
        val gripPx = with(density) { gripDp.toPx() }
        val innerPx = (totalWidthPx - padPx * 2f).coerceAtLeast(gripPx)
        val travelPx = (innerPx - gripPx).coerceAtLeast(1f)

        val clampedX = dragX.value.coerceIn(0f, travelPx)
        val progress = (clampedX / travelPx).coerceIn(0f, 1f)

        // Subtle squash when pulled past 0 (matching SQUASH_MAX = 0.08)
        val pullBack = (-dragX.value).coerceAtLeast(0f)
        val squashQ = (1f - (pullBack / 110f).coerceAtMost(0.08f))
        val swell = if (isHeld && phase == SlideCommitPhase.IDLE) 1.02f else 1f

        val labelAlpha = (1f - (progress / 0.55f)).coerceIn(0f, 1f)
        val arrowAlpha = (1f - ((progress - 0.55f) / 0.4f)).coerceIn(0f, 1f)

        // Track surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(outerRadius))
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = handleColor.copy(alpha = if (isHeld) 0.35f else 0.16f),
                    shape = RoundedCornerShape(outerRadius)
                )
                .pointerInput(disabled, phase, travelPx) {
                    if (disabled || phase != SlideCommitPhase.IDLE) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isHeld = true
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onDragCancel = {
                            isHeld = false
                            scope.launch {
                                dragX.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
                                )
                            }
                        },
                        onDragEnd = {
                            isHeld = false
                            scope.launch {
                                if (dragX.value >= travelPx * commitThreshold) {
                                    // Commit!
                                    dragX.animateTo(
                                        travelPx,
                                        spring(dampingRatio = 1f, stiffness = Spring.StiffnessMedium)
                                    )
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    phase = SlideCommitPhase.PENDING
                                    delay(160)
                                    phase = SlideCommitPhase.DONE
                                    // Landing dip pulse (1 -> 0.974 -> 1)
                                    pulse.animateTo(
                                        1f,
                                        keyframes {
                                            durationMillis = 420
                                            0.974f at 220 using FastOutSlowInEasing
                                            1f at 420 using FastOutSlowInEasing
                                        }
                                    )
                                    delay(holdBeforeCallbackMs)
                                    onConfirm()
                                } else {
                                    // Return with signature bouncy spring (returnBounce = 0.38)
                                    dragX.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.62f, stiffness = 420f)
                                    )
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (dragX.value + dragAmount).coerceIn(-16f, travelPx)
                            scope.launch { dragX.snapTo(next) }
                        }
                    )
                }
        ) {
            // Centered fading label (plain vs error)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = gripDp + 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (phase == SlideCommitPhase.ERROR) errorLabel else label,
                    color = if (phase == SlideCommitPhase.ERROR) dangerColor else handleColor.copy(alpha = 0.85f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.alpha(if (phase == SlideCommitPhase.IDLE) labelAlpha else 0f)
                )
            }

            // Dual translucent chevron hints on right (opacity .24 & .54)
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 18.dp)
                    .alpha(if (phase == SlideCommitPhase.IDLE) labelAlpha else 0f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChevronHint(color = handleColor.copy(alpha = 0.28f))
                ChevronHint(color = handleColor.copy(alpha = 0.62f))
            }

            // Expanding Capsule Fill (matches clipPath stretch inside SlideCommit)
            val capsuleWidthPx = if (phase == SlideCommitPhase.PENDING || phase == SlideCommitPhase.DONE) {
                innerPx
            } else {
                (gripPx + clampedX).coerceIn(gripPx, innerPx)
            }

            Box(
                modifier = Modifier
                    .padding(pad)
                    .width(with(density) { capsuleWidthPx.toDp() })
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = squashQ * swell
                        scaleY = swell / squashQ
                    }
                    .clip(RoundedCornerShape(gripRadius))
                    .background(capsuleBg),
                contentAlignment = Alignment.Center
            ) {
                when (phase) {
                    SlideCommitPhase.IDLE -> {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = capsuleFg,
                            modifier = Modifier
                                .size(24.dp)
                                .offset { IntOffset(((clampedX * 0.08f).roundToInt()), 0) }
                                .alpha(arrowAlpha.coerceAtLeast(0.45f))
                        )
                    }
                    SlideCommitPhase.PENDING -> {
                        Canvas(
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { rotationZ = spinAngle }
                        ) {
                            drawCircle(
                                color = capsuleFg.copy(alpha = 0.25f),
                                style = Stroke(width = 2.6.dp.toPx())
                            )
                            drawArc(
                                color = capsuleFg,
                                startAngle = -90f,
                                sweepAngle = 95f,
                                useCenter = false,
                                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                    SlideCommitPhase.DONE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (icon == Icons.Rounded.Close) Icons.Rounded.Close else Icons.Rounded.Check,
                                contentDescription = doneLabel,
                                tint = capsuleFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = doneLabel,
                                color = capsuleFg,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    SlideCommitPhase.ERROR -> {
                        Text(
                            text = errorLabel,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChevronHint(color: Color) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.25f, h * 0.16f)
            lineTo(w * 0.72f, h * 0.5f)
            lineTo(w * 0.25f, h * 0.84f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
