package com.example.data.repository

import com.example.data.local.UserSubjectDao
import com.example.data.local.UserSubjectEntity
import com.example.data.local.toDomain
import com.example.data.model.UserSubject
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed repository for the student's active subjects & study hours.
 * Drives synchronized state across Derslerim, the Home Pie Chart Status Bar, Akış, and Eksiklerim.
 */
class UserSubjectRepository(
    private val dao: UserSubjectDao
) {
    val subjectsFlow: Flow<List<UserSubject>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun ensureDefaultSubjectsSeeded() = withContext(Dispatchers.IO) {
        if (dao.count() == 0) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                UserSubjectEntity(
                    id = "subj_matematik",
                    name = "Matematik",
                    nameNormalized = normalizeName("Matematik"),
                    studyHours = 4.5,
                    targetHours = 8.0,
                    colorIndex = 0,
                    createdAt = now
                ),
                UserSubjectEntity(
                    id = "subj_fizik",
                    name = "Fizik",
                    nameNormalized = normalizeName("Fizik"),
                    studyHours = 3.5,
                    targetHours = 6.0,
                    colorIndex = 1,
                    createdAt = now + 1
                ),
                UserSubjectEntity(
                    id = "subj_kimya",
                    name = "Kimya",
                    nameNormalized = normalizeName("Kimya"),
                    studyHours = 2.0,
                    targetHours = 4.0,
                    colorIndex = 2,
                    createdAt = now + 2
                )
            )
            dao.insertAll(defaults)
        }
    }

    suspend fun addSubject(
        rawName: String,
        initialHours: Double,
        targetHours: Double,
        existingCount: Int
    ): Result<UserSubject> = withContext(Dispatchers.IO) {
        val cleanName = rawName.trim().replace(Regex("\\s+"), " ").take(42)
        if (cleanName.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Lütfen en az 2 karakterli bir ders adı gir."))
        }
        val normalized = normalizeName(cleanName)
        if (dao.findByNormalizedName(normalized) != null) {
            return@withContext Result.failure(IllegalStateException("'$cleanName' dersi listende zaten bulunuyor."))
        }

        val safeInitial = roundHalf(initialHours.coerceIn(0.0, 200.0))
        val safeTarget = roundHalf(targetHours.coerceIn(0.5, 200.0))
        val entity = UserSubjectEntity(
            id = "subj_${UUID.randomUUID()}",
            name = cleanName,
            nameNormalized = normalized,
            studyHours = safeInitial,
            targetHours = safeTarget,
            colorIndex = existingCount % 6,
            createdAt = System.currentTimeMillis()
        )
        dao.upsert(entity)
        Result.success(entity.toDomain())
    }

    suspend fun updateSubject(
        subjectId: String,
        rawName: String,
        studyHours: Double,
        targetHours: Double,
        colorIndex: Int
    ): Result<UserSubject> = withContext(Dispatchers.IO) {
        val existing = dao.findById(subjectId)
            ?: return@withContext Result.failure(IllegalStateException("Güncellenecek ders bulunamadı."))
        val cleanName = rawName.trim().replace(Regex("\\s+"), " ").take(42)
        if (cleanName.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Lütfen en az 2 karakterli bir ders adı gir."))
        }
        val normalized = normalizeName(cleanName)
        val duplicate = dao.findByNormalizedName(normalized)
        if (duplicate != null && duplicate.id != subjectId) {
            return@withContext Result.failure(IllegalStateException("'$cleanName' dersi listende zaten bulunuyor."))
        }
        val updated = existing.copy(
            name = cleanName,
            nameNormalized = normalized,
            studyHours = roundHalf(studyHours.coerceIn(0.0, 500.0)),
            targetHours = roundHalf(targetHours.coerceIn(0.5, 500.0)),
            colorIndex = Math.floorMod(colorIndex, 6)
        )
        dao.upsert(updated)
        Result.success(updated.toDomain())
    }

    suspend fun updateStudyHours(subjectId: String, newHours: Double) = withContext(Dispatchers.IO) {
        val safeHours = roundHalf(newHours.coerceIn(0.0, 500.0))
        dao.updateHours(subjectId, safeHours)
    }

    suspend fun adjustHoursByName(subjectName: String, deltaHours: Double) = withContext(Dispatchers.IO) {
        val existing = dao.findByNormalizedName(normalizeName(subjectName)) ?: return@withContext
        val safeHours = roundHalf((existing.studyHours + deltaHours).coerceIn(0.0, 500.0))
        dao.updateHours(existing.id, safeHours)
    }

    suspend fun deleteSubject(subjectId: String) = withContext(Dispatchers.IO) {
        dao.deleteById(subjectId)
    }

    private fun normalizeName(raw: String): String =
        raw.trim().lowercase(Locale.forLanguageTag("tr-TR"))

    private fun roundHalf(value: Double): Double =
        (value * 10.0).roundToInt() / 10.0
}
