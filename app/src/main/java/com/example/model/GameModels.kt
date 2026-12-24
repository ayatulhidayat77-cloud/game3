package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PlayfulPink
import com.example.ui.theme.PlayfulPinkDark
import com.example.ui.theme.PlayfulPinkSoft
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SkySoft
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealSoft
import com.example.ui.theme.VioletDark
import com.example.ui.theme.VioletPurple
import com.example.ui.theme.VioletSoft

enum class ChildProfileKey(
    val key: String,
    val displayName: String,
    val emoji: String,
    val accentColor: Color
) {
    ALI("ali", "Ali", "👦", SkyBlue),
    DILA("dila", "Dila", "👧", PlayfulPink),
    SYIFA("syifa", "Syifa", "🧕", VioletPurple);

    companion object {
        fun fromKey(raw: String?): ChildProfileKey =
            entries.firstOrNull { it.key == raw } ?: ALI
    }
}

enum class AgeTier(
    val key: String,
    val title: String,
    val ageRange: String,
    val subtitle: String,
    val emoji: String
) {
    TUNAS("tunas", "Tunas", "4–6 Tahun", "PAUD / TK • Gambar & Suku Kata", "🌱"),
    CERDAS("cerdas", "Cerdas", "7–9 Tahun", "SD 1–3 • Cerita & Tabel Kali", "🚀"),
    JUARA("juara", "Juara", "10–12 Tahun", "SD 4–6 • Logika & Ide Pokok", "🏆");

    companion object {
        fun fromKey(raw: String?): AgeTier =
            entries.firstOrNull { it.key == raw } ?: TUNAS
    }
}

enum class LanguageChoice(
    val key: String,
    val displayName: String,
    val shortName: String,
    val flagEmoji: String,
    val localeTag: String,
    val accentColor: Color
) {
    ALL("all", "Semua 4 Bahasa", "Semua", "🌍", "id-ID", TealAccent),
    SUNDA("sunda", "Bahasa Sunda", "Sunda", "🌿", "id-ID", EmeraldGreen),
    INDONESIA("indonesia", "Bahasa Indonesia", "Indonesia", "🇮🇩", "id-ID", PlayfulPink),
    ARAB("arab", "Bahasa Arab", "Arab", "🕌", "ar-SA", TealDark),
    INGGRIS("inggris", "Bahasa Inggris", "Inggris", "🇬🇧", "en-US", SkyBlue);

    companion object {
        val concreteLanguages: List<LanguageChoice>
            get() = entries.filter { it != ALL }
    }
}

enum class MaterialCategory(
    val key: String,
    val label: String,
    val emoji: String,
    val accentColor: Color
) {
    TAMBAH("tambah", "Penjumlahan", "➕", EmeraldGreen),
    KURANG("kurang", "Pengurangan", "➖", SkyBlue),
    KALI("kali", "Perkalian", "✖️", VioletPurple),
    BAGI("bagi", "Pembagian", "➗", CoralOrange),
    BACA("baca", "Membaca", "📖", PlayfulPink),
    BAHASA("bahasa", "Penalaran Bahasa", "🌍", TealAccent),
    ISLAM("islam", "Hafalan Islam", "🕌", EmeraldDark);

    companion object {
        fun fromKey(raw: String?): MaterialCategory =
            entries.firstOrNull { it.key == raw } ?: TAMBAH
    }
}

enum class PuzzleDifficulty(
    val key: String,
    val label: String,
    val gridSize: Int,
    val starReward: Int,
    val emoji: String,
    val accentColor: Color
) {
    MUDAH("mudah", "Mudah (2×2)", 2, 2, "🌱", EmeraldGreen),
    SEDANG("sedang", "Sedang (3×3)", 3, 3, "🚀", SkyBlue),
    SULIT("sulit", "Sulit (4×4)", 4, 5, "🏆", VioletPurple)
}

