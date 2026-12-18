package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.JourneyNode
import com.example.data.NodeKind
import com.example.data.QuestEncounterData
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainerRose
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HeartRose
import com.example.ui.theme.HoneyTertiary
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.SoftPeachSurface
import com.example.ui.theme.StreakOrange

@Composable
fun StoryQuestDialog(
    node: JourneyNode,
    startingHearts: Int,
    onDismiss: () -> Unit,
    onFinish: (scorePercent: Int, heartsLeft: Int) -> Unit
) {
    val steps = remember(node.id) { QuestEncounterData.stepsForNode(node) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(startingHearts.coerceIn(1, 5)) }
    var finished by remember { mutableStateOf(false) }

    val accent = if (node.kind == NodeKind.BOSS) Color(0xFFDB2777) else EmeraldPrimary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (node.kind == NodeKind.BOSS) Color(0xFFFCE8F3) else SoftMintSurface,
                            CreamBackground
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Quest HUD
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("quest_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Exit quest", tint = ForestInk)
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (finished) 1f else (currentIndex + if (selectedOption != null) 1 else 0).toFloat() / steps.size
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = accent,
                        trackColor = Color.White
                    )
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color(0xFFFFE6EC)
                    ) {
                        Text(
                            text = "❤️ $hearts",
                            style = MaterialTheme.typography.labelLarge,
                            color = HeartRose,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (finished) {
                    // Victory / Summary Screen!
                    val scorePct = ((correctCount.toFloat() / steps.size) * 100f).toInt()
                    val stars = when {
                        scorePct >= 95 -> 3
                        scorePct >= 65 -> 2
                        scorePct >= 30 -> 1
                        else -> 0
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(if (stars >= 2) "🎉🏆🎉" else if (stars == 1) "⭐✨" else "💪🌿", fontSize = 54.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = when {
                                stars == 3 -> "Legendary Clear!"
                                stars >= 1 -> "Quest Cleared!"
                                else -> "Good Practice Run!"
                            },
                            style = MaterialTheme.typography.displayMedium,
                            color = ForestInk,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${node.emoji} ${node.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = accent
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(3) { s ->
                                Text(
                                    text = if (s < stars) "⭐" else "☆",
                                    fontSize = 42.sp,
                                    color = if (s < stars) CoinGold else Color(0xFFD5C8B7)
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, OutlineMint),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                SummaryStat("Score", "$scorePct%", accent)
                                SummaryStat("XP", "+${if (stars >= 1) node.xpReward else 10}", EmeraldDark)
                                SummaryStat("Coins", "+${if (stars >= 1) node.coinReward else 5} 🪙", Color(0xFFB45309))
                            }
                        }
                        Spacer(Modifier.height(28.dp))
                        Button(
                            onClick = { onFinish(scorePct, hearts) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("quest_claim_reward_button")
                        ) {
                            Text("Claim Rewards & Continue Map 🗺️", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                } else {
                    val step = steps[currentIndex]
                    AnimatedContent(
                        targetState = currentIndex,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        label = "questStep"
                    ) { _ ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Combo Badge
                            if (combo >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = SoftPeachSurface,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Text(
                                        text = "🔥 $combo× COMBO STREAK!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StreakOrange,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            // Story NPC Scene Card
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = Color.White,
                                shadowElevation = 4.dp,
                                border = BorderStroke(2.dp, accent.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(SoftHoneySurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(step.npcEmoji, fontSize = 28.sp)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(step.npcName, style = MaterialTheme.typography.titleMedium, color = ForestInk)
                                            Surface(
                                                shape = RoundedCornerShape(50.dp),
                                                color = accent.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = step.sceneBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = step.prompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ForestInk,
                                        lineHeight = 27.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            // Interactive Choice Cards
                            step.options.forEachIndexed { idx, opt ->
                                val answered = selectedOption != null
                                val isPicked = selectedOption == idx
                                val isRight = idx == step.correctIndex

                                val bg = when {
                                    !answered -> Color.White
                                    isRight -> SoftMintSurface
                                    isPicked && !isRight -> ErrorContainerRose
                                    else -> Color.White.copy(alpha = 0.6f)
                                }
                                val border = when {
                                    !answered -> OutlineMint
                                    isRight -> EmeraldPrimary
                                    isPicked && !isRight -> ErrorCrimson
                                    else -> OutlineMint.copy(alpha = 0.5f)
                                }
                                val marker = when {
                                    !answered -> ('A' + idx).toString()
                                    isRight -> "✓"
                                    isPicked && !isRight -> "✕"
                                    else -> ('A' + idx).toString()
                                }

                                Surface(
                                    onClick = {
                                        if (selectedOption == null) {
                                            selectedOption = idx
                                            if (idx == step.correctIndex) {
                                                correctCount += 1
                                                combo += 1
                                            } else {
                                                combo = 0
                                                if (hearts > 1) hearts -= 1
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = bg,
                                    border = BorderStroke(if (answered && (isRight || isPicked)) 2.5.dp else 1.5.dp, border),
                                    shadowElevation = if (!answered) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .testTag("quest_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(border.copy(alpha = if (answered && (isRight || isPicked)) 1f else 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = marker,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (answered && (isRight || isPicked)) Color.White else ForestInk
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = ForestInk,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Explanation Pop-in Card
                            AnimatedVisibility(visible = selectedOption != null) {
                                val wasRight = selectedOption == step.correctIndex
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (wasRight) SoftMintSurface else SoftPeachSurface,
                                    border = BorderStroke(1.5.dp, if (wasRight) EmeraldPrimary else CoralSecondary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = if (wasRight) "🎉 Spot on! Lab Genius!" else "💡 Learning Moment!",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (wasRight) EmeraldDark else Color(0xFFB43C20)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = step.explanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ForestInk
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                        }
                    }

                    // Bottom Next Button
                    if (selectedOption != null) {
                        Button(
                            onClick = {
                                if (currentIndex < steps.lastIndex) {
                                    currentIndex += 1
                                    selectedOption = null
                                } else {
                                    finished = true
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 560.dp)
                                .height(56.dp)
                                .testTag("quest_next_button")
                        ) {
                            Text(
                                text = if (currentIndex < steps.lastIndex) "Next Encounter →" else "See Treasure Rewards 🏆",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = SageInk)
    }
}
