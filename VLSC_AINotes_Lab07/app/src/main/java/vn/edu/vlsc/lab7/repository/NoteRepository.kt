package vn.edu.vlsc.lab7.repository

import kotlinx.coroutines.flow.Flow
import vn.edu.vlsc.lab7.data.local.NoteDao
import vn.edu.vlsc.lab7.data.local.NoteEntity

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    suspend fun insert(note: NoteEntity) {
        noteDao.insertNote(note)
    }
}