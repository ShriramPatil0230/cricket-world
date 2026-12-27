package com.example.cricketworld.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cricketworld.data.models.Team
import com.example.cricketworld.data.models.Tournament

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchSetupDialog(
    tournaments: List<Tournament>,
    teams: List<Team>,
    onConfirm: (
        tournamentId: String,
        teamA: String,
        teamB: String,
        totalOvers: Int,
        venue: String,
        date: String,
        tossWinner: String,
        decision: String,
        openingStriker: String,
        openingNonStriker: String,
        openingBowler: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultTourId = tournaments.firstOrNull()?.id ?: ""
    var selectedTourId by remember { mutableStateOf(defaultTourId) }

    val teamNames = remember(teams) {
        if (teams.isNotEmpty()) teams.map { it.name } else listOf("Team A", "Team B")
    }

    var teamA by remember { mutableStateOf(teamNames.firstOrNull() ?: "Team A") }
    var teamB by remember { mutableStateOf(teamNames.getOrNull(1) ?: "Team B") }
    var totalOversStr by remember { mutableStateOf("20") }
    var venue by remember { mutableStateOf("Main Cricket Stadium") }
    var date by remember { mutableStateOf("Today") }

    var tossWinner by remember { mutableStateOf(teamA) }
    var decision by remember { mutableStateOf("Bat first") }

    var openingStriker by remember { mutableStateOf("Opener 1") }
    var openingNonStriker by remember { mutableStateOf("Opener 2") }
    var openingBowler by remember { mutableStateOf("Bowler 1") }

    val parsedOvers = totalOversStr.toIntOrNull()
    val isOversValid = parsedOvers != null && parsedOvers > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SportsCricket,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Configure New Match",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (tournaments.isNotEmpty()) {
                    Text("Select Tournament", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        tournaments.forEach { tour ->
                            FilterChip(
                                selected = selectedTourId == tour.id,
                                onClick = { selectedTourId = tour.id },
                                label = { Text(tour.name) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = teamA,
                        onValueChange = {
                            teamA = it
                            if (tossWinner == teamA || tossWinner.isBlank()) tossWinner = it
                        },
                        label = { Text("Team A (Batting 1st)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = teamB,
                        onValueChange = {
                            teamB = it
                            if (tossWinner == teamB) tossWinner = it
                        },
                        label = { Text("Team B (Fielding 1st)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Text("Match Overs Configuration (Manual)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedIconButton(
                        onClick = {
                            val current = totalOversStr.toIntOrNull() ?: 20
                            if (current > 1) totalOversStr = (current - 1).toString()
                        }
                    ) {
                        Text("-", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }

                    OutlinedTextField(
                        value = totalOversStr,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 3) {
                                totalOversStr = input
                            }
                        },
                        label = { Text("Manual Overs Limit") },
                        placeholder = { Text("Enter overs (e.g. 1, 2, 7, 12, 15, 20)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = !isOversValid && totalOversStr.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedIconButton(
                        onClick = {
                            val current = totalOversStr.toIntOrNull() ?: 20
                            totalOversStr = (current + 1).toString()
                        }
                    ) {
                        Text("+", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text("Venue") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Text("Toss Details", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = tossWinner == teamA,
                        onClick = { tossWinner = teamA },
                        label = { Text("$teamA won toss") }
                    )
                    FilterChip(
                        selected = tossWinner == teamB,
                        onClick = { tossWinner = teamB },
                        label = { Text("$teamB won toss") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = decision == "Bat first",
                        onClick = { decision = "Bat first" },
                        label = { Text("Chose to Bat") }
                    )
                    FilterChip(
                        selected = decision == "Bowl first",
                        onClick = { decision = "Bowl first" },
                        label = { Text("Chose to Bowl") }
                    )
                }

                Text("Opening Players", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                OutlinedTextField(
                    value = openingStriker,
                    onValueChange = { openingStriker = it },
                    label = { Text("Striker Batsman") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = openingNonStriker,
                    onValueChange = { openingNonStriker = it },
                    label = { Text("Non-Striker Batsman") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = openingBowler,
                    onValueChange = { openingBowler = it },
                    label = { Text("Opening Bowler") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val overs = totalOversStr.toIntOrNull() ?: 20
                    onConfirm(
                        selectedTourId,
                        teamA,
                        teamB,
                        overs,
                        venue,
                        date,
                        tossWinner,
                        decision,
                        openingStriker,
                        openingNonStriker,
                        openingBowler
                    )
                },
                enabled = teamA.isNotBlank() && teamB.isNotBlank() && isOversValid
            ) {
                Text("Start Match")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
