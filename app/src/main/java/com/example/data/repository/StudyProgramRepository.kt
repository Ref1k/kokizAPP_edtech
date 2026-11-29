package com.example.data.repository

import com.example.data.local.StudyProgramDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.StudyProgramItem
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed repository for the student's manual and assistant-generated study schedule.
 */
class StudyProgramRepository(
    private val dao: StudyProgramDao
) {
    val programItemsFlow: Flow<List<StudyProgramItem>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureInitialProgramSeeded() = withContext(Dispatchers.IO) {
        if (dao.count() == 0) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                StudyProgramItem(
                    id = "seed_prog_1",
                    dayLabel = "Pazartesi",
                    timeSlot = "19:00 - 19:45",
                    subject = "Matematik",
                    topic = "Türev ve Mutlak Maksimum/Minimum",
                    goalNote = "Kapalı aralık uç noktaları ile kritik noktaları karşılaştırarak 3 soru çöz.",
                    isCompleted = false,
                    source = "manual",
                    createdAt = now
                ),
                StudyProgramItem(
                    id = "seed_prog_2",
                    dayLabel = "Çarşamba",
                    timeSlot = "20:00 - 20:45",
                    subject = "Fizik",
                    topic = "Newton'un Hareket Yasaları",
                    goalNote = "Serbest cisim diyagramı çizerek sabit hız ve etki-tepki yanılgılarını onar.",
                    isCompleted = false,
                    source = "manual",
                    createdAt = now + 1
                )
            )
            dao.upsertAll(defaults.map { it.toEntity() })
        }
    }

    suspend fun saveItem(
        id: String? = null,
        dayLabel: String,
        timeSlot: String,
        subject: String,
        topic: String,
        goalNote: String,
        source: String = "manual",
        isCompleted: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val item = StudyProgramItem(
            id = id ?: "prog_${UUID.randomUUID()}",
            dayLabel = dayLabel.trim().ifBlank { "Hafta İçi" },
            timeSlot = timeSlot.trim().ifBlank { "19:30 - 20:15" },
            subject = subject.trim().ifBlank { "Genel" },
            topic = topic.trim().ifBlank { "Kavram Tekrarı" },
            goalNote = goalNote.trim().ifBlank { "Örnek çözüm ve kök yanılgı kontrolü." },
            isCompleted = isCompleted,
            source = source,
            createdAt = System.currentTimeMillis()
        )
        dao.upsert(item.toEntity())
    }

    suspend fun replaceAiSchedule(items: List<StudyProgramItem>) = withContext(Dispatchers.IO) {
        dao.deleteAiGenerated()
        if (items.isNotEmpty()) {
            dao.upsertAll(items.map { it.toEntity() })
        }
    }

    suspend fun toggleCompleted(id: String, completed: Boolean) = withContext(Dispatchers.IO) {
        dao.setCompleted(id, completed)
    }

    suspend fun deleteItem(id: String) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }
}
