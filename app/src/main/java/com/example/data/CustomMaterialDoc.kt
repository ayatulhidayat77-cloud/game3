package com.example.data

import androidx.annotation.Keep
import com.example.model.AgeTier
import com.example.model.CustomMaterial
import com.example.model.MaterialCategory
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CustomMaterialDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = MaterialCategory.TAMBAH.key,
    val ageTier: String = AgeTier.TUNAS.key,
    val question: String = "",
    val correctAnswer: String = "",
    val wrongOption1: String = "",
    val wrongOption2: String = "",
    val wrongOption3: String = "",
    val explanation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): CustomMaterial = CustomMaterial(
        id = id,
        title = title,
        category = MaterialCategory.fromKey(category),
        ageTier = AgeTier.fromKey(ageTier),
        question = question,
        correctAnswer = correctAnswer,
        wrongOption1 = wrongOption1,
        wrongOption2 = wrongOption2,
        wrongOption3 = wrongOption3,
        explanation = explanation,
        createdAtMillis = createdAt?.toDate()?.time ?: 0L
    )
}
