package com.tiffin.app.di

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.tiffin.app.BuildConfig
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.LogcatAnalytics
import com.tiffin.app.data.parser.KitchenCatalogParser
import com.tiffin.app.data.repository.DefaultDebugControls
import com.tiffin.app.data.repository.DefaultDeliverySlotRepository
import com.tiffin.app.data.repository.DefaultEntitlementRepository
import com.tiffin.app.data.repository.DefaultKitchenRepository
import com.tiffin.app.data.repository.DefaultLaunchRepository
import com.tiffin.app.data.source.AssetKitchenLocalDataSource
import com.tiffin.app.data.store.PreferencesAppStateStore
import com.tiffin.app.domain.repository.DebugControls
import com.tiffin.app.domain.repository.DeliverySlotRepository
import com.tiffin.app.domain.repository.EntitlementRepository
import com.tiffin.app.domain.repository.KitchenRepository
import com.tiffin.app.domain.repository.LaunchRepository
import com.tiffin.app.domain.usecase.GetKitchenUseCase
import com.tiffin.app.domain.usecase.GetKitchensUseCase
import com.tiffin.app.domain.usecase.ObserveDeliverySlotUseCase
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.RecordLaunchUseCase
import com.tiffin.app.domain.usecase.SelectDeliverySlotUseCase
import com.tiffin.app.domain.usecase.StartTrialUseCase
import java.time.Clock
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.Dispatchers

class AppContainer(
    context: Context,
    val clock: Clock = Clock.systemDefaultZone(),
    val locale: Locale = Locale.getDefault(),
) {
    private val appContext: Context = context.applicationContext

    val analytics: Analytics = LogcatAnalytics()

    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { appContext.preferencesDataStoreFile("tiffin_state") },
    )

    private val stateStore = PreferencesAppStateStore(dataStore)

    val debugControls: DebugControls = DefaultDebugControls(stateStore)

    private val kitchenRepository: KitchenRepository = DefaultKitchenRepository(
        localDataSource = AssetKitchenLocalDataSource(appContext.assets, Dispatchers.IO),
        parser = KitchenCatalogParser(),
        debugControls = debugControls,
        ioDispatcher = Dispatchers.IO,
    )

    private val launchRepository: LaunchRepository = DefaultLaunchRepository(stateStore)

    private val entitlementRepository: EntitlementRepository = DefaultEntitlementRepository(
        store = stateStore,
        clock = clock,
    )

    private val deliverySlotRepository: DeliverySlotRepository = DefaultDeliverySlotRepository(stateStore)

    val getKitchens: GetKitchensUseCase = GetKitchensUseCase(kitchenRepository)
    val getKitchen: GetKitchenUseCase = GetKitchenUseCase(kitchenRepository)
    val recordLaunch: RecordLaunchUseCase = RecordLaunchUseCase(launchRepository)
    val observeEntitlement: ObserveEntitlementUseCase = ObserveEntitlementUseCase(entitlementRepository)
    val startTrial: StartTrialUseCase = StartTrialUseCase(entitlementRepository)
    val observeSlot: ObserveDeliverySlotUseCase = ObserveDeliverySlotUseCase(deliverySlotRepository)
    val selectSlot: SelectDeliverySlotUseCase = SelectDeliverySlotUseCase(deliverySlotRepository)

    val zoneId: ZoneId get() = clock.zone
    val isDebugBuild: Boolean = BuildConfig.DEBUG
}
