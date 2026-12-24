package com.tiffin.app.data.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tiffin.app.domain.model.DeliverySlot
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class PreferencesAppStateStore(
    private val dataStore: DataStore<Preferences>,
) : AppStateStore {

    private val safeData: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    override val launchCount: Flow<Int> = safeData
        .map { preferences -> preferences[LAUNCH_COUNT_KEY] ?: 0 }
        .distinctUntilChanged()

    override val trialStartedAt: Flow<Instant?> = safeData
        .map { preferences -> preferences[TRIAL_STARTED_AT_KEY]?.let(Instant::ofEpochMilli) }
        .distinctUntilChanged()

    override val paidActivatedAt: Flow<Instant?> = safeData
        .map { preferences -> preferences[PAID_ACTIVATED_AT_KEY]?.let(Instant::ofEpochMilli) }
        .distinctUntilChanged()

    override suspend fun incrementLaunchCount(): Int {
        val updated = dataStore.edit { preferences ->
            val next = (preferences[LAUNCH_COUNT_KEY] ?: 0) + 1
            preferences[LAUNCH_COUNT_KEY] = next
        }
        return updated[LAUNCH_COUNT_KEY] ?: 1
    }

    override suspend fun startTrialIfAbsent(startedAt: Instant): Instant {
        val updated = dataStore.edit { preferences ->
            if (preferences[TRIAL_STARTED_AT_KEY] == null) {
                preferences[TRIAL_STARTED_AT_KEY] = startedAt.toEpochMilli()
            }
        }
        return Instant.ofEpochMilli(updated[TRIAL_STARTED_AT_KEY] ?: startedAt.toEpochMilli())
    }

    override suspend fun markPaid(activatedAt: Instant) {
        dataStore.edit { preferences ->
            if (preferences[PAID_ACTIVATED_AT_KEY] == null) {
                preferences[PAID_ACTIVATED_AT_KEY] = activatedAt.toEpochMilli()
            }
        }
    }

    override fun observeSlot(kitchenId: String): Flow<DeliverySlot?> = safeData
        .map { preferences ->
            val raw = preferences[slotKey(kitchenId)]
            raw?.let { stored -> DeliverySlot.entries.firstOrNull { it.name == stored } }
        }
        .distinctUntilChanged()

    override suspend fun saveSlot(kitchenId: String, slot: DeliverySlot) {
        dataStore.edit { preferences ->
            preferences[slotKey(kitchenId)] = slot.name
        }
    }

    override suspend fun clearAll() {
        dataStore.edit { preferences -> preferences.clear() }
    }

    private fun slotKey(kitchenId: String) = stringPreferencesKey("slot_$kitchenId")

    private companion object {
        val LAUNCH_COUNT_KEY = intPreferencesKey("launch_count")
        val TRIAL_STARTED_AT_KEY = longPreferencesKey("trial_started_at_ms")
        val PAID_ACTIVATED_AT_KEY = longPreferencesKey("paid_activated_at_ms")
    }
}
