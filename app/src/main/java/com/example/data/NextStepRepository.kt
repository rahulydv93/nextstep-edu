package com.example.data

import kotlinx.coroutines.flow.Flow

class NextStepRepository(private val dao: NextStepDao) {
    val colleges: Flow<List<CollegeEntity>> = dao.observeColleges()
    val exams: Flow<List<EntranceExamEntity>> = dao.observeExams()
    val careers: Flow<List<CareerPathEntity>> = dao.observeCareers()
    val scholarships: Flow<List<ScholarshipEntity>> = dao.observeScholarships()
    val news: Flow<List<NewsArticleEntity>> = dao.observeNews()
    val enquiries: Flow<List<StudentEnquiryEntity>> = dao.observeEnquiries()
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val savedItems: Flow<List<SavedItemEntity>> = dao.observeSavedItems()

    suspend fun ensureSeeded() {
        val existingNames = dao.getExistingCollegeNames().map { it.trim().lowercase() }.toSet()
        val missingColleges = SeedData.colleges.filter { it.name.trim().lowercase() !in existingNames }
        if (missingColleges.isNotEmpty()) {
            dao.insertColleges(missingColleges)
        }
        if (dao.countExams() == 0) dao.insertExams(SeedData.exams)
        if (dao.countCareers() == 0) dao.insertCareers(SeedData.careers)
        if (dao.countScholarships() == 0) dao.insertScholarships(SeedData.scholarships)
        if (dao.countNews() == 0) dao.insertNewsList(SeedData.news)
    }

    /**
     * Parses CSV rows into CollegeEntity items and bulk-inserts them into Room.
     * Expected columns:
     * Name,ShortName,Category,Ownership,City,State,AnnualFeesLakhs,AvgPackageLpa,HighestPackageLpa,WebsiteUrl
     */
    suspend fun importCollegesFromCsv(csvText: String): Int {
        val existingNames = dao.getExistingCollegeNames().map { it.trim().lowercase() }.toMutableSet()
        val lines = csvText.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val toInsert = mutableListOf<CollegeEntity>()
        for (line in lines) {
            val cols = parseCsvLine(line)
            if (cols.size < 2) continue
            val name = cols[0].trim()
            if (name.isEmpty() || name.equals("name", ignoreCase = true) || name.equals("college name", ignoreCase = true)) {
                continue
            }
            if (name.lowercase() in existingNames) continue

            val shortName = cols.getOrNull(1)?.trim().takeUnless { it.isNullOrEmpty() } ?: name.take(24)
            val category = cols.getOrNull(2)?.trim().takeUnless { it.isNullOrEmpty() } ?: "Government"
            val ownership = cols.getOrNull(3)?.trim().takeUnless { it.isNullOrEmpty() } ?: "Government"
            val city = cols.getOrNull(4)?.trim().takeUnless { it.isNullOrEmpty() } ?: "India"
            val state = cols.getOrNull(5)?.trim().takeUnless { it.isNullOrEmpty() } ?: "India"
            val feesL = cols.getOrNull(6)?.trim()?.toDoubleOrNull() ?: 1.5
            val avgL = cols.getOrNull(7)?.trim()?.toDoubleOrNull() ?: 8.0
            val highL = cols.getOrNull(8)?.trim()?.toDoubleOrNull() ?: (avgL * 2.2)
            val website = cols.getOrNull(9)?.trim().takeUnless { it.isNullOrEmpty() } ?: "https://www.education.gov.in"

            existingNames.add(name.lowercase())
            toInsert.add(
                CollegeEntity(
                    name = name,
                    shortName = shortName,
                    category = category,
                    ownership = ownership,
                    city = city,
                    state = state,
                    establishedYear = 2000,
                    nirfRankLabel = "CSV Imported",
                    rating = 4.0f,
                    coursesCsv = "Check official portal",
                    eligibility = "Verify on official admission website.",
                    admissionProcess = "Entrance Test / Merit Counselling.",
                    examsAcceptedCsv = "Check official portal",
                    annualFeesLakhs = feesL,
                    feeSummary = "₹${feesL}L / year (imported ref)",
                    hostelInfo = "Verify hostel facilities on official website.",
                    highestPackageLpa = highL,
                    averagePackageLpa = avgL,
                    medianPackageLpa = (avgL * 0.9 * 10).toInt() / 10.0,
                    placementPercent = 0,
                    studentsPlaced = 0,
                    companiesVisited = 0,
                    topRecruitersCsv = "Verify official placement cell report",
                    branchPlacementsSummary = "Avg:$avgL",
                    yearlyPlacementsSummary = "2025:$avgL",
                    placementSource = "Admin CSV Bulk Import",
                    placementYear = "2025",
                    scholarshipsInfo = "Check NSP & institute scholarships.",
                    websiteUrl = if (website.startsWith("http")) website else "https://$website",
                    imageKey = if (category.equals("Medical", true)) "medical" else "campus",
                    sponsored = false,
                )
            )
        }
        if (toInsert.isNotEmpty()) {
            dao.insertColleges(toInsert)
        }
        return toInsert.size
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }

    suspend fun toggleSaved(itemType: String, itemId: Int, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.removeSavedItem(itemType, itemId)
        } else {
            dao.saveItem(SavedItemEntity(itemType = itemType, itemId = itemId))
        }
    }

    suspend fun saveProfile(profile: UserProfileEntity) = dao.upsertProfile(profile)

    suspend fun submitEnquiry(enquiry: StudentEnquiryEntity) = dao.insertEnquiry(enquiry)

    suspend fun deleteEnquiry(enquiry: StudentEnquiryEntity) = dao.deleteEnquiry(enquiry)

    suspend fun addCollege(college: CollegeEntity) = dao.insertCollege(college)
    suspend fun updateCollege(college: CollegeEntity) = dao.updateCollege(college)
    suspend fun deleteCollegeById(id: Int) = dao.deleteCollegeById(id)

    suspend fun addExam(exam: EntranceExamEntity) = dao.insertExam(exam)
    suspend fun updateExam(exam: EntranceExamEntity) = dao.updateExam(exam)
    suspend fun deleteExamById(id: Int) = dao.deleteExamById(id)

    suspend fun addScholarship(scholarship: ScholarshipEntity) = dao.insertScholarship(scholarship)
    suspend fun deleteScholarshipById(id: Int) = dao.deleteScholarshipById(id)

    suspend fun publishNews(article: NewsArticleEntity) = dao.insertNews(article)
    suspend fun deleteNewsById(id: Int) = dao.deleteNewsById(id)
}
