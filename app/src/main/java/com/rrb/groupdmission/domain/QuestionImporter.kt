package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.DifficultyLevel
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.MessageDigest

@Serializable
data class ImportableQuestionJson(
    val uniqueId: String? = null,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: String,
    val explanation: String = "",
    val subject: String = "SCIENCE",
    val subCategory: String = "Physics",
    val chapter: String = "General",
    val difficulty: String = "MEDIUM",
    val source: String = "Imported",
    val isPyq: Boolean = false,
    val publicationDate: String? = null
)

data class QuestionImportResult(
    val validQuestions: List<QuestionEntity>,
    val duplicateCount: Int,
    val invalidCount: Int,
    val errors: List<String>
)

/**
 * Parses CSV or JSON question banks with strict schema validation and duplicate detection.
 *
 * Supported CSV header columns:
 * uniqueId,questionText,optionA,optionB,optionC,optionD,correctOption,explanation,subject,subCategory,chapter,difficulty,source,isPyq,publicationDate
 */
object QuestionImporter {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun importFromJson(
        rawJson: String,
        existingIds: Set<String>,
        defaultSubjectId: String = SubjectId.SCIENCE.code
    ): QuestionImportResult {
        val items = runCatching {
            json.decodeFromString<List<ImportableQuestionJson>>(rawJson.trim())
        }.getOrElse { err ->
            return QuestionImportResult(
                validQuestions = emptyList(),
                duplicateCount = 0,
                invalidCount = 1,
                errors = listOf("Invalid JSON format: ${err.message}")
            )
        }

        val seenIds = existingIds.toMutableSet()
        val valid = mutableListOf<QuestionEntity>()
        val errors = mutableListOf<String>()
        var duplicates = 0
        var invalid = 0

        items.forEachIndexed { idx, item ->
            val mapped = validateAndMap(
                rowNumber = idx + 1,
                uniqueId = item.uniqueId,
                questionText = item.questionText,
                optionA = item.optionA,
                optionB = item.optionB,
                optionC = item.optionC,
                optionD = item.optionD,
                correctOptionRaw = item.correctOption,
                explanation = item.explanation,
                subjectRaw = item.subject.ifBlank { defaultSubjectId },
                subCategory = item.subCategory,
                chapter = item.chapter,
                difficultyRaw = item.difficulty,
                source = item.source,
                isPyq = item.isPyq,
                publicationDate = item.publicationDate,
                seenIds = seenIds
            )
            when (mapped) {
                is RowOutcome.Valid -> {
                    seenIds += mapped.entity.uniqueId
                    valid += mapped.entity
                }
                RowOutcome.Duplicate -> duplicates++
                is RowOutcome.Invalid -> {
                    invalid++
                    if (errors.size < 10) errors += mapped.message
                }
            }
        }

        return QuestionImportResult(valid, duplicates, invalid, errors)
    }

    fun importFromCsv(
        rawCsv: String,
        existingIds: Set<String>,
        defaultSubjectId: String = SubjectId.SCIENCE.code
    ): QuestionImportResult {
        val lines = parseCsvLines(rawCsv)
        if (lines.isEmpty()) {
            return QuestionImportResult(emptyList(), 0, 1, listOf("CSV file is empty."))
        }

        val startIdx = if (lines.first().firstOrNull()?.contains("question", ignoreCase = true) == true ||
            lines.first().firstOrNull()?.contains("uniqueId", ignoreCase = true) == true
        ) 1 else 0

        val seenIds = existingIds.toMutableSet()
        val valid = mutableListOf<QuestionEntity>()
        val errors = mutableListOf<String>()
        var duplicates = 0
        var invalid = 0

        for (i in startIdx until lines.size) {
            val cols = lines[i]
            if (cols.size < 7) {
                invalid++
                if (errors.size < 10) errors += "Row ${i + 1}: expected at least 7 columns, found ${cols.size}"
                continue
            }
            val mapped = validateAndMap(
                rowNumber = i + 1,
                uniqueId = cols.getOrNull(0),
                questionText = cols.getOrNull(1).orEmpty(),
                optionA = cols.getOrNull(2).orEmpty(),
                optionB = cols.getOrNull(3).orEmpty(),
                optionC = cols.getOrNull(4).orEmpty(),
                optionD = cols.getOrNull(5).orEmpty(),
                correctOptionRaw = cols.getOrNull(6).orEmpty(),
                explanation = cols.getOrNull(7).orEmpty(),
                subjectRaw = cols.getOrNull(8).orEmpty().ifBlank { defaultSubjectId },
                subCategory = cols.getOrNull(9).orEmpty().ifBlank { "Physics" },
                chapter = cols.getOrNull(10).orEmpty().ifBlank { "General" },
                difficultyRaw = cols.getOrNull(11).orEmpty().ifBlank { "MEDIUM" },
                source = cols.getOrNull(12).orEmpty().ifBlank { "CSV Import" },
                isPyq = cols.getOrNull(13)?.trim()?.equals("true", ignoreCase = true) == true ||
                    cols.getOrNull(13)?.trim()?.equals("pyq", ignoreCase = true) == true,
                publicationDate = cols.getOrNull(14)?.trim()?.takeIf { it.isNotEmpty() },
                seenIds = seenIds
            )
            when (mapped) {
                is RowOutcome.Valid -> {
                    seenIds += mapped.entity.uniqueId
                    valid += mapped.entity
                }
                RowOutcome.Duplicate -> duplicates++
                is RowOutcome.Invalid -> {
                    invalid++
                    if (errors.size < 10) errors += mapped.message
                }
            }
        }

        return QuestionImportResult(valid, duplicates, invalid, errors)
    }

