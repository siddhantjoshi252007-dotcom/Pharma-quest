package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.JourneyNode
import com.example.data.QuestEncounterData
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HoneyTertiary
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftMintSurface

@Composable
fun FlashcardDialog(
    node: JourneyNode,
    onDismiss: () -> Unit,
    onComplete: (reviewedCount: Int) -> Unit
) {
    val cards = remember(node.id) { QuestEncounterData.flashcardsForNode(node) }
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "flipRotation"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(SoftHoneySurface, CreamBackground)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close flashcards", tint = ForestInk)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🃏 Quick Flip Deck", style = MaterialTheme.typography.titleLarge, color = ForestInk)
                        Text(
                            text = "${node.subjectCode} • Card ${index + 1} of ${cards.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageInk
                        )
                    }
                    Spacer(Modifier.width(48.dp))
                }

                Spacer(Modifier.weight(1f))

                val card = cards[index]
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = if (rotation <= 90f) Color.White else SoftMintSurface,
                    border = BorderStroke(2.5.dp, if (rotation <= 90f) HoneyTertiary.copy(alpha = 0.5f) else EmeraldPrimary),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .height(300.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clickable { flipped = !flipped }
                        .testTag("flashcard_surface")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (rotation <= 90f) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(card.frontEmoji, fontSize = 52.sp)
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = card.frontTerm,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ForestInk,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = SoftHoneySurface
                                ) {
                                    Text(
                                        text = "Hint: ${card.hint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Spacer(Modifier.height(18.dp))
                                Text("Tap card to flip ↻", style = MaterialTheme.typography.labelLarge, color = SageInk)
                            }
                        } else {
                            Column(
                                modifier = Modifier.graphicsLayer { rotationY = 180f },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("💡 KEY TAKEAWAY", style = MaterialTheme.typography.labelMedium, color = EmeraldDark)
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = card.backAnswer,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ForestInk,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 28.sp
                                )
                                Spacer(Modifier.height(20.dp))
                                Text("Tap to see front ↺", style = MaterialTheme.typography.bodySmall, color = SageInk)
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (index > 0) {
                                index -= 1
                                flipped = false
                            }
                        },
                        enabled = index > 0,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, OutlineMint),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text("← Prev", style = MaterialTheme.typography.labelLarge, color = ForestInk)
                    }
                    Button(
                        onClick = {
                            if (index < cards.lastIndex) {
                                index += 1
                                flipped = false
                            } else {
                                onComplete(cards.size)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("flashcard_next_button")
                    ) {
                        Text(
                            text = if (index < cards.lastIndex) "Next →" else "Finish (+25 XP) ✨",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