enum class LearningWorld(
    val key: String,
    val title: String,
    val worldName: String,
    val symbol: String,
    val description: String,
    val primaryColor: Color,
    val darkColor: Color,
    val softColor: Color
) {
    TAMBAH(
        key = "tambah",
        title = "Penjumlahan",
        worldName = "Taman Tambah",
        symbol = "➕",
        description = "Gabungkan benda & cari angka hilang",
        primaryColor = EmeraldGreen,
        darkColor = EmeraldDark,
        softColor = EmeraldSoft
    ),
    KURANG(
        key = "kurang",
        title = "Pengurangan",
        worldName = "Pulau Kurang",
        symbol = "➖",
        description = "Hitung sisa & selisih dengan seru",
        primaryColor = SkyBlue,
        darkColor = SkyDark,
        softColor = SkySoft
    ),
    KALI(
        key = "kali",
        title = "Perkalian",
        worldName = "Menara Kali",
        symbol = "✖️",
        description = "Kelompok berulang & sifat distributif",
        primaryColor = VioletPurple,
        darkColor = VioletDark,
        softColor = VioletSoft
    ),
    BAGI(
        key = "bagi",
        title = "Pembagian",
        worldName = "Kebun Bagi",
        symbol = "➗",
        description = "Berbagi sama rata di setiap piring",
        primaryColor = CoralOrange,
        darkColor = CoralDark,
        softColor = CoralSoft
    ),
    BACA(
        key = "baca",
        title = "Membaca",
        worldName = "Istana Kata",
        symbol = "📖",
        description = "Eja suku kata, cerita & penalaran",
        primaryColor = PlayfulPink,
        darkColor = PlayfulPinkDark,
        softColor = PlayfulPinkSoft
    ),
    BAHASA(
        key = "bahasa",
        title = "Penalaran Bahasa",
        worldName = "Taman 4 Bahasa",
        symbol = "🌍",
        description = "Sunda, Indonesia, Arab & Inggris",
        primaryColor = TealAccent,
        darkColor = TealDark,
        softColor = TealSoft
    )
}

enum class ArcadeFilter(val label: String, val world: LearningWorld?) {
    ALL("Semua", null),
    TAMBAH("➕", LearningWorld.TAMBAH),
    KURANG("➖", LearningWorld.KURANG),
    KALI("✖️", LearningWorld.KALI),
    BAGI("➗", LearningWorld.BAGI),
    BACA("📖", LearningWorld.BACA),
    BAHASA("🌍", LearningWorld.BAHASA)
}

sealed interface VisualAid {
    data class AdditionGroups(
        val emoji: String,
        val leftCount: Int,
        val rightCount: Int,
        val hint: String
    ) : VisualAid

    data class SubtractionCrossOut(
        val emoji: String,
        val startCount: Int,
        val takeCount: Int,
        val hint: String
    ) : VisualAid

    data class MultiplicationGroups(
        val emoji: String,
        val groups: Int,
        val perGroup: Int,
        val hint: String
    ) : VisualAid

    data class DivisionPlates(
        val emoji: String,
        val total: Int,
        val plates: Int,
        val perPlate: Int,
        val hint: String
    ) : VisualAid

    data class SyllableCards(
        val syllables: List<String>,
        val word: String,
        val emoji: String,
        val clue: String,
        val hint: String
    ) : VisualAid

    data class LanguageCard(
        val language: LanguageChoice,
        val emoji: String,
        val nativeExpression: String,
        val readingGuide: String?,
        val speakPhrase: String,
        val clueTip: String
    ) : VisualAid

    data class ReasoningSteps(
        val title: String,
        val steps: List<String>,
        val highlightEquation: String? = null
    ) : VisualAid
}

data class QuizQuestion(
    val world: LearningWorld,
    val tag: String,
    val question: String,
    val story: String,
    val speakText: String,
    val options: List<String>,
    val correctAnswer: String,
    val visualAid: VisualAid,
    val explanation: String
)

data class SubjectStats(
    val correct: Int = 0,
    val total: Int = 0
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else ((correct * 100f) / total).toInt().coerceIn(0, 100)
}

data class BadgeItem(
    val id: String,
    val title: String,
    val requirement: String,
    val emoji: String,
    val unlocked: Boolean
)

data class LevelInfo(
    val title: String,
    val emoji: String,
    val currentMinStars: Int,
    val nextLevelStars: Int?
)

