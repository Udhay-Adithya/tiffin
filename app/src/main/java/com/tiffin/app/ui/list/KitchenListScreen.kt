package com.tiffin.app.ui.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.tiffin.app.R
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.ui.components.AccentIconBadge
import com.tiffin.app.ui.components.HeroTiffinPhoto
import com.tiffin.app.ui.components.KitchenCard
import com.tiffin.app.ui.components.StatePanel
import com.tiffin.app.ui.components.TiffinBowlMark
import com.tiffin.app.ui.theme.LocalTiffinAccents
import kotlinx.coroutines.flow.distinctUntilChanged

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
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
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
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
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
                            size = 76.dp,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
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
                            size = 72.dp,
                        )
                    },
                )

                is KitchenListUiState.Content -> {
                    if (state.kitchens.isEmpty() && searchQuery.isNotBlank()) {
                        StatePanel(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.list_search_empty, searchQuery.trim()),
                            message = stringResource(R.string.list_search_empty_hint),
                            actionLabel = stringResource(R.string.list_search_clear),
                            onAction = { onSearchQueryChange("") },
                            illustration = {
                                AccentIconBadge(
                                    icon = Icons.Default.Search,
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    size = 72.dp,
                                )
                            },
                        )
                    } else {
                        KitchenListContent(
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
    }
}

@Composable
private fun ListHero(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isDebugBuild: Boolean,
    debugScenario: LoadScenario,
    onDebugScenarioChange: (LoadScenario) -> Unit,
    onResetOnboarding: () -> Unit,
) {
    val accents = LocalTiffinAccents.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(accents.heroBackground)
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 10.dp, bottom = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiffinBowlMark(
                size = 38.dp,
                containerColor = accents.heroControlContainer,
                contentColor = accents.heroContent,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = accents.heroContent,
                )
                Text(
                    text = stringResource(R.string.startup_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = accents.heroMutedContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isDebugBuild) {
                DebugMenu(
                    scenario = debugScenario,
                    onScenarioChange = onDebugScenarioChange,
                    onResetOnboarding = onResetOnboarding,
                    controlContainerColor = accents.heroControlContainer,
                    iconTint = accents.heroContent,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        KitchenSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
        )

        AnimatedVisibility(
            visible = searchQuery.isBlank(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.list_heading),
                        style = MaterialTheme.typography.headlineMedium,
                        color = accents.heroContent,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.list_subheading),
                        style = MaterialTheme.typography.bodySmall,
                        color = accents.heroMutedContent,
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                HeroTiffinPhoto(
                    size = 90.dp,
                    ringColor = accents.heroContent.copy(alpha = 0.28f),
                )
            }
        }
    }
}

@Composable
private fun KitchenSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val textFieldState = rememberTextFieldState(initialText = query)
    val currentQuery by rememberUpdatedState(query)
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { value ->
                if (value != currentQuery) {
                    currentOnQueryChange(value)
                }
            }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = if (query.isNotEmpty()) 4.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.list_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    state = textFieldState,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = { focusManager.clearFocus() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.list_search_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DebugMenu(
    scenario: LoadScenario,
    onScenarioChange: (LoadScenario) -> Unit,
    onResetOnboarding: () -> Unit,
    controlContainerColor: Color,
    iconTint: Color,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(color = controlContainerColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.debug_tools),
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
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
                strokeWidth = 3.dp,
            )
            Spacer(modifier = Modifier.height(16.dp))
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.list_kitchens_heading),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = pluralStringResource(R.plurals.kitchen_count, kitchenCount, kitchenCount),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
