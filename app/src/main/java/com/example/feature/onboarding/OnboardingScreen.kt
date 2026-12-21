package com.example.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.design.CodeSunRobotMascot
import com.example.core.design.GlassPanel
import com.example.core.design.RobotMood
import com.example.core.design.StudioBackdrop
import com.example.core.design.StudioPrimaryButton
import com.example.core.i18n.LocalStrings
import com.example.ui.theme.CodeSunTheme
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun OnboardingScreen(
    onComplete: (
        primaryUse: String,
        preferredLanguage: String,
        preferredVoiceType: String,
        interestedFeatures: String,
        experienceLevel: String
    ) -> Unit
) {
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current

    val questions = remember(strings) {
        listOf(
            strings.onboardingQ1 to strings.onboardingQ1Opts,
            strings.onboardingQ2 to strings.onboardingQ2Opts,
            strings.onboardingQ3 to strings.onboardingQ3Opts,
            strings.onboardingQ4 to strings.onboardingQ4Opts,
            strings.onboardingQ5 to strings.onboardingQ5Opts
        )
    }

    // Step 0..4 = 5 questions, Step 5 = Welcome finale
    var step by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateListOf("", "", "", "", "") }
    val progress by animateFloatAsState(
        targetValue = (step + 1).toFloat() / (questions.size + 1).toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "onboard_progress"
    )

    StudioBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Back / Brand / Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step in 1..4) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.testTag("onboarding_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back,
                            tint = colors.textPrimary
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.codesun_voice_logo),
                            contentDescription = "CodeSun Voice Studio logo",
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CodeSun",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                    }
                }

                if (step < questions.size) {
                    TextButton(
                        onClick = { step = questions.size },
                        modifier = Modifier.testTag("onboarding_skip")
                    ) {
                        Text(
                            text = strings.skip,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated capsule progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.border)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.accent)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            AnimatedVisibility(visible = step < questions.size) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${step + 1} / ${questions.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = colors.accent
                    )
                    Text(
                        text = strings.noAccountBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }
            }

            // Animated step body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally { it / 3 * dir } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 3 * dir } + fadeOut())
                    },
                    label = "onboarding_step"
                ) { currentStep ->
                    if (currentStep < questions.size) {
                        val (questionText, options) = questions[currentStep]
                        val selectedOption = answers[currentStep]
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(top = 24.dp, bottom = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CodeSunRobotMascot(
                                    mood = if (selectedOption.isNotEmpty()) RobotMood.HAPPY else RobotMood.IDLE,
                                    size = 56.dp
                                )
                                Text(
                                    text = questionText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            options.forEachIndexed { idx, opt ->
                                val isSelected = selectedOption == opt
                                OnboardingOptionTile(
                                    text = opt,
                                    selected = isSelected,
                                    onClick = { answers[currentStep] = opt },
                                    testTag = "onboarding_opt_${currentStep}_$idx"
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    } else {
                        // Welcome Finale
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Surface(
                                    shape = RoundedCornerShape(32.dp),
                                    color = colors.surfaceElevated,
                                    border = BorderStroke(1.dp, colors.borderAccent),
                                    modifier = Modifier.size(128.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Image(
                                            painter = painterResource(id = R.drawable.codesun_voice_logo),
                                            contentDescription = "CodeSun Voice Studio",
                                            modifier = Modifier
                                                .size(92.dp)
                                                .clip(RoundedCornerShape(20.dp))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            CodeSunRobotMascot(mood = RobotMood.HAPPY, size = 76.dp)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = strings.onboardingWelcomeTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = strings.onboardingWelcomeSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            GlassPanel(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strings.onboardingPrivacyNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom primary CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 8.dp, bottom = 6.dp)
            ) {
                if (step < questions.size) {
                    val hasChoice = answers[step].isNotEmpty()
                    StudioPrimaryButton(
                        text = strings.next,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        enabled = true,
                        onClick = {
                            if (!hasChoice && questions[step].second.isNotEmpty()) {
                                // Gently accept default if user hits Continue immediately
                                answers[step] = questions[step].second.first()
                            }
                            step += 1
                        },
                        testTag = "onboarding_next",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    StudioPrimaryButton(
                        text = strings.onboardingEnterStudio,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            onComplete(
                                answers[0],
                                answers[1],
                                answers[2],
                                answers[3],
                                answers[4]
                            )
                        },
                        testTag = "onboarding_finish",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingOptionTile(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = CodeSunTheme.colors
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(shape)
            .background(if (selected) colors.accentSoft else colors.surface.copy(alpha = 0.85f))
            .border(
                BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) colors.accent else colors.border
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) colors.accent else colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) colors.accent else colors.border.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = colors.onAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
