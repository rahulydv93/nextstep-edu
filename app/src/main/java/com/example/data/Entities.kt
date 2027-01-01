package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "colleges")
data class CollegeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val shortName: String,
    val category: String, // IIT, NIT, IIIT, Government, Private, Medical, Management
    val ownership: String, // Government, Private
    val city: String,
    val state: String,
    val establishedYear: Int,
    val nirfRankLabel: String,
    val rating: Float,
    val coursesCsv: String,
    val eligibility: String,
    val admissionProcess: String,
    val examsAcceptedCsv: String,
    val annualFeesLakhs: Double,
    val feeSummary: String,
    val hostelInfo: String,
    val highestPackageLpa: Double,
    val averagePackageLpa: Double,
    val medianPackageLpa: Double,
    val placementPercent: Int,
    val studentsPlaced: Int,
    val companiesVisited: Int,
    val topRecruitersCsv: String,
    val branchPlacementsSummary: String, // e.g. "CSE:32.5|ECE:21.4|EE:18.2|ME:12.8"
    val yearlyPlacementsSummary: String, // e.g. "2023:18.5|2024:20.2|2025:22.4"
    val placementSource: String,
    val placementYear: String,
    val scholarshipsInfo: String,
    val websiteUrl: String,
    val imageKey: String, // "campus", "engineering", "medical"
    val sponsored: Boolean = false,
)

@Entity(tableName = "entrance_exams")
data class EntranceExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val shortCode: String,
    val stream: String, // Engineering, Medical, Undergraduate, Management, Law, Defence, Government
    val conductingBody: String,
    val level: String, // National
    val mode: String, // Computer Based Test, Pen & Paper
    val eligibility: String,
    val applicationProcess: String,
    val importantDates: String,
    val nextDeadlineLabel: String,
    val examPattern: String,
    val syllabus: String,
    val applicationFees: String,
    val prepResources: String,
    val previousPapersNote: String,
    val officialUrl: String,
)

@Entity(tableName = "career_paths")
data class CareerPathEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val stage: String, // After 10th, 12th Science, 12th Commerce, 12th Arts, Graduation, Engineering, Medical
    val title: String,
    val summary: String,
    val qualifications: String,
    val skillsCsv: String,
    val salaryRange: String,
    val growthOutlook: String,
    val relevantCoursesCsv: String,
    val entranceExamsCsv: String,
    val jobOpportunitiesCsv: String,
)

@Entity(tableName = "scholarships")
data class ScholarshipEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val provider: String,
    val category: String, // Government, State, Private, Merit-based, Need-based
    val eligibility: String,
    val benefits: String,
    val deadlineLabel: String,
    val officialUrl: String,
    val amountBadge: String,
)

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // Admissions, Exams, Results, Placements, Policy, Scholarships
    val publishedDate: String,
    val readTime: String,
    val summary: String,
    val body: String,
    val sourceLabel: String,
)

@Entity(tableName = "student_enquiries")
data class StudentEnquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val enquiryType: String, // Student, Parent
    val fullName: String,
    val email: String,
    val phone: String,
    val currentClassOrStream: String,
    val targetGoal: String,
    val message: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val email: String,
    val targetStream: String,
    val currentClass: String,
    val role: String, // "STUDENT" or "ADMIN"
    val signedIn: Boolean = false,
)

@Entity(tableName = "saved_items", primaryKeys = ["itemType", "itemId"])
data class SavedItemEntity(
    val itemType: String, // "COLLEGE", "ARTICLE", "EXAM", "CAREER", "SCHOLARSHIP"
    val itemId: Int,
    val savedAtMillis: Long = System.currentTimeMillis(),
)
