package com.rrb.groupdmission.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rrb.groupdmission.data.local.dao.ChapterDao
import com.rrb.groupdmission.data.local.dao.FitnessDao
import com.rrb.groupdmission.data.local.dao.McqAttemptDao
import com.rrb.groupdmission.data.local.dao.MistakeDao
import com.rrb.groupdmission.data.local.dao.MockTestDao
import com.rrb.groupdmission.data.local.dao.NoteDao
import com.rrb.groupdmission.data.local.dao.QuestionDao
import com.rrb.groupdmission.data.local.dao.RevisionDao
import com.rrb.groupdmission.data.local.dao.StudyGoalDao
import com.rrb.groupdmission.data.local.dao.StudySessionDao
import com.rrb.groupdmission.data.local.dao.SubjectDao
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.FitnessRecordEntity
import com.rrb.groupdmission.data.local.entity.McqAttemptEntity
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.StudySessionEntity
import com.rrb.groupdmission.data.local.entity.SubjectEntity

@Database(
    entities = [
        SubjectEntity::class,
        ChapterEntity::class,
        QuestionEntity::class,
        McqAttemptEntity::class,
        StudyGoalEntity::class,
        StudySessionEntity::class,
        MistakeEntity::class,
        RevisionEntity::class,
        MockTestResultEntity::class,
        NoteEntity::class,
        FitnessRecordEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class GroupDMissionDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun questionDao(): QuestionDao
    abstract fun mcqAttemptDao(): McqAttemptDao
    abstract fun studyGoalDao(): StudyGoalDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun revisionDao(): RevisionDao
    abstract fun mockTestDao(): MockTestDao
    abstract fun noteDao(): NoteDao
    abstract fun fitnessDao(): FitnessDao

    companion object {
        const val DATABASE_NAME = "group_d_mission.db"

        /**
         * Placeholder migration pattern for future schema upgrades without destructive fallback.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Future non-destructive migrations go here.
            }
        }

        @Volatile
        private var INSTANCE: GroupDMissionDatabase? = null

        fun getInstance(context: Context): GroupDMissionDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GroupDMissionDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
