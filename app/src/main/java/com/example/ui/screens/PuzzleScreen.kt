package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChildProfileKey
import com.example.model.PuzzleDifficulty
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PlayfulPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.ui.theme.SunnyAmberLight
import com.example.ui.theme.TealAccent
import com.example.ui.theme.VioletPurple
import kotlinx.coroutines.delay

private enum class PuzzleTheme(
    val key: String,
    val label: String,
    val emoji: String
) {
    HERO_ART("hero", "Gambar Ali Dila Syifa", "🎨"),
    RAINBOW("rainbow", "Taman Pelangi", "🌈"),
    SPACE("space", "Angkasa Ceria", "🚀")
}

private val rainbowEmojis = listOf(
    "🍎", "🍌", "🍓", "🍇", "🍉", "🍊", "🍍", "🥝",
    "🌻", "🌷", "🦋", "🐝", "🌈", "☀️", "🎈", "🎁"
)
private val spaceEmojis = listOf(
    "🚀", "🪐", "🌙", "⭐", "☄️", "🛸", "🌍", "☀️",
    "🔭", "🛰️", "🌠", "👩‍🚀", "💫", "🌌", "⚡", "🏆"
)
private val tilePalette = listOf(
    EmeraldGreen, SkyBlue, VioletPurple, PlayfulPink,
    CoralOrange, TealAccent, BrandIndigo, SunnyAmberDark
)

private fun createShuffledTiles(gridSize: Int): List<Int> {
    val total = gridSize * gridSize
    val solved = (0 until total).toList()
    var candidate = solved.shuffled()
    var guard = 0
    while (candidate == solved && guard < 10) {
        candidate = solved.shuffled()
        guard++
    }
    if (candidate == solved && total >= 2) {
        val mutable = candidate.toMutableList()
        val tmp = mutable[0]
        mutable[0] = mutable[1]
        mutable[1] = tmp
        candidate = mutable
    }
    return candidate
}

