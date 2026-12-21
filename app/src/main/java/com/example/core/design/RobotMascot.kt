package com.example.core.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CodeSunTheme
import kotlin.math.PI
import kotlin.math.sin

enum class RobotMood {
    IDLE,
    THINKING,
    SPEAKING,
    HAPPY,
    ERROR,
    RECORDING
}

/**
 * Lightweight vector bouncing AI Robot Mascot for CodeSun Voice Studio.
 * Reacts smoothly to idle, synthesis thinking, playback audio waves, recording pulse,
 * success celebration, and error state without heavy 3D rendering.
 */
@Composable
fun CodeSunRobotMascot(
    mood: RobotMood = RobotMood.IDLE,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = CodeSunTheme.colors
    val infinite = rememberInfiniteTransition(label = "robot_anim")

    val bounceSpeed = when (mood) {
        RobotMood.HAPPY -> 420
        RobotMood.THINKING -> 650
        RobotMood.SPEAKING, RobotMood.RECORDING -> 520
        RobotMood.ERROR -> 320
        RobotMood.IDLE -> 1500
    }

    val bounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(bounceSpeed, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_bounce"
    )

    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "robot_wave"
    )

    val pulse by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_pulse"
    )

    val accentColor = when (mood) {
        RobotMood.ERROR -> Color(0xFFFF5C6C)
        RobotMood.RECORDING -> Color(0xFFFF5C6C)
        else -> colors.accent
    }
    val secondaryAccent = when (mood) {
        RobotMood.ERROR, RobotMood.RECORDING -> Color(0xFFFF8F9B)
        else -> colors.accentSecondary
    }
    val headFillTop = if (colors.isDark) Color(0xFF1B2820) else Color(0xFFE7F2EB)
    val headFillBottom = if (colors.isDark) Color(0xFF0E1611) else Color(0xFFD0E2D7)
    val visorColor = Color(0xFF050807)

    val moodDescription = when (mood) {
        RobotMood.IDLE -> "CodeSun voice assistant ready"
        RobotMood.THINKING -> "Generating voice audio"
        RobotMood.SPEAKING -> "Playing generated voice"
        RobotMood.HAPPY -> "Voice ready"
        RobotMood.ERROR -> "Audio generation encountered an issue"
        RobotMood.RECORDING -> "Recording microphone audio"
    }

    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = moodDescription }
            .then(clickableMod)
    ) {
        val w = this.size.width
        val h = this.size.height
        val yOffset = when (mood) {
            RobotMood.HAPPY -> -h * 0.08f * bounce
            RobotMood.ERROR -> 0f
            RobotMood.THINKING -> -h * 0.035f * bounce
            else -> -h * 0.045f * bounce
        }
        val tiltDegrees = when (mood) {
            RobotMood.ERROR -> (bounce - 0.5f) * 14f
            RobotMood.HAPPY -> (bounce - 0.5f) * 6f
            else -> 0f
        }

        // Soft floor shadow
        drawOval(
            color = accentColor.copy(alpha = 0.14f + 0.08f * (1f - bounce)),
            topLeft = Offset(w * 0.24f, h * 0.87f),
            size = Size(w * 0.52f, h * 0.09f)
        )

        // Outer subtle aura ring for speaking / thinking / recording
        if (mood == RobotMood.SPEAKING || mood == RobotMood.RECORDING || mood == RobotMood.THINKING) {
            drawCircle(
                color = accentColor.copy(alpha = 0.18f * pulse),
                radius = w * (0.43f + 0.06f * pulse),
                center = Offset(w * 0.5f, h * 0.52f + yOffset)
            )
        }

        rotate(degrees = tiltDegrees, pivot = Offset(w * 0.5f, h * 0.52f + yOffset)) {
            // Antenna stem
            val antTopY = h * 0.12f + yOffset
            val headTopY = h * 0.26f + yOffset
            drawLine(
                color = accentColor.copy(alpha = 0.7f),
                start = Offset(w * 0.5f, headTopY),
                end = Offset(w * 0.5f, antTopY + h * 0.04f),
                strokeWidth = w * 0.042f,
                cap = StrokeCap.Round
            )
            // Antenna orb
            drawCircle(
                color = accentColor,
                radius = w * (0.055f + if (mood == RobotMood.THINKING || mood == RobotMood.RECORDING) 0.015f * pulse else 0f),
                center = Offset(w * 0.5f, antTopY + h * 0.01f)
            )

            // Side headphone / ear capsules
            val earWidth = w * 0.09f
            val earHeight = h * 0.22f
            val earY = h * 0.42f + yOffset
            drawRoundRect(
                color = secondaryAccent,
                topLeft = Offset(w * 0.09f, earY),
                size = Size(earWidth, earHeight),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            drawRoundRect(
                color = secondaryAccent,
                topLeft = Offset(w * 0.82f, earY),
                size = Size(earWidth, earHeight),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )

            // Robot head body
            val headLeft = w * 0.16f
            val headWidth = w * 0.68f
            val headHeight = h * 0.52f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(headFillTop, headFillBottom),
                    startY = headTopY,
                    endY = headTopY + headHeight
                ),
                topLeft = Offset(headLeft, headTopY),
                size = Size(headWidth, headHeight),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
            )
            // Hairline neon rim
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(accentColor.copy(alpha = 0.72f), Color.White.copy(alpha = 0.18f), secondaryAccent.copy(alpha = 0.45f))
                ),
                topLeft = Offset(headLeft, headTopY),
                size = Size(headWidth, headHeight),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                style = Stroke(width = w * 0.025f)
            )

            // Dark visor screen
            val visorLeft = w * 0.23f
            val visorTop = h * 0.36f + yOffset
            val visorW = w * 0.54f
            val visorH = h * 0.30f
            drawRoundRect(
                color = visorColor,
                topLeft = Offset(visorLeft, visorTop),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )

            // Expression inside visor
            when (mood) {
                RobotMood.SPEAKING, RobotMood.RECORDING -> {
                    val bars = 5
                    val barAreaW = visorW * 0.72f
                    val startX = visorLeft + (visorW - barAreaW) / 2f
                    val step = barAreaW / (bars - 1)
                    val centerY = visorTop + visorH / 2f
                    for (i in 0 until bars) {
                        val amp = 0.28f + 0.65f * ((sin(wavePhase + i * 1.1f) + 1f) / 2f)
                        val barH = visorH * 0.68f * amp
                        val x = startX + i * step
                        drawLine(
                            color = accentColor,
                            start = Offset(x, centerY - barH / 2f),
                            end = Offset(x, centerY + barH / 2f),
                            strokeWidth = w * 0.048f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                RobotMood.THINKING -> {
                    val centerY = visorTop + visorH * 0.5f
                    for (i in 0 until 3) {
                        val dotX = visorLeft + visorW * (0.28f + i * 0.22f)
                        val lift = sin(wavePhase + i * 1.2f) * visorH * 0.15f
                        drawCircle(
                            color = accentColor.copy(alpha = 0.55f + 0.45f * ((sin(wavePhase + i) + 1f) / 2f)),
                            radius = w * 0.045f,
                            center = Offset(dotX, centerY + lift)
                        )
                    }
                }
                RobotMood.HAPPY -> {
                    // Smiling curved eyes
                    val eyeY = visorTop + visorH * 0.46f
                    val leftX = visorLeft + visorW * 0.30f
                    val rightX = visorLeft + visorW * 0.70f
                    val r = visorW * 0.10f
                    drawArc(
                        color = accentColor,
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(leftX - r, eyeY - r * 0.7f),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(rightX - r, eyeY - r * 0.7f),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
                    )
                    // Cheerful smile
                    drawArc(
                        color = accentColor,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(visorLeft + visorW * 0.36f, visorTop + visorH * 0.50f),
                        size = Size(visorW * 0.28f, visorH * 0.30f),
                        style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
                    )
                }
                RobotMood.ERROR -> {
                    // Cross eyes
                    val eyeY = visorTop + visorH * 0.48f
                    val d = w * 0.045f
                    val lx = visorLeft + visorW * 0.30f
                    val rx = visorLeft + visorW * 0.70f
                    val stroke = w * 0.036f
                    drawLine(accentColor, Offset(lx - d, eyeY - d), Offset(lx + d, eyeY + d), stroke, StrokeCap.Round)
                    drawLine(accentColor, Offset(lx + d, eyeY - d), Offset(lx - d, eyeY + d), stroke, StrokeCap.Round)
                    drawLine(accentColor, Offset(rx - d, eyeY - d), Offset(rx + d, eyeY + d), stroke, StrokeCap.Round)
                    drawLine(accentColor, Offset(rx + d, eyeY - d), Offset(rx - d, eyeY + d), stroke, StrokeCap.Round)
                }
                RobotMood.IDLE -> {
                    // Glowing rounded pill eyes with gentle blink-like breath
                    val eyeH = visorH * (0.40f + 0.04f * bounce)
                    val eyeW = visorW * 0.13f
                    val eyeY = visorTop + (visorH - eyeH) * 0.46f
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(visorLeft + visorW * 0.24f, eyeY),
                        size = Size(eyeW, eyeH),
                        cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
                    )
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(visorLeft + visorW * 0.63f, eyeY),
                        size = Size(eyeW, eyeH),
                        cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
                    )
                    // Subtle micro smile
                    drawLine(
                        color = accentColor.copy(alpha = 0.65f),
                        start = Offset(visorLeft + visorW * 0.44f, visorTop + visorH * 0.76f),
                        end = Offset(visorLeft + visorW * 0.56f, visorTop + visorH * 0.76f),
                        strokeWidth = w * 0.025f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
