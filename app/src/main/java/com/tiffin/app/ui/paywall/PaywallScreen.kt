package com.tiffin.app.ui.paywall

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiffin.app.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private val PaywallDarkGround = Color(0xFF0D1520)
private val PaywallDarkCard = Color(0xFF192434)
private val PaywallDarkSheet = Color(0xFF162232)
private val PaywallDarkBorder = Color(0xFF243347)
private val PaywallEmerald = Color(0xFF2CE39A)
private val PaywallEmeraldInk = Color(0xFF062418)
private val PaywallTextPrimary = Color(0xFFF3F6FA)
private val PaywallTextMuted = Color(0xFF8E9BB0)
private val PaywallAmber = Color(0xFFFBBF24)

private data class UpiOption(
    val name: String,
    @param:DrawableRes val logoRes: Int,
)

private val UpiOptions: List<UpiOption> = listOf(
    UpiOption(name = "GPay", logoRes = R.drawable.upi_gpay),
    UpiOption(name = "PhonePe", logoRes = R.drawable.upi_phonepe),
    UpiOption(name = "Paytm", logoRes = R.drawable.upi_paytm),
    UpiOption(name = "WhatsApp", logoRes = R.drawable.upi_whatsapp),
)

private const val EXIT_OFFER_DURATION_SECONDS = 180
private const val EXIT_OFFER_DURATION_MS = EXIT_OFFER_DURATION_SECONDS * 1_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PaywallScreen(
    state: PaywallUiState,
    onStartTrial: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showExitSheet by rememberSaveable { mutableStateOf(false) }
    var exitSheetShown by rememberSaveable { mutableStateOf(false) }
    var offerDeadlineMillis by rememberSaveable { mutableLongStateOf(0L) }
    var remainingSeconds by remember { mutableIntStateOf(EXIT_OFFER_DURATION_SECONDS) }

    LaunchedEffect(state) {
        if (state is PaywallUiState.AlreadyEntitled) {
            showExitSheet = false
            onClose()
        } else if (state !is PaywallUiState.Idle) {
            showExitSheet = false
        }
    }

    LaunchedEffect(showExitSheet, offerDeadlineMillis) {
        if (!showExitSheet || offerDeadlineMillis == 0L) return@LaunchedEffect
        while (true) {
            val remainingMs = (offerDeadlineMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingSeconds = ((remainingMs + 999L) / 1_000L).toInt()
            if (remainingMs == 0L) break
            delay(1_000L)
        }
    }

    val requestExit: () -> Unit = {
        if (state is PaywallUiState.Idle && !exitSheetShown) {
            exitSheetShown = true
            offerDeadlineMillis = System.currentTimeMillis() + EXIT_OFFER_DURATION_MS
            remainingSeconds = EXIT_OFFER_DURATION_SECONDS
            showExitSheet = true
        } else {
            onClose()
        }
    }

    val backAllowed = state is PaywallUiState.Idle ||
        state is PaywallUiState.Error ||
        state is PaywallUiState.Success
    BackHandler(enabled = true) {
        if (backAllowed) {
            requestExit()
        }
    }

    when (state) {
        PaywallUiState.Checking, PaywallUiState.AlreadyEntitled -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(PaywallDarkGround)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                if (state is PaywallUiState.Checking) {
                    CircularProgressIndicator(
                        color = PaywallEmerald,
                        trackColor = PaywallDarkCard,
                        strokeWidth = 3.dp,
                    )
                }
            }
        }

        is PaywallUiState.Idle -> PrismStyleOfferPaywall(
            offer = state.offer,
            processing = false,
            showClose = true,
            onClose = requestExit,
            onStartTrial = onStartTrial,
            modifier = modifier,
        )

        is PaywallUiState.Processing -> PrismStyleOfferPaywall(
            offer = state.offer,
            processing = true,
            showClose = false,
            onClose = onClose,
            onStartTrial = {},
            modifier = modifier,
        )

        is PaywallUiState.Success -> PaywallLayout(
            modifier = modifier,
            heroColor = MaterialTheme.colorScheme.secondary,
            heroContentColor = MaterialTheme.colorScheme.onSecondary,
            heroControlColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.18f),
            showClose = true,
            onClose = onClose,
            hero = {
                SuccessHero(
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    badgeContainer = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.2f),
                )
            },
            body = { SuccessBody(bindingNamedDate = state.bindingNamedDate) },
            bottomBar = {
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_continue),
                    onPrimary = onClose,
                    primaryEnabled = true,
                )
            },
        )

        PaywallUiState.Error -> PaywallLayout(
            modifier = modifier,
            heroColor = MaterialTheme.colorScheme.error,
            heroContentColor = MaterialTheme.colorScheme.onError,
            heroControlColor = MaterialTheme.colorScheme.onError.copy(alpha = 0.18f),
            showClose = true,
            onClose = onClose,
            hero = {
                ErrorHero(
                    contentColor = MaterialTheme.colorScheme.onError,
                    badgeContainer = MaterialTheme.colorScheme.onError.copy(alpha = 0.2f),
                )
            },
            body = { ErrorBody() },
            bottomBar = {
                PaywallBottomBar(
                    primaryLabel = stringResource(R.string.paywall_try_again),
                    onPrimary = onRetry,
                    primaryEnabled = true,
                    secondaryLabel = stringResource(R.string.paywall_not_now),
                    onSecondary = onClose,
                )
            },
        )
    }

    if (showExitSheet && state is PaywallUiState.Idle) {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
        ModalBottomSheet(
            onDismissRequest = { showExitSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            ExitOfferSheetContent(
                remainingSeconds = remainingSeconds,
                onClaim = {
                    showExitSheet = false
                    onStartTrial()
                },
                onDecline = {
                    showExitSheet = false
                    onClose()
                },
            )
        }
    }
}

