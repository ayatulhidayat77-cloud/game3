package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.QuestionGenerator
import com.example.model.AgeTier
import com.example.model.ArcadeFilter
import com.example.model.ArcadePrompt
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PlayfulPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VioletPurple
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingBalloon(
    val id: Long,
    val label: String,
    val isCorrect: Boolean,
    val color: Color,
    var xFraction: Float,
    var yFraction: Float,
    val speedY: Float,
    val swayAmp: Float,
    val swayPhase: Float,
    val radiusFraction: Float
)

private data class BurstParticle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    var life: Float,
    val radius: Float
)

private data class ScoreFloater(
    val text: String,
    val color: Color,
    var x: Float,
    var y: Float,
    var life: Float
)

@Composable
fun BalloonArcadeScreen(
    ageTier: AgeTier,
    arcadeBest: Int,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPopSound: () -> Unit,
    onWrongSound: () -> Unit,
    onFanfare: () -> Unit,
    onArcadeFinished: (score: Int, correctPops: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val balloonPalette = remember {
        listOf(PlayfulPink, SkyBlue, EmeraldGreen, VioletPurple, CoralOrange, SunnyAmber)
    }

    var selectedFilter by remember { mutableStateOf(ArcadeFilter.ALL) }
    var prompt by remember { mutableStateOf(QuestionGenerator.generateArcadePrompt(ArcadeFilter.ALL, ageTier)) }
    var score by remember { mutableIntStateOf(0) }
    var correctPops by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(1) }
    var timeLeftSec by remember { mutableFloatStateOf(45f) }
    var isPaused by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var celebrationTrigger by remember { mutableIntStateOf(0) }

    val balloons = remember { mutableStateListOf<FloatingBalloon>() }
    val particles = remember { mutableStateListOf<BurstParticle>() }
    val floaters = remember { mutableStateListOf<ScoreFloater>() }
    var nextId by remember { mutableLongStateOf(1L) }

    fun spawnWave(currentPrompt: ArcadePrompt) {
        balloons.clear()
        val labels = (listOf(currentPrompt.correctLabel) + currentPrompt.distractors.take(3)).shuffled()
        val laneCenters = listOf(0.18f, 0.40f, 0.62f, 0.82f)
        val colors = balloonPalette.shuffled()
        labels.forEachIndexed { idx, label ->
            val lane = laneCenters[idx % laneCenters.size] + (Random.nextFloat() - 0.5f) * 0.06f
            balloons.add(
                FloatingBalloon(
                    id = nextId++,
                    label = label,
                    isCorrect = label == currentPrompt.correctLabel,
                    color = colors[idx % colors.size],
                    xFraction = lane.coerceIn(0.14f, 0.86f),
                    yFraction = 0.92f + idx * 0.14f + Random.nextFloat() * 0.08f,
                    speedY = 0.13f + Random.nextFloat() * 0.055f,
                    swayAmp = 0.025f + Random.nextFloat() * 0.02f,
                    swayPhase = Random.nextFloat() * 6.28f,
                    radiusFraction = if (label.length > 4) 0.115f else 0.105f
                )
            )
        }
    }

    fun startNewRound(filter: ArcadeFilter) {
        selectedFilter = filter
        score = 0
        correctPops = 0
        combo = 1
        timeLeftSec = 45f
        isPaused = false
        isFinished = false
        particles.clear()
        floaters.clear()
        val p = QuestionGenerator.generateArcadePrompt(filter, ageTier)
        prompt = p
        spawnWave(p)
        onSpeak(p.speakText)
    }

    LaunchedEffect(Unit) {
        spawnWave(prompt)
        onSpeak(prompt.speakText)
    }

    // 60fps animation & countdown loop
    LaunchedEffect(isPaused, isFinished) {
        if (isPaused || isFinished) return@LaunchedEffect
        var lastNanos = 0L
        while (!isPaused && !isFinished) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastNanos = now

                timeLeftSec = (timeLeftSec - dt).coerceAtLeast(0f)
                if (timeLeftSec <= 0f && !isFinished) {
                    isFinished = true
                    celebrationTrigger++
                    onFanfare()
                    onArcadeFinished(score, correctPops)
                }

                // Move balloons upward and recycle if off-top
                balloons.forEach { b ->
                    b.yFraction -= b.speedY * dt
                    if (b.yFraction < -0.16f) {
                        b.yFraction = 1.12f
                        b.xFraction = (0.16f + Random.nextFloat() * 0.68f)
                    }
                }

                // Update burst particles
                val pIter = particles.listIterator()
                while (pIter.hasNext()) {
                    val p = pIter.next()
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.life -= dt * 1.9f
                    if (p.life <= 0f) pIter.remove()
                }

                // Update floating text popups
                val fIter = floaters.listIterator()
                while (fIter.hasNext()) {
                    val f = fIter.next()
                    f.y -= 95f * dt
                    f.life -= dt * 1.35f
                    if (f.life <= 0f) fIter.remove()
                }

                frameTick = now
            }
        }
    }

    val density = LocalDensity.current
    val textPaint = remember(density) {
        Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(120, 0, 0, 0))
        }
    }
    val floaterPaint = remember(density) {
        Paint().apply {
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = with(density) { 20.sp.toPx() }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("arcade_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArcadeBadge("⏱ ${timeLeftSec.toInt()}d", if (timeLeftSec <= 10f) Color(0xFFDC2626) else BrandIndigo)
                    ArcadeBadge("⭐ $score", SunnyAmber)
                    ArcadeBadge("x$combo", EmeraldGreen)
                }

                Row {
                    IconButton(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier.testTag("arcade_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (isPaused) "Lanjutkan game" else "Jeda game",
                            tint = BrandIndigo
                        )
                    }
                    IconButton(
                        onClick = { startNewRound(selectedFilter) },
                        modifier = Modifier.testTag("arcade_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = "Mulai ulang game",
                            tint = CoralOrange
                        )
                    }
                }
            }

            // Subject Filter Chips (min 48.dp touch height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArcadeFilter.entries.forEach { filter ->
                    val selected = filter == selectedFilter
                    Surface(
                        shape = CircleShape,
                        color = if (selected) BrandIndigo else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) BrandIndigo else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { startNewRound(filter) }
                            .testTag("arcade_filter_${filter.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Current Prompt Banner with Speaker Button
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, prompt.world.primaryColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${prompt.world.symbol} Pecahkan balon yang benar:",
                            style = MaterialTheme.typography.labelMedium,
                            color = prompt.world.darkColor
                        )
                        Text(
                            text = prompt.promptText,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { onSpeak(prompt.speakText) },
                        modifier = Modifier.testTag("arcade_speak_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_button),
                            tint = prompt.world.primaryColor
                        )
                    }
                }
            }

            // Interactive Sky Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF7DD3FC),
                                Color(0xFFBAE6FD),
                                Color(0xFFE0F2FE)
                            )
                        )
                    )
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(isPaused, isFinished) {
                        detectTapGestures { tapOffset ->
                            if (isPaused || isFinished || canvasSize.width == 0) return@detectTapGestures
                            val w = canvasSize.width.toFloat()
                            val h = canvasSize.height.toFloat()
                            val tSec = frameTick / 1_000_000_000f

                            // Hit test top-most balloon
                            val hit = balloons.lastOrNull { b ->
                                val swayX = sin(tSec * 2.4f + b.swayPhase) * b.swayAmp * w
                                val cx = b.xFraction * w + swayX
                                val cy = b.yFraction * h
                                val rx = (w * b.radiusFraction).coerceIn(48f, 118f)
                                val ry = rx * 1.18f
                                hypot((tapOffset.x - cx) / rx, (tapOffset.y - cy) / ry) <= 1.2f
                            } ?: return@detectTapGestures

                            val swayX = sin(tSec * 2.4f + hit.swayPhase) * hit.swayAmp * w
                            val bx = hit.xFraction * w + swayX
                            val by = hit.yFraction * h

                            // Burst particles
                            repeat(14) { i ->
                                val angle = (i / 14f) * 6.283f + Random.nextFloat() * 0.3f
                                val speed = 120f + Random.nextFloat() * 220f
                                particles.add(
                                    BurstParticle(
                                        x = bx,
                                        y = by,
                                        vx = cos(angle) * speed,
                                        vy = sin(angle) * speed,
                                        color = hit.color,
                                        life = 1f,
                                        radius = 6f + Random.nextFloat() * 7f
                                    )
                                )
                            }

                            if (hit.isCorrect) {
                                onPopSound()
                                val gained = 10 * combo
                                score += gained
                                correctPops++
                                floaters.add(
                                    ScoreFloater(
                                        text = if (combo > 1) "+$gained (x$combo!)" else "+$gained",
                                        color = Color(0xFF047857),
                                        x = bx,
                                        y = by,
                                        life = 1f
                                    )
                                )
                                combo = (combo + 1).coerceAtMost(5)
                                val nextPrompt = QuestionGenerator.generateArcadePrompt(selectedFilter, ageTier)
                                prompt = nextPrompt
                                spawnWave(nextPrompt)
                                onSpeak(nextPrompt.speakText)
                            } else {
                                onWrongSound()
                                combo = 1
                                balloons.remove(hit)
                                floaters.add(
                                    ScoreFloater(
                                        text = "Coba lagi!",
                                        color = Color(0xFFDC2626),
                                        x = bx,
                                        y = by,
                                        life = 1f
                                    )
                                )
                            }
                        }
                    }
                    .testTag("balloon_arcade_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val tSec = frameTick / 1_000_000_000f

                    // Decorative drifting clouds
                    for (i in 0..3) {
                        val cloudX = ((size.width * (0.15f + i * 0.28f) + tSec * (14f + i * 4f)) % (size.width + 180f)) - 90f
                        val cloudY = size.height * (0.12f + (i % 2) * 0.16f)
                        val cloudColor = Color.White.copy(alpha = 0.65f)
                        drawCircle(cloudColor, radius = 34f, center = Offset(cloudX, cloudY))
                        drawCircle(cloudColor, radius = 44f, center = Offset(cloudX + 34f, cloudY - 8f))
                        drawCircle(cloudColor, radius = 32f, center = Offset(cloudX + 68f, cloudY))
                    }

                    // Draw floating balloons
                    balloons.forEach { b ->
                        val swayX = sin(tSec * 2.4f + b.swayPhase) * b.swayAmp * size.width
                        val cx = b.xFraction * size.width + swayX
                        val cy = b.yFraction * size.height
                        val rx = (size.width * b.radiusFraction).coerceIn(48f, 118f)
                        val ry = rx * 1.18f

                        // Wavy string
                        val stringPath = Path().apply {
                            moveTo(cx, cy + ry)
                            quadraticTo(
                                cx + sin(tSec * 4f + b.swayPhase) * 14f,
                                cy + ry + 32f,
                                cx - sin(tSec * 3f + b.swayPhase) * 10f,
                                cy + ry + 64f
                            )
                        }
                        drawPath(
                            path = stringPath,
                            color = Color(0xFF475569).copy(alpha = 0.65f),
                            style = Stroke(width = 3f)
                        )

                        // Balloon knot
                        drawCircle(
                            color = b.color,
                            radius = 7f,
                            center = Offset(cx, cy + ry + 2f)
                        )

                        // Balloon body oval
                        drawOval(
                            color = b.color,
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )

                        // Glossy highlight
                        drawOval(
                            color = Color.White.copy(alpha = 0.36f),
                            topLeft = Offset(cx - rx * 0.58f, cy - ry * 0.62f),
                            size = Size(rx * 0.42f, ry * 0.62f)
                        )

                        // Answer label
                        textPaint.textSize = when {
                            b.label.length <= 3 -> rx * 0.68f
                            b.label.length <= 6 -> rx * 0.48f
                            else -> rx * 0.36f
                        }
                        val baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f
                        drawContext.canvas.nativeCanvas.drawText(b.label, cx, baseline, textPaint)
                    }

                    // Draw pop burst particles
                    particles.forEach { p ->
                        drawCircle(
                            color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                            radius = p.radius * p.life.coerceIn(0.2f, 1f),
                            center = Offset(p.x, p.y)
                        )
                    }

                    // Draw floating score popups
                    floaters.forEach { f ->
                        floaterPaint.color = android.graphics.Color.argb(
                            (f.life.coerceIn(0f, 1f) * 255).toInt(),
                            (f.color.red * 255).toInt(),
                            (f.color.green * 255).toInt(),
                            (f.color.blue * 255).toInt()
                        )
                        drawContext.canvas.nativeCanvas.drawText(f.text, f.x, f.y, floaterPaint)
                    }
                }

                // Pause Overlay
                if (isPaused && !isFinished) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = "⏸️ Dijeda", style = MaterialTheme.typography.headlineSmall)
                                Button(
                                    onClick = { isPaused = false },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Lanjutkan")
                                }
                            }
                        }
                    }
                }

                // Game Over Overlay
                if (isFinished) {
                    val bestNow = maxOf(arcadeBest, score)
                    val earnedStars = (correctPops / 2).coerceAtLeast(if (score >= 10) 1 else 0)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.50f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .padding(20.dp)
                                .widthIn(max = 380.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = "🎈🎉", fontSize = 44.sp)
                                Text(
                                    text = "Waktu Habis!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BrandIndigo
                                )
                                Text(
                                    text = "Skor Akhir: $score • Balon Benar: $correctPops",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SunnyAmber.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "🏆 Rekor: $bestNow   •   +$earnedStars ⭐",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { startNewRound(selectedFilter) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("arcade_replay_button")
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Main Lagi")
                                }
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("arcade_home_button")
                                ) {
                                    Icon(Icons.Filled.Home, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.btn_back_home))
                                }
                            }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(triggerCount = celebrationTrigger)
    }
}

@Composable
private fun ArcadeBadge(text: String, accent: Color) {
    Surface(
        shape = CircleShape,
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
