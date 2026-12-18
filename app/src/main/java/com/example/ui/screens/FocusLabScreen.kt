package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NepSyllabusData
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
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun FocusLabScreen(
    selectedSemester: Int,
    totalStudyMinutes: Long,
    onBrewCompleted: (subjectCode: String, subjectTitle: String, emoji: String, minutes: Int) -> Unit
) {
    val subjects = remember(selectedSemester) { NepSyllabusData.realmFor(selectedSemester).subjects }
    var chosenSubject by remember(subjects) { mutableStateOf(subjects.first()) }
    var durationMinutes by remember { mutableIntStateOf(25) }
    var secondsLeft by remember(durationMinutes) { mutableIntStateOf(durationMinutes * 60) }
    var running by remember { mutableStateOf(false) }

    val totalSeconds = (durationMinutes * 60).coerceAtLeast(1)
    val progress = 1f - (secondsLeft.toFloat() / totalSeconds.toFloat())
    val brewedMinutes = ((totalSeconds - secondsLeft) / 60).coerceAtLeast(0)

    LaunchedEffect(running, secondsLeft) {
        if (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (secondsLeft == 0) {
                running = false
                onBrewCompleted(chosenSubject.code, chosenSubject.shortTitle, chosenSubject.emoji, durationMinutes)
                secondsLeft = durationMinutes * 60
            }
        }
    }

    val bubblePhase by rememberInfiniteTransition(label = "bubbles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubblePhase"
    )

    val flaskColor = Color(chosenSubject.accentHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SoftMintSurface, CreamBackground, SoftHoneySurface.copy(alpha = 0.5f)))
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("focus_lab_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
            Text("⚗️ Potion Focus Lab", style = MaterialTheme.typography.headlineLarge, color = ForestInk)
            Text(
                text = "Stay focused to brew XP potions & earn apothecary coins! Total: $totalStudyMinutes min",
                style = MaterialTheme.typography.bodySmall,
                color = SageInk
            )
        }

        Spacer(Modifier.height(14.dp))

        // Subject Ingredient Picker
        LazyRow(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjects, key = { it.code }) { subj ->
                val active = subj.code == chosenSubject.code
                Surface(
                    onClick = { if (!running) chosenSubject = subj },
                    shape = RoundedCornerShape(50.dp),
                    color = if (active) Color(subj.accentHex) else Color.White,
                    border = BorderStroke(1.5.dp, Color(subj.accentHex).copy(alpha = 0.35f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(subj.emoji, fontSize = 16.sp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = subj.shortTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else ForestInk
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Animated Bubbling Flask Card
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            border = BorderStroke(2.dp, flaskColor.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val neckW = w * 0.26f
                        val neckTop = h * 0.14f
                        val neckBot = h * 0.36f
                        val bulbBot = h * 0.90f
                        val cx = w / 2f

                        val flaskPath = Path().apply {
                            moveTo(cx - neckW / 2f, neckTop)
                            lineTo(cx - neckW / 2f, neckBot)
                            cubicTo(
                                w * 0.12f, h * 0.56f,
                                w * 0.12f, bulbBot,
                                cx, bulbBot
                            )
                            cubicTo(
                                w * 0.88f, bulbBot,
                                w * 0.88f, h * 0.56f,
                                cx + neckW / 2f, neckBot
                            )
                            lineTo(cx + neckW / 2f, neckTop)
                            close()
                        }

                        // Soft glass background
                        drawPath(flaskPath, color = flaskColor.copy(alpha = 0.08f))

                        // Clipped rising liquid potion + animated bubbles
                        val visualFill = if (running) (0.28f + progress * 0.62f) else 0.45f
                        val fillTopY = bulbBot - (bulbBot - neckBot) * visualFill

                        clipPath(flaskPath) {
                            val wavePath = Path().apply {
                                moveTo(0f, bulbBot + 20f)
                                lineTo(0f, fillTopY)
                                val steps = 16
                                for (i in 0..steps) {
                                    val x = (w / steps) * i
                                    val waveOffset = if (running) {
                                        sin((i * 0.8f + bubblePhase * 6.28f).toDouble()).toFloat() * 7f
                                    } else {
                                        sin((i * 0.7f).toDouble()).toFloat() * 3f
                                    }
                                    lineTo(x, fillTopY + waveOffset)
                                }
                                lineTo(w, bulbBot + 20f)
                                close()
                            }
                            drawPath(
                                path = wavePath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(flaskColor.copy(alpha = 0.72f), flaskColor),
                                    startY = fillTopY,
                                    endY = bulbBot
                                )
                            )

                            // Rising sparkly bubbles
                            val bubbleSeeds = listOf(0.32f, 0.48f, 0.62f, 0.41f, 0.56f)
                            bubbleSeeds.forEachIndexed { idx, xFrac ->
                                val phase = (bubblePhase + idx * 0.21f) % 1f
                                val by = bulbBot - phase * (bulbBot - fillTopY)
                                val bx = w * xFrac + sin((phase * 6.28f + idx).toDouble()).toFloat() * 8f
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.55f * (1f - phase * 0.5f)),
                                    radius = (4.dp + (idx % 3).dp).toPx(),
                                    center = Offset(bx, by)
                                )
                            }
                        }

                        // Cork stopper
                        drawRoundRect(
                            color = Color(0xFFD1A474),
                            topLeft = Offset(cx - neckW * 0.42f, h * 0.06f),
                            size = Size(neckW * 0.84f, h * 0.09f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )

                        // Crisp glass outline + lip
                        drawPath(
                            flaskPath,
                            color = ForestInk.copy(alpha = 0.75f),
                            style = Stroke(width = 4.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
                        )
                        drawLine(
                            color = ForestInk.copy(alpha = 0.75f),
                            start = Offset(cx - neckW * 0.65f, neckTop),
                            end = Offset(cx + neckW * 0.65f, neckTop),
                            strokeWidth = 5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Center Timer Digit Display
                    val mins = secondsLeft / 60
                    val secs = secondsLeft % 60
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = 54.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${chosenSubject.emoji} Brewing ${chosenSubject.shortTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestInk
                )
                Text(
                    text = "Reward: +${durationMinutes * 3} XP • +$durationMinutes 🪙",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldDark
                )

                Spacer(Modifier.height(14.dp))

                // Duration Selector Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 15, 25, 45).forEach { m ->
                        val active = durationMinutes == m
                        Surface(
                            onClick = {
                                if (!running) {
                                    durationMinutes = m
                                    secondsLeft = m * 60
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) SoftHoneySurface else CreamBackground,
                            border = BorderStroke(1.5.dp, if (active) HoneyTertiary else OutlineMint),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${m}m",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color(0xFFB45309) else ForestInk
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { running = !running },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (running) CoralSecondary else EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier.weight(1.4f).height(54.dp).testTag("focus_start_pause_button")
                    ) {
                        Text(
                            text = if (running) "Pause Brew ⏸️" else "Start Brew ✨",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            running = false
                            secondsLeft = durationMinutes * 60
                        },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, OutlineMint),
                        modifier = Modifier.weight(0.8f).height(54.dp)
                    ) {
                        Text("Reset", style = MaterialTheme.typography.labelLarge, color = ForestInk)
                    }
                }

                // Quick log button if student wants to bottle their current sprint
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        running = false
                        val minsToLog = brewedMinutes.coerceAtLeast(5)
                        onBrewCompleted(chosenSubject.code, chosenSubject.shortTitle, chosenSubject.emoji, minsToLog)
                        secondsLeft = durationMinutes * 60
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, HoneyTertiary.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("focus_log_session_button")
                ) {
                    Text(
                        text = if (brewedMinutes >= 1) "Bottle $brewedMinutes min Now (+${brewedMinutes * 3} XP) 🧪" else "Log Quick 5m Sprint (+15 XP) ⚡",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFB45309)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "💡 Tip: Keep your phone face down while brewing — every minute earns coins for Streak Freezes & themes!",
            style = MaterialTheme.typography.bodySmall,
            color = SageInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 380.dp)
        )
        Spacer(Modifier.height(20.dp))
    }
}