@Composable
internal fun ExitOfferSheetContent(
    remainingSeconds: Int,
    onClaim: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.paywall_exit_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(18.dp))

        DiscountBadgeMark(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            sealColor = MaterialTheme.colorScheme.primary,
            symbolColor = MaterialTheme.colorScheme.onPrimary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.paywall_exit_discount),
            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.paywall_exit_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimerClockMark(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.paywall_exit_timer, formatCountdown(remainingSeconds)),
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onClaim,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(
                text = stringResource(R.string.paywall_exit_claim),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        TextButton(
            onClick = onDecline,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_exit_decline),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DiscountBadgeMark(
    containerColor: Color,
    sealColor: Color,
    symbolColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(84.dp)
            .background(color = containerColor, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(62.dp)
                .clearAndSetSemantics { },
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension / 2f
            val innerR = outerR * 0.84f
            val points = 12
            val path = Path()
            for (i in 0 until points * 2) {
                val angle = (i * PI / points) - (PI / 2.0)
                val radius = if (i % 2 == 0) outerR else innerR
                val x = center.x + (radius * cos(angle)).toFloat()
                val y = center.y + (radius * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = sealColor)

            // Percent slash and dots.
            val stroke = size.minDimension * 0.075f
            drawLine(
                color = symbolColor,
                start = Offset(size.width * 0.63f, size.height * 0.34f),
                end = Offset(size.width * 0.37f, size.height * 0.66f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = symbolColor,
                radius = size.minDimension * 0.075f,
                center = Offset(size.width * 0.38f, size.height * 0.38f),
                style = Stroke(width = stroke * 0.85f),
            )
            drawCircle(
                color = symbolColor,
                radius = size.minDimension * 0.075f,
                center = Offset(size.width * 0.62f, size.height * 0.62f),
                style = Stroke(width = stroke * 0.85f),
            )
        }
    }
}

@Composable
private fun TimerClockMark(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clearAndSetSemantics { }) {
        val stroke = size.minDimension * 0.11f
        val radius = (size.minDimension - stroke) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = stroke),
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x, center.y - radius * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x + radius * 0.42f, center.y + radius * 0.22f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun formatCountdown(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val minutes = clamped / 60
    val seconds = clamped % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}

@Composable
private fun PaywallLayout(
    heroColor: Color,
    heroContentColor: Color,
    heroControlColor: Color,
    showClose: Boolean,
    onClose: () -> Unit,
    hero: @Composable () -> Unit,
    body: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(heroColor)
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (showClose) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(color = heroControlColor, shape = CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = heroContentColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            hero()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
            body()
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                bottomBar()
            }
        }
    }
}

