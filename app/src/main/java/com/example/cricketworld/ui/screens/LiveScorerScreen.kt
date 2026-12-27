package com.example.cricketworld.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cricketworld.data.models.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScorerScreen(
    matches: List<Match>,
    currentUserRole: UserRole = UserRole.SUPER_ADMIN,
    onRecordBall: (
        matchId: String,
        runs: Int,
        extraType: ExtraType,
        isWicket: Boolean,
        wicketType: String,
        outBatsmanName: String,
        fielderName: String,
        newBatsmanName: String,
        nextBowlerName: String
    ) -> Unit,
    onUndoLastBall: (matchId: String) -> Unit,
    onOpenMatchSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canScore = currentUserRole.canScore
    val canManage = currentUserRole.canManage

    val activeMatches = matches.filter { it.status == MatchStatus.LIVE || it.status == MatchStatus.UPCOMING }
    var selectedMatchId by remember(activeMatches) { mutableStateOf(activeMatches.firstOrNull()?.id ?: matches.firstOrNull()?.id ?: "") }
    val currentMatch = matches.find { it.id == selectedMatchId }

    var selectedRuns by remember { mutableIntStateOf(0) }
    var selectedExtra by remember { mutableStateOf(ExtraType.NONE) }

    // Wicket Dialog state
    var showWicketDialog by remember { mutableStateOf(false) }
    var selectedWicketType by remember { mutableStateOf("Bowled") }
    var outBatsmanName by remember { mutableStateOf("") }
    var fielderName by remember { mutableStateOf("") }
    var newBatsmanName by remember { mutableStateOf("") }
    var isWicketRecorded by remember { mutableStateOf(false) }

    // Over transition dialog state
    var showNextBowlerDialog by remember { mutableStateOf(false) }
    var nextBowlerNameInput by remember { mutableStateOf("") }

    // Striker and Bowler overrides
    var strikerInput by remember(currentMatch) { mutableStateOf(currentMatch?.currentStriker.orEmpty().ifBlank { "Striker" }) }
    var nonStrikerInput by remember(currentMatch) { mutableStateOf(currentMatch?.currentNonStriker.orEmpty().ifBlank { "Non-Striker" }) }
    var bowlerInput by remember(currentMatch) { mutableStateOf(currentMatch?.currentBowler.orEmpty().ifBlank { "Bowler" }) }

    LaunchedEffect(currentMatch) {
        currentMatch?.let {
            if (it.currentStriker.isNotBlank()) strikerInput = it.currentStriker
            if (it.currentNonStriker.isNotBlank()) nonStrikerInput = it.currentNonStriker
            if (it.currentBowler.isNotBlank()) bowlerInput = it.currentBowler
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = if (canScore) "CricHeroes Console" else "Live Scoreboard",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                actions = {
                    if (canManage || canScore) {
                        IconButton(onClick = onOpenMatchSetup) {
                            Icon(Icons.Rounded.Add, contentDescription = "New Match Setup")
                        }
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
            if (!canScore) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Viewer Mode (${currentUserRole.displayName}): Read-only live score view. Switch to Scorer/Admin mode to record balls.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Select Match Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select Match", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                if (canManage || canScore) {
                    Button(
                        onClick = onOpenMatchSetup,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Match", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(matches) { match ->
                    FilterChip(
                        selected = match.id == selectedMatchId,
                        onClick = { selectedMatchId = match.id },
                        label = { Text("${match.teamA} vs ${match.teamB}") }
                    )
                }
            }

            if (currentMatch == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No match selected. Tap 'New Match' to setup a game.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                val isInnings1 = currentMatch.currentInnings == 1
                val currentRuns = if (isInnings1) currentMatch.scoreA else currentMatch.scoreB
                val currentWickets = if (isInnings1) currentMatch.wicketsA else currentMatch.wicketsB
                val currentOvers = if (isInnings1) currentMatch.oversA else currentMatch.oversB

                // Overs & Run Rate Calculations
                val wholeOvers = currentOvers.toInt()
                val ballsInOver = ((currentOvers - wholeOvers) * 10).toInt()
                val totalLegalBalls = (wholeOvers * 6) + ballsInOver
                val totalLegalOvers = if (totalLegalBalls > 0) totalLegalBalls / 6.0 else 0.001

                val crr = if (currentRuns > 0 && totalLegalOvers > 0) currentRuns / totalLegalOvers else 0.0

                val target = currentMatch.targetRuns
                val runsNeeded = target - currentRuns
                val ballsRemaining = maxOf(0, (currentMatch.totalOvers * 6) - totalLegalBalls)
                val oversRemaining = if (ballsRemaining > 0) ballsRemaining / 6.0 else 0.001
                val rrr = if (!isInnings1 && target > 0 && runsNeeded > 0 && oversRemaining > 0) runsNeeded / oversRemaining else 0.0

                // Scoreboard Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${currentMatch.teamA} vs ${currentMatch.teamB}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Surface(
                                color = if (currentMatch.status == MatchStatus.LIVE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = currentMatch.status.displayName,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "$currentRuns / $currentWickets",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "Overs: ${String.format("%.1f", currentOvers)} / ${currentMatch.totalOvers}.0",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("CRR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                                Text(String.format("%.2f", crr), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            if (!isInnings1 && target > 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                                    Text("$target", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("RRR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                                    Text(String.format("%.2f", rrr), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }

                        if (currentMatch.result.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentMatch.result,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Players On Field Card
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Current Players", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            if (canScore) {
                                TextButton(
                                    onClick = {
                                        val temp = strikerInput
                                        strikerInput = nonStrikerInput
                                        nonStrikerInput = temp
                                    }
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Swap Strike")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = strikerInput,
                                onValueChange = { if (canScore) strikerInput = it },
                                label = { Text("Striker (*)") },
                                modifier = Modifier.weight(1f),
                                readOnly = !canScore,
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = nonStrikerInput,
                                onValueChange = { if (canScore) nonStrikerInput = it },
                                label = { Text("Non-Striker") },
                                modifier = Modifier.weight(1f),
                                readOnly = !canScore,
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = bowlerInput,
                            onValueChange = { if (canScore) bowlerInput = it },
                            label = { Text("Bowler") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = !canScore,
                            singleLine = true
                        )
                    }
                }

                if (canScore) {
                    // Runs Scoring Options (0, 1, 2, 3, 4, 6)
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Runs On Ball", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                listOf(0, 1, 2, 3, 4, 6).forEach { runs ->
                                    FilterChip(
                                        selected = selectedRuns == runs,
                                        onClick = { selectedRuns = runs },
                                        label = { Text(if (runs == 0) "0 (Dot)" else "+$runs", fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = when (runs) {
                                                4 -> MaterialTheme.colorScheme.primary
                                                6 -> MaterialTheme.colorScheme.tertiary
                                                else -> MaterialTheme.colorScheme.secondaryContainer
                                            }
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Extras Options
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Extras", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ExtraType.entries) { extra ->
                                    FilterChip(
                                        selected = selectedExtra == extra,
                                        onClick = { selectedExtra = extra },
                                        label = { Text(extra.displayName) }
                                    )
                                }
                            }
                        }
                    }

                    // Wicket Action
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = if (isWicketRecorded) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Dangerous,
                                    contentDescription = null,
                                    tint = if (isWicketRecorded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isWicketRecorded) "Wicket Selected: $selectedWicketType" else "Wicket Fallen?",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isWicketRecorded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isWicketRecorded && outBatsmanName.isNotBlank()) {
                                        Text("Out: $outBatsmanName", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    outBatsmanName = strikerInput
                                    showWicketDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isWicketRecorded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Text(if (isWicketRecorded) "Edit Wicket" else "Record Wicket")
                            }
                        }
                    }

                    // Submit & Undo Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Undo Ball Button
                        OutlinedButton(
                            onClick = { onUndoLastBall(currentMatch.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            enabled = currentMatch.ballEvents.isNotEmpty()
                        ) {
                            Icon(Icons.Rounded.Undo, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("UNDO BALL", fontWeight = FontWeight.Bold)
                        }

                        // Record Ball Button
                        Button(
                            onClick = {
                                onRecordBall(
                                    currentMatch.id,
                                    selectedRuns,
                                    selectedExtra,
                                    isWicketRecorded,
                                    if (isWicketRecorded) selectedWicketType else "N/A",
                                    outBatsmanName,
                                    fielderName,
                                    newBatsmanName,
                                    bowlerInput
                                )
                                // Reset local ball inputs
                                selectedRuns = 0
                                selectedExtra = ExtraType.NONE
                                isWicketRecorded = false
                                showWicketDialog = false
                                outBatsmanName = ""
                                fielderName = ""
                                newBatsmanName = ""

                                // Check if over ended
                                if (selectedExtra != ExtraType.WIDE && selectedExtra != ExtraType.NO_BALL) {
                                    if ((ballsInOver + 1) >= 6) {
                                        showNextBowlerDialog = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RECORD BALL", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Ball-by-Ball History Timeline
                if (currentMatch.ballEvents.isNotEmpty()) {
                    Text(
                        text = "Ball-by-Ball Timeline (${currentMatch.ballEvents.size} balls)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(currentMatch.ballEvents) { ball ->
                            ElevatedCard(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = when {
                                        ball.isWicket -> MaterialTheme.colorScheme.errorContainer
                                        ball.runs == 6 -> MaterialTheme.colorScheme.tertiaryContainer
                                        ball.runs == 4 -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${ball.over}.${ball.ball}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = when {
                                            ball.isWicket -> "W"
                                            ball.extraType == ExtraType.WIDE -> "WD+${ball.runs}"
                                            ball.extraType == ExtraType.NO_BALL -> "NB+${ball.runs}"
                                            ball.extraType == ExtraType.LEG_BYE -> "LB${ball.runs}"
                                            ball.extraType == ExtraType.BYE -> "B${ball.runs}"
                                            else -> "${ball.runs}"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                    Text(
                                        text = ball.batsmanName.take(8),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Wicket Details Modal Dialog
        if (showWicketDialog) {
            AlertDialog(
                onDismissRequest = { showWicketDialog = false },
                title = { Text("Wicket Details", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Dismissal Type", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Bowled", "Caught", "LBW", "Run Out", "Stumped")) { type ->
                                FilterChip(
                                    selected = selectedWicketType == type,
                                    onClick = { selectedWicketType = type },
                                    label = { Text(type) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = outBatsmanName,
                            onValueChange = { outBatsmanName = it },
                            label = { Text("Out Batsman") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (selectedWicketType in listOf("Caught", "Run Out", "Stumped")) {
                            OutlinedTextField(
                                value = fielderName,
                                onValueChange = { fielderName = it },
                                label = { Text("Fielder Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = newBatsmanName,
                            onValueChange = { newBatsmanName = it },
                            label = { Text("Incoming Batsman Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isWicketRecorded = true
                            showWicketDialog = false
                        }
                    ) {
                        Text("Confirm Wicket")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showWicketDialog = false
                            isWicketRecorded = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Over Completed Next Bowler Dialog
        if (showNextBowlerDialog) {
            AlertDialog(
                onDismissRequest = { showNextBowlerDialog = false },
                title = { Text("Over Completed! 🏏", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Enter the name of the new bowler for the next over.")
                        OutlinedTextField(
                            value = nextBowlerNameInput,
                            onValueChange = { nextBowlerNameInput = it },
                            label = { Text("Next Bowler Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (nextBowlerNameInput.isNotBlank()) {
                                bowlerInput = nextBowlerNameInput
                            }
                            showNextBowlerDialog = false
                            nextBowlerNameInput = ""
                        }
                    ) {
                        Text("Start Next Over")
                    }
                }
            )
        }
    }
}
