package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NextStepDao {
    // Colleges
    @Query("SELECT * FROM colleges ORDER BY rating DESC, name ASC")
    fun observeColleges(): Flow<List<CollegeEntity>>

    @Query("SELECT COUNT(*) FROM colleges")
    suspend fun countColleges(): Int

    @Query("SELECT name FROM colleges")
    suspend fun getExistingCollegeNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColleges(items: List<CollegeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollege(item: CollegeEntity): Long

    @Update
    suspend fun updateCollege(item: CollegeEntity)

    @Query("DELETE FROM colleges WHERE id = :id")
    suspend fun deleteCollegeById(id: Int)

    // Exams
    @Query("SELECT * FROM entrance_exams ORDER BY name ASC")
    fun observeExams(): Flow<List<EntranceExamEntity>>

    @Query("SELECT COUNT(*) FROM entrance_exams")
    suspend fun countExams(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(items: List<EntranceExamEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(item: EntranceExamEntity): Long

    @Update
    suspend fun updateExam(item: EntranceExamEntity)

    @Query("DELETE FROM entrance_exams WHERE id = :id")
    suspend fun deleteExamById(id: Int)

    // Careers
    @Query("SELECT * FROM career_paths ORDER BY stage ASC, title ASC")
    fun observeCareers(): Flow<List<CareerPathEntity>>

    @Query("SELECT COUNT(*) FROM career_paths")
    suspend fun countCareers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareers(items: List<CareerPathEntity>)

    // Scholarships
    @Query("SELECT * FROM scholarships ORDER BY title ASC")
    fun observeScholarships(): Flow<List<ScholarshipEntity>>

    @Query("SELECT COUNT(*) FROM scholarships")
    suspend fun countScholarships(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScholarships(items: List<ScholarshipEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScholarship(item: ScholarshipEntity): Long

    @Query("DELETE FROM scholarships WHERE id = :id")
    suspend fun deleteScholarshipById(id: Int)

    // News
    @Query("SELECT * FROM news_articles ORDER BY id DESC")
    fun observeNews(): Flow<List<NewsArticleEntity>>

    @Query("SELECT COUNT(*) FROM news_articles")
    suspend fun countNews(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsList(items: List<NewsArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(item: NewsArticleEntity): Long

    @Query("DELETE FROM news_articles WHERE id = :id")
    suspend fun deleteNewsById(id: Int)

    // Enquiries
    @Query("SELECT * FROM student_enquiries ORDER BY createdAtMillis DESC")
    fun observeEnquiries(): Flow<List<StudentEnquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(enquiry: StudentEnquiryEntity): Long

    @Delete
    suspend fun deleteEnquiry(enquiry: StudentEnquiryEntity)

    // User profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Saved items
    @Query("SELECT * FROM saved_items ORDER BY savedAtMillis DESC")
    fun observeSavedItems(): Flow<List<SavedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveItem(item: SavedItemEntity)

    @Query("DELETE FROM saved_items WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun removeSavedItem(itemType: String, itemId: Int)
}