data class LearnerProgress(
    val profileKey: ChildProfileKey,
    val stars: Int = 0,
    val bestStreak: Int = 0,
    val arcadeBest: Int = 0,
    val statsByWorld: Map<LearningWorld, SubjectStats> = LearningWorld.entries.associateWith { SubjectStats() },
    val lastAgeTier: AgeTier = AgeTier.TUNAS
) {
    val totalCorrect: Int
        get() = statsByWorld.values.sumOf { it.correct }

    val totalAttempts: Int
        get() = statsByWorld.values.sumOf { it.total }

    fun statsFor(world: LearningWorld): SubjectStats = statsByWorld[world] ?: SubjectStats()

    val levelInfo: LevelInfo
        get() = when {
            stars >= 100 -> LevelInfo("Profesor Muda", "🎓", 100, null)
            stars >= 65 -> LevelInfo("Juara Hebat", "🏆", 65, 100)
            stars >= 35 -> LevelInfo("Kapten Cerdas", "🚀", 35, 65)
            stars >= 15 -> LevelInfo("Bintang Nalar", "🌟", 15, 35)
            else -> LevelInfo("Penjelajah Cilik", "🌱", 0, 15)
        }

    val badges: List<BadgeItem>
        get() = listOf(
            BadgeItem(
                id = "jago_tambah",
                title = "Jago Tambah",
                requirement = "5 benar Penjumlahan",
                emoji = "➕",
                unlocked = statsFor(LearningWorld.TAMBAH).correct >= 5
            ),
            BadgeItem(
                id = "jago_kurang",
                title = "Jago Kurang",
                requirement = "5 benar Pengurangan",
                emoji = "➖",
                unlocked = statsFor(LearningWorld.KURANG).correct >= 5
            ),
            BadgeItem(
                id = "jago_kali",
                title = "Jago Kali",
                requirement = "5 benar Perkalian",
                emoji = "✖️",
                unlocked = statsFor(LearningWorld.KALI).correct >= 5
            ),
            BadgeItem(
                id = "jago_bagi",
                title = "Jago Bagi",
                requirement = "5 benar Pembagian",
                emoji = "➗",
                unlocked = statsFor(LearningWorld.BAGI).correct >= 5
            ),
            BadgeItem(
                id = "pecinta_buku",
                title = "Pecinta Buku",
                requirement = "5 benar Membaca",
                emoji = "📖",
                unlocked = statsFor(LearningWorld.BACA).correct >= 5
            ),
            BadgeItem(
                id = "duta_bahasa",
                title = "Duta 4 Bahasa",
                requirement = "5 benar Penalaran Bahasa",
                emoji = "🌍",
                unlocked = statsFor(LearningWorld.BAHASA).correct >= 5
            ),
            BadgeItem(
                id = "master_balon",
                title = "Master Balon",
                requirement = "Rekor Balon ≥ 50",
                emoji = "🎈",
                unlocked = arcadeBest >= 50
            )
        )
}

data class ArcadePrompt(
    val promptText: String,
    val speakText: String,
    val correctLabel: String,
    val distractors: List<String>,
    val world: LearningWorld
)

data class CustomMaterial(
    val id: String = "",
    val title: String,
    val category: MaterialCategory,
    val ageTier: AgeTier,
    val question: String,
    val correctAnswer: String,
    val wrongOption1: String,
    val wrongOption2: String,
    val wrongOption3: String,
    val explanation: String,
    val createdAtMillis: Long = 0L
) {
    fun toLearningWorld(): LearningWorld = when (category) {
        MaterialCategory.TAMBAH -> LearningWorld.TAMBAH
        MaterialCategory.KURANG -> LearningWorld.KURANG
        MaterialCategory.KALI -> LearningWorld.KALI
        MaterialCategory.BAGI -> LearningWorld.BAGI
        MaterialCategory.BACA -> LearningWorld.BACA
        MaterialCategory.BAHASA -> LearningWorld.BAHASA
        MaterialCategory.ISLAM -> LearningWorld.BACA
    }

    fun toQuizQuestion(): QuizQuestion {
        val shuffledOptions = listOf(
            correctAnswer,
            wrongOption1,
            wrongOption2,
            wrongOption3
        ).distinct().shuffled()
        return QuizQuestion(
            world = toLearningWorld(),
            tag = "Materi Orang Tua/Guru • ${category.label}",
            question = question,
            story = "📘 $title (${ageTier.title})",
            speakText = "$title. $question",
            options = shuffledOptions,
            correctAnswer = correctAnswer,
            visualAid = VisualAid.ReasoningSteps(
                title = "Petunjuk Materi Orang Tua / Guru",
                steps = listOf(
                    "Judul materi: $title",
                    "Kategori: ${category.emoji} ${category.label} • Tingkat ${ageTier.title}",
                    "Penjelasan: $explanation"
                )
            ),
            explanation = explanation
        )
    }
}

