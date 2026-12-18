package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LevelRules
import com.example.data.UserProfile
import com.example.data.local.OfflineDbSummary
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HeartRose
import com.example.ui.theme.HoneyTertiary
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.SoftPeachSurface

@Composable
fun ProfileScreen(
    profile: UserProfile,
    userEmail: String?,
    offlineSummary: OfflineDbSummary,
    onBuyHeartRefill: () -> Unit,
    onBuyStreakFreeze: () -> Unit,
    onSelectOrBuyTheme: (String, Int) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onReseedOfflineSyllabus: () -> Unit,
    onSignOut: () -> Unit
) {
    var showPrivacyDialog by remember { mutableStateOf(false) }
    val rank = LevelRules.rankForXp(profile.xp.toInt())
    val xpRange = (rank.nextXp - rank.minXp).coerceAtLeast(1)
    val levelPct = ((profile.xp.toInt() - rank.minXp).toFloat() / xpRange).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_avatar_1797613714054),
                        contentDescription = "PharmaQuest mascot avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = ForestInk)
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${rank.emoji} Lv ${rank.level} • ${rank.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("XP to next rank", style = MaterialTheme.typography.bodySmall, color = SageInk)
                        Text("${profile.xp} / ${rank.nextXp} XP", style = MaterialTheme.typography.labelSmall, color = ForestInk)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { levelPct },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
        }

        // Apothecary Coin Shop
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SoftHoneySurface,
                border = BorderStroke(1.5.dp, HoneyTertiary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🛍️ Apothecary Shop", style = MaterialTheme.typography.titleLarge, color = ForestInk)
                        Surface(shape = RoundedCornerShape(50.dp), color = Color.White) {
                            Text(
                                text = "🪙 ${profile.coins}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShopPowerCard(
                            emoji = "❤️",
                            title = "Heart Refill",
                            sub = "Now: ${profile.hearts}/5",
                            cost = "40 🪙",
                            color = HeartRose,
                            onClick = onBuyHeartRefill,
                            modifier = Modifier.weight(1f).testTag("buy_hearts_button")
                        )
                        ShopPowerCard(
                            emoji = "🧊",
                            title = "Streak Freeze",
                            sub = "Owned: ${profile.streakFreezes}",
                            cost = "80 🪙",
                            color = Color(0xFF0891B2),
                            onClick = onBuyStreakFreeze,
                            modifier = Modifier.weight(1f).testTag("buy_freeze_button")
                        )
                    }

                    Text("🎨 Unlock Live App Themes", style = MaterialTheme.typography.titleSmall, color = ForestInk)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LevelRules.shopThemes, key = { it.key }) { theme ->
                            val owned = profile.unlockedThemes.contains(theme.key)
                            val equipped = profile.avatarTheme == theme.key
                            Surface(
                                onClick = { onSelectOrBuyTheme(theme.key, theme.price) },
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(
                                    width = if (equipped) 2.5.dp else 1.2.dp,
                                    color = if (equipped) Color(theme.previewHex) else OutlineMint
                                ),
                                modifier = Modifier.width(126.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(theme.emoji, fontSize = 26.sp)
                                    Text(theme.title, style = MaterialTheme.typography.labelSmall, color = ForestInk, maxLines = 1)
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = if (equipped) Color(theme.previewHex) else if (owned) SoftMintSurface else SoftHoneySurface
                                    ) {
                                        Text(
                                            text = when {
                                                equipped -> "Active ✓"
                                                owned -> "Equip"
                                                else -> "${theme.price} 🪙"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (equipped) Color.White else ForestInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Badge Trophy Gallery
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, OutlineMint),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏆 Trophy Badges (${profile.unlockedBadges.size}/${LevelRules.allBadges.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestInk
                    )
                    Spacer(Modifier.height(10.dp))
                    val rows = LevelRules.allBadges.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { badge ->
                                    val unlocked = profile.unlockedBadges.contains(badge.id)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (unlocked) Color(badge.accentHex).copy(alpha = 0.12f) else CreamBackground,
                                        border = BorderStroke(1.dp, if (unlocked) Color(badge.accentHex).copy(alpha = 0.4f) else OutlineMint),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(if (unlocked) badge.emoji else "🔒", fontSize = 24.sp)
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = badge.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (unlocked) ForestInk else SageInk,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Study Goal
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, OutlineMint),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🎯 Daily Study Goal: ${profile.dailyGoalMinutes} min", style = MaterialTheme.typography.titleMedium, color = ForestInk)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { goal ->
                            val selected = profile.dailyGoalMinutes.toInt() == goal
                            Surface(
                                onClick = { onUpdateDailyGoal(goal) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) EmeraldPrimary else CreamBackground,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${goal}m",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else ForestInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Offline SQLite Status & Privacy / Data Safety (Play Store Transparency)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SoftMintSurface,
                border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "💾 ${stringResource(R.string.offline_db_title)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldDark
                    )
                    Text(
                        text = "Cached offline in SQLite (pharmaquest_local.db): ${offlineSummary.syllabusTopicsCount} topics • ${offlineSummary.trackedNodesCount} nodes • ${offlineSummary.studyLogsCount} brews • ${offlineSummary.notesCount} notes",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onReseedOfflineSyllabus,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("refresh_offline_db_button")
                        ) {
                            Text("Sync Syllabus", style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                        }
                        OutlinedButton(
                            onClick = { showPrivacyDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, OutlineMint),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("privacy_policy_button")
                        ) {
                            Text("🔒 Data Safety", style = MaterialTheme.typography.labelLarge, color = ForestInk)
                        }
                    }
                }
            }
        }

        // Account & Sign Out
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, OutlineMint),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("☁️ Google Cloud Sync Active", style = MaterialTheme.typography.titleSmall, color = EmeraldDark)
                    if (!userEmail.isNullOrBlank()) {
                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = SageInk)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, ErrorCrimson.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
                    ) {
                        Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = ErrorCrimson)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = CreamBackground,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(stringResource(R.string.privacy_dialog_title), style = MaterialTheme.typography.titleLarge, color = ForestInk)
            },
            text = {
                Text(stringResource(R.string.privacy_dialog_summary), style = MaterialTheme.typography.bodyMedium, color = SageInk)
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Got it", color = EmeraldDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ShopPowerCard(
    emoji: String,
    title: String,
    sub: String,
    cost: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 26.sp)
            Text(title, style = MaterialTheme.typography.titleSmall, color = ForestInk)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = SageInk)
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(cost, style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}