@Composable
private fun PrismStyleOfferPaywall(
    offer: PaywallUiState.Offer,
    processing: Boolean,
    showClose: Boolean,
    onClose: () -> Unit,
    onStartTrial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedUpiIndex by rememberSaveable { mutableIntStateOf(0) }
    val socialProofMessages = listOf(
        stringResource(R.string.paywall_social_proof_1),
        stringResource(R.string.paywall_social_proof_2),
        stringResource(R.string.paywall_social_proof_3),
        stringResource(R.string.paywall_social_proof_4),
    )
    var socialProofIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3_500L)
            socialProofIndex = (socialProofIndex + 1) % socialProofMessages.size
        }
    }

    val selectedUpi = UpiOptions[selectedUpiIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaywallDarkGround),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top close row (hidden during Processing).
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showClose) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(color = PaywallDarkCard, shape = CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = PaywallTextPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (showClose) {
                    TextButton(
                        onClick = onClose,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.paywall_not_now),
                            style = MaterialTheme.typography.labelLarge,
                            color = PaywallTextMuted,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Banner headline flanked by thin emerald lines.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.5.dp)
                        .background(PaywallEmerald.copy(alpha = 0.55f)),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.paywall_banner),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = PaywallEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.5.dp)
                        .background(PaywallEmerald.copy(alpha = 0.55f)),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Live-style social proof pill (simulated copy).
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PaywallDarkCard,
                border = BorderStroke(1.dp, PaywallDarkBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BoltIcon(
                        color = PaywallEmerald,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AnimatedContent(
                        targetState = socialProofMessages[socialProofIndex],
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "social_proof_ticker",
                        modifier = Modifier.weight(1f, fill = false),
                    ) { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelMedium,
                            color = PaywallTextPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.paywall_free_headline),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = PaywallTextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(R.string.paywall_hero_price),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 76.sp,
                    lineHeight = 82.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = PaywallEmerald,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(5) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PaywallAmber,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.paywall_rating_summary),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = PaywallTextPrimary,
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Subtle muted autopay disclosure line (keeps exact spec sentence and testTag).
            Text(
                text = offer.disclosure,
                style = MaterialTheme.typography.bodySmall,
                color = PaywallTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .testTag("paywall_disclosure"),
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 4-column feature strip.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DarkFeatureTile(
                    icon = Icons.Default.DateRange,
                    label = stringResource(R.string.paywall_feat_menu),
                    modifier = Modifier.weight(1f),
                )
                DarkFeatureTile(
                    icon = Icons.Default.Place,
                    label = stringResource(R.string.paywall_feat_slots),
                    modifier = Modifier.weight(1f),
                )
                DarkFeatureTile(
                    icon = Icons.Default.Home,
                    label = stringResource(R.string.paywall_feat_kitchens),
                    modifier = Modifier.weight(1f),
                )
                DarkFeatureTile(
                    icon = Icons.Default.Check,
                    label = stringResource(R.string.paywall_feat_cancel),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = stringResource(R.string.paywall_supports_upi),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PaywallTextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PaywallDarkCard,
                border = BorderStroke(1.dp, PaywallDarkBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UpiOptions.forEachIndexed { index, option ->
                        val selected = index == selectedUpiIndex
                        UpiAppChip(
                            option = option,
                            selected = selected,
                            onClick = { selectedUpiIndex = index },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = PaywallDarkGround,
                        border = BorderStroke(1.dp, PaywallDarkBorder),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.paywall_upi_more),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = PaywallTextPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Sticky elevated payment sheet bar.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = PaywallDarkSheet,
            contentColor = PaywallTextPrimary,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UpiMiniBadge(option = selectedUpi)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = selectedUpi.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PaywallTextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { selectedUpiIndex = (selectedUpiIndex + 1) % UpiOptions.size },
                        enabled = !processing,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.paywall_change),
                            style = MaterialTheme.typography.labelLarge,
                            color = PaywallEmerald,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onStartTrial,
                    enabled = !processing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PaywallEmerald,
                        contentColor = PaywallEmeraldInk,
                        disabledContainerColor = PaywallDarkBorder,
                        disabledContentColor = PaywallTextMuted,
                    ),
                ) {
                    if (processing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = LocalContentColor.current,
                            strokeWidth = 2.2.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = stringResource(
                            if (processing) R.string.paywall_processing else R.string.paywall_start_cta,
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = PaywallEmerald,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.paywall_secure_payments),
                        style = MaterialTheme.typography.labelMedium,
                        color = PaywallEmerald,
                    )
                }
            }
        }
    }
}

