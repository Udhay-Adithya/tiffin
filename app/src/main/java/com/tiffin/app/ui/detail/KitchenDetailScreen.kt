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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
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
import com.tiffin.app.ui.components.KitchenArtwork
import com.tiffin.app.ui.components.SectionHeading
import com.tiffin.app.ui.components.SlotPicker
import com.tiffin.app.ui.components.StatePanel
import com.tiffin.app.ui.components.WeeklyMenu
import com.tiffin.app.ui.theme.LocalTiffinAccents
import com.tiffin.app.ui.theme.TiffinCream
import com.tiffin.app.ui.theme.TiffinInk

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

    when (state) {
        KitchenDetailUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
            ) {
                DetailTopBar(onBack = onBack)
                DetailLoading(modifier = Modifier.weight(1f))
            }
        }

        KitchenDetailUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
            ) {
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
                                size = 80.dp,
                                shape = RoundedCornerShape(24.dp),
                            )
                        },
                    )
                }
            }
        }

        is KitchenDetailUiState.Content -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    DetailHero(
                        kitchen = state.kitchen,
                        onBack = onBack,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-26).dp)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 20.dp),
                    ) {
                        Spacer(modifier = Modifier.height(22.dp))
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
                strokeWidth = 3.5.dp,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.detail_loading),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun DetailHero(
    kitchen: Kitchen,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(218.dp),
    ) {
        KitchenArtwork(
            kitchenId = kitchen.id,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 12.dp, top = 8.dp),
        ) {
            Surface(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = TiffinInk,
                contentColor = TiffinCream,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = TiffinCream,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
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
    val accents = LocalTiffinAccents.current

    Row(verticalAlignment = Alignment.CenterVertically) {
        DietBadge(diet = kitchen.diet)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "${kitchen.area} · " + stringResource(
                R.string.distance_away,
                KitchenFormatting.formatOneDecimal(kitchen.distanceKm),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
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
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(18.dp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Metric(
                label = stringResource(R.string.detail_rating_label),
                modifier = Modifier.weight(1f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = accents.star,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = KitchenFormatting.formatOneDecimal(kitchen.rating),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            MetricDivider()
            Metric(
                label = stringResource(R.string.detail_price_label),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(
                        R.string.price_per_tiffin,
                        KitchenFormatting.formatRupees(kitchen.pricePerTiffin),
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            MetricDivider()
            Metric(
                label = stringResource(R.string.detail_distance_label),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(
                        R.string.distance_km,
                        KitchenFormatting.formatOneDecimal(kitchen.distanceKm),
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    when (state.entitlement) {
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
        WeeklyMenu(
            menu = kitchen.weeklyMenu,
            today = state.today,
        )
    } else {
        LockedWeeklyMenuPanel()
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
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
private fun Metric(
    label: String,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.padding(horizontal = 12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        value()
    }
}

@Composable
private fun MetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

@Composable
private fun PlanStatusCard(
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AccentIconBadge(
                icon = Icons.Default.Check,
                tint = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.primary,
                size = 44.dp,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.82f),
                )
            }
        }
    }
}

@Composable
private fun LockedWeeklyMenuPanel() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            AccentIconBadge(
                icon = Icons.Default.Lock,
                tint = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.primary,
                size = 48.dp,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.weekly_menu_locked_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.inverseOnSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.weekly_menu_locked_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.82f),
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
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Text(
                text = stringResource(R.string.subscribe_supporting),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.82f),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onSubscribe,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(
                    text = stringResource(R.string.subscribe),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
