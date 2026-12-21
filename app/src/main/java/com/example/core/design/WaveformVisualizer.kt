package com.example.core.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.theme.CodeSunTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Interactive waveform visualizer supporting playback scrubbing, live microphone amplitude bars,
 * and idle animated studio preview.
 */
@Composable
fun WaveformVisualizer(
    progress: Float,
    modifier: Modifier = Modifier,
    amplitudes: List<Float> = emptyList(),
    isPlaying: Boolean = false,
    barCount: Int = 38,
    activeColor: Color? = null,
    inactiveColor: Color? = null,
    onSeek: ((Float) -> Unit)? = null
) {
    val colors = CodeSunTheme.colors
    val active = activeColor ?: colors.accent
    val inactive = inactiveColor ?: colors.textTertiary.copy(alpha = 0.36f)

    val infinite = rememberInfiniteTransition(label = "waveform")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val seekModifier = if (onSeek != null) {
        Modifier
            .pointerInput(onSeek) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            }
            .pointerInput(onSeek) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            }
    } else Modifier

    Canvas(modifier = modifier.then(seekModifier)) {
        val totalW = size.width
        val totalH = size.height
        val spacing = totalW / barCount
        val barW = (spacing * 0.56f).coerceAtLeast(3f)
        val centerY = totalH / 2f

        for (i in 0 until barCount) {
            val fraction = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val baseAmp = if (amplitudes.isNotEmpty()) {
                val mappedIdx = ((fraction * (amplitudes.size - 1)).toInt()).coerceIn(0, amplitudes.lastIndex)
                amplitudes[mappedIdx].coerceIn(0.12f, 1f)
            } else {
                // Organic harmonic contour when no PCM peaks exist yet
                val wave = 0.32f + 0.52f * abs(sin(fraction * 7.4f + 0.6f))
                val envelope = 0.55f + 0.45f * sin(fraction * PI.toFloat())
                (wave * envelope).coerceIn(0.14f, 0.95f)
            }

            val dynamicBoost = if (isPlaying) {
                0.85f + 0.28f * ((sin(animPhase * 2f + i * 0.55f) + 1f) / 2f)
            } else 1f

            val barH = (totalH * baseAmp * dynamicBoost).coerceIn(totalH * 0.14f, totalH * 0.94f)
            val x = i * spacing + (spacing - barW) / 2f
            val y = centerY - barH / 2f
            val color = if (fraction <= progress) active else inactive

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

/**
 * Live scrolling microphone RMS level bar visualizer for voice recording.
 */
@Composable
fun LiveRecordingWaveform(
    levels: List<Float>,
    isRecording: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color? = null
) {
    val colors = CodeSunTheme.colors
    val active = barColor ?: if (isRecording) colors.accent else colors.textTertiary.copy(alpha = 0.4f)
    val barCount = 42

    Canvas(modifier = modifier) {
        val totalW = size.width
        val totalH = size.height
        val spacing = totalW / barCount
        val barW = (spacing * 0.54f).coerceAtLeast(3f)
        val centerY = totalH / 2f
        val padded = if (levels.size >= barCount) {
            levels.takeLast(barCount)
        } else {
            List(barCount - levels.size) { 0.08f } + levels
        }

        padded.forEachIndexed { idx, amp ->
            val clamped = amp.coerceIn(0.08f, 1f)
            val barH = (totalH * clamped).coerceAtLeast(6f)
            val x = idx * spacing + (spacing - barW) / 2f
            val alpha = if (isRecording) 0.45f + 0.55f * (idx.toFloat() / barCount) else 0.35f
            drawRoundRect(
                color = active.copy(alpha = alpha),
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}
