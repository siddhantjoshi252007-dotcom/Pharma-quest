package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.JourneyNode
import com.example.data.LevelRules
import com.example.data.NepSyllabusData
import com.example.data.NodeKind
import com.example.data.NodeProgress
import com.example.data.UserProfile
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HeartRose
import com.example.ui.theme.HoneyTertiary
import com.example.ui.theme.MapTrailPending
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.SoftPeachSurface
import com.example.ui.theme.StreakOrange
import kotlin.math.roundToInt

@Composable
fun JourneyMapScreen(
    profile: UserProfile,
    selectedSemester: Int,
    progressList: List<NodeProgress>,
    onSelectSemester: (Int) -> Unit,
    onNodeClicked: (JourneyNode) -> Unit,
    onOpenShop: () -> Unit,
    onQuickBrew: () -> Unit
) {
    val realm = NepSyllabusData.realmFor(selectedSemester)
    val realmAccent = Color(realm.accentHex)
    val realmSoftBg = Color(realm.softBgHex)
    val nodes = realm.journeyNodes
    val progressByNode = progressList.associateBy { it.nodeId }
    val clearedCount = nodes.count { node ->
        if (node.kind == NodeKind.TREASURE) profile.claimedChestIds.contains(node.id)
        else progressByNode[node.id]?.questCleared == true
    }
    val rank = LevelRules.rankForXp(profile.xp.toInt())

    // Determine which node is the "active next quest"
    val activeNodeId = nodes.firstOrNull { node ->
        if (node.kind == NodeKind.TREASURE) !profile.claimedChestIds.contains(node.id)
        else progressByNode[node.id]?.questCleared != true
    }?.id

    val pulseScale by rememberInfiniteTransition(label = "nodePulse").animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val bounceOffset by rememberInfiniteTransition(label = "arrowBounce").animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(realmSoftBg, CreamBackground, Color(0xFFFFF5E8))
                )
            )
            .testTag("journey_map_screen"),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Live Game HUD Bar (Streak, Hearts, Coins, Level)
        item {
            GameHudBar(
                profile = profile,
                rankEmoji = rank.emoji,
                rankLevel = rank.level,
                onOpenShop = onOpenShop,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // 2. Realm Selector Pills (Sem 1..8)
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NepSyllabusData.realms, key = { it.semester }) { r ->
                    val isSelected = r.semester == selectedSemester
                    Surface(
                        onClick = { onSelectSemester(r.semester) },
                        shape = RoundedCornerShape(50.dp),
                        color = if (isSelected) Color(r.accentHex) else Color.White,
                        border = BorderStroke(
                            width = if (isSelected) 0.dp else 1.5.dp,
                            color = if (isSelected) Color.Transparent else Color(r.accentHex).copy(alpha = 0.35f)
                        ),
                        shadowElevation = if (isSelected) 4.dp else 1.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("realm_chip_sem_${r.semester}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.emoji, fontSize = 16.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Sem ${r.semester}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else ForestInk
                            )
                        }
                    }
                }
            }
        }

        // 3. Realm Adventure Hero Banner
        item {
            Spacer(Modifier.height(10.dp))
            RealmBannerCard(
                realmEmoji = realm.emoji,
                realmTitle = realm.realmName,
                semester = realm.semester,
                credits = realm.totalCredits,
                tagline = realm.tagline,
                cleared = clearedCount,
                total = nodes.size,
                accentColor = realmAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp)
            )
        }

        // 4. Daily Quest Mascot Cheer Strip
        item {
            Spacer(Modifier.height(12.dp))
            Surface(
                onClick = onQuickBrew,
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, OutlineMint),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp)
                    .testTag("quick_brew_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_avatar_1797613714054),
                        contentDescription = "Pip the potion flask mascot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, EmeraldPrimary, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Goal: ${profile.totalStudyMinutes} min brewed ☕",
                            style = MaterialTheme.typography.titleSmall,
                            color = ForestInk
                        )
                        Text(
                            text = "Tap a map island to play a Story Quest or brew a potion!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageInk
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftHoneySurface
                    ) {
                        Text(
                            text = "⚗️ Lab",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // 5. SERPENTINE WINDING JOURNEY MAP
        item {
            Spacer(Modifier.height(18.dp))
            Text(
                text = "🗺️ ${realm.realmName.uppercase()} TRAIL",
                style = MaterialTheme.typography.labelMedium,
                color = realmAccent
            )
            Spacer(Modifier.height(6.dp))

            val rowHeightDp = 136.dp
            val totalHeight = rowHeightDp * nodes.size + 40.dp

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(totalHeight)
                    .padding(horizontal = 16.dp)
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val rowHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { rowHeightDp.toPx() }
                val topOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { 58.dp.toPx() }

                // Alternating wave X positions (0.25, 0.72, 0.50, 0.25, ...)
                val fractions = listOf(0.5f, 0.23f, 0.74f, 0.5f, 0.26f, 0.72f, 0.5f)
                val centers = nodes.indices.map { i ->
                    val frac = fractions[i % fractions.size]
                    Offset(widthPx * frac, topOffsetPx + i * rowHeightPx)
                }

                // Draw clouds, decorative leaves & glowing serpentine trail
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Decorative soft meadow circles behind nodes
                    centers.forEachIndexed { idx, pt ->
                        val islandColor = if (idx % 2 == 0) realmAccent.copy(alpha = 0.09f) else HoneyTertiary.copy(alpha = 0.10f)
                        drawCircle(
                            color = islandColor,
                            radius = 64.dp.toPx(),
                            center = pt
                        )
                    }

                    // Winding dotted cubic Bezier path between nodes
                    for (i in 0 until centers.lastIndex) {
                        val start = centers[i]
                        val end = centers[i + 1]
                        val midY = (start.y + end.y) / 2f
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            cubicTo(
                                start.x, midY,
                                end.x, midY,
                                end.x, end.y
                            )
                        }
                        val prevCleared = if (nodes[i].kind == NodeKind.TREASURE) {
                            profile.claimedChestIds.contains(nodes[i].id)
                        } else {
                            progressByNode[nodes[i].id]?.questCleared == true
                        }
                        drawPath(
                            path = path,
                            color = if (prevCleared) realmAccent else MapTrailPending,
                            style = Stroke(
                                width = 10.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = if (prevCleared) null else PathEffect.dashPathEffect(floatArrayOf(22f, 20f))
                            )
                        )
                    }
                }

                // Place interactive floating quest node stations on top of path
                val density = androidx.compose.ui.platform.LocalDensity.current
                nodes.forEachIndexed { index, node ->
                    val center = centers[index]
                    val nodeProgress = progressByNode[node.id]
                    val isClaimed = profile.claimedChestIds.contains(node.id)
                    val isCompleted = if (node.kind == NodeKind.TREASURE) isClaimed else (nodeProgress?.questCleared == true)
                    val isActive = node.id == activeNodeId
                    val stars = (nodeProgress?.stars ?: 0L).toInt()
                    val isLeftSide = center.x < widthPx * 0.45f
                    val isRightSide = center.x > widthPx * 0.55f

                    val nodeBoxSizePx = with(density) { 104.dp.toPx() }
                    val topLeftX = (center.x - nodeBoxSizePx / 2f).roundToInt()
                    val topLeftY = (center.y - with(density) { 44.dp.toPx() }).roundToInt()

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(topLeftX, topLeftY) }
                            .width(104.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Floating START! indicator above the active node
                            if (isActive) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = CoralSecondary,
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .offset(y = (bounceOffset - 6).dp)
                                ) {
                                    Text(
                                        text = if (node.kind == NodeKind.TREASURE) "OPEN! 🎁" else "PLAY! ▼",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                            }

                            // 3D Raised Circular Node Medallion
                            val baseColor = when {
                                node.kind == NodeKind.BOSS -> Color(0xFFDB2777)
                                node.kind == NodeKind.TREASURE -> Color(0xFFF59E0B)
                                isCompleted -> realmAccent
                                isActive -> realmAccent
                                else -> Color(0xFFE7DFD3)
                            }
                            val lipColor = when {
                                node.kind == NodeKind.BOSS -> Color(0xFF9D174D)
                                node.kind == NodeKind.TREASURE -> Color(0xFFB45309)
                                isCompleted || isActive -> EmeraldDark
                                else -> Color(0xFFCEC2B0)
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(76.dp)
                                    .scale(if (isActive) pulseScale else 1f)
                                    .testTag("journey_node_${node.id}")
                            ) {
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(CircleShape)
                                            .background(baseColor.copy(alpha = 0.22f))
                                            .border(3.dp, baseColor.copy(alpha = 0.55f), CircleShape)
                                    )
                                }
                                // Bottom 3D lip
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .offset(y = 5.dp)
                                        .clip(CircleShape)
                                        .background(lipColor)
                                )
                                // Top tactile button face
                                Surface(
                                    onClick = { onNodeClicked(node) },
                                    shape = CircleShape,
                                    color = baseColor,
                                    border = BorderStroke(3.dp, Color.White),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when {
                                                node.kind == NodeKind.TREASURE && isClaimed -> "✨"
                                                else -> node.emoji
                                            },
                                            fontSize = 27.sp
                                        )
                                    }
                                }
                                // Small checkmark badge when completed
                                if (isCompleted) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-2).dp, y = 2.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(CoinGold)
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✓", color = ForestInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))

                            // Stars row
                            if (node.kind != NodeKind.TREASURE) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(3) { s ->
                                        Text(
                                            text = if (s < stars) "⭐" else "☆",
                                            fontSize = 11.sp,
                                            color = if (s < stars) CoinGold else Color(0xFFB5A897)
                                        )
                                    }
                                }
                            }

                            // Crisp label pill
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.94f),
                                shadowElevation = 1.dp,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = node.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestInk,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Side scenic flavor sticker on open space opposite the node
                    val stickerEmoji = when (index % 4) {
                        0 -> "🌿"
                        1 -> "✨"
                        2 -> "☁️"
                        else -> "🌸"
                    }
                    if (isLeftSide || isRightSide) {
                        val stickerX = if (isLeftSide) (widthPx * 0.72f).roundToInt() else (widthPx * 0.14f).roundToInt()
                        Text(
                            text = stickerEmoji,
                            fontSize = 26.sp,
                            modifier = Modifier.offset { IntOffset(stickerX, (center.y - 14f).roundToInt()) }
                        )
                    }
                }
            }
        }

        // 6. Next Realm Teaser Portal
        if (selectedSemester < 8) {
            val nextRealm = NepSyllabusData.realmFor(selectedSemester + 1)
            item {
                Spacer(Modifier.height(8.dp))
                Surface(
                    onClick = { onSelectSemester(nextRealm.semester) },
                    shape = RoundedCornerShape(24.dp),
                    color = Color(nextRealm.softBgHex),
                    border = BorderStroke(2.dp, Color(nextRealm.accentHex).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .padding(horizontal = 16.dp)
                        .testTag("next_realm_portal")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(nextRealm.emoji, fontSize = 32.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NEXT REALM • SEM ${nextRealm.semester}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(nextRealm.accentHex)
                            )
                            Text(
                                text = nextRealm.realmName,
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestInk
                            )
                        }
                        Text("→", fontSize = 24.sp, color = Color(nextRealm.accentHex), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameHudBar(
    profile: UserProfile,
    rankEmoji: String,
    rankLevel: Int,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, OutlineMint),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudChip("🔥", "${profile.streakDays}", StreakOrange, SoftPeachSurface)
            HudChip("❤️", "${profile.hearts}", HeartRose, Color(0xFFFFE6EC))
            HudChip(
                emoji = "🪙",
                value = "${profile.coins}",
                textColor = Color(0xFFB45309),
                bgColor = SoftHoneySurface,
                modifier = Modifier
                    .clickable(onClick = onOpenShop)
                    .testTag("hud_coins_chip")
            )
            HudChip(rankEmoji, "Lv$rankLevel", EmeraldDark, SoftMintSurface)
        }
    }
}

@Composable
private fun HudChip(
    emoji: String,
    value: String,
    textColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = textColor
            )
        }
    }
}

@Composable
private fun RealmBannerCard(
    realmEmoji: String,
    realmTitle: String,
    semester: Int,
    credits: Int,
    tagline: String,
    cleared: Int,
    total: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val fraction = if (total > 0) cleared.toFloat() / total.toFloat() else 0f
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        shadowElevation = 5.dp,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_banner_1797613711570),
                    contentDescription = "Sunny pharmacy study corner with golden trophy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    accentColor.copy(alpha = 0.85f),
                                    accentColor.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "SEM $semester • $credits NEP CREDITS",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$realmEmoji $realmTitle",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = SageInk
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Realm Progress",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestInk
                    )
                    Text(
                        text = "$cleared / $total stages cleared",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50.dp)),
                    color = accentColor,
                    trackColor = accentColor.copy(alpha = 0.14f)
                )
            }
        }
    }
}
