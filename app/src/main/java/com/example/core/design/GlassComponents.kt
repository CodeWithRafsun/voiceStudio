package com.example.core.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CodeSunTheme

/**
 * Editorial dark/light ambient studio backdrop with a whisper-subtle neon green radial glow
 * near the top edge, keeping the surface ultra-minimal and never cluttered.
 */
@Composable
fun StudioBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = CodeSunTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundDeep)
            .drawBehind {
                val glowColor = if (colors.isDark) {
                    colors.accent.copy(alpha = 0.075f)
                } else {
                    colors.accent.copy(alpha = 0.06f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.04f),
                        radius = size.width * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.accentSecondary.copy(alpha = 0.035f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.42f),
                        radius = size.width * 0.65f
                    )
                )
            },
        content = content
    )
}

/**
 * Liquid Glass container inspired by iOS translucent capsules with crisp hairline borders
 * and graceful fallback on all Android API levels.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    highlighted: Boolean = false,
    padding: PaddingValues = PaddingValues(16.dp),
    backgroundColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = CodeSunTheme.colors
    val fill = backgroundColor ?: if (highlighted) {
        if (colors.isDark) colors.surfaceElevated else colors.surface
    } else {
        if (colors.isDark) colors.surface.copy(alpha = 0.88f) else colors.surface.copy(alpha = 0.94f)
    }
    val borderBrush = if (highlighted) {
        Brush.linearGradient(
            listOf(colors.accent.copy(alpha = 0.55f), colors.border, colors.accentSecondary.copy(alpha = 0.25f))
        )
    } else {
        Brush.linearGradient(
            listOf(
                if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                colors.border
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(BorderStroke(1.dp, borderBrush), shape)
            .padding(padding),
        content = content
    )
}

/**
 * Pressable Neon Green primary CTA button with tactile spring compression.
 */
@Composable
fun StudioPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val colors = CodeSunTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(colors.accent, colors.accentSecondary))
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            colors.textTertiary.copy(alpha = 0.25f),
                            colors.textTertiary.copy(alpha = 0.20f)
                        )
                    )
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = colors.onAccent.copy(alpha = 0.22f)),
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) colors.onAccent else colors.textTertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) colors.onAccent else colors.textTertiary
            )
        }
    }
}

/**
 * Secondary glass outlined action button meeting 48dp minimum touch targets.
 */
@Composable
fun StudioSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentTint: Boolean = false,
    testTag: String? = null
) {
    val colors = CodeSunTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sec_btn_scale"
    )
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (accentTint && enabled) colors.borderAccent else colors.border
    val contentColor = when {
        !enabled -> colors.textTertiary
        accentTint -> colors.accent
        else -> colors.textPrimary
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (accentTint && enabled) colors.accentSoft else colors.glassSurface)
            .border(1.dp, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = colors.accent.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    color: Color? = null
) {
    val colors = CodeSunTheme.colors
    val dotColor = color ?: if (active) colors.accent else colors.warning
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = dotColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = dotColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = CodeSunTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.weight(1f)) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier,
    paddingHorizontal: Dp = 0.dp
) {
    Box(
        modifier = modifier
            .padding(horizontal = paddingHorizontal)
            .height(1.dp)
            .background(CodeSunTheme.colors.border)
    )
}