@Composable
private fun DarkFeatureTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(54.dp),
            shape = RoundedCornerShape(14.dp),
            color = PaywallDarkCard,
            border = BorderStroke(1.dp, PaywallDarkBorder),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PaywallTextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PaywallTextMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UpiAppChip(
    option: UpiOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.RadioButton,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = if (selected) {
            BorderStroke(2.dp, PaywallEmerald)
        } else {
            null
        },
    ) {
        Box(
            modifier = Modifier.padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = option.logoRes),
                contentDescription = option.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun UpiMiniBadge(option: UpiOption) {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
    ) {
        Box(
            modifier = Modifier.padding(5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = option.logoRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun BoltIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clearAndSetSemantics { }) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.58f, 0f)
            lineTo(w * 0.14f, h * 0.56f)
            lineTo(w * 0.48f, h * 0.56f)
            lineTo(w * 0.42f, h)
            lineTo(w * 0.86f, h * 0.42f)
            lineTo(w * 0.52f, h * 0.42f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun SuccessHero(
    contentColor: Color,
    badgeContainer: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(74.dp)
                .background(color = badgeContainer, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(color = contentColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.paywall_success_title),
            style = MaterialTheme.typography.displaySmall,
            color = contentColor,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.paywall_success_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor.copy(alpha = 0.88f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ErrorHero(
    contentColor: Color,
    badgeContainer: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(color = badgeContainer, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.paywall_error_title),
            style = MaterialTheme.typography.headlineLarge,
            color = contentColor,
        )
    }
}

@Composable
private fun SuccessBody(bindingNamedDate: String) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = stringResource(R.string.paywall_success_body, bindingNamedDate),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                SummaryRow(
                    label = stringResource(R.string.paywall_success_status_label),
                    value = {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.paywall_success_status_value),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))
                SummaryRow(
                    label = stringResource(R.string.paywall_success_today_label),
                    valueText = stringResource(R.string.paywall_success_today_value),
                    emphasize = true,
                )
                Spacer(modifier = Modifier.height(12.dp))
                SummaryRow(
                    label = stringResource(R.string.paywall_success_starts_label),
                    valueText = bindingNamedDate,
                )
                Spacer(modifier = Modifier.height(12.dp))
                SummaryRow(
                    label = stringResource(R.string.paywall_success_price_label),
                    valueText = stringResource(R.string.paywall_success_price_value),
                )
            }
        }

        Column {
            Text(
                text = stringResource(R.string.paywall_success_unlocked_heading),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column {
                    UnlockedFeatureRow(
                        icon = Icons.Default.DateRange,
                        title = stringResource(R.string.paywall_success_feature_menu_title),
                        body = stringResource(R.string.paywall_success_feature_menu_body),
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    UnlockedFeatureRow(
                        icon = Icons.Default.Place,
                        title = stringResource(R.string.paywall_success_feature_slot_title),
                        body = stringResource(R.string.paywall_success_feature_slot_body),
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    UnlockedFeatureRow(
                        icon = Icons.Default.Info,
                        title = stringResource(R.string.paywall_success_feature_cancel_title),
                        body = stringResource(R.string.paywall_success_feature_cancel_body),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    valueText: String,
    emphasize: Boolean = false,
) {
    SummaryRow(
        label = label,
        value = {
            Text(
                text = valueText,
                style = if (emphasize) {
                    MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                } else {
                    MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                },
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
            )
        },
    )
}

@Composable
private fun SummaryRow(
    label: String,
    value: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            value()
        }
    }
}

@Composable
private fun UnlockedFeatureRow(
    icon: ImageVector,
    title: String,
    body: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ErrorBody() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = stringResource(R.string.paywall_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        )
    }
}

@Composable
private fun PaywallBottomBar(
    primaryLabel: String,
    onPrimary: () -> Unit,
    primaryEnabled: Boolean,
    loading: Boolean = false,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Button(
            onClick = onPrimary,
            enabled = primaryEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.2.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = primaryLabel,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(modifier = Modifier.height(2.dp))
            TextButton(
                onClick = onSecondary,
                enabled = primaryEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(
                    text = secondaryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
