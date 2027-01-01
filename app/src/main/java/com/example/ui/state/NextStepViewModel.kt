package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.CareerPathEntity
import com.example.data.CollegeEntity
import com.example.data.EntranceExamEntity
import com.example.data.NewsArticleEntity
import com.example.data.NextStepRepository
import com.example.data.ScholarshipEntity
import com.example.data.StudentEnquiryEntity
import com.example.data.UserProfileEntity
import com.example.firebase.ADMIN_EMAIL
import com.example.firebase.CloudEnquiry
import com.example.firebase.CloudStreamResult
import com.example.firebase.CloudUserProfile
import com.example.firebase.FirestoreSyncRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "NextStepViewModel"

data class CollegeFilters(
    val query: String = "",
    val category: String = "All",
    val state: String = "All",
    val city: String = "All",
    val course: String = "All",
    val ownership: String = "All",
    val exam: String = "All",
    val maxAnnualFeesLakhs: Float = 15f,
    val minAvgPackageLpa: Float = 0f,
)

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val isUser: Boolean,
    val isError: Boolean = false,
)

data class NextStepUiState(
    val isReady: Boolean = false,
    val colleges: List<CollegeEntity> = emptyList(),
    val filteredColleges: List<CollegeEntity> = emptyList(),
    val exams: List<EntranceExamEntity> = emptyList(),
    val careers: List<CareerPathEntity> = emptyList(),
    val scholarships: List<ScholarshipEntity> = emptyList(),
    val news: List<NewsArticleEntity> = emptyList(),
    val enquiries: List<StudentEnquiryEntity> = emptyList(),
    val cloudEnquiries: List<CloudEnquiry> = emptyList(),
    val streamResults: List<CloudStreamResult> = emptyList(),
    val isCloudSynced: Boolean = false,
    val isVerifiedAdmin: Boolean = false,
    val cloudSyncError: String? = null,
    val profile: UserProfileEntity = UserProfileEntity(
        id = 1,
        fullName = "Student",
        email = "",
        targetStream = "Exploring",
        currentClass = "Class 10",
        role = "STUDENT",
        signedIn = false,
    ),
    val savedCollegeIds: Set<Int> = emptySet(),
    val savedExamIds: Set<Int> = emptySet(),
    val savedArticleIds: Set<Int> = emptySet(),
    val savedCareerIds: Set<Int> = emptySet(),
    val savedScholarshipIds: Set<Int> = emptySet(),
    val compareCollegeIds: List<Int> = emptyList(),
    val filters: CollegeFilters = CollegeFilters(),
    val snackbarMessage: String? = null,
)

