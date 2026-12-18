package com.example.data

import android.content.Context
import com.example.R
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PharmaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun validateUserMatch(expectedUserId: String): String {
        val uid = requireUserId()
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logIfCurrentUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeNodeProgress(userId: String): Flow<List<NodeProgress>> = flow {
        val path = "users/$userId/nodeProgress"
        emitAll(
            db.collection("users").document(userId).collection("nodeProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NodeProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logIfCurrentUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeStudyLogs(userId: String): Flow<List<StudyLog>> = flow {
        val path = "users/$userId/studyLogs"
        emitAll(
            db.collection("users").document(userId).collection("studyLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logIfCurrentUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logIfCurrentUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    private fun logIfCurrentUser(error: Throwable, userId: String, op: OperationType, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) return
        val ex = fsError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(ex, op, path)
        }
    }

    suspend fun ensureProfileExists(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = validateUserMatch(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Pharma Explorer" }.take(60)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "currentSemester" to 1,
                    "xp" to 0,
                    "coins" to 60,
                    "hearts" to 5,
                    "streakDays" to 1,
                    "streakFreezes" to 0,
                    "lastStudyDayKey" to todayKey(),
                    "dailyGoalMinutes" to 30,
                    "avatarTheme" to "EMERALD",
                    "unlockedThemes" to listOf("EMERALD"),
                    "unlockedBadges" to emptyList<String>(),
                    "claimedChestIds" to emptyList<String>(),
                    "totalStudyMinutes" to 0,
                    "totalQuestsWon" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(userId: String, fields: Map<String, Any>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = validateUserMatch(userId)
            val sanitized = fields
                .filterKeys { it != "userId" && it != "createdAt" && it != "id" }
                .toMutableMap()
            sanitized["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(uid).update(sanitized).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertNodeProgress(
        userId: String,
        nodeId: String,
        semester: Int,
        stars: Int,
        bestScore: Int,
        completedTopics: List<String>,
        questCleared: Boolean,
        flashcardsReviewed: Int
    ): Result<Unit> {
        val path = "users/$userId/nodeProgress/$nodeId"
        return try {
            val uid = validateUserMatch(userId)
            require(nodeId.isNotBlank() && nodeId.length <= 80) { "Invalid nodeId" }
            val safeTopics = completedTopics.distinct().take(30)
            val docRef = db.collection("users").document(uid)
                .collection("nodeProgress").document(nodeId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "semester" to semester.coerceIn(1, 8),
                        "stars" to stars.coerceIn(0, 3),
                        "bestScore" to bestScore.coerceIn(0, 100),
                        "completedTopics" to safeTopics,
                        "questCleared" to questCleared,
                        "flashcardsReviewed" to flashcardsReviewed.coerceIn(0, 10_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "nodeId" to nodeId,
                        "semester" to semester.coerceIn(1, 8),
                        "stars" to stars.coerceIn(0, 3),
                        "bestScore" to bestScore.coerceIn(0, 100),
                        "completedTopics" to safeTopics,
                        "questCleared" to questCleared,
                        "flashcardsReviewed" to flashcardsReviewed.coerceIn(0, 10_000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudyLog(
        userId: String,
        subjectCode: String,
        subjectTitle: String,
        emoji: String,
        minutes: Int,
        xpEarned: Int,
        coinsEarned: Int,
        logId: String? = null
    ): Result<Unit> {
        var path = "users/$userId/studyLogs"
        return try {
            val uid = validateUserMatch(userId)
            val collectionRef = db.collection("users").document(uid).collection("studyLogs")
            val docRef = if (!logId.isNullOrBlank()) collectionRef.document(logId) else collectionRef.document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "subjectCode" to subjectCode.trim().ifBlank { "GEN" }.take(24),
                    "subjectTitle" to subjectTitle.trim().ifBlank { "Study Session" }.take(100),
                    "emoji" to emoji.trim().ifBlank { "💊" }.take(16),
                    "minutes" to minutes.coerceIn(1, 240),
                    "xpEarned" to xpEarned.coerceIn(0, 2000),
                    "coinsEarned" to coinsEarned.coerceIn(0, 1000),
                    "dayKey" to todayKey(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addNote(
        userId: String,
        title: String,
        body: String,
        subjectCode: String,
        emoji: String,
        noteId: String? = null
    ): Result<Unit> {
        var path = "users/$userId/notes"
        return try {
            val uid = validateUserMatch(userId)
            val safeTitle = title.trim().take(100)
            require(safeTitle.isNotEmpty()) { "Note title cannot be empty" }
            val collectionRef = db.collection("users").document(uid).collection("notes")
            val docRef = if (!noteId.isNullOrBlank()) collectionRef.document(noteId) else collectionRef.document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "body" to body.trim().take(1000),
                    "subjectCode" to subjectCode.trim().ifBlank { "GEN" }.take(24),
                    "emoji" to emoji.trim().ifBlank { "📝" }.take(16),
                    "done" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleNoteDone(userId: String, noteId: String, done: Boolean): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = validateUserMatch(userId)
            db.collection("users").document(uid).collection("notes").document(noteId)
                .update(
                    mapOf(
                        "done" to done,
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

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = validateUserMatch(userId)
            db.collection("users").document(uid).collection("notes").document(noteId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun todayKey(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }
    }
}
