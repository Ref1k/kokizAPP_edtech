package com.example.data.repository

import com.example.data.local.GapNoteDao
import com.example.data.local.GapNoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed repository storing personal study notes for each misconception item in Eksiklerim.
 */
class GapNoteRepository(
    private val dao: GapNoteDao
) {
    val notesMapFlow: Flow<Map<String, String>> = dao.observeAll().map { entities ->
        entities.associate { it.gapId to it.noteText }
    }

    suspend fun saveNote(gapId: String, rawText: String) = withContext(Dispatchers.IO) {
        val trimmed = rawText.trim().take(1000)
        if (trimmed.isEmpty()) {
            dao.deleteByGapId(gapId)
        } else {
            dao.upsert(
                GapNoteEntity(
                    gapId = gapId,
                    noteText = trimmed,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteNote(gapId: String) = withContext(Dispatchers.IO) {
        dao.deleteByGapId(gapId)
    }
}
