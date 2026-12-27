package com.example.cricketworld.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cricketworld.data.models.Team

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTournamentDialog(
    availableTeams: List<Team>,
    onConfirm: (
        name: String,
        season: String,
        format: String,
        totalOvers: Int,
        ballType: String,
        teamCount: Int,
        venue: String,
        selectedTeamNames: List<String>
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("Wankhede Stadium, Mumbai") }
    var season by remember { mutableStateOf("2026") }
    var totalOversStr by remember { mutableStateOf("20") }
    var teamCount by remember { mutableIntStateOf(4) }
    var selectedBallType by remember { mutableStateOf("Leather Ball") }

    val parsedOvers = totalOversStr.toIntOrNull()
    val isOversValid = parsedOvers != null && parsedOvers > 0

    val defaultTeamNamesList = listOf(
        "Mumbai Strikers", "Chennai Kings", "Royal Challengers", "Delhi Capitals",
        "Sunrisers", "Gujarat Titans", "Kolkata Knight Riders", "Rajasthan Royals",
        "Punjab Kings", "Lucknow Super Giants", "Highland Warriors", "Coastal Express",
        "Urban Legends", "Desert Eagles", "Falcon XI", "Thunderbolts"
    )

    // Dynamic list of custom team names matching teamCount size
    val customTeamNames = remember(teamCount) {
        mutableStateListOf<String>().apply {
            val available = availableTeams.map { it.name }
            for (i in 0 until teamCount) {
                val defaultName = if (i < available.size) available[i] else defaultTeamNamesList.getOrElse(i) { "Team ${i + 1}" }
                add(defaultName)
            }
        }
    }

    val availableOvers = listOf(5, 8, 10, 15, 20, 50)
    val availableTeamCounts = listOf(2, 4, 6, 8, 12, 16)
    val ballTypes = listOf("Leather Ball", "Tennis Ball", "Tape Ball")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Create Custom Tournament",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tournament Name") },
                    placeholder = { Text("e.g. Premier League 2026") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text("Venue / City") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = season,
                        onValueChange = { season = it },
                        label = { Text("Season") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Overs Manual Custom Input
                Text("Match Overs (Manual Input)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
                        label = { Text("Total Overs per Innings") },
                        placeholder = { Text("Enter manual overs (e.g. 1, 2, 7, 12, 20, 50)") },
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

                // Quick preset chips for quick selection
                Text("Quick Overs Presets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableOvers) { overs ->
                        FilterChip(
                            selected = totalOversStr == overs.toString(),
                            onClick = {
                                totalOversStr = overs.toString()
                            },
                            label = { Text("$overs Overs") }
                        )
                    }
                }

                // Team Count Selection
                Text("Total Teams Count", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableTeamCounts) { count ->
                        FilterChip(
                            selected = teamCount == count,
                            onClick = { teamCount = count },
                            label = { Text("$count Teams") }
                        )
                    }
                }

                // Ball Type Selection
                Text("Ball Type", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ballTypes) { type ->
                        FilterChip(
                            selected = selectedBallType == type,
                            onClick = { selectedBallType = type },
                            label = { Text(type) }
                        )
                    }
                }

                // Custom Team Names List
                Text("Custom Team Names", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (index in 0 until teamCount) {
                        OutlinedTextField(
                            value = customTeamNames.getOrElse(index) { "" },
                            onValueChange = { newName ->
                                if (index < customTeamNames.size) {
                                    customTeamNames[index] = newName
                                }
                            },
                            label = { Text("Team ${index + 1} Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalOvers = totalOversStr.toIntOrNull() ?: 20
                    val computedFormat = when (finalOvers) {
                        50 -> "ODI"
                        20 -> "T20"
                        10 -> "T10"
                        else -> "${finalOvers}-Over"
                    }
                    if (name.isNotBlank() && isOversValid) {
                        val teamNamesList = customTeamNames.filter { it.isNotBlank() }
                        onConfirm(
                            name,
                            season,
                            computedFormat,
                            finalOvers,
                            selectedBallType,
                            teamCount,
                            venue,
                            teamNamesList
                        )
                    }
                },
                enabled = name.isNotBlank() && isOversValid
            ) {
                Text("Create Tournament")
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
