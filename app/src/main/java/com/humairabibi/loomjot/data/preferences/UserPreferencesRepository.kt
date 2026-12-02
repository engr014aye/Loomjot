package com.humairabibi.loomjot.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.humairabibi.loomjot.domain.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "loomjot_preferences")

class UserPreferencesRepository(private val context: Context) {
    companion object {
        private val KEY_IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
        private val KEY_DEFAULT_SORT = intPreferencesKey("default_sort_option")
    }

    val isGridView: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_GRID_VIEW] ?: true
    }

    val defaultSortOption: Flow<SortOption> = context.dataStore.data.map { prefs ->
        val ordinal = prefs[KEY_DEFAULT_SORT] ?: SortOption.DATE_MODIFIED_NEWEST.ordinal
        SortOption.entries.getOrNull(ordinal) ?: SortOption.DATE_MODIFIED_NEWEST
    }

    suspend fun setGridView(isGrid: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_GRID_VIEW] = isGrid
        }
    }

    suspend fun toggleViewMode() {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_IS_GRID_VIEW] ?: true
            prefs[KEY_IS_GRID_VIEW] = !current
        }
    }

    suspend fun setDefaultSortOption(option: SortOption) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_SORT] = option.ordinal
        }
    }
}
