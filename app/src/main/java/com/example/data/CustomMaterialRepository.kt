package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AgeTier
import com.example.model.CustomMaterial
import com.example.model.MaterialCategory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CustomMaterialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
        check(uid == expectedUserId) { "Akun pengguna berubah; operasi dibatalkan." }
        return uid
    }

    private fun materialsCollection(userId: String) =
        db.collection("users").document(userId).collection("custom_materials")

    fun observeMaterials(userId: String): Flow<List<CustomMaterial>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/custom_materials"
        emitAll(
            materialsCollection(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomMaterialDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addMaterial(
        userId: String,
        title: String,
        category: MaterialCategory,
        ageTier: AgeTier,
        question: String,
        correctAnswer: String,
        wrongOption1: String,
        wrongOption2: String,
        wrongOption3: String,
        explanation: String
    ): Result<Unit> {
        val collectionPath = "users/$userId/custom_materials"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(80)
            val cleanQuestion = question.trim().take(240)
            val cleanCorrect = correctAnswer.trim().take(120)
            val cleanWrong1 = wrongOption1.trim().take(120)
            val cleanWrong2 = wrongOption2.trim().take(120)
            val cleanWrong3 = wrongOption3.trim().take(120)
            val cleanExplanation = explanation.trim().ifEmpty {
                "Jawaban yang benar adalah $cleanCorrect."
            }.take(320)

            require(cleanTitle.isNotEmpty()) { "Judul materi tidak boleh kosong." }
            require(cleanQuestion.length >= 3) { "Pertanyaan minimal 3 karakter." }
            require(cleanCorrect.isNotEmpty()) { "Jawaban benar tidak boleh kosong." }
            require(cleanWrong1.isNotEmpty() && cleanWrong2.isNotEmpty() && cleanWrong3.isNotEmpty()) {
                "Semua pilihan pengecoh harus diisi."
            }

            // Explicit map without "id" field to satisfy firestore.rules exact allowlist
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "category" to category.key,
                "ageTier" to ageTier.key,
                "question" to cleanQuestion,
                "correctAnswer" to cleanCorrect,
                "wrongOption1" to cleanWrong1,
                "wrongOption2" to cleanWrong2,
                "wrongOption3" to cleanWrong3,
                "explanation" to cleanExplanation,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            materialsCollection(uid).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, collectionPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMaterial(
        userId: String,
        materialId: String
    ): Result<Unit> {
        val docPath = "users/$userId/custom_materials/$materialId"
        return try {
            val uid = requireUserId(userId)
            require(materialId.isNotBlank()) { "ID materi tidak valid." }
            materialsCollection(uid).document(materialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
