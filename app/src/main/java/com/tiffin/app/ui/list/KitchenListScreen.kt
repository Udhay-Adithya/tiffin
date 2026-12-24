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
import androidx.compose.ui.draw.clip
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
import com.tiffin.app.ui.components.TiffinDabbaIllustration
import com.tiffin.app.ui.theme.ChilliRed
import com.tiffin.app.ui.theme.TiffinCream
import com.tiffin.app.ui.theme.TiffinInk
import com.tiffin.app.ui.theme.TiffinSaffron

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
            .navigationBarsPadding(),
    ) {
        ListHero(
            isDebugBuild = isDebugBuild,
            debugScenario = debugScenario,
            onDebugScenarioChange = onDebugScenarioChange,
            onResetOnboarding = onResetOnboarding,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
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
                            size = 84.dp,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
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
                            size = 80.dp,
                            shape = RoundedCornerShape(24.dp),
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
}

@Composable
private fun ListHero(
    isDebugBuild: Boolean,
    debugScenario: LoadScenario,
    onDebugScenarioChange: (LoadScenario) -> Unit,
    onResetOnboarding: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(TiffinInk)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiffinBowlMark(
                size = 36.dp,
                containerColor = ChilliRed,
                contentColor = TiffinCream,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = TiffinCream,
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

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.list_heading),
            style = MaterialTheme.typography.displaySmall,
            color = TiffinCream,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(R.string.list_subheading),
                style = MaterialTheme.typography.bodyMedium,
                color = TiffinCream.copy(alpha = 0.82f),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            TiffinDabbaIllustration(
                modifier = Modifier.size(84.dp),
                bodyColor = TiffinCream,
                accentColor = TiffinSaffron,
                steamColor = TiffinCream.copy(alpha = 0.70f),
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
                tint = TiffinCream,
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
            modifier = Modifier.padding(bottom = 48.dp),
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
                strokeWidth = 3.5.dp,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.list_loading),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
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
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.list_kitchens_heading),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = pluralStringResource(R.plurals.kitchen_count, kitchenCount, kitchenCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}
