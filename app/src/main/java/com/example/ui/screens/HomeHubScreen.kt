package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.achievements.AchievementCatalog
import com.example.game.achievements.LocalAchievementState
import com.example.ui.components.AchievementTrophyCaseDialog
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PixelAvatarCatalog
import com.example.ui.components.PixelAvatarMedallion
import com.example.ui.components.ProfileAvatarPickerDialog
import com.example.ui.components.RulesReferenceBottomSheet
import com.example.ui.components.rememberBoardHaptics
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedGoldBright
import com.example.ui.theme.HairlineSepia
import com.example.ui.theme.ImperialJade
import com.example.ui.theme.IvoryCardSurface
import com.example.ui.theme.LacquerRed
import com.example.ui.theme.MahoganyInk
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RicePaperBackground

@Composable
fun HomeHubScreen(
    displayName: String,
    avatarId: Int,
    appLanguage: AppLanguage,
    soundEnabled: Boolean,
    achievementState: LocalAchievementState,
    onToggleSound: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSaveProfile: (name: String, avatarId: Int) -> Unit,
    onOpenNearbyLocal: () -> Unit,
    onOpenPassAndPlay: () -> Unit,
    onOpenLiveOnline: () -> Unit,
    onOpenTutorial: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val haptics = rememberBoardHaptics()
    var showRulesSheet by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showAchievementsDialog by remember { mutableStateOf(false) }
    val avatarSpec = PixelAvatarCatalog.specFor(avatarId)

    Scaffold(
        containerColor = RicePaperBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RicePaperBackground)
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout)),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Editorial 1960s NYC Chinatown Poster Hero + Bilingual Toggle Pill
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MahoganyInk,
                    border = BorderStroke(2.dp, BurnishedGold),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(228.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_chinatown_hero_1795885132795),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MahoganyInk.copy(alpha = 0.28f),
                                            MahoganyInk.copy(alpha = 0.65f),
                                            MahoganyInk.copy(alpha = 0.94f),
                                        )
                                    )
                                )
                        )

                        // Sound Toggle + Instant English / Persian Toggle Pill
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MahoganyInk.copy(alpha = 0.82f),
                                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.8f)),
                            ) {
                                IconButton(
                                    onClick = onToggleSound,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("home_sound_toggle_button"),
                                ) {
                                    Icon(
                                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = if (soundEnabled) strings.soundOnLabel else strings.soundOffLabel,
                                        tint = if (soundEnabled) BurnishedGoldBright else IvoryCardSurface.copy(alpha = 0.55f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            LanguageTogglePill(
                                currentLanguage = appLanguage,
                                isCurrentlyPersian = strings.isPersian,
                                onSelectLanguage = onSelectLanguage,
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LacquerRed,
                            ) {
                                Text(
                                    text = strings.heroRibbon,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryCardSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.displayMedium,
                                color = IvoryCardSurface,
                            )
                            Text(
                                text = strings.heroSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BurnishedGoldBright,
                            )
                        }
                    }
                }

                // Trader Profile Strip (Pixel Avatar + Name)
                Surface(
                    onClick = {
                        haptics.cardTap()
                        showProfileDialog = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = ParchmentSurface,
                    border = BorderStroke(1.2.dp, BurnishedGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_display_name_chip"),
                ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PixelAvatarMedallion(
                                avatarId = avatarId,
                                ringColor = LacquerRed,
                                size = 46.dp,
                                isActive = true,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (strings.isPersian) avatarSpec.titleFa else avatarSpec.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LacquerRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = strings.tapAvatarToCustomize,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = strings.profileStudioTitle,
                                tint = LacquerRed,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                // Quick Action Row: Local Trophies Tracker + Rules Reference
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            haptics.cardTap()
                            showAchievementsDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = ParchmentSurface,
                        border = BorderStroke(1.2.dp, BurnishedGold),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(54.dp)
                            .testTag("open_achievements_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = BurnishedGold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = strings.achievementsButtonLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MahoganyInk,
                                    maxLines = 1,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = LacquerRed,
                            ) {
                                Text(
                                    text = "${strings.digits(achievementState.unlockedCount)}/${strings.digits(AchievementCatalog.all.size)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryCardSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            haptics.cardTap()
                            showRulesSheet = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, BurnishedGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("open_rules_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = LacquerRed,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.rulesButton, color = MahoganyInk, maxLines = 1)
                    }
                }

                // Interactive Hands-On Onboarding Tutorial Card
                Surface(
                    onClick = {
                        haptics.cardTap()
                        onOpenTutorial()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = MahoganyInk,
                    border = BorderStroke(1.5.dp, BurnishedGoldBright),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_tutorial_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(LacquerRed),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = BurnishedGoldBright,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.tutorialCardBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGoldBright,
                            )
                            Text(
                                text = strings.tutorialCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryCardSurface,
                            )
                            Text(
                                text = strings.tutorialCardSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryCardSurface.copy(alpha = 0.78f),
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.tutorialCardTitle,
                            tint = BurnishedGoldBright,
                        )
                    }
                }

                // Section Title
                Text(
                    text = strings.chooseYourTable,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Mode Card 1: Local Wi-Fi & Bluetooth
                ModeLaunchCard(
                    title = strings.modeNearbyTitle,
                    subtitle = strings.modeNearbySubtitle,
                    badge = strings.modeNearbyBadge,
                    accentColor = LacquerRed,
                    icon = Icons.Default.BluetoothSearching,
                    testTag = "mode_nearby_local_card",
                    onClick = {
                        haptics.cardTap()
                        onOpenNearbyLocal()
                    },
                )

                // Mode Card 2: Pass-and-Play
                ModeLaunchCard(
                    title = strings.modePassTitle,
                    subtitle = strings.modePassSubtitle,
                    badge = strings.modePassBadge,
                    accentColor = ImperialJade,
                    icon = Icons.Default.Groups,
                    testTag = "mode_pass_and_play_card",
                    onClick = {
                        haptics.cardTap()
                        onOpenPassAndPlay()
                    },
                )

                // Mode Card 3: Live Online
                ModeLaunchCard(
                    title = strings.modeOnlineTitle,
                    subtitle = strings.modeOnlineSubtitle,
                    badge = strings.modeOnlineBadge,
                    accentColor = BurnishedGold,
                    icon = Icons.Default.Public,
                    testTag = "mode_live_online_card",
                    onClick = {
                        haptics.cardTap()
                        onOpenLiveOnline()
                    },
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showRulesSheet) {
        RulesReferenceBottomSheet(onDismiss = { showRulesSheet = false })
    }

    if (showProfileDialog) {
        ProfileAvatarPickerDialog(
            currentName = displayName,
            currentAvatarId = avatarId,
            onSave = { newName, newAvatarId ->
                onSaveProfile(newName, newAvatarId)
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false },
        )
    }

    if (showAchievementsDialog) {
        AchievementTrophyCaseDialog(
            state = achievementState,
            onDismiss = { showAchievementsDialog = false },
        )
    }
}

@Composable
private fun ModeLaunchCard(
    title: String,
    subtitle: String,
    badge: String,
    accentColor: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = IvoryCardSurface),
        border = BorderStroke(1.2.dp, HairlineSepia),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = title,
                tint = accentColor,
            )
        }
    }
}
