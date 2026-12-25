package com.tiffin.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.tiffin.app.di.AppContainer
import com.tiffin.app.domain.model.PaywallTrigger
import com.tiffin.app.ui.detail.KitchenDetailScreen
import com.tiffin.app.ui.detail.KitchenDetailViewModel
import com.tiffin.app.ui.list.KitchenListScreen
import com.tiffin.app.ui.list.KitchenListViewModel
import com.tiffin.app.ui.paywall.PaywallScreen
import com.tiffin.app.ui.paywall.PaywallViewModel
import com.tiffin.app.ui.startup.StartupUiState
import kotlinx.serialization.Serializable

@Serializable
internal data object KitchenListRoute

@Serializable
internal data class KitchenDetailRoute(val kitchenId: String)

@Serializable
internal data class PaywallRoute(
    val triggerKey: String,
    val kitchenId: String? = null,
)

@Composable
internal fun TiffinNavHost(
    startup: StartupUiState.Ready,
    container: AppContainer,
    onLaunchPaywallHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    LaunchedEffect(startup.openPaywallOnLaunch) {
        if (startup.openPaywallOnLaunch) {
            navController.navigate(
                PaywallRoute(triggerKey = PaywallTrigger.LAUNCH_GATE.key),
            ) {
                launchSingleTop = true
            }
            onLaunchPaywallHandled()
        }
    }

    NavHost(
        navController = navController,
        startDestination = KitchenListRoute,
        modifier = modifier,
    ) {
        composable<KitchenListRoute> {
            val viewModel: KitchenListViewModel = viewModel(factory = KitchenListViewModel.factory(container))
            val state by viewModel.state.collectAsStateWithLifecycle()
            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val debugScenario by viewModel.debugScenario.collectAsStateWithLifecycle()
            KitchenListScreen(
                state = state,
                onRetry = viewModel::retry,
                onKitchenClick = { kitchenId ->
                    navController.navigate(KitchenDetailRoute(kitchenId = kitchenId)) {
                        launchSingleTop = true
                    }
                },
                isDebugBuild = container.isDebugBuild,
                debugScenario = debugScenario,
                onDebugScenarioChange = viewModel::setDebugScenario,
                onResetOnboarding = viewModel::resetOnboarding,
                searchQuery = searchQuery,
                onSearchQueryChange = viewModel::onSearchQueryChange,
            )
        }

        composable<KitchenDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<KitchenDetailRoute>()
            val viewModel: KitchenDetailViewModel = viewModel(
                factory = KitchenDetailViewModel.factory(container, route.kitchenId),
            )
            val state by viewModel.state.collectAsStateWithLifecycle()
            KitchenDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSubscribe = {
                    navController.navigate(
                        PaywallRoute(
                            triggerKey = PaywallTrigger.SUBSCRIBE_TAP.key,
                            kitchenId = route.kitchenId,
                        ),
                    ) {
                        launchSingleTop = true
                    }
                },
                onSelectSlot = viewModel::selectDeliverySlot,
            )
        }

        composable<PaywallRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<PaywallRoute>()
            val trigger = PaywallTrigger.fromKey(route.triggerKey)
            if (trigger == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                val viewModel: PaywallViewModel = viewModel(
                    factory = PaywallViewModel.factory(
                        container = container,
                        trigger = trigger,
                        kitchenId = route.kitchenId,
                    ),
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                PaywallScreen(
                    state = state,
                    onStartTrial = viewModel::startTrialPurchase,
                    onRetry = viewModel::retry,
                    onClose = { navController.popBackStack() },
                )
            }
        }
    }
}
