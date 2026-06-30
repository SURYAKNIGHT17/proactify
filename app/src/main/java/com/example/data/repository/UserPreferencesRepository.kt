package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val USER_NAME = stringPreferencesKey("user_name")
        val AI_VOICE = stringPreferencesKey("ai_voice")
    }

    val userNameFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[USER_NAME] ?: "Jordan"
        }

    val aiVoiceFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[AI_VOICE] ?: "Nova (Neutral)"
        }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME] = name
        }
    }

    suspend fun updateAiVoice(voice: String) {
        context.dataStore.edit { preferences ->
            preferences[AI_VOICE] = voice
        }
    }
}
