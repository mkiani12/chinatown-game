package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.data.firebase.GoogleAuthHelper
import com.example.data.firebase.MatchRecord
import com.example.data.firebase.OnlineRoomSummary
import com.example.data.nearby.NearbyConnectionUiState
import com.example.data.nearby.NearbyRole
import com.example.game.engine.ChinatownEngine
import com.example.game.model.LobbySeat
import com.example.ui.components.BotChipTag
import com.example.ui.components.PixelAvatarMedallion
import com.example.ui.components.SeatAvatarPickerDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedGoldContainer
import com.example.ui.theme.HairlineSepia
import com.example.ui.theme.ImperialJade
import com.example.ui.theme.IvoryCardSurface
import com.example.ui.theme.LacquerRed
import com.example.ui.theme.MahoganyInk
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RicePaperBackground
import com.example.ui.theme.clanColor
import com.example.ui.viewmodel.OnlineUiState
import com.example.ui.viewmodel.SessionUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

// ==================== 1. PASS-AND-PLAY LOBBY ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassAndPlayLobbyScreen(
    seats: List<LobbySeat>,
    onUpdateSeatName: (String, String) -> Unit,
    onCycleSeatColor: (String) -> Unit,
    onUpdateSeatAvatar: (String, Int) -> Unit,
    onToggleSeatBot: (String) -> Unit,
    onAddSeat: () -> Unit,
    onRemoveSeat: (String) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var pickingAvatarForSeatId by remember { mutableStateOf<String?>(null) }
    val humanCount = seats.count { !it.isBot }

    Scaffold(
        containerColor = RicePaperBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.modePassTitle, style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lobby_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MahoganyInk,
                    titleContentColor = IvoryCardSurface,
                    navigationIconContentColor = IvoryCardSurface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = strings.passLobbyHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                seats.forEachIndexed { idx, seat ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
                        border = BorderStroke(1.dp, HairlineSepia),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Pixel Avatar Portrait (tap to pick from 30 funny avatars)
                            Box(
                                modifier = Modifier
                                    .clickable { pickingAvatarForSeatId = seat.id }
                                    .testTag("seat_avatar_${seat.id}"),
                            ) {
                                PixelAvatarMedallion(
                                    avatarId = seat.avatarId,
                                    ringColor = clanColor(seat.colorIndex),
                                    size = 48.dp,
                                    isBot = seat.isBot,
                                )
                            }

                            // Clan color cycle dot
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(clanColor(seat.colorIndex))
                                    .clickable { onCycleSeatColor(seat.id) }
                                    .testTag("seat_color_${seat.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = strings.clanName(seat.colorIndex).take(1),
                                    color = IvoryCardSurface,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            OutlinedTextField(
                                value = seat.name,
                                onValueChange = { onUpdateSeatName(seat.id, it) },
                                label = {
                                    Text(
                                        if (seat.isBot) "${strings.botSeatLabel} ${strings.digits(idx + 1)}"
                                        else "${strings.familyPrefix} ${strings.digits(idx + 1)}"
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seat_name_${seat.id}"),
                            )

                            // Toggle Human / Smart Bot (preserve at least 1 human seat)
                            val canToggleBot = seat.isBot || humanCount > 1
                            IconButton(
                                onClick = { if (canToggleBot) onToggleSeatBot(seat.id) },
                                enabled = canToggleBot,
                                modifier = Modifier.testTag("seat_bot_toggle_${seat.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = if (seat.isBot) strings.botSeatLabel else strings.humanSeatLabel,
                                    tint = if (seat.isBot) ImperialJade else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                )
                            }

                            if (seats.size > 3) {
                                IconButton(
                                    onClick = { onRemoveSeat(seat.id) },
                                    modifier = Modifier.testTag("remove_seat_${seat.id}"),
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = strings.cancelLabel,
                                        tint = LacquerRed,
                                    )
                                }
                            }
                        }
                    }
                }

                if (seats.size < 5) {
                    OutlinedButton(
                        onClick = onAddSeat,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_player_seat_button"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("${strings.addPlayerLabel} (${strings.digits(seats.size)}/${strings.digits(5)})")
                    }
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onStartMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_pass_and_play_button"),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.dealYear1Label} (${strings.digits(seats.size)} ${strings.playersUnit})")
                }
            }
        }
    }

    val seatBeingEdited = seats.firstOrNull { it.id == pickingAvatarForSeatId }
    if (seatBeingEdited != null) {
        SeatAvatarPickerDialog(
            seatName = seatBeingEdited.name.ifBlank { strings.familyPrefix },
            currentAvatarId = seatBeingEdited.avatarId,
            onSelect = { avatarId ->
                onUpdateSeatAvatar(seatBeingEdited.id, avatarId)
                pickingAvatarForSeatId = null
            },
            onDismiss = { pickingAvatarForSeatId = null },
        )
    }
}

