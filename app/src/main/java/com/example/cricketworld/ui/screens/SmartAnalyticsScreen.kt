package com.example.cricketworld.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cricketworld.data.models.Match
import com.example.cricketworld.data.models.MatchStatus
import com.example.cricketworld.data.models.Player
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartAnalyticsScreen(
    matches: List<Match>,
    players: List<Player>,
    onSelectMatch: (Match) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMatchId by remember(matches) {
        mutableStateOf(matches.firstOrNull { it.status == MatchStatus.LIVE }?.id ?: matches.firstOrNull()?.id ?: "")
    }

    val activeMatch = matches.find { it.id == selectedMatchId } ?: matches.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Smart Match Analytics",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Match Selection Row
            if (matches.isNotEmpty()) {
                Text(
                    text = "Select Match for Smart Analysis",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matches) { match ->
                        FilterChip(
                            selected = match.id == selectedMatchId,
                            onClick = { selectedMatchId = match.id },
                            label = { Text("${match.teamA} vs ${match.teamB}") },
                            leadingIcon = {
                                if (match.status == MatchStatus.LIVE) {
                                    Icon(
                                        Icons.Rounded.FiberManualRecord,
                                        contentDescription = "Live",
                                        tint = Color.Red,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        )
                    }
                }
            }

            if (activeMatch == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("✨ Smart AI Assistant Ready", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "Create a new match or select an active game to view real-time win probabilities, projected run rates, and tactical suggestions.",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Calculate Smart AI Win Probability
                val teamAWinProb = calculateSmartWinProbability(activeMatch)
                val teamBWinProb = (100 - teamAWinProb).coerceIn(0, 100)

                val animatedTeamA by animateFloatAsState(
                    targetValue = teamAWinProb.toFloat() / 100f,
                    animationSpec = tween(durationMillis = 800),
                    label = "winProbA"
                )

                // 1. Smart Win Predictor Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Analytics,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Smart Win Predictor",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "⚡ Realtime AI",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Team Probability Headers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = activeMatch.teamA,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${(animatedTeamA * 100).roundToInt()}% Win",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = activeMatch.teamB,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${((1f - animatedTeamA) * 100).roundToInt()}% Win",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Visual Meter Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedTeamA)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // 2. Smart Projected Scores & Run Rate Trajectory Card
                val crr = calculateRunRate(
                    if (activeMatch.currentInnings == 1) activeMatch.scoreA else activeMatch.scoreB,
                    if (activeMatch.currentInnings == 1) activeMatch.oversA else activeMatch.oversB
                )
                val totalOvers = activeMatch.totalOvers

                val projCurrentPace = (crr * totalOvers).roundToInt()
                val projPace6 = (6.0 * totalOvers).roundToInt()
                val projPace8 = (8.0 * totalOvers).roundToInt()
                val projPace10 = (10.0 * totalOvers).roundToInt()

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Run Rate Trajectory & Score Projections",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Text(
                            text = "Projected 1st Innings total at different run rates for $totalOvers manual overs:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProjectionTile(title = "Current Pace (${String.format("%.1f", crr)})", value = "$projCurrentPace runs")
                            ProjectionTile(title = "@ 6.0 RPO", value = "$projPace6 runs")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProjectionTile(title = "@ 8.0 RPO", value = "$projPace8 runs")
                            ProjectionTile(title = "@ 10.0 RPO", value = "$projPace10 runs")
                        }
                    }
                }

                // 3. Smart Tactical Assistant Card
                val tacticalAdvice = generateSmartTacticalAdvice(activeMatch)

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Smart Tactical Assistant",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }

                        tacticalAdvice.forEach { tip ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectionTile(
    title: String,
    value: String
) {
    Surface(
        modifier = Modifier
            .width(150.dp)
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun calculateSmartWinProbability(match: Match): Int {
    if (match.status == MatchStatus.COMPLETED) {
        return if (match.result.contains(match.teamA, ignoreCase = true)) 100 else 0
    }

    if (match.currentInnings == 1) {
        val score = match.scoreA
        val wickets = match.wicketsA
        val overs = match.oversA
        val totalOvers = match.totalOvers

        val oversRatio = if (totalOvers > 0) overs / totalOvers else 0.1
        val wicketsFactor = (10 - wickets) * 4.0
        val baseProb = (score * 0.4) + wicketsFactor + (oversRatio * 20.0)
        return baseProb.roundToInt().coerceIn(20, 80)
    } else {
        val target = match.targetRuns
        val currentScore = match.scoreB
        val wickets = match.wicketsB
        val overs = match.oversB
        val totalOvers = match.totalOvers

        val runsNeeded = target - currentScore
        val ballsRemaining = maxOf(1, (totalOvers * 6) - (overs.toInt() * 6 + ((overs - overs.toInt()) * 10).toInt()))
        val rrr = (runsNeeded * 6.0) / ballsRemaining

        return when {
            runsNeeded <= 0 -> 0
            wickets >= 10 -> 100
            rrr > 14.0 -> 85 // Team A heavily favored
            rrr > 10.0 -> 70
            rrr < 6.0 -> 30  // Team B favored
            else -> 50
        }
    }
}

private fun generateSmartTacticalAdvice(match: Match): List<String> {
    val list = mutableListOf<String>()

    if (match.currentInnings == 1) {
        if (match.oversA < 6.0) {
            list.add("Powerplay Phase: Maximize field restrictions by taking calculated aerial shots.")
        } else if (match.oversA > (match.totalOvers - 5)) {
            list.add("Death Overs: Target full tosses and yorkers with aggressive bat speed.")
        } else {
            list.add("Middle Overs: Build partnerships by working singles into deep gaps.")
        }

        if (match.wicketsA >= 4) {
            list.add("Tactical Alert: 4+ wickets down. Consolidate to bat through the remaining manual overs.")
        } else {
            list.add("Tactical Advantage: Wickets in hand allow for an accelerated finish in final overs.")
        }
    } else {
        val runsNeeded = match.targetRuns - match.scoreB
        if (runsNeeded > 0) {
            list.add("Chasing Target of ${match.targetRuns}: Keep required run rate below 9 RPO.")
            if (match.wicketsB < 3) {
                list.add("Innings Control: Top order intact. Attack short boundaries with confidence.")
            }
        }
    }

    list.add("Pitch Condition: Maintain pace variations & change-of-pace deliveries to disrupt batsman timing.")
    return list
}