    private sealed class RowOutcome {
        data class Valid(val entity: QuestionEntity) : RowOutcome()
        data object Duplicate : RowOutcome()
        data class Invalid(val message: String) : RowOutcome()
    }

    private fun validateAndMap(
        rowNumber: Int,
        uniqueId: String?,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOptionRaw: String,
        explanation: String,
        subjectRaw: String,
        subCategory: String,
        chapter: String,
        difficultyRaw: String,
        source: String,
        isPyq: Boolean,
        publicationDate: String?,
        seenIds: Set<String>
    ): RowOutcome {
        val cleanQuestion = questionText.trim()
        if (cleanQuestion.isBlank()) {
            return RowOutcome.Invalid("Row $rowNumber: empty question text")
        }
        if (optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            return RowOutcome.Invalid("Row $rowNumber: all four options are required")
        }
        val correctIndex = parseCorrectOption(correctOptionRaw)
            ?: return RowOutcome.Invalid("Row $rowNumber: invalid correct option '$correctOptionRaw'")

        val resolvedId = uniqueId?.trim()?.takeIf { it.isNotEmpty() }
            ?: "IMP-${sha256Short(cleanQuestion.lowercase())}"

        if (resolvedId in seenIds) {
            return RowOutcome.Duplicate
        }

        val normalizedSubject = normalizeSubject(subjectRaw)
        val difficulty = runCatching { DifficultyLevel.valueOf(difficultyRaw.trim().uppercase()) }
            .getOrDefault(DifficultyLevel.MEDIUM)

        return RowOutcome.Valid(
            QuestionEntity(
                uniqueId = resolvedId,
                subjectId = normalizedSubject,
                subCategory = subCategory.trim().ifEmpty { "General" },
                chapterName = chapter.trim().ifEmpty { "General" },
                questionText = cleanQuestion,
                optionA = optionA.trim(),
                optionB = optionB.trim(),
                optionC = optionC.trim(),
                optionD = optionD.trim(),
                correctOption = correctIndex,
                explanation = explanation.trim(),
                difficulty = difficulty,
                source = source.trim().ifEmpty { "Imported" },
                isPyq = isPyq,
                publicationDate = publicationDate
            )
        )
    }

    private fun parseCorrectOption(raw: String): Int? {
        return when (raw.trim().uppercase()) {
            "A", "0", "1" -> if (raw.trim() == "1") 1 else 0
            "B" -> 1
            "C", "2" -> 2
            "D", "3" -> 3
            else -> null
        }
    }

    private fun normalizeSubject(raw: String): String {
        val up = raw.trim().uppercase()
        return when {
            up.contains("MATH") -> SubjectId.MATHEMATICS.code
            up.contains("REAS") -> SubjectId.REASONING.code
            up.contains("SCI") || up in setOf("PHYSICS", "CHEMISTRY", "BIOLOGY") -> SubjectId.SCIENCE.code
            up.contains("GA") || up.contains("GENERAL_AWARENESS") || up.contains("GK") || up.contains("CURRENT") ->
                SubjectId.GENERAL_AWARENESS.code
            else -> SubjectId.SCIENCE.code
        }
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(6).joinToString("") { "%02X".format(it) }
    }

    internal fun parseCsvLines(csv: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0
        val text = csv.replace("\r\n", "\n").replace("\r", "\n")

        while (i < text.length) {
            val ch = text[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < text.length && text[i + 1] == '"') {
                        currentField.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == ',' && !inQuotes -> {
                    currentRow.add(currentField.toString())
                    currentField.setLength(0)
                }
                ch == '\n' && !inQuotes -> {
                    currentRow.add(currentField.toString())
                    currentField.setLength(0)
                    if (currentRow.any { it.isNotBlank() }) {
                        rows.add(currentRow.toList())
                    }
                    currentRow.clear()
                }
                else -> currentField.append(ch)
            }
            i++
        }
        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow.toList())
            }
        }
        return rows
    }
}