class NextStepViewModel(
    private val repository: NextStepRepository,
    private val cloudRepository: FirestoreSyncRepository,
    val aiRepository: AiRepository,
) : ViewModel() {

    private val _filters = MutableStateFlow(CollegeFilters())
    val filters: StateFlow<CollegeFilters> = _filters.asStateFlow()

    private val _compareIds = MutableStateFlow<List<Int>>(emptyList())
    val compareIds: StateFlow<List<Int>> = _compareIds.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _cloudSyncError = MutableStateFlow<String?>(null)

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                text = "Welcome to NextStepEdu Live AI Advisor! Ask me about choosing a stream after Class 10, IIT vs NIT ROI, NEET backup careers, or scholarships.",
                isUser = false,
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _isReady = MutableStateFlow(false)

    private val _cloudProfile = MutableStateFlow<CloudUserProfile?>(null)
    private val _cloudSaved = MutableStateFlow<List<com.example.firebase.CloudSavedItem>>(emptyList())
    private val _streamResults = MutableStateFlow<List<CloudStreamResult>>(emptyList())
    private val _cloudEnquiries = MutableStateFlow<List<CloudEnquiry>>(emptyList())
    private val _isCloudSynced = MutableStateFlow(false)

    private val aiHistory = mutableListOf<Content>()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
        startCloudObservers()
    }

    private fun startCloudObservers() {
        val currentUser = Firebase.auth.currentUser ?: return
        if (currentUser.uid.isBlank()) return

        // Profile observer
        viewModelScope.launch {
            cloudRepository.observeProfile()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _cloudSyncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync profile"
                }
                .collect { profile ->
                    _cloudProfile.value = profile
                    _isCloudSynced.value = true
                    _cloudSyncError.value = null
                    if (profile == null) {
                        // Seed initial cloud profile from signed-in Google account once
                        cloudRepository.upsertProfile(
                            fullName = currentUser.displayName ?: "Student",
                            email = currentUser.email ?: "student@nextstepedu.in",
                            currentClass = "Class 10",
                            targetStream = "Exploring",
                        )
                    }
                }
        }

        // Saved items observer
        viewModelScope.launch {
            cloudRepository.observeSavedItems()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _cloudSyncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync bookmarks"
                }
                .collect { items ->
                    _cloudSaved.value = items
                    _isCloudSynced.value = true
                }
        }

        // Class 10 Stream Selector results observer
        viewModelScope.launch {
            cloudRepository.observeStreamResults()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _cloudSyncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync stream results"
                }
                .collect { results ->
                    _streamResults.value = results
                }
        }

        // Enquiries observer (scoped to owner or all for verified admin)
        viewModelScope.launch {
            cloudRepository.observeEnquiries()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _cloudSyncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync enquiries"
                }
                .collect { enquiries ->
                    _cloudEnquiries.value = enquiries
                }
        }
    }

    private val coreCatalogFlow = combine(
        repository.colleges,
        repository.exams,
        repository.careers,
        repository.scholarships,
        repository.news,
    ) { colleges, exams, careers, scholarships, news ->
        CatalogBundle(colleges, exams, careers, scholarships, news)
    }

    private val cloudMetaFlow = combine(
        _cloudProfile,
        _cloudSaved,
        _streamResults,
        _cloudEnquiries,
        combine(_isCloudSynced, _cloudSyncError) { synced, err -> synced to err },
    ) { profile, saved, streams, enquiries, syncPair ->
        CloudMetaBundle(profile, saved, streams, enquiries, syncPair.first, syncPair.second)
    }

    private val userMetaFlow = combine(
        repository.enquiries,
        repository.profile,
        repository.savedItems,
        _compareIds,
        _snackbarMessage,
    ) { enquiries, profile, saved, compare, snack ->
        UserMetaBundle(enquiries, profile, saved, compare, snack)
    }

    val uiState: StateFlow<NextStepUiState> = combine(
        coreCatalogFlow,
        userMetaFlow,
        cloudMetaFlow,
        _filters,
        _isReady,
    ) { catalog, meta, cloud, currentFilters, ready ->
        val savedColleges = (meta.saved.filter { it.itemType == "COLLEGE" }.map { it.itemId } +
            cloud.saved.filter { it.itemType == "COLLEGE" }.map { it.itemId.toInt() }).toSet()
        val savedExams = (meta.saved.filter { it.itemType == "EXAM" }.map { it.itemId } +
            cloud.saved.filter { it.itemType == "EXAM" }.map { it.itemId.toInt() }).toSet()
        val savedArticles = (meta.saved.filter { it.itemType == "ARTICLE" }.map { it.itemId } +
            cloud.saved.filter { it.itemType == "ARTICLE" }.map { it.itemId.toInt() }).toSet()
        val savedCareers = (meta.saved.filter { it.itemType == "CAREER" }.map { it.itemId } +
            cloud.saved.filter { it.itemType == "CAREER" }.map { it.itemId.toInt() }).toSet()
        val savedScholarships = (meta.saved.filter { it.itemType == "SCHOLARSHIP" }.map { it.itemId } +
            cloud.saved.filter { it.itemType == "SCHOLARSHIP" }.map { it.itemId.toInt() }).toSet()

        val filtered = catalog.colleges.filter { c ->
            val q = currentFilters.query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                c.name.lowercase().contains(q) ||
                c.shortName.lowercase().contains(q) ||
                c.city.lowercase().contains(q) ||
                c.state.lowercase().contains(q) ||
                c.coursesCsv.lowercase().contains(q) ||
                c.examsAcceptedCsv.lowercase().contains(q)
            val matchesCat = currentFilters.category == "All" || c.category.equals(currentFilters.category, ignoreCase = true)
            val matchesState = currentFilters.state == "All" || c.state.equals(currentFilters.state, ignoreCase = true)
            val matchesCity = currentFilters.city == "All" || c.city.equals(currentFilters.city, ignoreCase = true)
            val matchesCourse = currentFilters.course == "All" || c.coursesCsv.contains(currentFilters.course, ignoreCase = true)
            val matchesOwn = currentFilters.ownership == "All" || c.ownership.equals(currentFilters.ownership, ignoreCase = true)
            val matchesExam = currentFilters.exam == "All" || c.examsAcceptedCsv.contains(currentFilters.exam, ignoreCase = true)
            val matchesFees = c.annualFeesLakhs <= currentFilters.maxAnnualFeesLakhs + 0.01
            val matchesPkg = c.averagePackageLpa >= currentFilters.minAvgPackageLpa - 0.01
            matchesQuery && matchesCat && matchesState && matchesCity &&
                matchesCourse && matchesOwn && matchesExam && matchesFees && matchesPkg
        }

        val authUser = Firebase.auth.currentUser
        val verifiedAdmin = cloudRepository.isVerifiedAdmin()
        val role = if (verifiedAdmin || meta.profile?.role == "ADMIN") "ADMIN" else "STUDENT"

        val effectiveProfile = UserProfileEntity(
            id = 1,
            fullName = cloud.profile?.fullName?.takeIf { it.isNotBlank() }
                ?: authUser?.displayName?.takeIf { it.isNotBlank() }
                ?: meta.profile?.fullName
                ?: "Student",
            email = cloud.profile?.email?.takeIf { it.isNotBlank() }
                ?: authUser?.email?.takeIf { it.isNotBlank() }
                ?: meta.profile?.email
                ?: ADMIN_EMAIL,
            targetStream = cloud.profile?.targetStream?.takeIf { it.isNotBlank() }
                ?: meta.profile?.targetStream
                ?: "Exploring",
            currentClass = cloud.profile?.currentClass?.takeIf { it.isNotBlank() }
                ?: meta.profile?.currentClass
                ?: "Class 10",
            role = role,
            signedIn = authUser != null,
        )

        NextStepUiState(
            isReady = ready,
            colleges = catalog.colleges,
            filteredColleges = filtered,
            exams = catalog.exams,
            careers = catalog.careers,
            scholarships = catalog.scholarships,
            news = catalog.news,
            enquiries = meta.enquiries,
            cloudEnquiries = cloud.enquiries,
            streamResults = cloud.streamResults,
            isCloudSynced = cloud.isSynced,
            isVerifiedAdmin = verifiedAdmin,
            cloudSyncError = cloud.error,
            profile = effectiveProfile,
            savedCollegeIds = savedColleges,
            savedExamIds = savedExams,
            savedArticleIds = savedArticles,
            savedCareerIds = savedCareers,
            savedScholarshipIds = savedScholarships,
            compareCollegeIds = meta.compareIds,
            filters = currentFilters,
            snackbarMessage = meta.snackbar,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NextStepUiState(),
    )

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // Filters
    fun updateQuery(query: String) = _filters.update { it.copy(query = query) }
    fun updateCategory(category: String) = _filters.update { it.copy(category = category) }
    fun applyFilters(newFilters: CollegeFilters) { _filters.value = newFilters }
    fun resetFilters() { _filters.value = CollegeFilters() }

    // Compare
    fun toggleCompare(collegeId: Int) {
        _compareIds.update { current ->
            if (collegeId in current) {
                current - collegeId
            } else if (current.size >= 3) {
                _snackbarMessage.value = "You can compare up to 3 colleges at a time."
                current
            } else {
                current + collegeId
            }
        }
    }

    fun clearCompare() {
        _compareIds.value = emptyList()
    }

    // Bookmarks / Saved items (synced to both Room and Firestore)
    fun toggleSaveCollege(id: Int) = toggleSaved("COLLEGE", id, id in uiState.value.savedCollegeIds, "College")
    fun toggleSaveExam(id: Int) = toggleSaved("EXAM", id, id in uiState.value.savedExamIds, "Exam")
    fun toggleSaveArticle(id: Int) = toggleSaved("ARTICLE", id, id in uiState.value.savedArticleIds, "Article")
    fun toggleSaveCareer(id: Int) = toggleSaved("CAREER", id, id in uiState.value.savedCareerIds, "Career")
    fun toggleSaveScholarship(id: Int) = toggleSaved("SCHOLARSHIP", id, id in uiState.value.savedScholarshipIds, "Scholarship")

    private fun toggleSaved(type: String, id: Int, currentlySaved: Boolean, label: String) {
        viewModelScope.launch {
            repository.toggleSaved(type, id, currentlySaved)
            val result = cloudRepository.setSavedItem(type, id, !currentlySaved)
            if (result.isSuccess) {
                _snackbarMessage.value = if (currentlySaved) "$label removed from saved." else "$label saved & synced to cloud."
            } else {
                _snackbarMessage.value = "$label saved locally (cloud sync pending)."
            }
        }
    }

    // Class 10 Stream Selector results (cloud synced)
    fun saveStreamResult(stream: String, fitScore: Int, summary: String) {
        viewModelScope.launch {
            val res = cloudRepository.saveStreamResult(stream, fitScore, summary)
            if (res.isSuccess) {
                // Also reflect chosen stream in profile
                val current = uiState.value.profile
                cloudRepository.upsertProfile(
                    fullName = current.fullName,
                    email = current.email,
                    currentClass = current.currentClass,
                    targetStream = stream,
                )
                _snackbarMessage.value = "Saved '$stream' ($fitScore% fit) to your cloud profile!"
            } else {
                _snackbarMessage.value = "Could not save result: ${res.exceptionOrNull()?.localizedMessage ?: "Try again"}"
            }
        }
    }

    fun deleteStreamResult(resultId: String) {
        viewModelScope.launch {
            val res = cloudRepository.deleteStreamResult(resultId)
            _snackbarMessage.value = if (res.isSuccess) "Stream result deleted." else "Failed to delete result."
        }
    }

    // Profile (synced to Firestore + Room cache)
    fun saveProfile(
        fullName: String,
        email: String,
        targetStream: String,
        currentClass: String,
        role: String,
        signedIn: Boolean,
    ) {
        viewModelScope.launch {
            repository.saveProfile(
                UserProfileEntity(
                    id = 1,
                    fullName = fullName.ifBlank { "Student" },
                    email = email.ifBlank { Firebase.auth.currentUser?.email ?: "student@nextstepedu.in" },
                    targetStream = targetStream,
                    currentClass = currentClass,
                    role = role,
                    signedIn = signedIn,
                )
            )
            val res = cloudRepository.upsertProfile(fullName, email, currentClass, targetStream)
            _snackbarMessage.value = if (res.isSuccess) {
                "Profile updated & synced to cloud."
            } else {
                "Profile saved locally (cloud sync failed)."
            }
        }
    }

    fun switchRole(role: String) {
        if (role == "ADMIN" && !cloudRepository.isVerifiedAdmin()) {
            _snackbarMessage.value = "Cloud enquiries require verified admin email ($ADMIN_EMAIL). Switching to local preview."
        }
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(role = role, signedIn = true))
        }
    }

    // Enquiries (local Room + Firestore cloud)
    fun submitEnquiry(enquiry: StudentEnquiryEntity) {
        viewModelScope.launch {
            repository.submitEnquiry(enquiry)
            val res = cloudRepository.submitEnquiry(
                enquiryType = enquiry.enquiryType,
                fullName = enquiry.fullName,
                email = enquiry.email,
                phone = enquiry.phone,
                currentClassOrStream = enquiry.currentClassOrStream,
                targetGoal = enquiry.targetGoal,
                message = enquiry.message,
            )
            _snackbarMessage.value = if (res.isSuccess) {
                "${enquiry.enquiryType} enquiry sent & synced to cloud!"
            } else {
                "Saved locally, but cloud sync failed: ${res.exceptionOrNull()?.localizedMessage ?: "Retry later"}"
            }
        }
    }

    fun deleteEnquiry(enquiry: StudentEnquiryEntity) {
        viewModelScope.launch {
            repository.deleteEnquiry(enquiry)
            _snackbarMessage.value = "Local enquiry removed."
        }
    }

    fun deleteCloudEnquiry(enquiryId: String) {
        viewModelScope.launch {
            val res = cloudRepository.deleteEnquiry(enquiryId)
            _snackbarMessage.value = if (res.isSuccess) "Cloud enquiry deleted." else "Could not delete enquiry."
        }
    }

    // Admin CRUD (local directory catalog)
    fun upsertCollege(college: CollegeEntity) {
        viewModelScope.launch {
            if (college.id == 0) {
                repository.addCollege(college)
                _snackbarMessage.value = "College added to directory."
            } else {
                repository.updateCollege(college)
                _snackbarMessage.value = "College updated."
            }
        }
    }

    fun deleteCollege(id: Int) {
        viewModelScope.launch {
            repository.deleteCollegeById(id)
            _compareIds.update { it - id }
            _snackbarMessage.value = "College deleted."
        }
    }

    fun importCollegesCsv(csvText: String) {
        viewModelScope.launch {
            val count = repository.importCollegesFromCsv(csvText)
            _snackbarMessage.value = if (count > 0) {
                "Imported $count new college(s) into directory."
            } else {
                "No new colleges found (check CSV format or duplicates)."
            }
        }
    }

    fun upsertExam(exam: EntranceExamEntity) {
        viewModelScope.launch {
            if (exam.id == 0) {
                repository.addExam(exam)
                _snackbarMessage.value = "Exam added."
            } else {
                repository.updateExam(exam)
                _snackbarMessage.value = "Exam updated."
            }
        }
    }

    fun deleteExam(id: Int) {
        viewModelScope.launch {
            repository.deleteExamById(id)
            _snackbarMessage.value = "Exam deleted."
        }
    }

    fun addScholarship(scholarship: ScholarshipEntity) {
        viewModelScope.launch {
            repository.addScholarship(scholarship)
            _snackbarMessage.value = "Scholarship added."
        }
    }

    fun deleteScholarship(id: Int) {
        viewModelScope.launch {
            repository.deleteScholarshipById(id)
            _snackbarMessage.value = "Scholarship deleted."
        }
    }

    fun publishNews(article: NewsArticleEntity) {
        viewModelScope.launch {
            repository.publishNews(article)
            _snackbarMessage.value = "News article published."
        }
    }

    fun deleteNews(id: Int) {
        viewModelScope.launch {
            repository.deleteNewsById(id)
            _snackbarMessage.value = "News article deleted."
        }
    }

    // Live Gemini AI Streaming Guidance
    fun sendAiPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _isAiThinking.value) return

        _aiError.value = null
        val userMsg = ChatMessage(text = trimmed, isUser = true)
        val assistantMsgId = System.nanoTime() + 1L
        _chatMessages.update { it + userMsg }
        _isAiThinking.value = true

        viewModelScope.launch {
            val accumulated = StringBuilder()
            var insertedAssistantBubble = false
            try {
                aiRepository.streamAdvisor(trimmed, aiHistory.toList()).collect { chunk ->
                    if (chunk.isNotEmpty()) {
                        accumulated.append(chunk)
                        val latestText = accumulated.toString()
                        if (!insertedAssistantBubble) {
                            insertedAssistantBubble = true
                            _chatMessages.update {
                                it + ChatMessage(id = assistantMsgId, text = latestText, isUser = false)
                            }
                        } else {
                            _chatMessages.update { list ->
                                list.map { msg ->
                                    if (msg.id == assistantMsgId) msg.copy(text = latestText) else msg
                                }
                            }
                        }
                    }
                }
                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    aiHistory.add(content("user") { text(trimmed) })
                    aiHistory.add(content("model") { text(finalText) })
                } else {
                    _aiError.value = "AI returned an empty response. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI streaming timed out", e)
                val msg = "Response timed out. Please try a shorter question or retry."
                _aiError.value = msg
                _chatMessages.update { it + ChatMessage(text = msg, isUser = false, isError = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI streaming failed", e)
                val msg = e.localizedMessage ?: "AI guidance request failed. Check connection and retry."
                _aiError.value = msg
                _chatMessages.update { it + ChatMessage(text = msg, isUser = false, isError = true) }
            } finally {
                _isAiThinking.value = false
            }
        }
    }

    fun clearAiError() {
        _aiError.value = null
    }

    private data class CatalogBundle(
        val colleges: List<CollegeEntity>,
        val exams: List<EntranceExamEntity>,
        val careers: List<CareerPathEntity>,
        val scholarships: List<ScholarshipEntity>,
        val news: List<NewsArticleEntity>,
    )

    private data class UserMetaBundle(
        val enquiries: List<StudentEnquiryEntity>,
        val profile: UserProfileEntity?,
        val saved: List<com.example.data.SavedItemEntity>,
        val compareIds: List<Int>,
        val snackbar: String?,
    )

    private data class CloudMetaBundle(
        val profile: CloudUserProfile?,
        val saved: List<com.example.firebase.CloudSavedItem>,
        val streamResults: List<CloudStreamResult>,
        val enquiries: List<CloudEnquiry>,
        val isSynced: Boolean,
        val error: String?,
    )

    class Factory(
        private val repository: NextStepRepository,
        private val cloudRepository: FirestoreSyncRepository,
        private val aiRepository: AiRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NextStepViewModel(repository, cloudRepository, aiRepository) as T
        }
    }
}

fun collegeImageDrawable(imageKey: String): Int {
    return when (imageKey) {
        "engineering" -> com.example.R.drawable.img_college_engineering
        "medical" -> com.example.R.drawable.img_college_medical
        else -> com.example.R.drawable.img_hero_campus
    }
}
