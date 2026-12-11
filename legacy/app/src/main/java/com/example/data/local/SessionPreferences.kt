package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pakarDataStore: DataStore<Preferences> by preferencesDataStore(name = "pakar_session")

data class StoredSession(
    val userId: String?,
    val authProvider: String?,
    val guidePendingForSession: Boolean
)

class SessionPreferences(private val context: Context) {
    private val keyUserId = stringPreferencesKey("active_user_id")
    private val keyAuthProvider = stringPreferencesKey("active_auth_provider")
    private val keyGuidePending = booleanPreferencesKey("guide_pending_for_session")

    val sessionFlow: Flow<StoredSession> = context.pakarDataStore.data.map { prefs ->
        StoredSession(
            userId = prefs[keyUserId],
            authProvider = prefs[keyAuthProvider],
            guidePendingForSession = prefs[keyGuidePending] ?: false
        )
    }

    suspend fun setActiveSession(
        userId: String,
        authProvider: String,
        guidePending: Boolean
    ) {
        context.pakarDataStore.edit { prefs ->
            prefs[keyUserId] = userId
            prefs[keyAuthProvider] = authProvider
            prefs[keyGuidePending] = guidePending
        }
    }

    suspend fun markGuideCompleted() {
        context.pakarDataStore.edit { prefs ->
            prefs[keyGuidePending] = false
        }
    }

    suspend fun clearSession() {
        context.pakarDataStore.edit { prefs ->
            prefs.remove(keyUserId)
            prefs.remove(keyAuthProvider)
            prefs.remove(keyGuidePending)
        }
    }
}
