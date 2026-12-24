package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AgeTier
import com.example.model.ChildProfileKey
import com.example.model.LearnerProgress
import com.example.model.LearningWorld
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LearnerProgressRepository(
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

    private fun profilesCollection(userId: String) =
        db.collection("users").document(userId).collection("learner_profiles")

    fun observeProfiles(userId: String): Flow<Map<ChildProfileKey, LearnerProgress>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/learner_profiles"
        emitAll(
            profilesCollection(uid)
                .snapshots()
                .map { snapshot ->
                    val docs = snapshot.toObjects(
                        LearnerProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    val byKey = docs.associate { doc ->
                        val domain = doc.toDomain()
                        domain.profileKey to domain
                    }
                    ChildProfileKey.entries.associateWith { key ->
                        byKey[key] ?: LearnerProgress(profileKey = key)
                    }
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

    private suspend fun ensureProfileExists(uid: String, profileKey: ChildProfileKey): Boolean {
        val docRef = profilesCollection(uid).document(profileKey.key)
        val snapshot = docRef.get().await()
        if (snapshot.exists()) return true

        val payload = mapOf(
            "userId" to uid,
            "profileKey" to profileKey.key,
            "displayName" to profileKey.displayName,
            "stars" to 0L,
            "bestStreak" to 0L,
            "arcadeBest" to 0L,
            "tambahCorrect" to 0L,
            "tambahTotal" to 0L,
            "kurangCorrect" to 0L,
            "kurangTotal" to 0L,
            "kaliCorrect" to 0L,
            "kaliTotal" to 0L,
            "bagiCorrect" to 0L,
            "bagiTotal" to 0L,
            "bacaCorrect" to 0L,
            "bacaTotal" to 0L,
            "bahasaCorrect" to 0L,
            "bahasaTotal" to 0L,
            "lastAgeTier" to AgeTier.TUNAS.key,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        return true
    }

    suspend fun saveProgress(
        userId: String,
        progress: LearnerProgress
    ): Result<Unit> {
        val docPath = "users/$userId/learner_profiles/${progress.profileKey.key}"
        return try {
            val uid = requireUserId(userId)
            ensureProfileExists(uid, progress.profileKey)
            val tambah = progress.statsFor(LearningWorld.TAMBAH)
            val kurang = progress.statsFor(LearningWorld.KURANG)
            val kali = progress.statsFor(LearningWorld.KALI)
            val bagi = progress.statsFor(LearningWorld.BAGI)
            val baca = progress.statsFor(LearningWorld.BACA)
            val bahasa = progress.statsFor(LearningWorld.BAHASA)

            val updatePayload = mapOf(
                "stars" to progress.stars.coerceIn(0, 1_000_000).toLong(),
                "bestStreak" to progress.bestStreak.coerceIn(0, 100_000).toLong(),
                "arcadeBest" to progress.arcadeBest.coerceIn(0, 1_000_000).toLong(),
                "tambahCorrect" to tambah.correct.coerceIn(0, tambah.total).toLong(),
                "tambahTotal" to tambah.total.coerceIn(0, 1_000_000).toLong(),
                "kurangCorrect" to kurang.correct.coerceIn(0, kurang.total).toLong(),
                "kurangTotal" to kurang.total.coerceIn(0, 1_000_000).toLong(),
                "kaliCorrect" to kali.correct.coerceIn(0, kali.total).toLong(),
                "kaliTotal" to kali.total.coerceIn(0, 1_000_000).toLong(),
                "bagiCorrect" to bagi.correct.coerceIn(0, bagi.total).toLong(),
                "bagiTotal" to bagi.total.coerceIn(0, 1_000_000).toLong(),
                "bacaCorrect" to baca.correct.coerceIn(0, baca.total).toLong(),
                "bacaTotal" to baca.total.coerceIn(0, 1_000_000).toLong(),
                "bahasaCorrect" to bahasa.correct.coerceIn(0, bahasa.total).toLong(),
                "bahasaTotal" to bahasa.total.coerceIn(0, 1_000_000).toLong(),
                "lastAgeTier" to progress.lastAgeTier.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profilesCollection(uid)
                .document(progress.profileKey.key)
                .update(updatePayload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAgeTier(
        userId: String,
        profileKey: ChildProfileKey,
        ageTier: AgeTier
    ): Result<Unit> {
        val docPath = "users/$userId/learner_profiles/${profileKey.key}"
        return try {
            val uid = requireUserId(userId)
            ensureProfileExists(uid, profileKey)
            profilesCollection(uid)
                .document(profileKey.key)
                .update(
                    mapOf(
                        "lastAgeTier" to ageTier.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetProfile(
        userId: String,
        profileKey: ChildProfileKey
    ): Result<Unit> {
        val docPath = "users/$userId/learner_profiles/${profileKey.key}"
        return try {
            val uid = requireUserId(userId)
            ensureProfileExists(uid, profileKey)
            profilesCollection(uid)
                .document(profileKey.key)
                .update(
                    mapOf(
                        "stars" to 0L,
                        "bestStreak" to 0L,
                        "arcadeBest" to 0L,
                        "tambahCorrect" to 0L,
                        "tambahTotal" to 0L,
                        "kurangCorrect" to 0L,
                        "kurangTotal" to 0L,
                        "kaliCorrect" to 0L,
                        "kaliTotal" to 0L,
                        "bagiCorrect" to 0L,
                        "bagiTotal" to 0L,
                        "bacaCorrect" to 0L,
                        "bacaTotal" to 0L,
                        "bahasaCorrect" to 0L,
                        "bahasaTotal" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
