package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AgeTier
import com.example.model.LanguageChoice
import com.example.model.LearningWorld
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.VisualReasoningBox
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.SunnyAmber
import com.example.viewmodel.QuizSessionState
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    quiz: QuizSessionState,
    ageTier: AgeTier,
    activeLanguage: LanguageChoice,
    onBack: () -> Unit,
    onSelectLanguage: (LanguageChoice) -> Unit,
    onSpeakQuestion: (String) -> Unit,
    onSpeakInLanguage: (text: String, localeTag: String) -> Unit,
    onToggleReasoning: () -> Unit,
    onSelectOption: (String) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val question = quiz.currentQuestion ?: return
    val world = quiz.world

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(quiz.wrongShakeCounter) {
        if (quiz.wrongShakeCounter > 0) {
            val pattern = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
            pattern.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(42))
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Quiz Navigation & Progress Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("quiz_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                // 5 Progress Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(quiz.totalQuestions) { idx ->
                        val isCurrent = idx == quiz.currentIndex
                        val isDone = idx < quiz.currentIndex
                        val dotColor = when {
                            isDone -> EmeraldGreen
                            isCurrent -> world.primaryColor
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            shape = CircleShape,
                            color = dotColor,
                            modifier = Modifier.size(if (isCurrent) 14.dp else 10.dp)
                        ) {}
                    }
                }

                // Streak badge
                Surface(
                    shape = CircleShape,
                    color = if (quiz.currentStreak > 0) CoralOrange.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (quiz.currentStreak > 0) CoralOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${quiz.currentStreak}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (quiz.currentStreak > 0) CoralOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 6-Language Switcher Chips when inside Penalaran Bahasa
            if (world == LearningWorld.BAHASA) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageChoice.entries.forEach { lang ->
                        val selected = lang == activeLanguage
                        Surface(
                            shape = CircleShape,
                            color = if (selected) lang.accentColor else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) lang.accentColor else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectLanguage(lang) }
                                .testTag("quiz_lang_${lang.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = lang.flagEmoji, fontSize = 17.sp)
                                Text(
                                    text = lang.shortName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Question Card
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, world.primaryColor.copy(alpha = 0.30f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = world.primaryColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${world.symbol} ${question.tag}",
                                style = MaterialTheme.typography.labelMedium,
                                color = world.darkColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        IconButton(
                            onClick = { onSpeakQuestion(question.speakText) },
                            modifier = Modifier.testTag("speak_question_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_button),
                                tint = world.primaryColor
                            )
                        }
                    }

                    // Story / Context Text
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = question.story,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    // Main Question Prompt
                    val isMathPrompt = world != LearningWorld.BACA && world != LearningWorld.BAHASA
                    Text(
                        text = question.question,
                        style = if (isMathPrompt) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall,
                        color = world.darkColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )

                    // Toggle Reasoning Aid button (always open for Tunas and Penalaran Bahasa)
                    if (ageTier != AgeTier.TUNAS && world != LearningWorld.BAHASA) {
                        OutlinedButton(
                            onClick = onToggleReasoning,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SunnyAmber),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .height(48.dp)
                                .testTag("toggle_reasoning_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = SunnyAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (quiz.showReasoning) {
                                    stringResource(R.string.btn_hide_reasoning)
                                } else {
                                    stringResource(R.string.btn_show_reasoning)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = quiz.showReasoning || ageTier == AgeTier.TUNAS || world == LearningWorld.BAHASA,
                        enter = fadeIn() + expandVertically()
                    ) {
                        VisualReasoningBox(
                            visualAid = question.visualAid,
                            world = world,
                            onSpeakSyllable = onSpeakQuestion,
                            onSpeakInLanguage = onSpeakInLanguage
                        )
                    }
                }
            }

            // Answer Choices
            val isLongReadingText = question.options.any { it.length > 14 }
            if (isLongReadingText) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { idx, opt ->
                        AnswerOptionButton(
                            label = opt,
                            isSelected = quiz.selectedOption == opt,
                            isCorrectAnswer = opt == question.correctAnswer,
                            isAnswered = quiz.isAnswered,
                            accentColor = world.primaryColor,
                            onClick = { onSelectOption(opt) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("answer_option_$idx")
                        )
                    }
                }
            } else {
                val rows = question.options.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEachIndexed { rowIdx, rowOpts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowOpts.forEachIndexed { colIdx, opt ->
                                val idx = rowIdx * 2 + colIdx
                                AnswerOptionButton(
                                    label = opt,
                                    isSelected = quiz.selectedOption == opt,
                                    isCorrectAnswer = opt == question.correctAnswer,
                                    isAnswered = quiz.isAnswered,
                                    accentColor = world.primaryColor,
                                    onClick = { onSelectOption(opt) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("answer_option_$idx")
                                )
                            }
                        }
                    }
                }
            }

            // Feedback & Next Button
            AnimatedVisibility(
                visible = quiz.isAnswered,
                enter = fadeIn() + expandVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (quiz.isCorrect) EmeraldSoft else ErrorSoft,
                        border = BorderStroke(
                            1.5.dp,
                            if (quiz.isCorrect) EmeraldGreen else ErrorCoral
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (quiz.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                contentDescription = null,
                                tint = if (quiz.isCorrect) EmeraldGreen else ErrorCoral,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (quiz.isCorrect) "Hebat! Jawabanmu Benar (+1 ⭐)" else "Yuk Pelajari Cara Nalarnya!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (quiz.isCorrect) EmeraldDark else Color(0xFFB91C1C)
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1E293B)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandIndigo,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("next_question_button")
                    ) {
                        Text(
                            text = if (quiz.isLastQuestion) {
                                stringResource(R.string.btn_finish_round)
                            } else {
                                stringResource(R.string.btn_next_question)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Confetti shower when correct!
        ConfettiOverlay(triggerCount = quiz.celebrationCounter)
    }
}

@Composable
private fun AnswerOptionButton(
    label: String,
    isSelected: Boolean,
    isCorrectAnswer: Boolean,
    isAnswered: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isAnswered && isSelected && isCorrectAnswer) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "option_scale"
    )

    val containerColor = when {
        !isAnswered -> MaterialTheme.colorScheme.surface
        isCorrectAnswer -> EmeraldGreen
        isSelected -> ErrorCoral
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }

    val contentColor = when {
        !isAnswered -> MaterialTheme.colorScheme.onSurface
        isCorrectAnswer || isSelected -> Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val borderColor = when {
        !isAnswered -> accentColor.copy(alpha = 0.40f)
        isCorrectAnswer -> EmeraldDark
        isSelected -> Color(0xFFB91C1C)
        else -> MaterialTheme.colorScheme.outline
    }

    Button(
        onClick = onClick,
        enabled = !isAnswered,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor
        ),
        border = BorderStroke(2.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (!isAnswered) 3.dp else 0.dp),
        modifier = modifier
            .scale(scale)
            .height(if (label.length > 18) 68.dp else 62.dp)
    ) {
        Text(
            text = label,
            style = if (label.length > 18) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}