// ==================== 2. LOCAL NEARBY (WI-FI / BLUETOOTH) LOBBY ====================

private fun requiredNearbyPermissions(): Array<String> {
    return buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.NEARBY_WIFI_DEVICES)
            add(Manifest.permission.BLUETOOTH_ADVERTISE)
            add(Manifest.permission.BLUETOOTH_CONNECT)
            add(Manifest.permission.BLUETOOTH_SCAN)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(Manifest.permission.BLUETOOTH_ADVERTISE)
            add(Manifest.permission.BLUETOOTH_CONNECT)
            add(Manifest.permission.BLUETOOTH_SCAN)
            add(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }.toTypedArray()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyLocalLobbyScreen(
    displayName: String,
    nearbyState: NearbyConnectionUiState,
    roster: List<LobbySeat>,
    onStartHosting: () -> Unit,
    onStartScanning: () -> Unit,
    onConnectToTable: (endpointId: String, tableName: String) -> Unit,
    onStartMatchAsHost: () -> Unit,
    onStopAndBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val neededPerms = remember { requiredNearbyPermissions() }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        if (allGranted) {
            permissionDeniedNote = false
            pendingAction?.invoke()
        } else {
            permissionDeniedNote = true
        }
        pendingAction = null
    }

    fun runWithPermissions(action: () -> Unit) {
        val missing = neededPerms.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            permissionDeniedNote = false
            action()
        } else {
            pendingAction = action
            permLauncher.launch(missing.toTypedArray())
        }
    }

    Scaffold(
        containerColor = RicePaperBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.modeNearbyTitle, style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onStopAndBack, modifier = Modifier.testTag("nearby_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MahoganyInk,
                    titleContentColor = IvoryCardSurface,
                    navigationIconContentColor = IvoryCardSurface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ParchmentSurface,
                    border = BorderStroke(1.dp, HairlineSepia),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.BluetoothSearching, contentDescription = null, tint = LacquerRed)
                            Text(strings.nearbyZeroInternetTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${strings.nearbyZeroInternetBody} ($displayName)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (permissionDeniedNote) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LacquerRed.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, LacquerRed),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.nearbyPermsDenied,
                            style = MaterialTheme.typography.bodySmall,
                            color = LacquerRed,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { runWithPermissions(onStartHosting) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (nearbyState.role == NearbyRole.HOST) LacquerRed else MahoganyInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("nearby_host_button"),
                    ) {
                        Icon(Icons.Default.WifiTethering, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.hostTableButton)
                    }
                    OutlinedButton(
                        onClick = { runWithPermissions(onStartScanning) },
                        border = BorderStroke(1.5.dp, ImperialJade),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("nearby_scan_button"),
                    ) {
                        Icon(Icons.Default.Radar, contentDescription = null, tint = ImperialJade, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.scanTablesButton, color = ImperialJade)
                    }
                }

                // Status Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IvoryCardSurface,
                    border = BorderStroke(1.dp, HairlineSepia),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (nearbyState.advertising || nearbyState.discovering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = LacquerRed,
                            )
                        }
                        Text(
                            text = nearbyState.errorMessage ?: nearbyState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (nearbyState.errorMessage != null) LacquerRed else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Discovered Nearby Tables (for Guests)
                if (nearbyState.role == NearbyRole.GUEST && nearbyState.hostEndpointId == null) {
                    Text(strings.nearbyTablesFound, style = MaterialTheme.typography.labelLarge)
                    if (nearbyState.discoveredTables.isEmpty()) {
                        Text(
                            text = strings.listeningNearbyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        nearbyState.discoveredTables.forEach { table ->
                            Card(
                                onClick = { onConnectToTable(table.endpointId, table.tableName) },
                                colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
                                border = BorderStroke(1.dp, ImperialJade),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("nearby_table_${table.endpointId}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text(table.tableName, style = MaterialTheme.typography.titleMedium)
                                        Text(strings.tapToTakeSeat, style = MaterialTheme.typography.bodySmall, color = ImperialJade)
                                    }
                                    Text(strings.joinCaps, style = MaterialTheme.typography.labelLarge, color = ImperialJade)
                                }
                            }
                        }
                    }
                }

                // Seated Roster
                if (roster.isNotEmpty()) {
                    Text(
                        text = "${strings.seatedFamilies} (${strings.digits(roster.size)}/${strings.digits(5)})",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    roster.forEach { seat ->
                        SeatRowCard(seat)
                    }
                }

                if (nearbyState.role == NearbyRole.HOST) {
                    val canStart = roster.size in 3..5
                    Button(
                        onClick = onStartMatchAsHost,
                        enabled = canStart,
                        colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_nearby_match_button"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (canStart) "${strings.dealYear1Label} (${strings.digits(roster.size)} ${strings.devicesUnit})"
                            else "${strings.waitingMorePlayers} (${strings.digits(roster.size)}/${strings.digits(3)})"
                        )
                    }
                }
            }
        }
    }
}

