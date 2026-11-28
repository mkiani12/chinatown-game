package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.ChinatownEngine
import com.example.game.model.BusinessType
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameState
import com.example.game.model.PlayerState
import com.example.game.model.TradeOffer
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedGoldBright
import com.example.ui.theme.BurnishedGoldContainer
import com.example.ui.theme.HairlineSepia
import com.example.ui.theme.ImperialJade
import com.example.ui.theme.IvoryCardSurface
import com.example.ui.theme.LacquerRed
import com.example.ui.theme.MahoganyInk
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.clanColor
import com.example.ui.viewmodel.SessionUiState
import com.example.ui.viewmodel.TradeDraft

/**
 * Redesigned Bottom Match Console featuring:
 * 1. Pinned Phase Action Bar with clear 1-line step cue, direct CTA, and Full-Screen / Split toggle.
 * 2. Icon + Label Tab Selector with live numeric badge counters (Hand, Trade Desk, Ledger).
 * 3. Spacious scrollable Hand, Full-Screen-capable Trade Desk, and Ledger views.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchConsolePane(
    gameState: GameState,
    viewingPlayer: PlayerState,
    uiState: SessionUiState,
    selectedTab: Int,
    isFullScreen: Boolean,
    handBadgeCount: Int,
    incomingOfferCount: Int,
    totalPendingOfferCount: Int,
    unreadLedgerCount: Int,
    onToggleFullScreen: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onToggleKeepLot: (Int) -> Unit,
    onConfirmKeepLots: () -> Unit,
    onDrawShops: () -> Unit,
    onSelectShopToBuild: (String?) -> Unit,
    onUpdateTradeDraft: ((TradeDraft) -> TradeDraft) -> Unit,
    onSendTradeOffer: () -> Unit,
    onRespondTradeOffer: (String, Boolean) -> Unit,
    onCounterTradeOffer: (TradeOffer) -> Unit,
    onOpenTradeDeskModal: () -> Unit,
    onToggleDoneTrading: (Boolean) -> Unit,
    onToggleDoneBuilding: (Boolean) -> Unit,
    onSwitchPassAndPlayPlayer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val haptics = rememberBoardHaptics()
    val phase = gameState.phaseEnum()

    val consoleBorderColor by animateColorAsState(
        targetValue = if (isFullScreen) BurnishedGold else HairlineSepia,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "consoleBorderColor",
    )
    val consoleElevation by animateDpAsState(
        targetValue = if (isFullScreen) 8.dp else 2.dp,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "consoleElevation",
    )
    val consoleCornerRadius by animateDpAsState(
        targetValue = if (isFullScreen) 14.dp else 16.dp,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "consoleCornerRadius",
    )

    Surface(
        shape = RoundedCornerShape(consoleCornerRadius),
        color = IvoryCardSurface,
        border = BorderStroke(1.2.dp, consoleBorderColor),
        shadowElevation = consoleElevation,
        modifier = modifier.testTag("match_console_pane"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned Phase Action Bar + Expand/Collapse Full-Screen Toggle
            PinnedPhaseActionBar(
                gameState = gameState,
                viewingPlayer = viewingPlayer,
                selectedKeepLots = uiState.selectedKeepLots,
                selectedShopToBuild = uiState.selectedShopToBuild,
                incomingOfferCount = incomingOfferCount,
                isFullScreen = isFullScreen,
                onToggleFullScreen = {
                    haptics.cardTap()
                    onToggleFullScreen()
                },
                onConfirmKeepLots = {
                    haptics.milestoneConfirm()
                    onConfirmKeepLots()
                },
                onDrawShops = {
                    haptics.drawTiles()
                    onDrawShops()
                },
                onToggleDoneTrading = {
                    haptics.milestoneConfirm()
                    onToggleDoneTrading(!viewingPlayer.doneTrading)
                },
                onToggleDoneBuilding = {
                    haptics.milestoneConfirm()
                    onToggleDoneBuilding(!viewingPlayer.doneBuilding)
                },
            )

            // 2. Pass-and-Play human seat switcher during Trade phase
            if (gameState.modeEnum() == GameMode.PASS_AND_PLAY &&
                phase == GamePhase.TRADE &&
                gameState.players.count { !it.isBot } > 1
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentSurface)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.actingLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    gameState.players.filter { !it.isBot }.forEach { p ->
                        val active = p.id == viewingPlayer.id
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (!active) {
                                    haptics.cardTap()
                                    onSwitchPassAndPlayPlayer(p.id)
                                }
                            },
                            leadingIcon = {
                                PixelAvatarMedallion(
                                    avatarId = p.avatarId,
                                    ringColor = clanColor(p.colorIndex),
                                    size = 20.dp,
                                    isActive = active,
                                )
                            },
                            label = { Text(p.name.take(10), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(32.dp),
                        )
                    }
                }
            }

            // 3. Icon + Label Tab Selector with Live Counters
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ParchmentSurface,
                contentColor = LacquerRed,
                indicator = { tabPositions ->
                    if (selectedTab in tabPositions.indices) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 3.dp,
                            color = LacquerRed,
                        )
                    }
                },
            ) {
                ConsoleTabItem(
                    selected = selectedTab == 0,
                    icon = Icons.Default.Style,
                    label = strings.tabHand,
                    badgeCount = handBadgeCount,
                    badgeContainerColor = ImperialJade,
                    testTag = "console_tab_hand",
                    onClick = {
                        haptics.cardTap()
                        onSelectTab(0)
                    },
                )
                ConsoleTabItem(
                    selected = selectedTab == 1,
                    icon = Icons.Default.Handshake,
                    label = strings.tabTradeDesk,
                    badgeCount = totalPendingOfferCount,
                    badgeContainerColor = if (incomingOfferCount > 0) LacquerRed else BurnishedGold,
                    testTag = "console_tab_trade",
                    onClick = {
                        haptics.cardTap()
                        onSelectTab(1)
                    },
                )
                ConsoleTabItem(
                    selected = selectedTab == 2,
                    icon = Icons.Default.ReceiptLong,
                    label = strings.tabLedger,
                    badgeCount = unreadLedgerCount,
                    badgeContainerColor = MahoganyInk,
                    testTag = "console_tab_ledger",
                    onClick = {
                        haptics.cardTap()
                        onSelectTab(2)
                    },
                )
            }

            HorizontalDivider(color = HairlineSepia)

            // 4. Scrollable Active Tab Content with smooth slide-in & fade transitions
            AnimatedContent(
                targetState = isFullScreen to selectedTab,
                transitionSpec = {
                    val (prevFull, prevTab) = initialState
                    val (nextFull, nextTab) = targetState
                    when {
                        prevFull != nextFull && nextFull -> {
                            // Entering Full-Screen: slide up gently + fade in
                            (slideInVertically(
                                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                                initialOffsetY = { (it / 10).coerceAtMost(88) },
                            ) + fadeIn(
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                            )) togetherWith (slideOutVertically(
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                targetOffsetY = { -(it / 16).coerceAtMost(48) },
                            ) + fadeOut(
                                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                            ))
                        }
                        prevFull != nextFull && !nextFull -> {
                            // Returning to Default Split: slide down gently + fade in
                            (slideInVertically(
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                initialOffsetY = { -(it / 10).coerceAtMost(72) },
                            ) + fadeIn(
                                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                            )) togetherWith (slideOutVertically(
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                targetOffsetY = { (it / 14).coerceAtMost(56) },
                            ) + fadeOut(
                                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                            ))
                        }
                        else -> {
                            // Switching console tabs: subtle directional horizontal slide + fade
                            val dir = if (nextTab >= prevTab) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
                                initialOffsetX = { dir * (it / 14).coerceAtMost(44) },
                            ) + fadeIn(
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            )) togetherWith (slideOutHorizontally(
                                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                                targetOffsetX = { -dir * (it / 18).coerceAtMost(32) },
                            ) + fadeOut(
                                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                            ))
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "consoleModeAndTabContent",
            ) { (fullScreenMode, activeTab) ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (activeTab) {
                        0 -> PhaseAndHandPanel(
                            gameState = gameState,
                            viewingPlayer = viewingPlayer,
                            selectedKeepLots = uiState.selectedKeepLots,
                            selectedShopToBuild = uiState.selectedShopToBuild,
                            onToggleKeepLot = onToggleKeepLot,
                            onConfirmKeepLots = onConfirmKeepLots,
                            onDrawShops = onDrawShops,
                            onSelectShopToBuild = onSelectShopToBuild,
                            onToggleDoneBuilding = onToggleDoneBuilding,
                        )
                        1 -> TradeDeskPanel(
                            gameState = gameState,
                            viewingPlayer = viewingPlayer,
                            tradeDraft = uiState.tradeDraft,
                            onUpdateDraft = onUpdateTradeDraft,
                            onSendOffer = onSendTradeOffer,
                            onRespondOffer = onRespondTradeOffer,
                            onCounterOffer = onCounterTradeOffer,
                            onToggleDoneTrading = onToggleDoneTrading,
                            onOpenTradeDeskModal = onOpenTradeDeskModal,
                            isFullScreen = fullScreenMode,
                        )
                        2 -> LedgerFeedPanel(gameState = gameState)
                    }
                }
            }
        }
    }
}

@Composable
private fun PinnedPhaseActionBar(
    gameState: GameState,
    viewingPlayer: PlayerState,
    selectedKeepLots: Set<Int>,
    selectedShopToBuild: String?,
    incomingOfferCount: Int,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    onConfirmKeepLots: () -> Unit,
    onDrawShops: () -> Unit,
    onToggleDoneTrading: () -> Unit,
    onToggleDoneBuilding: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val phase = gameState.phaseEnum()
    val quota = ChinatownEngine.quotaFor(gameState.players.size, gameState.year)

    val phaseIcon: ImageVector
    val cueTitle: String
    val cueAccent: Color
    var ctaLabel: String? = null
    var ctaEnabled = true
    var ctaColor = LacquerRed
    var ctaTag = "pinned_phase_cta"
    var onCtaClick: (() -> Unit)? = null

    when (phase) {
        GamePhase.DEAL_LOTS -> {
            phaseIcon = Icons.Default.Map
            val needed = minOf(quota.keepLots, viewingPlayer.dealtLotIds.size)
            if (viewingPlayer.lotSelectionDone) {
                cueTitle = strings.stepCueWaitOthers
                cueAccent = ImperialJade
            } else {
                cueTitle = String.format(
                    strings.selectDealtCardsPrompt,
                    strings.digits(needed),
                    strings.digits(viewingPlayer.dealtLotIds.size),
                )
                cueAccent = LacquerRed
                ctaLabel = "${strings.digits(selectedKeepLots.size)}/${strings.digits(needed)}"
                ctaEnabled = selectedKeepLots.size == needed
                ctaColor = ImperialJade
                ctaTag = "pinned_confirm_keep_lots_button"
                onCtaClick = onConfirmKeepLots
            }
        }
        GamePhase.DRAW_SHOPS -> {
            phaseIcon = Icons.Default.Storefront
            if (viewingPlayer.shopsDrawnThisYear) {
                cueTitle = strings.stepCueWaitOthers
                cueAccent = ImperialJade
            } else {
                cueTitle = String.format(strings.yearShopDrawTitle, strings.digits(gameState.year))
                cueAccent = BurnishedGold
                ctaLabel = String.format(strings.drawShopsButton, strings.digits(quota.drawShops))
                ctaEnabled = true
                ctaColor = LacquerRed
                ctaTag = "pinned_draw_shops_button"
                onCtaClick = onDrawShops
            }
        }
        GamePhase.TRADE -> {
            phaseIcon = Icons.Default.Handshake
            val doneCount = gameState.players.count { it.doneTrading }
            cueTitle = if (viewingPlayer.doneTrading) {
                "${strings.stepCueWaitOthers} (${strings.digits(doneCount)}/${strings.digits(gameState.players.size)})"
            } else if (incomingOfferCount > 0) {
                "${strings.digits(incomingOfferCount)} ${strings.incomingOffersHeader.lowercase()}"
            } else {
                strings.negotiateOrReady
            }
            cueAccent = if (incomingOfferCount > 0) LacquerRed else ImperialJade
            ctaLabel = if (viewingPlayer.doneTrading) strings.reopenTradeButton else strings.doneTradingButton
            ctaEnabled = true
            ctaColor = if (viewingPlayer.doneTrading) MaterialTheme.colorScheme.outline else ImperialJade
            ctaTag = "pinned_done_trading_button"
            onCtaClick = onToggleDoneTrading
        }
        GamePhase.BUILD -> {
            phaseIcon = Icons.Default.Construction
            val vacantCount = ChinatownEngine.ownedLotsForPlayer(gameState, viewingPlayer.id)
                .count { it.businessType == null }
            cueTitle = if (viewingPlayer.doneBuilding) {
                strings.stepCueWaitOthers
            } else if (selectedShopToBuild != null) {
                val biz = BusinessType.fromNameSafe(selectedShopToBuild)
                val bizLabel = biz?.let { strings.businessName(it) } ?: selectedShopToBuild
                String.format(strings.tapGreenVacantHint, bizLabel)
            } else {
                String.format(strings.buildOnVacantTitle, strings.digits(vacantCount))
            }
            cueAccent = ImperialJade
            ctaLabel = if (viewingPlayer.doneBuilding) strings.reopenTradeButton else strings.readyCaps
            ctaEnabled = true
            ctaColor = if (viewingPlayer.doneBuilding) MaterialTheme.colorScheme.outline else LacquerRed
            ctaTag = "pinned_done_building_button"
            onCtaClick = onToggleDoneBuilding
        }
        else -> {
            phaseIcon = Icons.Default.CheckCircle
            cueTitle = strings.phaseTitle(phase)
            cueAccent = BurnishedGold
        }
    }

    val barBg by animateColorAsState(
        targetValue = if (isFullScreen) Color(0xFF2B1C17) else Color(0xFFF6ECDA),
        label = "pinnedBarBg",
    )
    val titleColor = if (isFullScreen) IvoryCardSurface else MahoganyInk

    Surface(
        color = barBg,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pinned_phase_action_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(cueAccent.copy(alpha = if (isFullScreen) 0.28f else 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = phaseIcon,
                    contentDescription = null,
                    tint = if (isFullScreen) BurnishedGoldBright else cueAccent,
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cueTitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (ctaLabel != null && onCtaClick != null) {
                Button(
                    onClick = onCtaClick,
                    enabled = ctaEnabled,
                    colors = ButtonDefaults.buttonColors(containerColor = ctaColor),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag(ctaTag),
                ) {
                    Text(
                        text = ctaLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = IvoryCardSurface,
                        maxLines = 1,
                    )
                }
            }

            // Expand / Collapse Full-Screen Toggle Pill with animated state transition
            val toggleDesc = if (isFullScreen) strings.defaultSplitConsoleLabel else strings.fullScreenConsoleLabel
            val toggleBg by animateColorAsState(
                targetValue = if (isFullScreen) BurnishedGoldBright else MahoganyInk,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "toggleBg",
            )
            val toggleIconTint by animateColorAsState(
                targetValue = if (isFullScreen) MahoganyInk else BurnishedGoldBright,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "toggleIconTint",
            )
            val toggleTextTint by animateColorAsState(
                targetValue = if (isFullScreen) MahoganyInk else IvoryCardSurface,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "toggleTextTint",
            )
            Surface(
                onClick = onToggleFullScreen,
                shape = RoundedCornerShape(10.dp),
                color = toggleBg,
                border = BorderStroke(1.dp, BurnishedGold),
                modifier = Modifier
                    .height(38.dp)
                    .semantics { contentDescription = toggleDesc }
                    .testTag("console_fullscreen_toggle"),
            ) {
                AnimatedContent(
                    targetState = isFullScreen,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            initialOffsetY = { if (targetState) it / 2 else -it / 2 },
                        ) + fadeIn(tween(180))) togetherWith (slideOutVertically(
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                            targetOffsetY = { if (targetState) -it / 2 else it / 2 },
                        ) + fadeOut(tween(140)))
                    },
                    label = "togglePillContent",
                ) { expanded ->
                    val labelText = if (expanded) strings.defaultSplitConsoleLabel else strings.fullScreenConsoleLabel
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.CloseFullscreen else Icons.Default.OpenInFull,
                            contentDescription = labelText,
                            tint = toggleIconTint,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = toggleTextTint,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleTabItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    badgeCount: Int,
    badgeContainerColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Tab(
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .height(50.dp)
            .testTag(testTag),
        content = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                BadgedBox(
                    badge = {
                        if (badgeCount > 0) {
                            Badge(
                                containerColor = badgeContainerColor,
                                contentColor = IvoryCardSurface,
                                modifier = Modifier.testTag("${testTag}_badge"),
                            ) {
                                Text(
                                    text = if (badgeCount > 99) "99+" else strings.digits(badgeCount),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) LacquerRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) LacquerRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseAndHandPanel(
    gameState: GameState,
    viewingPlayer: PlayerState,
    selectedKeepLots: Set<Int>,
    selectedShopToBuild: String?,
    onToggleKeepLot: (Int) -> Unit,
    onConfirmKeepLots: () -> Unit,
    onDrawShops: () -> Unit,
    onSelectShopToBuild: (String?) -> Unit,
    onToggleDoneBuilding: (Boolean) -> Unit,
) {
    val strings = LocalAppStrings.current
    val haptics = rememberBoardHaptics()
    val phase = gameState.phaseEnum()
    val quota = ChinatownEngine.quotaFor(gameState.players.size, gameState.year)

    when (phase) {
        GamePhase.DEAL_LOTS -> {
            if (viewingPlayer.lotSelectionDone) {
                ConsoleStatusCard(
                    title = strings.plotsClaimedTitle,
                    body = strings.plotsClaimedWaiting,
                )
            } else {
                val needed = minOf(quota.keepLots, viewingPlayer.dealtLotIds.size)
                Text(
                    text = strings.tapGlowingLotsHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    viewingPlayer.dealtLotIds.forEach { lotId ->
                        BuildingDeedCard(
                            lotId = lotId,
                            selected = lotId in selectedKeepLots,
                            onClick = {
                                haptics.cardTap()
                                onToggleKeepLot(lotId)
                            },
                        )
                    }
                }
                Button(
                    onClick = {
                        haptics.milestoneConfirm()
                        onConfirmKeepLots()
                    },
                    enabled = selectedKeepLots.size == needed,
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialJade),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_keep_lots_button"),
                ) {
                    Text(
                        String.format(
                            strings.claimPlotsButton,
                            strings.digits(selectedKeepLots.size),
                            strings.digits(needed),
                        )
                    )
                }
            }
        }

        GamePhase.DRAW_SHOPS -> {
            if (viewingPlayer.shopsDrawnThisYear) {
                ConsoleStatusCard(
                    title = strings.shopsDrawnTitle,
                    body = strings.shopsDrawnWaiting,
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BurnishedGoldContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, BurnishedGold),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = String.format(
                                strings.drawShopsHint,
                                strings.digits(quota.drawShops),
                                strings.digits(gameState.shopBag.size),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Button(
                            onClick = {
                                haptics.drawTiles()
                                onDrawShops()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("draw_shops_button"),
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(String.format(strings.drawShopsButton, strings.digits(quota.drawShops)))
                        }
                    }
                }
            }
        }

        GamePhase.BUILD -> {
            Text(
                text = if (selectedShopToBuild != null) {
                    val biz = BusinessType.fromNameSafe(selectedShopToBuild)
                    val bizLabel = biz?.let { strings.businessName(it) } ?: selectedShopToBuild
                    String.format(strings.tapGreenVacantHint, bizLabel)
                } else {
                    strings.tapShopThenPlotHint
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = {
                    haptics.milestoneConfirm()
                    onToggleDoneBuilding(!viewingPlayer.doneBuilding)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewingPlayer.doneBuilding) MaterialTheme.colorScheme.outline else LacquerRed
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("done_building_button"),
            ) {
                val doneCount = gameState.players.count { it.doneBuilding }
                Text(
                    if (viewingPlayer.doneBuilding) {
                        String.format(
                            strings.waitingBuildResume,
                            strings.digits(doneCount),
                            strings.digits(gameState.players.size),
                        )
                    } else {
                        String.format(strings.finishBuildingCollect, strings.digits(gameState.year))
                    }
                )
            }
        }

        else -> Unit
    }

    // Player's Tactile Die-Cut Shop Tile Tray
    HorizontalDivider(color = HairlineSepia)
    Text(
        text = "${strings.yourShopTilesHeader} (${strings.digits(viewingPlayer.shopHand.size)})",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (viewingPlayer.shopHand.isEmpty()) {
        Text(
            text = strings.noUnplacedShops,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        val grouped = viewingPlayer.shopHand.groupingBy { it }.eachCount()
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            grouped.forEach { (typeName, count) ->
                val biz = BusinessType.fromNameSafe(typeName) ?: return@forEach
                val isSelected = selectedShopToBuild == typeName && phase == GamePhase.BUILD
                ShopTileToken(
                    businessType = biz,
                    count = count,
                    selected = isSelected,
                    onClick = {
                        if (phase == GamePhase.BUILD) {
                            haptics.cardTap()
                            onSelectShopToBuild(typeName)
                        }
                    },
                    modifier = Modifier.testTag("hand_shop_$typeName"),
                )
            }
        }
    }

    // Family Standings Snapshot with Pixel Avatars & Bot Chips
    HorizontalDivider(color = HairlineSepia)
    Text(
        text = strings.familiesOnMottHeader,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    gameState.players.forEach { p ->
        val lotCount = ChinatownEngine.ownedLotsForPlayer(gameState, p.id).size
        val inc = ChinatownEngine.projectedIncomeForPlayer(gameState, p.id)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                PixelAvatarMedallion(
                    avatarId = p.avatarId,
                    ringColor = clanColor(p.colorIndex),
                    size = 28.dp,
                    isBot = p.isBot,
                )
                Text(
                    text = p.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (p.isBot) BotChipTag()
                Text(
                    text = "(${strings.digits(lotCount)} ${strings.plotsUnit})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Text(
                text = "${strings.formatUsd(p.cash)} (+${strings.formatUsd(inc)})",
                style = MaterialTheme.typography.labelSmall,
                color = BurnishedGold,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun LedgerFeedPanel(gameState: GameState) {
    val strings = LocalAppStrings.current
    if (gameState.ledger.isEmpty()) {
        Text(strings.noLedgerEntries, style = MaterialTheme.typography.bodySmall)
        return
    }
    gameState.ledger.asReversed().forEach { entry ->
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ParchmentSurface,
            border = BorderStroke(0.8.dp, HairlineSepia),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = if (strings.isPersian) "س${strings.digits(entry.year)}" else "Y${entry.year}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LacquerRed,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = strings.digits(entry.summary),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ConsoleStatusCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ImperialJade.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, ImperialJade),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ImperialJade)
            Text(body, style = MaterialTheme.typography.bodySmall)
        }
    }
}
