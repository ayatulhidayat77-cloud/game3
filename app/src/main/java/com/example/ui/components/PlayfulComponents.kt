package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChildProfileKey
import com.example.model.LearningWorld
import com.example.model.VisualAid
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PlayfulPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.ui.theme.SunnyAmberLight
import com.example.ui.theme.VioletPurple
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun TopAppHeader(
    activeProfile: ChildProfileKey,
    stars: Int,
    isMuted: Boolean,
    onHomeClick: () -> Unit,
    onReportClick: () -> Unit,
    onMuteToggle: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand + Active Profile Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onHomeClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("header_brand_button")
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = activeProfile.accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = activeProfile.emoji, fontSize = 22.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandIndigo,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pemain: ${activeProfile.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Star pill + action icons (all >= 48.dp touch targets!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunnyAmberLight,
                    border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onReportClick)
                        .testTag("header_stars_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = SunnyAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stars.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = SunnyAmberDark
                        )
                    }
                }

                IconButton(
                    onClick = onReportClick,
                    modifier = Modifier.testTag("report_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = stringResource(R.string.cd_report_button),
                        tint = BrandIndigo
                    )
                }

                IconButton(
                    onClick = onMuteToggle,
                    modifier = Modifier.testTag("mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.cd_mute_toggle),
                        tint = if (isMuted) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldGreen
                    )
                }

                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.cd_sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualReasoningBox(
    visualAid: VisualAid,
    world: LearningWorld,
    onSpeakSyllable: (String) -> Unit,
    onSpeakInLanguage: (text: String, localeTag: String) -> Unit = { text, _ -> onSpeakSyllable(text) },
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = world.primaryColor.copy(alpha = 0.09f),
        border = BorderStroke(1.5.dp, world.primaryColor.copy(alpha = 0.30f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (visualAid) {
                is VisualAid.AdditionGroups -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EmojiGroupCard(
                            emoji = visualAid.emoji,
                            count = visualAid.leftCount,
                            accent = world.primaryColor,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.headlineMedium,
                            color = world.darkColor,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        EmojiGroupCard(
                            emoji = visualAid.emoji,
                            count = visualAid.rightCount,
                            accent = world.primaryColor,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    ReasoningHintFooter(visualAid.hint, world.darkColor)
                }

                is VisualAid.SubtractionCrossOut -> {
                    val remaining = (visualAid.startCount - visualAid.takeCount).coerceAtLeast(0)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, world.primaryColor.copy(alpha = 0.28f))
                    ) {
                        FlowRow(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(remaining) {
                                Text(text = visualAid.emoji, fontSize = 30.sp)
                            }
                            repeat(visualAid.takeCount) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = visualAid.emoji,
                                        fontSize = 30.sp,
                                        modifier = Modifier.alpha(0.32f)
                                    )
                                    Text(
                                        text = "✕",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }
                    ReasoningHintFooter(visualAid.hint, world.darkColor)
                }

                is VisualAid.MultiplicationGroups -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(visualAid.groups) { idx ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, world.primaryColor.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Kotak ${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = world.darkColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = visualAid.emoji.repeat(visualAid.perGroup),
                                        fontSize = 24.sp
                                    )
                                }
                            }
                        }
                    }
                    ReasoningHintFooter(visualAid.hint, world.darkColor)
                }

                is VisualAid.DivisionPlates -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(visualAid.plates) { idx ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, world.primaryColor.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Piring ${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = world.darkColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = visualAid.emoji.repeat(visualAid.perPlate),
                                        fontSize = 24.sp
                                    )
                                }
                            }
                        }
                    }
                    ReasoningHintFooter(visualAid.hint, world.darkColor)
                }

                is VisualAid.SyllableCards -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        visualAid.syllables.forEachIndexed { index, syl ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 3.dp,
                                border = BorderStroke(2.dp, PlayfulPink.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onSpeakSyllable(syl) }
                                    .testTag("syllable_card_$index")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = syl,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = world.darkColor
                                    )
                                    Text(
                                        text = "🔊 ketuk",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    ReasoningHintFooter(visualAid.hint, world.darkColor)
                }

                is VisualAid.LanguageCard -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(2.dp, visualAid.language.accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                onSpeakInLanguage(visualAid.speakPhrase, visualAid.language.localeTag)
                            }
                            .testTag("language_pronounce_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = visualAid.language.accentColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${visualAid.language.flagEmoji} ${visualAid.language.displayName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = visualAid.language.accentColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            Text(
                                text = "${visualAid.emoji}  ${visualAid.nativeExpression}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            if (!visualAid.readingGuide.isNullOrBlank()) {
                                Text(
                                    text = visualAid.readingGuide,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = visualAid.language.accentColor,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = BrandIndigo.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = BrandIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Ketuk untuk dengar pengucapan",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandIndigo
                                    )
                                }
                            }
                        }
                    }
                    ReasoningHintFooter(visualAid.clueTip, world.darkColor)
                }

                is VisualAid.ReasoningSteps -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = SunnyAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = visualAid.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = world.darkColor
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        visualAid.steps.forEachIndexed { idx, step ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${idx + 1}. $step",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmojiGroupCard(
    emoji: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        FlowRow(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(count) {
                Text(text = emoji, fontSize = 28.sp)
            }
        }
    }
}

@Composable
private fun ReasoningHintFooter(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = color,
        textAlign = TextAlign.Center
    )
}

private data class ConfettiPiece(
    val xFraction: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val phase: Float,
    val spin: Float
)

@Composable
fun ConfettiOverlay(
    triggerCount: Int,
    modifier: Modifier = Modifier
) {
    if (triggerCount <= 0) return

    val pieces = remember(triggerCount) {
        val colors = listOf(SunnyAmber, PlayfulPink, EmeraldGreen, SkyBlue, VioletPurple, CoralOrange)
        List(44) {
            ConfettiPiece(
                xFraction = Random.nextFloat(),
                speed = 0.7f + Random.nextFloat() * 0.8f,
                sizeDp = 7f + Random.nextFloat() * 7f,
                color = colors.random(),
                phase = Random.nextFloat() * 6.28f,
                spin = (Random.nextFloat() - 0.5f) * 360f
            )
        }
    }

    val progress = remember(triggerCount) { Animatable(0f) }
    LaunchedEffect(triggerCount) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1600, easing = LinearEasing)
        )
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = (1f - t).coerceIn(0f, 1f)
            pieces.forEach { p ->
                val x = size.width * p.xFraction + sin(t * 10f + p.phase) * 28f
                val y = -30f + t * size.height * p.speed * 1.15f
                val s = p.sizeDp.dp.toPx()
                rotate(degrees = p.spin * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - s / 2f, y - s / 2f),
                        size = Size(s, s * 1.45f)
                    )
                }
            }
        }
    }
}
