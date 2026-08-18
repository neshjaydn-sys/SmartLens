package com.smartlens.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.smartlens.domain.repository.ShieldRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShieldRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ShieldRepository {

    private object PreferencesKeys {
        val SMS_SHIELD_ENABLED = booleanPreferencesKey("sms_shield_enabled")
        val CALL_SHIELD_ENABLED = booleanPreferencesKey("call_shield_enabled")
    }

    override fun isSmsShieldEnabled(): Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.SMS_SHIELD_ENABLED] ?: false
        }

    override suspend fun setSmsShieldEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SMS_SHIELD_ENABLED] = enabled
        }
    }

    override fun isCallShieldEnabled(): Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.CALL_SHIELD_ENABLED] ?: false
        }

    override suspend fun setCallShieldEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.CALL_SHIELD_ENABLED] = enabled
        }
    }
}
