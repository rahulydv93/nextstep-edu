package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CollegeEntity::class,
        EntranceExamEntity::class,
        CareerPathEntity::class,
        ScholarshipEntity::class,
        NewsArticleEntity::class,
        StudentEnquiryEntity::class,
        UserProfileEntity::class,
        SavedItemEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class NextStepDatabase : RoomDatabase() {
    abstract fun nextStepDao(): NextStepDao

    companion object {
        @Volatile
        private var INSTANCE: NextStepDatabase? = null

        fun getInstance(context: Context): NextStepDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NextStepDatabase::class.java,
                    "nextstepedu.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
