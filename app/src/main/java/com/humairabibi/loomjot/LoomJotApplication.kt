package com.humairabibi.loomjot

import android.app.Application
import com.humairabibi.loomjot.data.local.AppDatabase
import com.humairabibi.loomjot.data.preferences.UserPreferencesRepository
import com.humairabibi.loomjot.data.repository.NoteRepository
import com.humairabibi.loomjot.data.repository.NoteRepositoryImpl

class LoomJotApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val noteRepository: NoteRepository by lazy { NoteRepositoryImpl(database.noteDao) }
    val userPreferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
}
