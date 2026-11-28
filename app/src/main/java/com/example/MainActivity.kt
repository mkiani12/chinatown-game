package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.audio.LocalSoundManager
import com.example.data.nearby.NearbyRole
import com.example.game.model.GameMode
import com.example.ui.i18n.AppLanguage
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.InteractiveTutorialScreen
import com.example.ui.screens.MatchWorkspaceScreen
import com.example.ui.screens.NearbyLocalLobbyScreen
import com.example.ui.screens.OnlineMultiplayerScreen
import com.example.ui.screens.PassAndPlayLobbyScreen
import com.example.ui.theme.ChinatownTheme
import com.example.ui.viewmodel.GameSessionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Locale

object ChinatownRoutes {
    const val HOME_HUB = "home_hub"
    const val TUTORIAL = "tutorial"
    const val LOBBY_PASS_AND_PLAY = "lobby_pass_and_play"
    const val LOBBY_NEARBY_LOCAL = "lobby_nearby_local"
    const val LOBBY_ONLINE = "lobby_online"
    const val MATCH_WORKSPACE = "match_workspace"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            ChinatownApp()
        }
    }
}

@Composable
fun ChinatownApp(
    viewModel: GameSessionViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val nearbyState by viewModel.nearbyState.collectAsStateWithLifecycle()

    val configuration = LocalConfiguration.current
    val systemLang = configuration.locales[0]?.language ?: Locale.getDefault().language
    val isPersian = when (uiState.appLanguage) {
        AppLanguage.PERSIAN -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> systemLang.equals("fa", ignoreCase = true)
    }

    var hasAutoPromptedTutorial by rememberSaveable { mutableStateOf(false) }

    // Automatically launch the interactive onboarding tutorial once for brand-new players
    LaunchedEffect(uiState.tutorialCompleted) {
        if (uiState.tutorialCompleted == false &&
            !hasAutoPromptedTutorial &&
            uiState.gameState == null &&
            navController.currentDestination?.route == ChinatownRoutes.HOME_HUB
        ) {
            hasAutoPromptedTutorial = true
            navController.navigate(ChinatownRoutes.TUTORIAL) {
                launchSingleTop = true
            }
        }
    }

    // Automatically transition into the active Match Workspace whenever a Nearby or Online host starts the game
    LaunchedEffect(uiState.gameState?.sessionId) {
        if (uiState.gameState != null &&
            navController.currentDestination?.route != ChinatownRoutes.MATCH_WORKSPACE
        ) {
            navController.navigate(ChinatownRoutes.MATCH_WORKSPACE) {
                launchSingleTop = true
            }
        }
    }

    val canReplaceWithBot = when (uiState.gameState?.modeEnum()) {
        GameMode.PASS_AND_PLAY -> true
        GameMode.NEARBY_LOCAL -> nearbyState.role == NearbyRole.HOST
        GameMode.ONLINE -> {
            val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
            uid != null && uiState.activeOnlineRoom?.hostUid == uid
        }
        null -> false
    }

    CompositionLocalProvider(LocalSoundManager provides viewModel.soundManager) {
        ChinatownTheme(isPersian = isPersian) {
            NavHost(
                navController = navController,
                startDestination = ChinatownRoutes.HOME_HUB,
            ) {
                composable(ChinatownRoutes.HOME_HUB) {
                    HomeHubScreen(
                        displayName = uiState.localDisplayName,
                        avatarId = uiState.localAvatarId,
                        appLanguage = uiState.appLanguage,
                        soundEnabled = uiState.soundEnabled,
                        achievementState = uiState.achievementState,
                        onToggleSound = viewModel::toggleSoundEnabled,
                        onSelectLanguage = viewModel::setAppLanguage,
                        onSaveProfile = viewModel::updateProfile,
                        onOpenNearbyLocal = { navController.navigate(ChinatownRoutes.LOBBY_NEARBY_LOCAL) },
                        onOpenPassAndPlay = { navController.navigate(ChinatownRoutes.LOBBY_PASS_AND_PLAY) },
                        onOpenLiveOnline = { navController.navigate(ChinatownRoutes.LOBBY_ONLINE) },
                        onOpenTutorial = {
                            navController.navigate(ChinatownRoutes.TUTORIAL) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(ChinatownRoutes.TUTORIAL) {
                    InteractiveTutorialScreen(
                        onFinishTutorial = {
                            viewModel.markTutorialCompleted()
                            navController.popBackStack()
                        },
                    )
                }

                composable(ChinatownRoutes.LOBBY_PASS_AND_PLAY) {
                    PassAndPlayLobbyScreen(
                        seats = uiState.passAndPlaySeats,
                        onUpdateSeatName = viewModel::updatePassAndPlaySeatName,
                        onCycleSeatColor = viewModel::cyclePassAndPlaySeatColor,
                        onUpdateSeatAvatar = viewModel::updatePassAndPlaySeatAvatar,
                        onToggleSeatBot = viewModel::togglePassAndPlaySeatBot,
                        onAddSeat = viewModel::addPassAndPlaySeat,
                        onRemoveSeat = viewModel::removePassAndPlaySeat,
                        onStartMatch = {
                            viewModel.startPassAndPlayMatch()
                            navController.navigate(ChinatownRoutes.MATCH_WORKSPACE) {
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(ChinatownRoutes.LOBBY_NEARBY_LOCAL) {
                    NearbyLocalLobbyScreen(
                        displayName = uiState.localDisplayName,
                        nearbyState = nearbyState,
                        roster = uiState.nearbyRoster,
                        onStartHosting = viewModel::startNearbyHost,
                        onStartScanning = viewModel::startNearbyScan,
                        onConnectToTable = viewModel::connectToNearbyTable,
                        onStartMatchAsHost = viewModel::startNearbyMatchAsHost,
                        onStopAndBack = {
                            viewModel.stopNearbySession()
                            navController.popBackStack()
                        },
                    )
                }

                composable(ChinatownRoutes.LOBBY_ONLINE) {
                    OnlineMultiplayerScreen(
                        uiState = uiState,
                        onSignedIn = viewModel::startOnlineObserversForSignedInUser,
                        onBeforeSignOut = viewModel::stopOnlineObservers,
                        onCreateRoom = { viewModel.createOnlineRoom() },
                        onJoinRoom = { code -> viewModel.joinOnlineRoom(code) },
                        onOpenRoom = viewModel::openOnlineRoom,
                        onStartOnlineMatch = viewModel::startOnlineMatchAsHost,
                        onLeaveLobby = viewModel::leaveActiveOnlineLobby,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(ChinatownRoutes.MATCH_WORKSPACE) {
                    MatchWorkspaceScreen(
                        uiState = uiState,
                        soundEnabled = uiState.soundEnabled,
                        canReplaceWithBot = canReplaceWithBot,
                        onToggleSound = viewModel::toggleSoundEnabled,
                        onFocusBlock = viewModel::focusBlock,
                        onLotTapped = viewModel::onLotTappedOnBoard,
                        onToggleKeepLot = viewModel::toggleKeepLotSelection,
                        onConfirmKeepLots = viewModel::confirmKeepLots,
                        onDrawShops = viewModel::drawShopsForActivePlayer,
                        onSelectShopToBuild = viewModel::selectShopToBuild,
                        onUpdateTradeDraft = viewModel::updateTradeDraft,
                        onSendTradeOffer = viewModel::sendTradeOffer,
                        onRespondTradeOffer = viewModel::respondToTradeOffer,
                        onCounterTradeOffer = viewModel::prepareCounterOffer,
                        onToggleDoneTrading = viewModel::toggleDoneTrading,
                        onToggleDoneBuilding = viewModel::toggleDoneBuilding,
                        onAdvanceIncome = viewModel::advanceFromIncome,
                        onRevealPrivacyCurtain = viewModel::revealPrivacyCurtain,
                        onSwitchPassAndPlayPlayer = { pid -> viewModel.switchPassAndPlayViewingPlayer(pid) },
                        onReplacePlayerWithBot = viewModel::replacePlayerWithBot,
                        onDismissEndGameAwards = viewModel::dismissEndGameAwards,
                        onReplayEndGameAwards = viewModel::replayEndGameAwards,
                        onClearBanner = viewModel::clearBanner,
                        onRematchPassAndPlay = viewModel::startPassAndPlayMatch,
                        onExitToHub = {
                            viewModel.exitMatchToHub()
                            navController.popBackStack(ChinatownRoutes.HOME_HUB, inclusive = false)
                        },
                    )
                }
            }
        }
    }
}
