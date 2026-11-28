package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.BoardSfx
import com.example.audio.LocalSoundManager
import com.example.game.engine.ChinatownEngine
import com.example.game.model.BusinessType
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameState
import com.example.game.model.PlayerState
import com.example.game.model.TradeOffer
import com.example.game.model.TradeStatus
import com.example.ui.components.BuildingDeedCard
import com.example.ui.components.BusinessEmblemIcon
import com.example.ui.components.ChinatownBoardCanvas
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ParchmentTradeDeskModal
import com.example.ui.components.PlayerTurnDashboard
import com.example.ui.components.RulesReferenceBottomSheet
import com.example.ui.components.ShopTileToken
import com.example.ui.components.TradeDeskPanel
import com.example.ui.components.rememberBoardHaptics
import com.example.ui.i18n.AppLanguage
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
import com.example.ui.theme.RicePaperBackground
import com.example.ui.theme.clanColor
import com.example.ui.viewmodel.SessionUiState
import com.example.ui.viewmodel.TradeDraft

@Composable
fun MatchWorkspaceScreen(
    uiState: SessionUiState,
    appLanguage: AppLanguage,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFocusBlock: (Int?) -> Unit,
    onLotTapped: (Int) -> Unit,
    onToggleKeepLot: (Int) -> Unit,
    onConfirmKeepLots: () -> Unit,
    onDrawShops: () -> Unit,
    onSelectShopToBuild: (String?) -> Unit,
    onUpdateTradeDraft: ((TradeDraft) -> TradeDraft) -> Unit,
    onSendTradeOffer: () -> Unit,
    onRespondTradeOffer: (String, Boolean) -> Unit,
    onCounterTradeOffer: (TradeOffer) -> Unit,
    onToggleDoneTrading: (Boolean) -> Unit,
    onToggleDoneBuilding: (Boolean) -> Unit,
    onAdvanceIncome: () -> Unit,
    onRevealPrivacyCurtain: () -> Unit,
    onSwitchPassAndPlayPlayer: (String) -> Unit,
    onClearBanner: () -> Unit,
    onRematchPassAndPlay: () -> Unit,
    onExitToHub: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val haptics = rememberBoardHaptics()
    val soundManager = LocalSoundManager.current
    val gameState = uiState.gameState ?: return
    val viewingPlayer = gameState.playerById(uiState.viewingPlayerId ?: "") ?: gameState.players.first()
    val phase = gameState.phaseEnum()

    var selectedConsoleTab by remember { mutableIntStateOf(0) } // 0 = Action/Hand, 1 = Trade Desk, 2 = Ledger
    var showTradeDeskModal by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Auto-switch to Trade Desk tab when entering Phase 3, close modal when leaving Trade,
    // and trigger celebratory pentatonic fanfare on Year-End Income or Final Standings.
    LaunchedEffect(phase) {
        selectedConsoleTab = when (phase) {
            GamePhase.TRADE -> 1
            else -> 0
        }
        if (phase != GamePhase.TRADE) {
            showTradeDeskModal = false
        }
        if (phase == GamePhase.INCOME || phase == GamePhase.GAME_OVER) {
            soundManager?.play(BoardSfx.MILESTONE_FANFARE)
        }
    }

    LaunchedEffect(uiState.bannerMessage) {
        val msg = uiState.bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearBanner()
    }

    BackHandler {
        if (uiState.focusedBlockId != null) {
            haptics.blockZoomOut()
            onFocusBlock(null)
        } else {
            showExitConfirm = true
        }
    }

    val incomingOfferCount = gameState.tradeOffers.count {
        it.status == TradeStatus.PENDING.name && it.toPlayerId == viewingPlayer.id
    }

    Scaffold(
        containerColor = RicePaperBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (phase) {
                GamePhase.GAME_OVER -> {
                    FinalStandingsScreen(
                        gameState = gameState,
                        onRematch = if (gameState.modeEnum() == GameMode.PASS_AND_PLAY) onRematchPassAndPlay else null,
                        onExitToHub = onExitToHub,
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Vintage Lacquer HUD & Player Turn Dashboard
                        MatchTopHud(
                            gameState = gameState,
                            viewingPlayer = viewingPlayer,
                            appLanguage = appLanguage,
                            soundEnabled = soundEnabled,
                            onToggleSound = onToggleSound,
                            onSelectLanguage = onSelectLanguage,
                            onSwitchPassAndPlayPlayer = onSwitchPassAndPlayPlayer,
                            onShowRules = {
                                haptics.cardTap()
                                showRules = true
                            },
                            onRequestExit = {
                                haptics.cardTap()
                                showExitConfirm = true
                            },
                        )

                        // Adaptive Workspace: Two-Pane on Tablets/Foldables (>= 720dp), Stacked on Phones
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            val isWide = maxWidth >= 720.dp
                            if (isWide) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ChinatownBoardCanvas(
                                        gameState = gameState,
                                        viewingPlayerId = viewingPlayer.id,
                                        focusedBlockId = uiState.focusedBlockId,
                                        selectedKeepLots = uiState.selectedKeepLots,
                                        selectedShopToBuild = uiState.selectedShopToBuild,
                                        inspectedLotId = uiState.inspectedLotId,
                                        onFocusBlock = onFocusBlock,
                                        onLotTapped = onLotTapped,
                                        modifier = Modifier
                                            .weight(0.62f)
                                            .fillMaxHeight(),
                                    )
                                    MatchConsolePane(
                                        gameState = gameState,
                                        viewingPlayer = viewingPlayer,
                                        uiState = uiState,
                                        selectedTab = selectedConsoleTab,
                                        incomingOfferCount = incomingOfferCount,
                                        onSelectTab = { selectedConsoleTab = it },
                                        onToggleKeepLot = onToggleKeepLot,
                                        onConfirmKeepLots = onConfirmKeepLots,
                                        onDrawShops = onDrawShops,
                                        onSelectShopToBuild = onSelectShopToBuild,
                                        onUpdateTradeDraft = onUpdateTradeDraft,
                                        onSendTradeOffer = onSendTradeOffer,
                                        onRespondTradeOffer = onRespondTradeOffer,
                                        onCounterTradeOffer = { offer ->
                                            onCounterTradeOffer(offer)
                                            selectedConsoleTab = 1
                                            showTradeDeskModal = true
                                        },
                                        onOpenTradeDeskModal = { showTradeDeskModal = true },
                                        onToggleDoneTrading = onToggleDoneTrading,
                                        onToggleDoneBuilding = onToggleDoneBuilding,
                                        onSwitchPassAndPlayPlayer = onSwitchPassAndPlayPlayer,
                                        modifier = Modifier
                                            .weight(0.38f)
                                            .fillMaxHeight(),
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ChinatownBoardCanvas(
                                        gameState = gameState,
                                        viewingPlayerId = viewingPlayer.id,
                                        focusedBlockId = uiState.focusedBlockId,
                                        selectedKeepLots = uiState.selectedKeepLots,
                                        selectedShopToBuild = uiState.selectedShopToBuild,
                                        inspectedLotId = uiState.inspectedLotId,
                                        onFocusBlock = onFocusBlock,
                                        onLotTapped = onLotTapped,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(0.54f),
                                    )
                                    MatchConsolePane(
                                        gameState = gameState,
                                        viewingPlayer = viewingPlayer,
                                        uiState = uiState,
                                        selectedTab = selectedConsoleTab,
                                        incomingOfferCount = incomingOfferCount,
                                        onSelectTab = { selectedConsoleTab = it },
                                        onToggleKeepLot = onToggleKeepLot,
                                        onConfirmKeepLots = onConfirmKeepLots,
                                        onDrawShops = onDrawShops,
                                        onSelectShopToBuild = onSelectShopToBuild,
                                        onUpdateTradeDraft = onUpdateTradeDraft,
                                        onSendTradeOffer = onSendTradeOffer,
                                        onRespondTradeOffer = onRespondTradeOffer,
                                        onCounterTradeOffer = { offer ->
                                            onCounterTradeOffer(offer)
                                            selectedConsoleTab = 1
                                            showTradeDeskModal = true
                                        },
                                        onOpenTradeDeskModal = { showTradeDeskModal = true },
                                        onToggleDoneTrading = onToggleDoneTrading,
                                        onToggleDoneBuilding = onToggleDoneBuilding,
                                        onSwitchPassAndPlayPlayer = onSwitchPassAndPlayPlayer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(0.46f),
                                    )
                                }
                            }
                        }
                    }

                    // Year-End Income Ledger Modal Overlay
                    if (phase == GamePhase.INCOME) {
                        YearEndIncomeOverlay(
                            gameState = gameState,
                            onAdvance = {
                                haptics.milestoneConfirm()
                                onAdvanceIncome()
                            },
                        )
                    }

                    // Pass-and-Play Privacy Hand-Off Curtain
                    uiState.privacyCurtainForPlayerId?.let { nextPlayerId ->
                        val nextPlayer = gameState.playerById(nextPlayerId)
                        if (nextPlayer != null && phase != GamePhase.INCOME) {
                            PrivacyCurtainOverlay(
                                player = nextPlayer,
                                phase = phase,
                                year = gameState.year,
                                onReveal = {
                                    haptics.milestoneConfirm()
                                    onRevealPrivacyCurtain()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTradeDeskModal && phase == GamePhase.TRADE && uiState.privacyCurtainForPlayerId == null) {
        ParchmentTradeDeskModal(
            gameState = gameState,
            viewingPlayer = viewingPlayer,
            tradeDraft = uiState.tradeDraft,
            onUpdateDraft = onUpdateTradeDraft,
            onSendOffer = onSendTradeOffer,
            onRespondOffer = onRespondTradeOffer,
            onCounterOffer = onCounterTradeOffer,
            onToggleDoneTrading = onToggleDoneTrading,
            onSwitchPassAndPlayPlayer = onSwitchPassAndPlayPlayer,
            onDismiss = { showTradeDeskModal = false },
        )
    }

    if (showRules) {
        RulesReferenceBottomSheet(onDismiss = { showRules = false })
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = IvoryCardSurface,
            title = { Text(strings.leaveTableTitle, style = MaterialTheme.typography.headlineMedium) },
            text = { Text(strings.leaveTableBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExitToHub()
                    }
                ) { Text(strings.leaveButton, color = LacquerRed) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text(strings.stayButton) }
            },
        )
    }
}

@Composable
private fun MatchTopHud(
    gameState: GameState,
    viewingPlayer: PlayerState,
    appLanguage: AppLanguage,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSwitchPassAndPlayPlayer: (String) -> Unit,
    onShowRules: () -> Unit,
    onRequestExit: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val phase = gameState.phaseEnum()
    Surface(
        color = MahoganyInk,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LacquerRed,
                    ) {
                        Text(
                            text = strings.yearBadge(gameState.year),
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryCardSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.phaseTitle(phase),
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryCardSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.phaseHint(phase),
                            style = MaterialTheme.typography.bodySmall,
                            color = BurnishedGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    LanguageTogglePill(
                        currentLanguage = appLanguage,
                        isCurrentlyPersian = strings.isPersian,
                        onSelectLanguage = onSelectLanguage,
                    )
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("match_sound_toggle_button")) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (soundEnabled) strings.soundOnLabel else strings.soundOffLabel,
                            tint = if (soundEnabled) BurnishedGoldBright else IvoryCardSurface.copy(alpha = 0.55f),
                        )
                    }
                    IconButton(onClick = onShowRules, modifier = Modifier.testTag("match_rules_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = strings.rulesButton,
                            tint = IvoryCardSurface,
                        )
                    }
                    IconButton(onClick = onRequestExit, modifier = Modifier.testTag("match_exit_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = strings.leaveButton,
                            tint = IvoryCardSurface,
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Multi-Player Circular Avatar & Total Cash Turn Dashboard
            PlayerTurnDashboard(
                gameState = gameState,
                viewingPlayer = viewingPlayer,
                onSwitchPassAndPlayPlayer = onSwitchPassAndPlayPlayer,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchConsolePane(
    gameState: GameState,
    viewingPlayer: PlayerState,
    uiState: SessionUiState,
    selectedTab: Int,
    incomingOfferCount: Int,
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = IvoryCardSurface,
        border = BorderStroke(1.dp, HairlineSepia),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // In Pass-and-Play Trade phase, allow switching acting family cleanly
            if (gameState.modeEnum() == GameMode.PASS_AND_PLAY && gameState.phaseEnum() == GamePhase.TRADE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentSurface)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.actingLabel, style = MaterialTheme.typography.labelSmall)
                    gameState.players.forEach { p ->
                        val active = p.id == viewingPlayer.id
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (!active) {
                                    haptics.cardTap()
                                    onSwitchPassAndPlayPlayer(p.id)
                                }
                            },
                            label = { Text(p.name.take(8), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(30.dp),
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ParchmentSurface,
                contentColor = LacquerRed,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        haptics.cardTap()
                        onSelectTab(0)
                    },
                    text = { Text(strings.tabHand, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("console_tab_hand"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        haptics.cardTap()
                        onSelectTab(1)
                    },
                    text = {
                        BadgedBox(
                            badge = {
                                if (incomingOfferCount > 0) {
                                    Badge(containerColor = LacquerRed) {
                                        Text(strings.digits(incomingOfferCount))
                                    }
                                }
                            }
                        ) {
                            Text(strings.tabTradeDesk, style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    modifier = Modifier.testTag("console_tab_trade"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = {
                        haptics.cardTap()
                        onSelectTab(2)
                    },
                    text = { Text(strings.tabLedger, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("console_tab_ledger"),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (selectedTab) {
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
                    )
                    2 -> LedgerFeedPanel(gameState = gameState)
                }
            }
        }
    }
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
                StatusCard(
                    title = strings.plotsClaimedTitle,
                    body = strings.plotsClaimedWaiting,
                )
            } else {
                val needed = minOf(quota.keepLots, viewingPlayer.dealtLotIds.size)
                Text(
                    text = String.format(
                        strings.selectDealtCardsPrompt,
                        strings.digits(needed),
                        strings.digits(viewingPlayer.dealtLotIds.size),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = LacquerRed,
                )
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
                StatusCard(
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
                            text = String.format(strings.yearShopDrawTitle, strings.digits(gameState.year)),
                            style = MaterialTheme.typography.titleMedium,
                        )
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
            val vacantCount = ChinatownEngine.ownedLotsForPlayer(gameState, viewingPlayer.id)
                .count { it.businessType == null }
            Text(
                text = String.format(strings.buildOnVacantTitle, strings.digits(vacantCount)),
                style = MaterialTheme.typography.titleMedium,
                color = ImperialJade,
            )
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

    // Family Standings Snapshot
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
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(clanColor(p.colorIndex))
                )
                Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "(${strings.digits(lotCount)} ${strings.plotsUnit})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${strings.formatUsd(p.cash)} (+${strings.formatUsd(inc)})",
                style = MaterialTheme.typography.labelSmall,
                color = BurnishedGold,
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
private fun StatusCard(title: String, body: String) {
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

@Composable
private fun PrivacyCurtainOverlay(
    player: PlayerState,
    phase: GamePhase,
    year: Int,
    onReveal: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MahoganyInk.copy(alpha = 0.96f))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
            border = BorderStroke(2.dp, BurnishedGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(clanColor(player.colorIndex)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = IvoryCardSurface)
                }
                Text(
                    text = "${strings.yearBadge(year)} · ${strings.phaseTitle(phase)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LacquerRed,
                )
                Text(
                    text = "${strings.handDeviceTo} ${player.name}",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = strings.keepHiddenHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onReveal,
                    colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("reveal_privacy_curtain_button"),
                ) {
                    Text(String.format(strings.revealHandButton, player.name))
                }
            }
        }
    }
}

@Composable
private fun YearEndIncomeOverlay(
    gameState: GameState,
    onAdvance: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val chains = remember(gameState.boardLots) {
        ChinatownEngine.computeAllBusinessChains(gameState.boardLots)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MahoganyInk.copy(alpha = 0.85f))
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
            border = BorderStroke(2.dp, BurnishedGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            text = String.format(strings.yearIncomeLedgerTitle, strings.digits(gameState.year)),
                            style = MaterialTheme.typography.headlineMedium,
                            color = LacquerRed,
                        )
                        Text(strings.allBusinessesPaidOut, style = MaterialTheme.typography.bodySmall)
                    }
                }
                HorizontalDivider(color = HairlineSepia)

                gameState.players.forEach { player ->
                    val playerChains = chains.filter { it.ownerId == player.id }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ParchmentSurface,
                        border = BorderStroke(1.dp, HairlineSepia),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(clanColor(player.colorIndex)))
                                    Text(player.name, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = "+${strings.formatUsd(player.lastRoundIncome)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ImperialJade,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (playerChains.isEmpty()) {
                                Text(
                                    text = strings.noOperatingBusinesses,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                playerChains.forEach { chain ->
                                    val biz = BusinessType.fromNameSafe(chain.businessType)
                                    val statusLabel = if (chain.complete) strings.completeStar
                                    else "${strings.digits(chain.lotIds.size)}/${strings.digits(biz?.maxSize ?: 0)}"
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (biz != null) {
                                            BusinessEmblemIcon(biz, Color(biz.colorHex), size = 14.dp)
                                        }
                                        Text(
                                            text = "${biz?.let { strings.businessName(it) } ?: chain.businessType} ($statusLabel): ${strings.formatUsd(chain.payout)}",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${strings.newFortuneLabel}: ${strings.formatUsd(player.cash)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                            )
                        }
                    }
                }

                Button(
                    onClick = onAdvance,
                    colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("advance_after_income_button"),
                ) {
                    Text(
                        if (gameState.year >= ChinatownEngine.TOTAL_YEARS) strings.viewFinalStandings
                        else String.format(strings.advanceToYear, strings.digits(gameState.year + 1))
                    )
                }
            }
        }
    }
}

@Composable
private fun FinalStandingsScreen(
    gameState: GameState,
    onRematch: (() -> Unit)?,
    onExitToHub: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val ranked = remember(gameState.players) {
        gameState.players.sortedByDescending { it.cash }
    }
    val chains = remember(gameState.boardLots) {
        ChinatownEngine.computeAllBusinessChains(gameState.boardLots)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = BurnishedGold,
            modifier = Modifier.size(64.dp),
        )
        Text(strings.year6Complete, style = MaterialTheme.typography.labelLarge, color = LacquerRed)
        Text(
            text = "${ranked.first().name} ${strings.rulesChinatownSuffix}",
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "${strings.winningFortuneLabel}: ${strings.formatUsd(ranked.first().cash)}",
            style = MaterialTheme.typography.titleMedium,
            color = ImperialJade,
        )

        ranked.forEachIndexed { idx, player ->
            val completed = chains.count { it.ownerId == player.id && it.complete }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (idx == 0) BurnishedGoldContainer else IvoryCardSurface
                ),
                border = BorderStroke(if (idx == 0) 2.dp else 1.dp, if (idx == 0) BurnishedGold else HairlineSepia),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("#${strings.digits(idx + 1)}", style = MaterialTheme.typography.headlineMedium, color = LacquerRed)
                        Box(Modifier.size(14.dp).clip(CircleShape).background(clanColor(player.colorIndex)))
                        Column {
                            Text(player.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${strings.digits(completed)} ${strings.completedShopsUnit} · ${strings.digits(player.dealsClosed)} ${strings.dealsUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = strings.formatUsd(player.cash),
                        style = MaterialTheme.typography.titleMedium,
                        color = MahoganyInk,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        if (onRematch != null) {
            Button(
                onClick = onRematch,
                colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("rematch_button"),
            ) {
                Text(strings.playAnother6Years)
            }
        }
        OutlinedButton(
            onClick = onExitToHub,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("return_hub_button"),
        ) {
            Text(strings.returnToHomeHub)
        }
    }
}
