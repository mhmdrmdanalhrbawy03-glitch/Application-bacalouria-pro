package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

object ForumCategories {
    val all: List<String> = listOf(
        "الكل",
        "العبادات والصلاة",
        "الصيام والزكاة",
        "العقيدة",
        "المعاملات",
        "الأسرة والزواج",
        "القرآن والتفسير",
        "التجويد",
        "تزكية وأخلاق",
        "قضايا معاصرة"
    )
    val selectable: List<String> = all.drop(1)
}

@Keep
@IgnoreExtraProperties
data class ForumQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val anonymousAsk: Boolean = false,
    val category: String = "العبادات والصلاة",
    val title: String = "",
    val body: String = "",
    val status: String = "pending",
    val answersCount: Long = 0L,
    val sheikhAnswered: Boolean = false,
    val helpfulCount: Long = 0L,
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForumReply(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val authorName: String = "",
    val authorRole: String = "member",
    val body: String = "",
    val citation: String = "",
    val verifiedSheikh: Boolean = false,
    val helpfulCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Firestore repository for the Religious Q&A & Fatwa Forum (/academy/main/forumQuestions).
 * Strictly enforces named-database usage, server timestamps, Result<T> mutations,
 * CancellationException preservation, and structured Firestore error logging.
 */
class ForumRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")

    private fun questionsCol() =
        db.collection("academy").document("main").collection("forumQuestions")

    private fun repliesCol(questionId: String) =
        questionsCol().document(questionId).collection("replies")

    private fun <T> Flow<T>.logStreamErrors(uid: String, path: String): Flow<T> = catch { error ->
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

    fun observeQuestions(viewerUid: String): Flow<List<ForumQuestion>> = flow {
        val path = "academy/main/forumQuestions"
        emitAll(
            questionsCol()
                .snapshots()
                .map { snap ->
                    snap.toObjects(ForumQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<ForumQuestion> { it.pinned }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                                .thenByDescending { it.createdAt?.nanoseconds ?: 0 }
                        )
                }
                .logStreamErrors(viewerUid, path)
        )
    }

    fun observeReplies(questionId: String, viewerUid: String): Flow<List<ForumReply>> = flow {
        val path = "academy/main/forumQuestions/$questionId/replies"
        emitAll(
            repliesCol(questionId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ForumReply::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<ForumReply> { it.verifiedSheikh }
                                .thenBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                                .thenBy { it.createdAt?.nanoseconds ?: 0 }
                        )
                }
                .logStreamErrors(viewerUid, path)
        )
    }

    suspend fun createQuestion(
        authorDisplayName: String,
        anonymousAsk: Boolean,
        category: String,
        title: String,
        body: String
    ): Result<String> {
        val colPath = "academy/main/forumQuestions"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            val cleanCategory = category.trim().ifBlank { "العبادات والصلاة" }.take(40)
            require(cleanTitle.length in 3..140) { "يجب أن يكون عنوان السؤال بين 3 و140 حرفاً." }
            require(cleanBody.length in 10..2000) { "يجب أن يكون نص السؤال بين 10 و2000 حرف." }
            val shownName = if (anonymousAsk) {
                "سائل يخفي اسمه"
            } else {
                authorDisplayName.trim().ifBlank { "عضو نور القرآن" }.take(80)
            }

            val ref = questionsCol().document()
            val nowTs = FieldValue.serverTimestamp()
            val payload = mapOf(
                "userId" to uid,
                "authorName" to shownName,
                "anonymousAsk" to anonymousAsk,
                "category" to cleanCategory,
                "title" to cleanTitle,
                "body" to cleanBody,
                "status" to "pending",
                "answersCount" to 0L,
                "sheikhAnswered" to false,
                "helpfulCount" to 0L,
                "pinned" to false,
                "createdAt" to nowTs,
                "updatedAt" to nowTs
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colPath)
            Result.failure(e)
        }
    }

    suspend fun postReply(
        questionId: String,
        authorDisplayName: String,
        asVerifiedSheikh: Boolean,
        body: String,
        citation: String
    ): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId/replies"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim()
            val cleanCitation = citation.trim().take(300)
            require(cleanBody.length in 2..3000) { "يجب أن يكون الرد بين 2 و3000 حرف." }
            val shownName = authorDisplayName.trim().ifBlank {
                if (asVerifiedSheikh) "الشيخ المعتمد" else "عضو نور القرآن"
            }.take(80)

            val nowTs = FieldValue.serverTimestamp()
            val replyRef = repliesCol(questionId).document()
            val questionRef = questionsCol().document(questionId)

            val replyData = mapOf(
                "userId" to uid,
                "questionId" to questionId,
                "authorName" to shownName,
                "authorRole" to if (asVerifiedSheikh) "sheikh" else "member",
                "body" to cleanBody,
                "citation" to cleanCitation,
                "verifiedSheikh" to asVerifiedSheikh,
                "helpfulCount" to 0L,
                "createdAt" to nowTs,
                "updatedAt" to nowTs
            )

            val parentUpdates = mutableMapOf<String, Any>(
                "answersCount" to FieldValue.increment(1L),
                "updatedAt" to nowTs
            )
            if (asVerifiedSheikh) {
                parentUpdates["status"] = "answered"
                parentUpdates["sheikhAnswered"] = true
            }

            val batch = db.batch()
            batch.set(replyRef, replyData)
            batch.update(questionRef, parentUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markQuestionHelpful(questionId: String): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId"
        return try {
            requireUserId()
            questionsCol().document(questionId)
                .update(
                    mapOf(
                        "helpfulCount" to FieldValue.increment(1L),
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

    suspend fun markReplyHelpful(questionId: String, replyId: String): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId/replies/$replyId"
        return try {
            requireUserId()
            repliesCol(questionId).document(replyId)
                .update(
                    mapOf(
                        "helpfulCount" to FieldValue.increment(1L),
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

    suspend fun togglePinQuestion(questionId: String, pinned: Boolean): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId"
        return try {
            requireUserId()
            questionsCol().document(questionId)
                .update(
                    mapOf(
                        "pinned" to pinned,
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

    suspend fun setQuestionAnswered(questionId: String, answered: Boolean): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId"
        return try {
            requireUserId()
            questionsCol().document(questionId)
                .update(
                    mapOf(
                        "status" to if (answered) "answered" else "pending",
                        "sheikhAnswered" to answered,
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

    suspend fun deleteQuestion(questionId: String): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId"
        return try {
            requireUserId()
            questionsCol().document(questionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReply(questionId: String, replyId: String): Result<Unit> {
        val path = "academy/main/forumQuestions/$questionId/replies/$replyId"
        return try {
            requireUserId()
            repliesCol(questionId).document(replyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
