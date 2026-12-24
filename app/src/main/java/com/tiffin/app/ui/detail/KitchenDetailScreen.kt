package com.tiffin.app.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.tiffin.app.R
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.policy.KitchenFormatting
import com.tiffin.app.ui.components.AccentIconBadge
import com.tiffin.app.ui.components.DietBadge
import com.tiffin.app.ui.components.MenuDayCard
import com.tiffin.app.ui.components.SectionHeading
import com.tiffin.app.ui.components.SlotPicker
import com.tiffin.app.ui.components.StatePanel
import com.tiffin.app.ui.theme.LocalTiffinAccents

@Composable
internal fun KitchenDetailScreen(
    state: KitchenDetailUiState,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    onSelectSlot: (DeliverySlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    var subscribeLocked by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        subscribeLocked = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        when (state) {
            KitchenDetailUiState.Loading -> {
                DetailTopBar(onBack = onBack)
                DetailLoading(modifier = Modifier.weight(1f))
            }

            KitchenDetailUiState.Error -> {
                DetailTopBar(onBack = onBack)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    StatePanel(
                        title = stringResource(R.string.detail_not_found),
                        message = stringResource(R.string.detail_not_found_hint),
                        actionLabel = stringResource(R.string.back_to_kitchens),
                        onAction = onBack,
                        illustration = {
                            AccentIconBadge(
                                icon = Icons.Default.Warning,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                            )
                        },
                    )
                }
            }

            is KitchenDetailUiState.Content -> {
                DetailTopBar(onBack = onBack)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                ) {
                    DetailContent(
                        state = state,
                        onSelectSlot = onSelectSlot,
                    )
                    Spacer(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .height(24.dp),
                    )
                }
                if (!state.entitlement.isEntitled) {
                    SubscribeBar(
                        enabled = !subscribeLocked,
                        onSubscribe = {
                            if (!subscribeLocked) {
                                subscribeLocked = true
                                onSubscribe()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun DetailLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
                strokeWidth = 3.dp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.detail_loading),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DetailContent(
    state: KitchenDetailUiState.Content,
    onSelectSlot: (DeliverySlot) -> Unit,
) {
    val kitchen = state.kitchen
    val entitled = state.entitlement.isEntitled

    Spacer(modifier = Modifier.height(4.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        DietBadge(diet = kitchen.diet)
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "${kitchen.area} · " + stringResource(
                R.string.distance_away,
                KitchenFormatting.formatOneDecimal(kitchen.distanceKm),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = kitchen.name,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = kitchen.cuisine,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = kitchen.description,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(18.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatCard(
            label = stringResource(R.string.detail_rating_label),
            value = KitchenFormatting.formatOneDecimal(kitchen.rating),
            modifier = Modifier.weight(1f),
            leadingIcon = Icons.Default.Star,
            iconTint = LocalTiffinAccents.current.star,
        )
        StatCard(
            label = stringResource(R.string.detail_price_label),
            value = stringResource(
                R.string.price_per_tiffin,
                KitchenFormatting.formatRupees(kitchen.pricePerTiffin),
            ),
            modifier = Modifier.weight(1f),
        )
    }

    when (val entitlement = state.entitlement) {
        is Entitlement.Trial -> {
            Spacer(modifier = Modifier.height(14.dp))
            PlanStatusCard(
                title = stringResource(R.string.trial_active),
                body = stringResource(
                    R.string.trial_starts_on,
                    state.namedPlanDate.orEmpty(),
                ),
            )
        }

        is Entitlement.Paid -> {
            Spacer(modifier = Modifier.height(14.dp))
            PlanStatusCard(
                title = stringResource(R.string.plan_active),
                body = stringResource(R.string.plan_price),
            )
        }

        Entitlement.Free -> Unit
    }

    Spacer(modifier = Modifier.height(26.dp))
    SectionHeading(
        title = stringResource(R.string.weekly_menu_title),
        subtitle = if (entitled) stringResource(R.string.weekly_menu_subtitle) else null,
    )
    Spacer(modifier = Modifier.height(12.dp))
    if (entitled) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            kitchen.weeklyMenu.forEach { menuDay ->
                MenuDayCard(
                    menuDay = menuDay,
                    isToday = menuDay.day == state.today,
                )
            }
        }
    } else {
        LockedWeeklyMenuCard()
    }

    Spacer(modifier = Modifier.height(26.dp))
    SectionHeading(
        title = stringResource(R.string.delivery_slot_title),
        subtitle = if (entitled) stringResource(R.string.delivery_slot_subtitle) else null,
    )
    Spacer(modifier = Modifier.height(12.dp))
    if (entitled) {
        SlotPicker(
            selectedSlot = state.selectedSlot,
            onSlotSelected = onSelectSlot,
        )
    } else {
        LockedSlotCard()
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    iconTint: Color = Color.Unspecified,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun PlanStatusCard(
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(999.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.86f),
                )
            }
        }
    }
}

@Composable
private fun LockedWeeklyMenuCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top,
        ) {
            AccentIconBadge(
                icon = Icons.Default.Lock,
                tint = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.weekly_menu_locked_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.weekly_menu_locked_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun LockedSlotCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.delivery_slot_locked),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SubscribeBar(
    enabled: Boolean,
    onSubscribe: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.subscribe_supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onSubscribe,
                    enabled = enabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.subscribe),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}
