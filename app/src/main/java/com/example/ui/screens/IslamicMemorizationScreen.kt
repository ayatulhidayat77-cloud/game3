package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.IslamicContentBank
import com.example.domain.IslamicQuizItem
import com.example.domain.IslamicTopic
import com.example.domain.MemorizationEntry
import com.example.model.ChildProfileKey
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.ui.theme.SunnyAmberLight

private enum class IslamicMode {
    STUDY,
    QUIZ
}

@Composable
fun IslamicMemorizationScreen(
    activeProfile: ChildProfileKey,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onPlayClick: () -> Unit,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onPlayFanfare: () -> Unit,
    onAwardStars: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTopic by remember { mutableStateOf(IslamicTopic.NABI_25) }
    var mode by remember { mutableStateOf(IslamicMode.STUDY) }
    var memorizedIds by remember { mutableStateOf(setOf<String>()) }

    // Quiz local state
    var quizQuestions by remember { mutableStateOf<List<IslamicQuizItem>>(emptyList()) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var quizCorrectCount by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }
    var confettiCounter by remember { mutableIntStateOf(0) }

    fun startQuizFor(topic: IslamicTopic) {
        onPlayClick()
        onStopSpeech()
        val qs = IslamicContentBank.generateQuiz(topic, count = 5)
        quizQuestions = qs
        quizIndex = 0
        selectedOption = null
        isAnswered = false
        quizCorrectCount = 0
        quizFinished = false
        mode = IslamicMode.QUIZ
        qs.firstOrNull()?.let { onSpeak(it.speakText) }
    }

    val currentEntries = remember(selectedTopic) {
        IslamicContentBank.entriesFor(selectedTopic)
    }
    val topicMemorizedCount = remember(currentEntries, memorizedIds) {
        currentEntries.count { it.id in memorizedIds }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("islamic_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🕌 ${stringResource(R.string.islamic_title)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.islamic_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3 Topic Selector Pills (25 Nabi, Rukun Islam, Rukun Iman)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IslamicTopic.entries.forEach { topic ->
                    val selected = topic == selectedTopic
                    val bg by animateColorAsState(
                        targetValue = if (selected) topic.accentColor else MaterialTheme.colorScheme.surface,
                        label = "islamic_topic_bg"
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bg,
                        border = BorderStroke(
                            width = if (selected) 0.dp else 1.dp,
                            color = topic.accentColor.copy(alpha = 0.45f)
                        ),
                        shadowElevation = if (selected) 3.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onPlayClick()
                                onStopSpeech()
                                selectedTopic = topic
                                if (mode == IslamicMode.QUIZ) {
                                    startQuizFor(topic)
                                }
                            }
                            .testTag("islamic_tab_${topic.key}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = topic.emoji, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = topic.shortTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Study vs Quiz Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (mode == IslamicMode.STUDY) BrandIndigo else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, BrandIndigo.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onPlayClick()
                            onStopSpeech()
                            mode = IslamicMode.STUDY
                        }
                        .testTag("islamic_mode_study")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = if (mode == IslamicMode.STUDY) Color.White else BrandIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Belajar & Hafal",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (mode == IslamicMode.STUDY) Color.White else BrandIndigo
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (mode == IslamicMode.QUIZ) SunnyAmberDark else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, SunnyAmberDark.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { startQuizFor(selectedTopic) }
                        .testTag("islamic_mode_quiz")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Quiz,
                            contentDescription = null,
                            tint = if (mode == IslamicMode.QUIZ) Color.White else SunnyAmberDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kuis Hafalan",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (mode == IslamicMode.QUIZ) Color.White else SunnyAmberDark
                        )
                    }
                }
            }

            if (mode == IslamicMode.STUDY) {
                // Progress card + Read All button
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, selectedTopic.accentColor.copy(alpha = 0.35f)),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedTopic.emoji} ${selectedTopic.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tandai sudah hafal: $topicMemorizedCount / ${currentEntries.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = selectedTopic.accentColor
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onPlayClick()
                                    val allText = currentEntries.joinToString(". ") {
                                        "${it.orderNumber}, ${it.title}"
                                    }
                                    onSpeak("${selectedTopic.title}. $allText")
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("islamic_read_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Bacakan",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = {
                                if (currentEntries.isEmpty()) 0f
                                else (topicMemorizedCount.toFloat() / currentEntries.size).coerceIn(0f, 1f)
                            },
                            color = selectedTopic.accentColor,
                            trackColor = selectedTopic.accentColor.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(currentEntries, key = { it.id }) { entry ->
                        val isMemorized = entry.id in memorizedIds
                        MemorizationEntryCard(
                            entry = entry,
                            accentColor = selectedTopic.accentColor,
                            isMemorized = isMemorized,
                            onSpeakClick = {
                                onPlayClick()
                                onSpeak(entry.speakText)
                            },
                            onToggleMemorized = {
                                if (!isMemorized) {
                                    onPlayCorrect()
                                    memorizedIds = memorizedIds + entry.id
                                    val newCount = currentEntries.count { it.id in (memorizedIds + entry.id) }
                                    if (newCount == currentEntries.size) {
                                        confettiCounter++
                                        onPlayFanfare()
                                        onAwardStars(
                                            2,
                                            "MasyaAllah! ${activeProfile.displayName} menghafal semua ${selectedTopic.shortTitle} (+2 ⭐)"
                                        )
                                    }
                                } else {
                                    onPlayClick()
                                    memorizedIds = memorizedIds - entry.id
                                }
                            }
                        )
                    }
                }
            } else {
                // Quiz Mode
                IslamicQuizContent(
                    activeProfile = activeProfile,
                    topic = selectedTopic,
                    questions = quizQuestions,
                    currentIndex = quizIndex,
                    selectedOption = selectedOption,
                    isAnswered = isAnswered,
                    correctCount = quizCorrectCount,
                    isFinished = quizFinished,
                    onSpeak = onSpeak,
                    onSelectOption = { opt ->
                        if (isAnswered) return@IslamicQuizContent
                        val currentQ = quizQuestions.getOrNull(quizIndex) ?: return@IslamicQuizContent
                        selectedOption = opt
                        isAnswered = true
                        if (opt == currentQ.correctAnswer) {
                            quizCorrectCount++
                            confettiCounter++
                            onPlayCorrect()
                            onSpeak("MasyaAllah, benar sekali! ${currentQ.explanation}")
                        } else {
                            onPlayWrong()
                            onSpeak("Yuk ingat lagi ya! ${currentQ.explanation}")
                        }
                    },
                    onNext = {
                        onStopSpeech()
                        onPlayClick()
                        if (quizIndex < quizQuestions.lastIndex) {
                            quizIndex++
                            selectedOption = null
                            isAnswered = false
                            quizQuestions.getOrNull(quizIndex)?.let { onSpeak(it.speakText) }
                        } else {
                            quizFinished = true
                            confettiCounter++
                            onPlayFanfare()
                            val bonus = if (quizCorrectCount == quizQuestions.size && quizQuestions.isNotEmpty()) 2 else 0
                            val totalStars = (quizCorrectCount + bonus).coerceAtLeast(1)
                            onAwardStars(
                                totalStars,
                                "Kuis ${selectedTopic.shortTitle} selesai! +$totalStars ⭐ untuk ${activeProfile.displayName}"
                            )
                            onSpeak("Alhamdulillah ${activeProfile.displayName}! Kamu benar $quizCorrectCount dari ${quizQuestions.size} soal!")
                        }
                    },
                    onReplayQuiz = { startQuizFor(selectedTopic) },
                    onBackToStudy = {
                        onPlayClick()
                        onStopSpeech()
                        mode = IslamicMode.STUDY
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        ConfettiOverlay(triggerCount = confettiCounter)
    }
}

@Composable
private fun MemorizationEntryCard(
    entry: MemorizationEntry,
    accentColor: Color,
    isMemorized: Boolean,
    onSpeakClick: () -> Unit,
    onToggleMemorized: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMemorized) EmeraldGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isMemorized) 1.5.dp else 1.dp,
            color = if (isMemorized) EmeraldGreen else accentColor.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("islamic_entry_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(48.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = entry.badgeEmoji, fontSize = 18.sp)
                    Text(
                        text = "#${entry.orderNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
                Text(
                    text = entry.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onSpeakClick,
                    modifier = Modifier.testTag("islamic_speak_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Bacakan ${entry.title}",
                        tint = BrandIndigo
                    )
                }
                IconButton(
                    onClick = onToggleMemorized,
                    modifier = Modifier.testTag("islamic_check_${entry.id}")
                ) {
                    Icon(
                        imageVector = if (isMemorized) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = if (isMemorized) "Sudah hafal ${entry.title}" else "Tandai hafal ${entry.title}",
                        tint = if (isMemorized) EmeraldGreen else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
private fun IslamicQuizContent(
    activeProfile: ChildProfileKey,
    topic: IslamicTopic,
    questions: List<IslamicQuizItem>,
    currentIndex: Int,
    selectedOption: String?,
    isAnswered: Boolean,
    correctCount: Int,
    isFinished: Boolean,
    onSpeak: (String) -> Unit,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
    onReplayQuiz: () -> Unit,
    onBackToStudy: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isFinished) {
        val isPerfect = correctCount == questions.size && questions.isNotEmpty()
        LazyColumn(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = if (isPerfect) "🏆" else "🌟", fontSize = 54.sp)
                        Text(
                            text = if (isPerfect) "MasyaAllah Sempurna, ${activeProfile.displayName}!"
                            else "Hebat, ${activeProfile.displayName}!",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Benar $correctCount dari ${questions.size} soal ${topic.shortTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            color = topic.accentColor
                        )
                        Button(
                            onClick = onReplayQuiz,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = topic.accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("islamic_quiz_replay")
                        ) {
                            Icon(imageVector = Icons.Filled.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Main Kuis Lagi", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedButton(
                            onClick = onBackToStudy,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("islamic_quiz_back_study")
                        ) {
                            Text(text = "Kembali ke Daftar Hafalan", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
        return
    }

    val currentQ = questions.getOrNull(currentIndex) ?: return

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, topic.accentColor.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = topic.accentColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Soal ${currentIndex + 1} / ${questions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = topic.accentColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { onSpeak(currentQ.speakText) },
                            modifier = Modifier.testTag("islamic_quiz_speak")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_button),
                                tint = BrandIndigo
                            )
                        }
                    }

                    Text(
                        text = currentQ.question,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SunnyAmberLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = currentQ.clue,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = SunnyAmberDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        items(currentQ.options.withIndex().toList(), key = { it.index }) { (idx, option) ->
            val isCorrectOption = option == currentQ.correctAnswer
            val isChosen = option == selectedOption
            val containerColor = when {
                !isAnswered -> MaterialTheme.colorScheme.surface
                isCorrectOption -> EmeraldGreen
                isChosen -> CoralOrange
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val textColor = when {
                !isAnswered -> MaterialTheme.colorScheme.onSurface
                isCorrectOption || isChosen -> Color.White
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = containerColor,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (!isAnswered) topic.accentColor.copy(alpha = 0.35f) else Color.Transparent
                ),
                shadowElevation = if (!isAnswered) 2.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !isAnswered) { onSelectOption(option) }
                    .testTag("islamic_quiz_option_$idx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (!isAnswered) topic.accentColor.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (!isAnswered) topic.accentColor else Color.White
                            )
                        }
                    }
                    Text(
                        text = option,
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (isAnswered) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selectedOption == currentQ.correctAnswer) EmeraldGreen.copy(alpha = 0.14f) else SunnyAmberLight,
                    border = BorderStroke(
                        1.dp,
                        if (selectedOption == currentQ.correctAnswer) EmeraldGreen else SunnyAmber
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (selectedOption == currentQ.correctAnswer) "🎉 Benar Sekali!" else "💡 Yuk Ingat Bersama:",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selectedOption == currentQ.correctAnswer) EmeraldDark else SunnyAmberDark
                        )
                        Text(
                            text = currentQ.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = topic.accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("islamic_quiz_next")
                ) {
                    Text(
                        text = if (currentIndex < questions.lastIndex) "Soal Berikutnya" else "Lihat Hasil Kuis",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
