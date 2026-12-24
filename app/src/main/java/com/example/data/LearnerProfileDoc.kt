package com.example.data

import androidx.annotation.Keep
import com.example.model.AgeTier
import com.example.model.ChildProfileKey
import com.example.model.LearnerProgress
import com.example.model.LearningWorld
import com.example.model.SubjectStats
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class LearnerProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val profileKey: String = "ali",
    val displayName: String = "Ali",
    val stars: Long = 0L,
    val bestStreak: Long = 0L,
    val arcadeBest: Long = 0L,
    val tambahCorrect: Long = 0L,
    val tambahTotal: Long = 0L,
    val kurangCorrect: Long = 0L,
    val kurangTotal: Long = 0L,
    val kaliCorrect: Long = 0L,
    val kaliTotal: Long = 0L,
    val bagiCorrect: Long = 0L,
    val bagiTotal: Long = 0L,
    val bacaCorrect: Long = 0L,
    val bacaTotal: Long = 0L,
    val bahasaCorrect: Long = 0L,
    val bahasaTotal: Long = 0L,
    val lastAgeTier: String = "tunas",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): LearnerProgress {
        val key = ChildProfileKey.fromKey(profileKey.ifBlank { id })
        return LearnerProgress(
            profileKey = key,
            stars = stars.toInt().coerceAtLeast(0),
            bestStreak = bestStreak.toInt().coerceAtLeast(0),
            arcadeBest = arcadeBest.toInt().coerceAtLeast(0),
            statsByWorld = mapOf(
                LearningWorld.TAMBAH to SubjectStats(tambahCorrect.toInt(), tambahTotal.toInt()),
                LearningWorld.KURANG to SubjectStats(kurangCorrect.toInt(), kurangTotal.toInt()),
                LearningWorld.KALI to SubjectStats(kaliCorrect.toInt(), kaliTotal.toInt()),
                LearningWorld.BAGI to SubjectStats(bagiCorrect.toInt(), bagiTotal.toInt()),
                LearningWorld.BACA to SubjectStats(bacaCorrect.toInt(), bacaTotal.toInt()),
                LearningWorld.BAHASA to SubjectStats(bahasaCorrect.toInt(), bahasaTotal.toInt())
            ),
            lastAgeTier = AgeTier.fromKey(lastAgeTier)
        )
    }
}
