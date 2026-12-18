package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NepSyllabusData
import com.example.data.NodeKind
import com.example.data.NodeProgress
import com.example.data.StudyLog
import com.example.data.UserProfile
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HoneyTertiary
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftLavenderSurface
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.SoftPeachSurface
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StatsScreen(
    profile: UserProfile,
    progressList: List<NodeProgress>,
    studyLogs: List<StudyLog>
) {
    val progressByNode = progressList.associateBy { it.nodeId }
    val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val labelFmt = SimpleDateFormat("EEE", Locale.US)
    val last7 = (6 downTo 0).map { offset ->
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -offset)
        val key = dayFmt.format(cal.time)
        val mins = studyLogs.filter { it.dayKey == key }.sumOf { it.minutes }.toInt()
        labelFmt.format(cal.time).take(3) to mins
    }
    val maxMin = (last7.maxOfOrNull { it.second } ?: 0).coerceAtLeast(25)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Text("📊 Study Analytics", style = MaterialTheme.typography.headlineLarge, color = ForestInk)
                Text("Your real-time NEP 2020 progress & focus brews", style = MaterialTheme.typography.bodySmall, color = SageInk)
            }
        }

        // KPI Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard("⚡", "${profile.xp}", "Total XP", SoftMintSurface, EmeraldDark, Modifier.weight(1f))
                KpiCard("🔥", "${profile.streakDays}d", "Streak", SoftPeachSurface, CoralSecondary, Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard("⏳", "${profile.totalStudyMinutes}m", "Brewed", SoftHoneySurface, Color(0xFFB45309), Modifier.weight(1f))
                KpiCard("🛡️", "${profile.totalQuestsWon}", "Quests Won", SoftLavenderSurface, LavenderAccent, Modifier.weight(1f))
            }
        }

        // Weekly Brew Bar Chart (Custom Compose Canvas)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, OutlineMint),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("⚗️ Last 7 Days Focus Minutes", style = MaterialTheme.typography.titleMedium, color = ForestInk)
                    Spacer(Modifier.height(14.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val barCount = last7.size
                        val slotW = size.width / barCount
                        val barW = slotW * 0.52f
                        val maxBarH = size.height - 20.dp.toPx()

                        last7.forEachIndexed { idx, (_, mins) ->
                            val ratio = (mins.toFloat() / maxMin.toFloat()).coerceIn(0f, 1f)
                            val barH = if (mins > 0) (maxBarH * ratio).coerceAtLeast(10.dp.toPx()) else 8.dp.toPx()
                            val x = idx * slotW + (slotW - barW) / 2f
                            val y = maxBarH - barH

                            // Track
                            drawRoundRect(
                                color = SoftMintSurface,
                                topLeft = Offset(x, 0f),
                                size = Size(barW, maxBarH),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            // Filled bar
                            drawRoundRect(
                                color = if (idx == barCount - 1) CoralSecondary else EmeraldPrimary,
                                topLeft = Offset(x, y),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        last7.forEach { (day, mins) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(day, style = MaterialTheme.typography.labelSmall, color = ForestInk)
                                Text("${mins}m", style = MaterialTheme.typography.bodySmall, color = SageInk, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // Semester Mastery Progress Bars
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, OutlineMint),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🗺️ Realm Mastery (Sem 1–8)", style = MaterialTheme.typography.titleMedium, color = ForestInk)
                    NepSyllabusData.realms.forEach { realm ->
                        val nodes = realm.journeyNodes.filter { it.kind != NodeKind.TREASURE }
                        val cleared = nodes.count { progressByNode[it.id]?.questCleared == true }
                        val pct = if (nodes.isNotEmpty()) cleared.toFloat() / nodes.size else 0f
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${realm.emoji} Sem ${realm.semester} • ${realm.realmName}", style = MaterialTheme.typography.bodySmall, color = ForestInk, fontWeight = FontWeight.Bold)
                                Text("$cleared/${nodes.size}", style = MaterialTheme.typography.labelSmall, color = Color(realm.accentHex))
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50.dp)),
                                color = Color(realm.accentHex),
                                trackColor = Color(realm.softBgHex)
                            )
                        }
                    }
                }
            }
        }

        // Recent Brew History
        item {
            Text(
                text = "🧪 Recent Focus Brews",
                style = MaterialTheme.typography.titleMedium,
                color = ForestInk,
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            )
        }
        if (studyLogs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineMint),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_quest_1797613752985),
                            contentDescription = "Empty beaker",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("No potions brewed yet!", style = MaterialTheme.typography.titleSmall, color = ForestInk)
                            Text("Head to the Focus Lab tab to log your first study session.", style = MaterialTheme.typography.bodySmall, color = SageInk)
                        }
                    }
                }
            }
        } else {
            items(studyLogs.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(10), key = { it.id }) { log ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineMint),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${log.subjectCode} • ${log.subjectTitle}", style = MaterialTheme.typography.titleSmall, color = ForestInk)
                            Text(log.dayKey, style = MaterialTheme.typography.bodySmall, color = SageInk)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = SoftMintSurface) {
                            Text(
                                text = "${log.minutes}m • +${log.xpEarned} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun KpiCard(
    emoji: String,
    value: String,
    label: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.5.dp, Color.White),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(label, style = MaterialTheme.typography.bodySmall, color = ForestInk)
        }
    }
}
