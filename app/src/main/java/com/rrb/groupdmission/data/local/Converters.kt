package com.rrb.groupdmission.data.local

import androidx.room.TypeConverter
import com.rrb.groupdmission.data.local.entity.ChapterStatus
import com.rrb.groupdmission.data.local.entity.DifficultyLevel
import com.rrb.groupdmission.data.local.entity.FitnessRecordType
import com.rrb.groupdmission.data.local.entity.GoalScope
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.MockTestMode
import com.rrb.groupdmission.data.local.entity.NoteCategory

class Converters {
    @TypeConverter
    fun fromChapterStatus(value: ChapterStatus): String = value.name

    @TypeConverter
    fun toChapterStatus(value: String): ChapterStatus =
        runCatching { ChapterStatus.valueOf(value) }.getOrDefault(ChapterStatus.NOT_STARTED)

    @TypeConverter
    fun fromDifficultyLevel(value: DifficultyLevel): String = value.name

    @TypeConverter
    fun toDifficultyLevel(value: String): DifficultyLevel =
        runCatching { DifficultyLevel.valueOf(value) }.getOrDefault(DifficultyLevel.MEDIUM)

    @TypeConverter
    fun fromMistakeCategory(value: MistakeCategory): String = value.name

    @TypeConverter
    fun toMistakeCategory(value: String): MistakeCategory =
        runCatching { MistakeCategory.valueOf(value) }.getOrDefault(MistakeCategory.C)

    @TypeConverter
    fun fromGoalScope(value: GoalScope): String = value.name

    @TypeConverter
    fun toGoalScope(value: String): GoalScope =
        runCatching { GoalScope.valueOf(value) }.getOrDefault(GoalScope.DAILY)

    @TypeConverter
    fun fromMockTestMode(value: MockTestMode): String = value.name

    @TypeConverter
    fun toMockTestMode(value: String): MockTestMode =
        runCatching { MockTestMode.valueOf(value) }.getOrDefault(MockTestMode.FULL_CBT)

    @TypeConverter
    fun fromNoteCategory(value: NoteCategory): String = value.name

    @TypeConverter
    fun toNoteCategory(value: String): NoteCategory =
        runCatching { NoteCategory.valueOf(value) }.getOrDefault(NoteCategory.MATH_FORMULAS)

    @TypeConverter
    fun fromFitnessRecordType(value: FitnessRecordType): String = value.name

    @TypeConverter
    fun toFitnessRecordType(value: String): FitnessRecordType =
        runCatching { FitnessRecordType.valueOf(value) }.getOrDefault(FitnessRecordType.RUN)
}
