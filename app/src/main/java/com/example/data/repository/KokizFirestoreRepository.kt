package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.GapStatus
import com.example.data.model.LabMode
import com.example.data.model.LabSessionDoc
import com.example.data.model.MisconceptionGapDoc
import com.example.data.model.UserProfileDoc
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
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

class KokizFirestoreRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth? = runCatching { Firebase.auth }.getOrNull()
) {
    constructor(context: Context) : this(
        db = runCatching {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                FirebaseApp.initializeApp(appCtx)
            }
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
            } else {
                null
            }
        }.getOrNull(),
        auth = runCatching { Firebase.auth }.getOrNull()
    )

    private fun requireDb(): FirebaseFirestore {
        return checkNotNull(db) {
            "Bulut veritabanı bu cihazda yapılandırılmamış; misafir/yerel mod aktif."
        }
    }

    private fun requireUserId(): String {
        val uid = auth?.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "User must be signed in with Google before accessing Firestore."
        }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfileDoc?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val firestore = db
        if (firestore == null) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            firestore.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth?.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeMisconceptions(userId: String): Flow<List<MisconceptionGapDoc>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/misconceptions"
        emitAll(
            firestore.collection("users").document(userId).collection("misconceptions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MisconceptionGapDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth?.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLabSessions(userId: String): Flow<List<LabSessionDoc>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/labSessions"
        emitAll(
            firestore.collection("users").document(userId).collection("labSessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LabSessionDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth?.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(initialKvkkConsent: Boolean): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val docRef = firestore.collection("users").document(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "kvkkConsent" to initialKvkkConsent,
                    "completedQuestionIds" to emptyList<String>(),
                    "duelBestScore" to 0L,
                    "duelCount" to 0L,
                    "bookmarkedTopicIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateKvkkConsent(consent: Boolean): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("users").document(uid)
            path = docRef.path
            ensureUserProfile(consent).getOrThrow()
            docRef.update(
                mapOf(
                    "kvkkConsent" to consent,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCompletedQuestions(completedIds: List<String>): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("users").document(uid)
            path = docRef.path
            ensureUserProfile(true).getOrThrow()
            docRef.update(
                mapOf(
                    "completedQuestionIds" to completedIds.distinct().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBookmarks(bookmarkedIds: List<String>): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("users").document(uid)
            path = docRef.path
            ensureUserProfile(true).getOrThrow()
            docRef.update(
                mapOf(
                    "bookmarkedTopicIds" to bookmarkedIds.distinct().take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordDuelResult(newBestScore: Long, newDuelCount: Long): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("users").document(uid)
            path = docRef.path
            ensureUserProfile(true).getOrThrow()
            docRef.update(
                mapOf(
                    "duelBestScore" to newBestScore.coerceIn(0L, 100000L),
                    "duelCount" to newDuelCount.coerceIn(0L, 100000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMisconceptionGap(
        questionId: String,
        topic: String,
        misconceptionName: String,
        rootHint: String,
        learningOutcome: String,
        source: String,
        aiRepairSummary: String? = null
    ): Result<Unit> {
        var path = "users/unauthenticated/misconceptions"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("users").document(uid)
                .collection("misconceptions").document()
            path = docRef.path
            val safeSource = if (source in setOf("akis", "lab", "fetih")) source else "akis"
            val rawPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "questionId" to questionId.trim().take(64).ifEmpty { "custom_q" },
                "topic" to topic.trim().take(120).ifEmpty { "Genel" },
                "misconceptionName" to misconceptionName.trim().take(160).ifEmpty { "Kavram Yanılgısı" },
                "rootHint" to rootHint.trim().take(500).ifEmpty { "Kök kavramı tekrar incele." },
                "learningOutcome" to learningOutcome.trim().take(500).ifEmpty { "Kavramsal ilişkiyi kurar." },
                "status" to GapStatus.ACTIVE.key,
                "source" to safeSource,
                "aiRepairSummary" to aiRepairSummary?.trim()?.take(1200)?.takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val payload: Map<String, Any> = rawPayload.filterValues { it != null }.mapValues { it.value!! }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGapStatus(
        gapId: String,
        status: GapStatus,
        aiRepairSummary: String? = null
    ): Result<Unit> {
        var path = "users/unauthenticated/misconceptions/$gapId"
        return try {
            val uid = requireUserId()
            require(gapId.isNotBlank()) { "Gap ID must not be blank" }
            val docRef = requireDb().collection("users").document(uid)
                .collection("misconceptions").document(gapId)
            path = docRef.path
            val updates = mutableMapOf<String, Any>(
                "status" to status.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!aiRepairSummary.isNullOrBlank()) {
                updates["aiRepairSummary"] = aiRepairSummary.trim().take(1200)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMisconceptionGap(gapId: String): Result<Unit> {
        var path = "users/unauthenticated/misconceptions/$gapId"
        return try {
            val uid = requireUserId()
            require(gapId.isNotBlank()) { "Gap ID must not be blank" }
            val docRef = requireDb().collection("users").document(uid)
                .collection("misconceptions").document(gapId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addLabSession(
        mode: LabMode,
        topic: String,
        misconceptionName: String,
        summary: String
    ): Result<Unit> {
        var path = "users/unauthenticated/labSessions"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("users").document(uid)
                .collection("labSessions").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "mode" to mode.key,
                "topic" to topic.trim().take(120).ifEmpty { "Genel" },
                "misconceptionName" to misconceptionName.trim().take(160).ifEmpty { "Kavram Analizi" },
                "summary" to summary.trim().take(1500).ifEmpty { "Bilişsel analiz tamamlandı." },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
