package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JourneyNode
import com.example.data.NodeKind
import com.example.data.NodeProgress
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HoneyTertiary
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.SoftPeachSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestStationSheet(
    node: JourneyNode,
    progress: NodeProgress?,
    isChestClaimed: Boolean,
    onDismiss: () -> Unit,
    onToggleTopic: (String) -> Unit,
    onStartStoryQuest: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onClaimChest: () -> Unit,
    onStartFocusBrew: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = when (node.kind) {
        NodeKind.BOSS -> Color(0xFFDB2777)
        NodeKind.TREASURE -> HoneyTertiary
        NodeKind.LAB -> Color(0xFF0891B2)
        NodeKind.LESSON -> EmeraldPrimary
    }
    val completedTopics = progress?.completedTopics.orEmpty().toSet()
    val stars = (progress?.stars ?: 0L).toInt()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CreamBackground,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(node.emoji, fontSize = 32.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = accent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${node.subjectCode} • ${node.kind.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestInk
                    )
                    Text(
                        text = node.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SageInk
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Rewards & Stars strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RewardPill("⚡ +${node.xpReward} XP", SoftMintSurface, EmeraldDark, Modifier.weight(1f))
                RewardPill("🪙 +${node.coinReward}", SoftHoneySurface, Color(0xFFB45309), Modifier.weight(1f))
                if (node.kind != NodeKind.TREASURE) {
                    RewardPill(
                        text = "${"⭐".repeat(stars)}${"☆".repeat(3 - stars)}",
                        bg = SoftPeachSurface,
                        ink = CoralSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (node.kind == NodeKind.TREASURE) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SoftHoneySurface,
                    border = BorderStroke(1.5.dp, HoneyTertiary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(if (isChestClaimed) "✨" else "🎁", fontSize = 44.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isChestClaimed) "Treasure Already Claimed!" else "Bonus Apothecary Stash!",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk
                        )
                        Text(
                            text = if (isChestClaimed) "Keep advancing along the map to find the next chest." else "Open this chest to grab free Coins & XP for your shop upgrades!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageInk
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        onClaimChest()
                        onDismiss()
                    },
                    enabled = !isChestClaimed,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HoneyTertiary, contentColor = ForestInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("claim_chest_button")
                ) {
                    Text(
                        text = if (isChestClaimed) "Opened ✓" else "Open Treasure Chest 🎁",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            } else {
                // Syllabus Unit Checklist
                Text(
                    text = "📋 Unit Checkpoints (+15 XP each)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestInk
                )
                Spacer(Modifier.height(8.dp))

                node.topics.forEachIndexed { idx, topic ->
                    val topicId = "t$idx"
                    val checked = completedTopics.contains(topicId)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (checked) SoftMintSurface else Color.White,
                        border = BorderStroke(1.dp, if (checked) EmeraldPrimary.copy(alpha = 0.4f) else OutlineMint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onToggleTopic(topicId) }
                            .testTag("station_topic_$topicId")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleTopic(topicId) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EmeraldPrimary,
                                    uncheckedColor = SageInk
                                )
                            )
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (checked) EmeraldDark else ForestInk,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            if (checked) {
                                Text("✨", fontSize = 15.sp, modifier = Modifier.padding(end = 8.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Primary Action: Play Story Quest!
                Button(
                    onClick = onStartStoryQuest,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_story_quest_button")
                ) {
                    Text(
                        text = if (node.kind == NodeKind.BOSS) "🐉 Challenge Viva Boss!" else "⚔️ Start Story Quest",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Secondary Actions: Flashcards + Brew Focus Potion
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenFlashcards,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("open_flashcards_button")
                    ) {
                        Text("🃏 Flashcards", style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onStartFocusBrew()
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, HoneyTertiary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("station_brew_button")
                    ) {
                        Text("⚗️ Brew Timer", style = MaterialTheme.typography.labelLarge, color = Color(0xFFB45309))
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardPill(text: String, bg: Color, ink: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1)
        }
    }
}