// ==================== 3. LIVE ONLINE (AUTH-GATED FIRESTORE) ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineMultiplayerScreen(
    uiState: SessionUiState,
    onSignedIn: (uid: String) -> Unit,
    onBeforeSignOut: () -> Unit,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onStartOnlineMatch: () -> Unit,
    onLeaveLobby: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val firebaseAuth = remember { runCatching { Firebase.auth }.getOrNull() }
    var currentUser by remember { mutableStateOf(firebaseAuth?.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(firebaseAuth) {
        val auth = firebaseAuth ?: return@DisposableEffect onDispose {}
        val listener = FirebaseAuth.AuthStateListener { updated ->
            currentUser = updated.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { currentUser = firebaseAuth?.currentUser },
                onUnauthenticated = {},
            )
        }
    }

    Scaffold(
        containerColor = RicePaperBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.modeOnlineTitle, style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("online_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel)
                    }
                },
                actions = {
                    if (currentUser != null) {
                        IconButton(
                            onClick = {
                                GoogleAuthHelper.signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onBeforeSignOut = onBeforeSignOut,
                                    onSignOutComplete = { currentUser = null },
                                )
                            },
                            modifier = Modifier.testTag("online_sign_out_button"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = strings.leaveButton,
                                tint = IvoryCardSurface,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MahoganyInk,
                    titleContentColor = IvoryCardSurface,
                    navigationIconContentColor = IvoryCardSurface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val signedInUser = currentUser
            if (signedInUser == null) {
                // Auth Gate: Zero Firestore reads/listeners before Google Sign-In
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = BurnishedGoldContainer,
                        modifier = Modifier.size(72.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Public,
                                contentDescription = null,
                                tint = LacquerRed,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.signInOnlineTitle,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.signInOnlineBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    if (authError != null) {
                        Text(
                            text = authError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = LacquerRed,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                    Button(
                        onClick = {
                            isSigningIn = true
                            authError = null
                            GoogleAuthHelper.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isSigningIn = false
                                    currentUser = firebaseAuth?.currentUser
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    isSigningIn = false
                                },
                            )
                        },
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button"),
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = IvoryCardSurface,
                            )
                        } else {
                            Text(strings.signInWithGoogle)
                        }
                    }
                }
            } else {
                val uid = signedInUser.uid
                key(uid) {
                    LaunchedEffect(uid) { onSignedIn(uid) }
                    OnlineLobbyContent(
                        uid = uid,
                        userLabel = signedInUser.displayName ?: uiState.localDisplayName,
                        uiState = uiState,
                        onCreateRoom = onCreateRoom,
                        onJoinRoom = onJoinRoom,
                        onOpenRoom = onOpenRoom,
                        onStartOnlineMatch = onStartOnlineMatch,
                        onLeaveLobby = onLeaveLobby,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineLobbyContent(
    uid: String,
    userLabel: String,
    uiState: SessionUiState,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onStartOnlineMatch: () -> Unit,
    onLeaveLobby: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var joinCodeInput by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    val activeRoom = uiState.activeOnlineRoom

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (activeRoom != null && activeRoom.status == "LOBBY") {
            // Waiting Room Lounge
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MahoganyInk,
                border = BorderStroke(2.dp, BurnishedGold),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(strings.roomInviteCode, style = MaterialTheme.typography.labelSmall, color = BurnishedGold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = activeRoom.roomCode,
                            style = MaterialTheme.typography.displayMedium,
                            color = IvoryCardSurface,
                        )
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Chinatown Room Code", activeRoom.roomCode))
                            },
                            modifier = Modifier.testTag("copy_room_code_button"),
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = strings.roomInviteCode, tint = BurnishedGold)
                        }
                    }
                    Text(
                        text = strings.shareCodeHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryCardSurface.copy(alpha = 0.8f),
                    )
                }
            }

            val displayRoster = remember(activeRoom.roster) {
                ChinatownEngine.deduplicateSeatNames(activeRoom.roster)
            }
            Text(
                text = "${strings.seatedFamilies} (${strings.digits(displayRoster.size)}/${strings.digits(5)})",
                style = MaterialTheme.typography.labelLarge,
            )
            displayRoster.forEach { seat -> SeatRowCard(seat) }

            if (activeRoom.hostUid == uid) {
                val canStart = activeRoom.roster.size in 3..5 && !uiState.isOnlineBusy
                Button(
                    onClick = onStartOnlineMatch,
                    enabled = canStart,
                    colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_online_match_button"),
                ) {
                    Text(
                        if (activeRoom.roster.size in 3..5) "${strings.dealYear1Label} (${strings.digits(activeRoom.roster.size)} ${strings.playersUnit})"
                        else "${strings.waitingMorePlayers} (${strings.digits(activeRoom.roster.size)}/${strings.digits(3)})"
                    )
                }
            } else {
                Text(
                    text = strings.waitingHostStart,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ImperialJade,
                )
            }

            OutlinedButton(
                onClick = onLeaveLobby,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leave_online_lobby_button"),
            ) {
                Text(if (activeRoom.hostUid == uid) strings.closeLobby else strings.leaveLobby, color = LacquerRed)
            }
            return
        }

        // Standard Online Hub: Create / Join + Active Rooms / Career Ledger Tabs
        Text(
            text = "${strings.signedInAs}: $userLabel",
            style = MaterialTheme.typography.labelMedium,
            color = ImperialJade,
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
            border = BorderStroke(1.dp, HairlineSepia),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onCreateRoom,
                    enabled = !uiState.isOnlineBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = LacquerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("create_online_room_button"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.createPrivateRoom)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { joinCodeInput = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(6) },
                        label = { Text(strings.sixCharRoomCode) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("join_room_code_input"),
                    )
                    Button(
                        onClick = { onJoinRoom(joinCodeInput) },
                        enabled = joinCodeInput.length == 6 && !uiState.isOnlineBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ImperialJade),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("join_online_room_button"),
                    ) {
                        Text(strings.joinButton)
                    }
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ParchmentSurface,
            contentColor = LacquerRed,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)),
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.tabMyRooms) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.tabCareerLedger) })
        }

        if (selectedTab == 0) {
            when (val roomsState = uiState.onlineRoomsState) {
                is OnlineUiState.Loading, OnlineUiState.Idle -> {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LacquerRed)
                    }
                }
                is OnlineUiState.Error -> {
                    Text(roomsState.message, color = LacquerRed, style = MaterialTheme.typography.bodySmall)
                }
                is OnlineUiState.Success -> {
                    if (roomsState.data.isEmpty()) {
                        Text(
                            text = strings.noActiveRooms,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        roomsState.data.forEach { room ->
                            OnlineRoomRowCard(room = room, onClick = { onOpenRoom(room.roomCode) })
                        }
                    }
                }
            }
        } else {
            when (val hist = uiState.matchHistoryState) {
                is OnlineUiState.Loading, OnlineUiState.Idle -> {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LacquerRed)
                    }
                }
                is OnlineUiState.Error -> {
                    Text(hist.message, color = LacquerRed, style = MaterialTheme.typography.bodySmall)
                }
                is OnlineUiState.Success -> {
                    if (hist.data.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = BurnishedGold)
                            Text(
                                text = strings.noHistoryYet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        hist.data.forEach { rec -> MatchHistoryCard(rec) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatRowCard(seat: LobbySeat) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = IvoryCardSurface,
        border = BorderStroke(1.dp, HairlineSepia),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PixelAvatarMedallion(
                avatarId = seat.avatarId,
                ringColor = clanColor(seat.colorIndex),
                size = 40.dp,
                isBot = seat.isBot,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(seat.name, style = MaterialTheme.typography.titleSmall)
                    if (seat.isBot) BotChipTag()
                }
                val clanLabel = if (strings.isPersian) "${strings.clanSuffix} ${strings.clanName(seat.colorIndex)}"
                else "${strings.clanName(seat.colorIndex)} ${strings.clanSuffix}"
                Text(
                    text = if (seat.host) "${strings.hostBadge} · $clanLabel" else clanLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(strings.readyCaps, style = MaterialTheme.typography.labelSmall, color = ImperialJade)
        }
    }
}

@Composable
private fun OnlineRoomRowCard(room: OnlineRoomSummary, onClick: () -> Unit) {
    val strings = LocalAppStrings.current
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
        border = BorderStroke(1.dp, HairlineSepia),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(room.roomCode, style = MaterialTheme.typography.titleMedium, color = LacquerRed)
                Text(
                    text = "${strings.digits(room.roster.size)} ${strings.playersUnit} · ${strings.yearBadge(room.year)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(strings.openCaps, style = MaterialTheme.typography.labelLarge, color = ImperialJade)
        }
    }
}

@Composable
private fun MatchHistoryCard(record: MatchRecord) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = IvoryCardSurface,
        border = BorderStroke(1.dp, HairlineSepia),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "#${strings.digits(record.rank)}/${strings.digits(record.playerCount)} · ${strings.winnerLabel}: ${record.winnerName}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "${strings.digits(record.completedBusinesses)} ${strings.completedShopsUnit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = strings.formatUsd(record.finalCash),
                style = MaterialTheme.typography.labelMedium,
                color = BurnishedGold,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
