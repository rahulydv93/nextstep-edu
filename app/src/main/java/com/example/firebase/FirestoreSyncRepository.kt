package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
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

private val ALLOWED_SAVED_TYPES = setOf("COLLEGE", "EXAM", "ARTICLE", "CAREER", "SCHOLARSHIP")

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        require(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun isVerifiedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun observeProfile(): Flow<CloudUserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertProfile(
        fullName: String,
        email: String,
        currentClass: String,
        targetStream: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val safeName = fullName.trim().ifBlank { "Student" }.take(100)
            val safeEmail = email.trim().ifBlank { auth.currentUser?.email ?: "student@nextstepedu.in" }.take(160)
            val safeClass = currentClass.trim().ifBlank { "Class 10" }.take(60)
            val safeStream = targetStream.trim().ifBlank { "Exploring" }.take(80)

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "fullName" to safeName,
                        "email" to safeEmail,
                        "currentClass" to safeClass,
                        "targetStream" to safeStream,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to safeName,
                        "email" to safeEmail,
                        "currentClass" to safeClass,
                        "targetStream" to safeStream,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedItems(): Flow<List<CloudSavedItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/savedItems"
        emitAll(
            db.collection("users").document(uid).collection("savedItems")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudSavedItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setSavedItem(itemType: String, itemId: Int, saved: Boolean): Result<Unit> {
        val normalizedType = itemType.uppercase()
        if (normalizedType !in ALLOWED_SAVED_TYPES || itemId < 0) {
            return Result.failure(IllegalArgumentException("Invalid saved item payload."))
        }
        val docKey = "${normalizedType}_$itemId"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedItems/$docKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedItems").document(docKey)
            docPath = docRef.path
            if (saved) {
                docRef.set(
                    mapOf(
                        "itemType" to normalizedType,
                        "itemId" to itemId.toLong(),
                        "savedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (saved) OperationType.WRITE else OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeStreamResults(): Flow<List<CloudStreamResult>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/streamResults"
        emitAll(
            db.collection("users").document(uid).collection("streamResults")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudStreamResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStreamResult(
        recommendedStream: String,
        fitScore: Int,
        summary: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/streamResults"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("streamResults").document()
            docPath = docRef.path
            val payload = mapOf(
                "recommendedStream" to recommendedStream.trim().ifBlank { "Science (PCM)" }.take(80),
                "fitScore" to fitScore.coerceIn(0, 100).toLong(),
                "summary" to summary.trim().ifBlank { "Stream recommendation result." }.take(400),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStreamResult(resultId: String): Result<Unit> {
        if (resultId.isBlank()) return Result.failure(IllegalArgumentException("Blank result ID"))
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/streamResults/$resultId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("streamResults").document(resultId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeEnquiries(): Flow<List<CloudEnquiry>> = flow {
        val uid = requireUserId()
        val path = "enquiries"
        val query = if (isVerifiedAdmin()) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CloudEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitEnquiry(
        enquiryType: String,
        fullName: String,
        email: String,
        phone: String,
        currentClassOrStream: String,
        targetGoal: String,
        message: String,
    ): Result<Unit> {
        var docPath = "enquiries"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("enquiries").document()
            docPath = docRef.path
            val safeType = if (enquiryType.equals("Parent", ignoreCase = true)) "Parent" else "Student"
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "enquiryType" to safeType,
                "fullName" to fullName.trim().take(120),
                "email" to email.trim().take(160),
                "phone" to phone.trim().take(30).ifEmpty { null },
                "currentClassOrStream" to currentClassOrStream.trim().take(100).ifEmpty { null },
                "targetGoal" to targetGoal.trim().take(160).ifEmpty { null },
                "message" to message.trim().take(1500).ifEmpty { null },
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEnquiry(enquiryId: String): Result<Unit> {
        if (enquiryId.isBlank()) return Result.failure(IllegalArgumentException("Blank enquiry ID"))
        var docPath = "enquiries/$enquiryId"
        return try {
            requireUserId()
            val docRef = db.collection("enquiries").document(enquiryId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
