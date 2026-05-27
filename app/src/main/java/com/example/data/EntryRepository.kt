package com.example.data

import kotlinx.coroutines.flow.Flow

class EntryRepository(private val entryDao: EntryDao) {
    val allEntries: Flow<List<Entry>> = entryDao.getAllEntries()

    suspend fun getEntryById(id: Int): Entry? {
        return entryDao.getEntryById(id)
    }

    suspend fun insert(entry: Entry): Long {
        return entryDao.insertEntry(entry)
    }

    suspend fun update(entry: Entry) {
        entryDao.updateEntry(entry)
    }

    suspend fun delete(entry: Entry) {
        entryDao.deleteEntry(entry)
    }

    suspend fun deleteById(id: Int) {
        entryDao.deleteEntryById(id)
    }
}
