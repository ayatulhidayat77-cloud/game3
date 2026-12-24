package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AgeTier
import com.example.model.ChildProfileKey
import com.example.model.LanguageChoice
import com.example.model.LearnerProgress
import com.example.model.LearningWorld
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PlayfulPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealDark
import com.example.ui.theme.VioletDark
import com.example.ui.theme.VioletPurple

@Composable
fun HomeScreen(
    activeProfile: ChildProfileKey,
    activeAgeTier: AgeTier,
    activeLanguage: LanguageChoice,
    progress: LearnerProgress,
    customMaterialsCount: Int,
    onSelectProfile: (ChildProfileKey) -> Unit,
    onSelectAgeTier: (AgeTier) -> Unit,
    onSelectWorld: (LearningWorld) -> Unit,
    onSelectLanguage: (LanguageChoice) -> Unit,
    onOpenArcade: () -> Unit,
    onOpenIslamic: () -> Unit,
    onOpenPuzzle: () -> Unit,
    onOpenParentTeacher: () -> Unit,
    onPlayCustomMaterials: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Hero Card with Ali, Dila, Syifa Illustration & Profile Switcher
            item {
                HeroWelcomeCard(
                    activeProfile = activeProfile,
                    progress = progress,
                    onSelectProfile = onSelectProfile,
                    onOpenReport = onOpenReport
                )
            }

            // 2. Age Tier Selector (4-6, 7-9, 10-12 Tahun)
            item {
                AgeTierSection(
                    activeAgeTier = activeAgeTier,
                    onSelectAgeTier = onSelectAgeTier
                )
            }

            // 3. Six Learning Worlds Grid (Math, Reading & 4-Language Reasoning)
            item {
                LearningWorldsSection(
                    progress = progress,
                    onSelectWorld = onSelectWorld
                )
            }

            // 3b. Direct 4-Language Quick Selector Bar
            item {
                FourLanguagesQuickSection(
                    activeLanguage = activeLanguage,
                    onSelectLanguage = onSelectLanguage
                )
            }

            // 4. Special Menus: Hafalan Agama Islam & Puzzle Seru
            item {
                SpecialActivitiesSection(
                    onOpenIslamic = onOpenIslamic,
                    onOpenPuzzle = onOpenPuzzle
                )
            }

            // 5. Featured Balon Nalar Arcade Card
            item {
                BalloonArcadeBannerCard(
                    arcadeBest = progress.arcadeBest,
                    onOpenArcade = onOpenArcade
                )
            }

            // 6. Parent / Teacher Menu Card (Add Custom Materials)
            item {
                ParentTeacherBannerCard(
                    customMaterialsCount = customMaterialsCount,
                    onOpenParentTeacher = onOpenParentTeacher,
                    onPlayCustomMaterials = onPlayCustomMaterials
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HeroWelcomeCard(
    activeProfile: ChildProfileKey,
    progress: LearnerProgress,
    onSelectProfile: (ChildProfileKey) -> Unit,
    onOpenReport: () -> Unit
) {
    val level = progress.levelInfo
    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.hero_ali_dila_syifa),
                    contentDescription = stringResource(R.string.cd_hero_illustration),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.55f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Halo, ${activeProfile.displayName}! ${activeProfile.emoji}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "${level.emoji} ${level.title} • ${progress.stars} Bintang",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFEF08A)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenReport)
                            .testTag("hero_level_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = SunnyAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${progress.badges.count { it.unlocked }}/${progress.badges.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandIndigo
                            )
                        }
                    }
                }
            }

            // Profile Switcher Pills (Ali, Dila, Syifa)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Siapa yang bermain sekarang?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChildProfileKey.entries.forEach { profile ->
                        val selected = profile == activeProfile
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) profile.accentColor else MaterialTheme.colorScheme.surfaceVariant,
                            label = "profile_bg"
                        )
                        val textColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = if (selected) 3.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectProfile(profile) }
                                .testTag("profile_pill_${profile.key}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = profile.emoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = textColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgeTierSection(
    activeAgeTier: AgeTier,
    onSelectAgeTier: (AgeTier) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Pilih Tingkat Usia",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AgeTier.entries.forEach { tier ->
                val selected = tier == activeAgeTier
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) BrandIndigo else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) BrandIndigo else MaterialTheme.colorScheme.outline
                    ),
                    shadowElevation = if (selected) 4.dp else 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectAgeTier(tier) }
                        .testTag("age_tier_${tier.key}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = tier.emoji, fontSize = 24.sp)
                        Text(
                            text = tier.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tier.ageRange,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color(0xFFE0E7FF) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "${activeAgeTier.emoji} ${activeAgeTier.title} (${activeAgeTier.ageRange}): ${activeAgeTier.subtitle}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun LearningWorldsSection(
    progress: LearnerProgress,
    onSelectWorld: (LearningWorld) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Pilih Dunia Belajar",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 560.dp) 3 else 2
            val rows = LearningWorld.entries.chunked(columns)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowWorlds ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowWorlds.forEach { world ->
                            val stats = progress.statsFor(world)
                            LearningWorldCard(
                                world = world,
                                correctCount = stats.correct,
                                accuracyPercent = stats.accuracyPercent,
                                onClick = { onSelectWorld(world) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowWorlds.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningWorldCard(
    world: LearningWorld,
    correctCount: Int,
    accuracyPercent: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.5.dp, world.primaryColor.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("world_card_${world.key}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = world.primaryColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = world.symbol, fontSize = 24.sp)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = world.primaryColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = world.primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "$correctCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = world.darkColor
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = world.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = world.worldName,
                    style = MaterialTheme.typography.labelMedium,
                    color = world.darkColor,
                    maxLines = 1
                )
            }

            Text(
                text = world.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            LinearProgressIndicator(
                progress = { (accuracyPercent / 100f).coerceIn(0f, 1f) },
                color = world.primaryColor,
                trackColor = world.primaryColor.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Main 5 Soal",
                    style = MaterialTheme.typography.labelLarge,
                    color = world.darkColor
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = world.primaryColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun BalloonArcadeBannerCard(
    arcadeBest: Int,
    onOpenArcade: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onOpenArcade)
            .testTag("arcade_banner_button")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SkyBlue, VioletPurple, PlayfulPink)
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🎈", fontSize = 30.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = null,
                                tint = Color(0xFFFEF08A),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "MINI-GAME SERU • 45 DETIK",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFEF08A)
                            )
                        }
                        Text(
                            text = stringResource(R.string.arcade_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.arcade_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "🏆 Rekor Tertinggi: $arcadeBest",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Button(
                        onClick = onOpenArcade,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = BrandIndigo
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("arcade_start_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.btn_play_arcade),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FourLanguagesQuickSection(
    activeLanguage: LanguageChoice,
    onSelectLanguage: (LanguageChoice) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, TealAccent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🌍", fontSize = 24.sp)
                Column {
                    Text(
                        text = "Penalaran 4 Bahasa (Sunda, Indonesia, Arab & Inggris)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TealDark
                    )
                    Text(
                        text = "Pilih langsung bahasa untuk latihan kosakata, sapaan & logika",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageChoice.entries.forEach { lang ->
                    val isSelected = lang == activeLanguage
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) lang.accentColor else lang.accentColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, lang.accentColor.copy(alpha = 0.50f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectLanguage(lang) }
                            .testTag("home_lang_${lang.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = lang.flagEmoji, fontSize = 18.sp)
                            Text(
                                text = lang.shortName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else lang.accentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialActivitiesSection(
    onOpenIslamic: () -> Unit,
    onOpenPuzzle: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Hafalan & Permainan Asah Otak",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 500.dp
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IslamicMenuCard(
                        onClick = onOpenIslamic,
                        modifier = Modifier.weight(1f)
                    )
                    PuzzleMenuCard(
                        onClick = onOpenPuzzle,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IslamicMenuCard(
                        onClick = onOpenIslamic,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PuzzleMenuCard(
                        onClick = onOpenPuzzle,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun IslamicMenuCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, EmeraldGreen.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_islamic_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldGreen.copy(alpha = 0.16f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🕌", fontSize = 28.sp)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.islamic_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = EmeraldDark
                )
                Text(
                    text = stringResource(R.string.islamic_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Belajar Suara & Kuis →",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldGreen
                )
            }
        }
    }
}

@Composable
private fun PuzzleMenuCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, VioletPurple.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_puzzle_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VioletPurple.copy(alpha = 0.16f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🧩", fontSize = 28.sp)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.puzzle_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = VioletDark
                )
                Text(
                    text = stringResource(R.string.puzzle_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Pilih Tingkat & Susun →",
                    style = MaterialTheme.typography.labelLarge,
                    color = VioletPurple
                )
            }
        }
    }
}

@Composable
private fun ParentTeacherBannerCard(
    customMaterialsCount: Int,
    onOpenParentTeacher: () -> Unit,
    onPlayCustomMaterials: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, CoralOrange.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_parent_teacher_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CoralOrange.copy(alpha = 0.16f),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "👩‍🏫", fontSize = 26.sp)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.parent_teacher_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (customMaterialsCount > 0) {
                            "$customMaterialsCount materi buatan tersimpan • Tambah atau mainkan soal khusus"
                        } else {
                            stringResource(R.string.parent_teacher_subtitle)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenParentTeacher,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_open_parent_teacher_button")
                ) {
                    Text(
                        text = "➕ Tambah Materi",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                if (customMaterialsCount > 0) {
                    Button(
                        onClick = onPlayCustomMaterials,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_play_custom_materials_button")
                    ) {
                        Text(
                            text = "▶ Mainkan ($customMaterialsCount)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
