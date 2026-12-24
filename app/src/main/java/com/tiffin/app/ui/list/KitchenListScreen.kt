package com.tiffin.app.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.tiffin.app.R
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.ui.components.AccentIconBadge
import com.tiffin.app.ui.components.KitchenCard
import com.tiffin.app.ui.components.StatePanel
import com.tiffin.app.ui.components.TiffinBowlMark

@Composable
internal fun KitchenListScreen(
    state: KitchenListUiState,
    onRetry: () -> Unit,
    onKitchenClick: (String) -> Unit,
    isDebugBuild: Boolean,
    debugScenario: LoadScenario,
    onDebugScenarioChange: (LoadScenario) -> Unit,
    onResetOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var navigationLocked by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        navigationLocked = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ListTopBar(
            isDebugBuild = isDebugBuild,
            debugScenario = debugScenario,
            onDebugScenarioChange = onDebugScenarioChange,
            onResetOnboarding = onResetOnboarding,
        )

        when (state) {
            KitchenListUiState.Loading -> ListLoading()
            KitchenListUiState.Empty -> StatePanel(
                modifier = Modifier.fillMaxSize(),
                title = stringResource(R.string.list_empty),
                message = stringResource(R.string.list_empty_hint),
                actionLabel = stringResource(R.string.retry),
                onAction = onRetry,
                illustration = {
                    TiffinBowlMark(
                        size = 72.dp,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                },
            )

            KitchenListUiState.Error -> StatePanel(
                modifier = Modifier.fillMaxSize(),
                title = stringResource(R.string.list_error),
                message = stringResource(R.string.list_error_hint),
                actionLabel = stringResource(R.string.retry),
                onAction = onRetry,
                illustration = {
                    AccentIconBadge(
                        icon = Icons.Default.Warning,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    )
                },
            )

            is KitchenListUiState.Content -> KitchenListContent(
                kitchens = state.kitchens,
                listState = listState,
                onKitchenClick = { kitchenId ->
                    if (!navigationLocked) {
                        navigationLocked = true
                        onKitchenClick(kitchenId)
                    }
                },
            )
        }
    }
}

@Composable
private fun ListTopBar(
    isDebugBuild: Boolean,
    debugScenario: LoadScenario,
    onDebugScenarioChange: (LoadScenario) -> Unit,
    onResetOnboarding: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiffinBowlMark(size = 38.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (isDebugBuild) {
            DebugMenu(
                scenario = debugScenario,
                onScenarioChange = onDebugScenarioChange,
                onResetOnboarding = onResetOnboarding,
            )
        }
    }
}

@Composable
private fun DebugMenu(
    scenario: LoadScenario,
    onScenarioChange: (LoadScenario) -> Unit,
    onResetOnboarding: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.debug_tools),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            Text(
                text = stringResource(R.string.debug_scenarios),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            LoadScenario.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(scenarioLabel(option)) },
                    onClick = {
                        expanded = false
                        onScenarioChange(option)
                    },
                    leadingIcon = {
                        if (option == scenario) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Spacer(modifier = Modifier.size(24.dp))
                        }
                    },
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.debug_reset_onboarding)) },
                onClick = {
                    expanded = false
                    onResetOnboarding()
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }
    }
}

@Composable
private fun scenarioLabel(scenario: LoadScenario): String = stringResource(
    when (scenario) {
        LoadScenario.NORMAL -> R.string.debug_scenario_normal
        LoadScenario.SLOW -> R.string.debug_scenario_slow
        LoadScenario.EMPTY -> R.string.debug_scenario_empty
        LoadScenario.ERROR -> R.string.debug_scenario_error
    },
)

@Composable
private fun ListLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 56.dp),
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
                strokeWidth = 3.dp,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.list_loading),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun KitchenListContent(
    kitchens: List<Kitchen>,
    listState: LazyListState,
    onKitchenClick: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "list-header") {
            ListHeader(kitchenCount = kitchens.size)
        }
        items(
            items = kitchens,
            key = { kitchen -> kitchen.id },
        ) { kitchen ->
            KitchenCard(
                kitchen = kitchen,
                onClick = { onKitchenClick(kitchen.id) },
            )
        }
    }
}

@Composable
private fun ListHeader(kitchenCount: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.list_heading),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.list_subheading),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                text = pluralStringResource(R.plurals.kitchen_count, kitchenCount, kitchenCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
