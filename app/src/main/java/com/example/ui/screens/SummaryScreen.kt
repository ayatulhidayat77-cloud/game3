package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChildProfileKey
import com.example.model.LearnerProgress
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.ui.theme.SunnyAmberLight
import com.example.viewmodel.QuizSessionState

@Composable
fun SummaryScreen(
    profile: ChildProfileKey,
    progress: LearnerProgress,
    quiz: QuizSessionState,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)

    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateIn = true }

    val trophyScale by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "trophy_scale"
    )

    val isPerfect = quiz.roundCorrectCount == quiz.totalQuestions && quiz.totalQuestions > 0
    val level = progress.levelInfo
    val levelProgress = if (level.nextLevelStars == null) {
        1f
    } else {
        val span = (level.nextLevelStars - level.currentMinStars).coerceAtLeast(1)
        ((progress.stars - level.currentMinStars).toFloat() / span).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SunnyAmberLight,
                        modifier = Modifier
                            .size(96.dp)
                            .scale(trophyScale)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isPerfect) "🏆" else if (quiz.roundCorrectCount >= 3) "🌟" else "💪",
                                fontSize = 48.sp
                            )
                        }
                    }

                    Text(
                        text = if (isPerfect) {
                            "Sempurna, ${profile.displayName}!"
                        } else if (quiz.roundCorrectCount >= 3) {
                            "Hebat Sekali, ${profile.displayName}!"
                        } else {
                            "Terus Semangat, ${profile.displayName}!"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "${quiz.world.symbol} ${quiz.world.worldName} selesai!",
                        style = MaterialTheme.typography.titleMedium,
                        color = quiz.world.darkColor
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryStatCard(
                            title = "Benar",
                            value = "${quiz.roundCorrectCount}/${quiz.totalQuestions}",
                            accent = EmeraldGreen,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            title = "Bintang Ronde",
                            value = "+${quiz.roundStarsEarned} ⭐",
                            accent = SunnyAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (isPerfect) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SunnyAmberLight,
                            border = BorderStroke(1.dp, SunnyAmber),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎉 Bonus Sempurna 5/5: +2 Bintang Tambahan!",
                                style = MaterialTheme.typography.labelLarge,
                                color = SunnyAmberDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Level Progress Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${level.emoji} ${level.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrandIndigo
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = SunnyAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${progress.stars}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                color = BrandIndigo,
                                trackColor = BrandIndigo.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = if (level.nextLevelStars != null) {
                                    "Kumpulkan ${level.nextLevelStars - progress.stars} bintang lagi untuk naik tingkat!"
                                } else {
                                    "Luar biasa! Kamu sudah mencapai tingkat tertinggi!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onPlayAgain,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = quiz.world.primaryColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("summary_play_again_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_play_again),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    OutlinedButton(
                        onClick = onBackHome,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("summary_home_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Home, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_back_home),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        ConfettiOverlay(triggerCount = quiz.celebrationCounter.coerceAtLeast(1))
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
