package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "rahulmotla5005@gmail.com"
const val SUPPORT_EMAIL = "rahulmotla5005@gmail.com"

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val currentClass: String = "Class 10",
    val targetStream: String = "Exploring",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudSavedItem(
    @DocumentId val id: String = "",
    val itemType: String = "COLLEGE",
    val itemId: Long = 0L,
    @ServerTimestamp val savedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudStreamResult(
    @DocumentId val id: String = "",
    val recommendedStream: String = "",
    val fitScore: Long = 0L,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudEnquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val enquiryType: String = "Student",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val currentClassOrStream: String = "",
    val targetGoal: String = "",
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
