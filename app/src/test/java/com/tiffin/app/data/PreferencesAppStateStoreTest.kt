package com.tiffin.app.data

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import com.tiffin.app.data.store.PreferencesAppStateStore
import com.tiffin.app.domain.model.DeliverySlot
import java.io.File
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferencesAppStateStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `persists launch count trial activation and slots then clears everything`() = runTest {
        val file = File(tempFolder.newFolder("datastore"), "tiffin_state.preferences_pb")
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = scope,
            produceFile = { file },
        )
        try {
            val store = PreferencesAppStateStore(dataStore)
            val start = Instant.parse("2026-12-24T16:15:00Z")
            val end = Instant.parse("2026-12-25T16:15:00Z")

            assertEquals(0, store.launchCount.first())
            assertEquals(1, store.incrementLaunchCount())
            assertEquals(2, store.incrementLaunchCount())
            assertEquals(2, store.launchCount.first())

            assertEquals(start, store.startTrialIfAbsent(start))
            assertEquals(start, store.startTrialIfAbsent(end))
            assertEquals(start, store.trialStartedAt.first())

            store.markPaid(end)
            store.markPaid(start)
            assertEquals(end, store.paidActivatedAt.first())

            store.saveSlot("kitchen-a", DeliverySlot.LUNCH)
            store.saveSlot("kitchen-a", DeliverySlot.DINNER)
            store.saveSlot("kitchen-b", DeliverySlot.LUNCH)
            assertEquals(DeliverySlot.DINNER, store.observeSlot("kitchen-a").first())
            assertEquals(DeliverySlot.LUNCH, store.observeSlot("kitchen-b").first())
            assertNull(store.observeSlot("kitchen-c").first())

            store.clearAll()
            assertEquals(0, store.launchCount.first())
            assertNull(store.trialStartedAt.first())
            assertNull(store.paidActivatedAt.first())
            assertNull(store.observeSlot("kitchen-a").first())
        } finally {
            scope.cancel()
        }
    }
}
