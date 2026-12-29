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
import kotlin.random.Random

class AlgoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access your tracker.")

    fun observeProblems(userId: String): Flow<List<Problem>> = flow {
        val path = "users/$userId/problems"
        emitAll(
            db.collection("users").document(userId).collection("problems")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Problem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeExplanations(userId: String): Flow<List<SavedExplanation>> = flow {
        val path = "users/$userId/explanations"
        emitAll(
            db.collection("users").document(userId).collection("explanations")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedExplanation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: it.updatedAt }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<PublicProfile>> = flow {
        val path = "publicProfiles"
        emitAll(
            db.collection("publicProfiles")
                .whereEqualTo("visibility", "public")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeMyPublicProfile(userId: String): Flow<PublicProfile?> = flow {
        val path = "publicProfiles/$userId"
        emitAll(
            db.collection("publicProfiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PublicProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeMySprints(userId: String): Flow<List<Sprint>> = flow {
        val path = "sprints"
        emitAll(
            db.collection("sprints")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Sprint::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun saveProblem(
        existingId: String?,
        title: String,
        problemNumber: Int?,
        platform: Platform,
        difficulty: Difficulty,
        status: ProblemStatus,
        tags: List<String>,
        url: String?,
        timeComplexity: String?,
        spaceComplexity: String?,
        notes: String?,
        solutionSnippet: String?,
        attempts: Int,
        confidence: Int,
        bookmarked: Boolean,
        preserveSolvedAt: com.google.firebase.Timestamp? = null
    ): Result<String> {
        val cleanTitle = title.trim().take(150)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Problem title is required."))
        val safeTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10)
        val safeAttempts = attempts.coerceIn(0, 999).toLong()
        val safeConfidence = confidence.coerceIn(1, 5).toLong()
        val cleanNumber = problemNumber?.coerceIn(0, 99999)?.toLong()
        val cleanUrl = url?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
        val cleanTime = timeComplexity?.trim()?.takeIf { it.isNotEmpty() }?.take(60)
        val cleanSpace = spaceComplexity?.trim()?.takeIf { it.isNotEmpty() }?.take(60)
        val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(4000)
        val cleanSnippet = solutionSnippet?.trim()?.takeIf { it.isNotEmpty() }?.take(8000)

        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/problems"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("problems")
            val isCreate = existingId.isNullOrBlank()
            val docRef = if (isCreate) col.document() else col.document(existingId)
            path = docRef.path

            val base = mutableMapOf<String, Any?>(
                "title" to cleanTitle,
                "problemNumber" to cleanNumber,
                "platform" to platform.name,
                "difficulty" to difficulty.name,
                "status" to status.name,
                "tags" to safeTags,
                "url" to cleanUrl,
                "timeComplexity" to cleanTime,
                "spaceComplexity" to cleanSpace,
                "notes" to cleanNotes,
                "solutionSnippet" to cleanSnippet,
                "attempts" to safeAttempts,
                "confidence" to safeConfidence,
                "bookmarked" to bookmarked,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (status == ProblemStatus.SOLVED) {
                base["solvedAt"] = preserveSolvedAt ?: FieldValue.serverTimestamp()
            }

            if (isCreate) {
                base["userId"] = uid
                base["createdAt"] = FieldValue.serverTimestamp()
                val payload = base.filterValues { it != null }.mapValues { it.value!! }
                docRef.set(payload).await()
            } else {
                val payload = base.filterValues { it != null }.mapValues { it.value!! }
                docRef.update(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProblemFields(
        problemId: String,
        status: ProblemStatus? = null,
        confidence: Int? = null,
        attempts: Int? = null,
        bookmarked: Boolean? = null,
        notes: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/problems/$problemId"
        return try {
            val uid = requireUserId()
            require(problemId.isNotBlank()) { "Problem ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("problems").document(problemId)
            path = docRef.path
            val payload = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            status?.let {
                payload["status"] = it.name
                if (it == ProblemStatus.SOLVED) {
                    payload["solvedAt"] = FieldValue.serverTimestamp()
                }
            }
            confidence?.let { payload["confidence"] = it.coerceIn(1, 5).toLong() }
            attempts?.let { payload["attempts"] = it.coerceIn(0, 999).toLong() }
            bookmarked?.let { payload["bookmarked"] = it }
            notes?.let { payload["notes"] = it.trim().take(4000) }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProblem(problemId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/problems/$problemId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("problems").document(problemId)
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

    suspend fun saveExplanation(
        topic: String,
        mode: CoachMode,
        prompt: String,
        content: String,
        tags: List<String>,
        problemId: String? = null,
        problemTitle: String? = null
    ): Result<String> {
        val cleanTopic = topic.trim().ifEmpty { "DSA Explanation" }.take(160)
        val cleanPrompt = prompt.trim().ifEmpty { cleanTopic }.take(2000)
        val cleanContent = content.trim().take(20000)
        if (cleanContent.isEmpty()) return Result.failure(IllegalArgumentException("Explanation content is empty."))
        val safeTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10)

        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/explanations"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("explanations").document()
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "problemId" to problemId?.takeIf { it.isNotBlank() }?.take(128),
                "problemTitle" to problemTitle?.takeIf { it.isNotBlank() }?.take(150),
                "topic" to cleanTopic,
                "mode" to mode.name,
                "prompt" to cleanPrompt,
                "content" to cleanContent,
                "tags" to safeTags,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }.mapValues { it.value!! }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExplanation(explanationId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/explanations/$explanationId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("explanations").document(explanationId)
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

    suspend fun upsertPublicProfile(
        stats: DashboardStats,
        displayNameOverride: String? = null,
        handleOverride: String? = null,
        dailyGoalOverride: Int? = null,
        targetTrackOverride: String? = null,
        visibilityOverride: String? = null,
        existingProfile: PublicProfile? = null
    ): Result<Unit> {
        var path = "publicProfiles/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            val docRef = db.collection("publicProfiles").document(uid)
            path = docRef.path

            val defaultName = user.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Algo Coder"
            val defaultHandle = defaultName.lowercase()
                .replace(Regex("[^a-z0-9]"), "_")
                .trim('_')
                .ifEmpty { "coder_${uid.take(4).lowercase()}" }
                .take(24)
                .let { if (it.length < 2) "${it}_1" else it }

            val name = (displayNameOverride ?: existingProfile?.displayName ?: defaultName).trim().take(60).ifEmpty { "Coder" }
            val handle = (handleOverride ?: existingProfile?.handle ?: defaultHandle).trim().take(30).let {
                if (it.length < 2) defaultHandle else it
            }
            val visibility = (visibilityOverride ?: existingProfile?.visibility ?: "public").let {
                if (it == "private") "private" else "public"
            }
            val dailyGoal = (dailyGoalOverride ?: existingProfile?.dailyGoal?.toInt() ?: 2).coerceIn(1, 50).toLong()
            val targetTrack = (targetTrackOverride ?: existingProfile?.targetTrack ?: "FAANG Prep").trim().take(40).ifEmpty { "FAANG Prep" }
            val topTag = stats.topTag.trim().take(40).ifEmpty { "Arrays" }
            val photoUrl = user.photoUrl?.toString()?.take(500)

            val payload = mutableMapOf<String, Any?>(
                "displayName" to name,
                "handle" to handle,
                "photoUrl" to photoUrl,
                "visibility" to visibility,
                "solvedCount" to stats.totalSolved.toLong().coerceIn(0L, 50000L),
                "easyCount" to stats.easySolved.toLong().coerceIn(0L, 50000L),
                "mediumCount" to stats.mediumSolved.toLong().coerceIn(0L, 50000L),
                "hardCount" to stats.hardSolved.toLong().coerceIn(0L, 50000L),
                "streakDays" to stats.streakDays.toLong().coerceIn(0L, 10000L),
                "xpScore" to stats.xpScore.toLong().coerceIn(0L, 5000000L),
                "dailyGoal" to dailyGoal,
                "topTag" to topTag,
                "targetTrack" to targetTrack,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(payload.filterValues { it != null }.mapValues { it.value!! }).await()
            } else {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload.filterValues { it != null }.mapValues { it.value!! }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createSprint(title: String, tagFocus: String, targetCount: Int): Result<String> {
        val cleanTitle = title.trim().take(80)
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Sprint title must be at least 2 characters."))
        }
        val cleanTag = tagFocus.trim().take(40).ifEmpty { "Arrays" }
        val safeTarget = targetCount.coerceIn(1, 200).toLong()
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = buildString {
            repeat(6) { append(alphabet[Random.nextInt(alphabet.length)]) }
        }
        var path = "sprints/$code"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("sprints").document(code)
            path = docRef.path
            val payload = mapOf(
                "ownerId" to uid,
                "title" to cleanTitle,
                "tagFocus" to cleanTag,
                "targetCount" to safeTarget,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinSprintByCode(rawCode: String): Result<String> {
        val code = rawCode.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (code.length < 3 || code.length > 32) {
            return Result.failure(IllegalArgumentException("Enter a valid sprint invite code."))
        }
        var path = "sprints/$code"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("sprints").document(code)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No sprint found with code $code."))
            }
            val currentMembers = (snap.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            if (uid in currentMembers) {
                return Result.success(code)
            }
            if (currentMembers.size >= 20) {
                return Result.failure(IllegalStateException("This sprint room is already full (20 members)."))
            }
            docRef.update(
                mapOf(
                    "memberUids" to (currentMembers + uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSprint(sprintId: String): Result<Unit> {
        val path = "sprints/$sprintId"
        return try {
            requireUserId()
            db.collection("sprints").document(sprintId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
