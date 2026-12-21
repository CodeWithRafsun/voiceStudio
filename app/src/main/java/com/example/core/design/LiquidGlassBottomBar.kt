package com.example.core.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.ui.theme.CodeSunTheme

enum class StudioDestination(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    VOICE_CLONE("voice_clone", Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq, "nav_voice_clone"),
    HISTORY("history", Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
    SETTINGS("settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
    HELP("help", Icons.Rounded.Help, Icons.Outlined.HelpOutline, "nav_help")
}

/**
 * Floating iOS-inspired Liquid Glass capsule navigation bar.
 * Explicitly applies WindowInsets.navigationBars padding so it never overlaps gesture/3-button bars.
 */
@Composable
fun LiquidGlassBottomBar(
    currentDestination: StudioDestination,
    onSelect: (StudioDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current
    val capsuleShape = RoundedCornerShape(32.dp)

    val glassBackground = if (colors.isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xE0141D17),
                Color(0xEC0B100D)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xEBFFFFFF),
                Color(0xF0F1F6F3)
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        listOf(
            if (colors.isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.10f),
            colors.accent.copy(alpha = 0.28f),
            if (colors.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 20.dp else 12.dp,
                    shape = capsuleShape,
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = colors.accent.copy(alpha = 0.16f)
                )
                .clip(capsuleShape)
                .background(glassBackground)
                .border(BorderStroke(1.dp, borderBrush), capsuleShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioDestination.entries.forEach { dest ->
                val selected = dest == currentDestination
                val label = when (dest) {
                    StudioDestination.HOME -> strings.navHome
                    StudioDestination.VOICE_CLONE -> strings.navClone
                    StudioDestination.HISTORY -> strings.navHistory
                    StudioDestination.SETTINGS -> strings.navSettings
                    StudioDestination.HELP -> strings.navHelp
                }
                GlassNavItem(
                    label = label,
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    selected = selected,
                    onClick = { onSelect(dest) },
                    testTag = dest.testTag,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = CodeSunTheme.colors
    val iconColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.textSecondary,
        label = "nav_icon_color"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_scale"
    )
    val pillWidth by animateDpAsState(
        targetValue = if (selected) 18.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_indicator"
    )
    val itemShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(itemShape)
            .background(if (selected) colors.accentSoft else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = colors.accent.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .height(54.dp)
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier
                    .size(21.dp)
                    .scale(scale)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = iconColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .width(pillWidth)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (selected) colors.accent else Color.Transparent)
            )
        }
    }
}