@Composable
fun PuzzleScreen(
    activeProfile: ChildProfileKey,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayClick: () -> Unit,
    onPlayPop: () -> Unit,
    onPlayFanfare: () -> Unit,
    onAwardStars: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var difficulty by remember { mutableStateOf(PuzzleDifficulty.MUDAH) }
    var theme by remember { mutableStateOf(PuzzleTheme.HERO_ART) }
    var tiles by remember { mutableStateOf(createShuffledTiles(PuzzleDifficulty.MUDAH.gridSize)) }
    var selectedSlot by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isSolved by remember { mutableStateOf(false) }
    var showHintNumbers by remember { mutableStateOf(true) }
    var showPeekPreview by remember { mutableStateOf(false) }
    var confettiCounter by remember { mutableIntStateOf(0) }

    // Slice R.drawable.hero_ali_dila_syifa into square N x N ImageBitmaps when gridSize changes
    val heroTiles: List<ImageBitmap> = remember(difficulty.gridSize) {
        val raw = BitmapFactory.decodeResource(context.resources, R.drawable.hero_ali_dila_syifa)
        if (raw == null) {
            emptyList()
        } else {
            val side = minOf(raw.width, raw.height)
            val startX = (raw.width - side) / 2
            val startY = (raw.height - side) / 2
            val square = Bitmap.createBitmap(raw, startX, startY, side, side)
            val n = difficulty.gridSize
            val pieceSize = (side / n).coerceAtLeast(1)
            buildList {
                for (r in 0 until n) {
                    for (c in 0 until n) {
                        val piece = Bitmap.createBitmap(
                            square,
                            c * pieceSize,
                            r * pieceSize,
                            pieceSize,
                            pieceSize
                        )
                        add(piece.asImageBitmap())
                    }
                }
            }
        }
    }

    fun resetBoard(newDifficulty: PuzzleDifficulty = difficulty) {
        difficulty = newDifficulty
        tiles = createShuffledTiles(newDifficulty.gridSize)
        selectedSlot = null
        moves = 0
        elapsedSeconds = 0
        isSolved = false
        showPeekPreview = false
    }

    LaunchedEffect(difficulty, isSolved) {
        while (!isSolved) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val matchedCount = remember(tiles) {
        tiles.withIndex().count { (slotIdx, pieceId) -> slotIdx == pieceId }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            item {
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
                            modifier = Modifier.testTag("puzzle_back_button")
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
                            text = "🧩 ${stringResource(R.string.puzzle_title)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.puzzle_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Difficulty Selector (Mudah, Sedang, Sulit)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PuzzleDifficulty.entries.forEach { level ->
                        val selected = level == difficulty
                        val bg by animateColorAsState(
                            targetValue = if (selected) level.accentColor else MaterialTheme.colorScheme.surface,
                            label = "puzzle_diff_bg"
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(
                                width = if (selected) 0.dp else 1.dp,
                                color = level.accentColor.copy(alpha = 0.45f)
                            ),
                            shadowElevation = if (selected) 3.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onPlayClick()
                                    resetBoard(level)
                                }
                                .testTag("puzzle_diff_${level.key}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${level.emoji} ${level.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "+${level.starReward} ⭐",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color(0xFFFEF08A) else level.accentColor
                                )
                            }
                        }
                    }
                }
            }

            // Theme selector pills
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PuzzleTheme.entries.forEach { t ->
                        val selected = t == theme
                        Surface(
                            shape = CircleShape,
                            color = if (selected) BrandIndigo else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, BrandIndigo.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onPlayClick()
                                    theme = t
                                }
                                .testTag("puzzle_theme_${t.key}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = t.emoji, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = t.label.substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PuzzleStatBadge(
                        label = "Langkah",
                        value = "$moves",
                        color = SkyBlue,
                        modifier = Modifier.weight(1f)
                    )
                    PuzzleStatBadge(
                        label = "Waktu",
                        value = "${elapsedSeconds}d",
                        color = VioletPurple,
                        modifier = Modifier.weight(1f)
                    )
                    PuzzleStatBadge(
                        label = "Tepat",
                        value = "$matchedCount/${tiles.size}",
                        color = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Puzzle Board
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isSolved) EmeraldGreen else difficulty.accentColor.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .padding(10.dp)
                    ) {
                        if (showPeekPreview && theme == PuzzleTheme.HERO_ART) {
                            Image(
                                painter = painterResource(R.drawable.hero_ali_dila_syifa),
                                contentDescription = stringResource(R.string.cd_hero_illustration),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        } else {
                            val n = difficulty.gridSize
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (row in 0 until n) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        for (col in 0 until n) {
                                            val slotIdx = row * n + col
                                            val pieceId = if (showPeekPreview) slotIdx else tiles[slotIdx]
                                            val isSelected = selectedSlot == slotIdx
                                            val isInPlace = pieceId == slotIdx

                                            PuzzleTileCell(
                                                pieceId = pieceId,
                                                gridSize = n,
                                                theme = theme,
                                                heroBitmap = heroTiles.getOrNull(pieceId),
                                                isSelected = isSelected,
                                                isInPlace = isInPlace,
                                                showHintNumber = showHintNumbers || theme != PuzzleTheme.HERO_ART,
                                                onClick = {
                                                    if (isSolved || showPeekPreview) return@PuzzleTileCell
                                                    val firstSlot = selectedSlot
                                                    if (firstSlot == null) {
                                                        onPlayClick()
                                                        selectedSlot = slotIdx
                                                    } else if (firstSlot == slotIdx) {
                                                        onPlayClick()
                                                        selectedSlot = null
                                                    } else {
                                                        onPlayPop()
                                                        val updated = tiles.toMutableList()
                                                        val tmp = updated[firstSlot]
                                                        updated[firstSlot] = updated[slotIdx]
                                                        updated[slotIdx] = tmp
                                                        tiles = updated
                                                        selectedSlot = null
                                                        moves++

                                                        val solvedNow = updated.withIndex().all { (i, v) -> i == v }
                                                        if (solvedNow) {
                                                            isSolved = true
                                                            confettiCounter++
                                                            onPlayFanfare()
                                                            onAwardStars(
                                                                difficulty.starReward,
                                                                "Hore! ${activeProfile.displayName} menyelesaikan Puzzle ${difficulty.label} (+${difficulty.starReward} ⭐)"
                                                            )
                                                            onSpeak(
                                                                "Hebat sekali ${activeProfile.displayName}! Puzzle berhasil disusun dalam $moves langkah!"
                                                            )
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxSize()
                                                    .testTag("puzzle_tile_$slotIdx")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Solved Celebration Card
            if (isSolved) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = SunnyAmberLight),
                        border = BorderStroke(1.5.dp, SunnyAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "🎉 Puzzle Selesai, ${activeProfile.displayName}!",
                                style = MaterialTheme.typography.titleLarge,
                                color = SunnyAmberDark,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Selesai dalam $moves langkah (${elapsedSeconds} detik) • +${difficulty.starReward} Bintang!",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onPlayClick()
                                        resetBoard(difficulty)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("puzzle_play_again")
                                ) {
                                    Text("Main Lagi", style = MaterialTheme.typography.labelLarge)
                                }
                                val nextDifficulty = when (difficulty) {
                                    PuzzleDifficulty.MUDAH -> PuzzleDifficulty.SEDANG
                                    PuzzleDifficulty.SEDANG -> PuzzleDifficulty.SULIT
                                    PuzzleDifficulty.SULIT -> PuzzleDifficulty.MUDAH
                                }
                                Button(
                                    onClick = {
                                        onPlayClick()
                                        resetBoard(nextDifficulty)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = nextDifficulty.accentColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("puzzle_next_level")
                                ) {
                                    Text(
                                        text = if (difficulty == PuzzleDifficulty.SULIT) "Coba Mudah" else "Naik Tingkat",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Helpful Action Bar: Shuffle, Peek, Numbers Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlayClick()
                            resetBoard(difficulty)
                        },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_shuffle_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Acak", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = {
                            onPlayClick()
                            showPeekPreview = !showPeekPreview
                        },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_peek_button")
                    ) {
                        Icon(
                            imageVector = if (showPeekPreview) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showPeekPreview) "Tutup" else "Intip", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = {
                            onPlayClick()
                            showHintNumbers = !showHintNumbers
                        },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_numbers_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Numbers, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showHintNumbers) "Angka: On" else "Angka: Off", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item {
                Text(
                    text = "💡 Ketuk satu kotak lalu ketuk kotak lain untuk menukar posisinya hingga tersusun rapi!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        ConfettiOverlay(triggerCount = confettiCounter)
    }
}

@Composable
private fun PuzzleTileCell(
    pieceId: Int,
    gridSize: Int,
    theme: PuzzleTheme,
    heroBitmap: ImageBitmap?,
    isSelected: Boolean,
    isInPlace: Boolean,
    showHintNumber: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tile_scale"
    )
    val tileShape = RoundedCornerShape(if (gridSize >= 4) 10.dp else 14.dp)
    val borderColor = when {
        isSelected -> SunnyAmber
        isInPlace -> EmeraldGreen
        else -> Color.White.copy(alpha = 0.65f)
    }
    val borderWidth = if (isSelected) 3.5.dp else if (isInPlace) 2.dp else 1.dp

    Box(
        modifier = modifier
            .scale(scale)
            .clip(tileShape)
            .border(borderWidth, borderColor, tileShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            theme == PuzzleTheme.HERO_ART && heroBitmap != null -> {
                Image(
                    bitmap = heroBitmap,
                    contentDescription = "Potongan puzzle nomor ${pieceId + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                val baseColor = tilePalette[pieceId % tilePalette.size]
                val emoji = if (theme == PuzzleTheme.SPACE) {
                    spaceEmojis[pieceId % spaceEmojis.size]
                } else {
                    rainbowEmojis[pieceId % rainbowEmojis.size]
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(baseColor, baseColor.copy(alpha = 0.72f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = emoji,
                            fontSize = when (gridSize) {
                                2 -> 42.sp
                                3 -> 28.sp
                                else -> 20.sp
                            }
                        )
                        if (showHintNumber) {
                            Text(
                                text = "${pieceId + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Corner number hint badge for Hero Art theme
        if (theme == PuzzleTheme.HERO_ART && showHintNumber) {
            Surface(
                shape = CircleShape,
                color = if (isInPlace) EmeraldDark.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            ) {
                Text(
                    text = "${pieceId + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PuzzleStatBadge(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
