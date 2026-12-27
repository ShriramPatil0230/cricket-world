package com.example.cricketworld.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cricketworld.data.models.Player
import com.example.cricketworld.data.models.PlayerRole
import com.example.cricketworld.data.models.Team
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTeamPlayerDialog(
    availableTeams: List<Team>,
    onConfirmPlayer: (Player) -> Unit,
    onConfirmTeam: (name: String, code: String, logoUrl: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Player, 1 = Team

    // Player form states
    var playerName by remember { mutableStateOf("") }
    var selectedTeamName by remember { mutableStateOf(availableTeams.firstOrNull()?.name ?: "Custom XI") }
    var selectedRole by remember { mutableStateOf(PlayerRole.BATSMAN) }
    var battingStyle by remember { mutableStateOf("Right-hand bat") }
    var bowlingStyle by remember { mutableStateOf("Right-arm medium") }
    var driveImageUrl by remember { mutableStateOf("") }

    // Team form states
    var teamName by remember { mutableStateOf("") }
    var teamCode by remember { mutableStateOf("") }
    var teamLogoUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = if (selectedTab == 0) "Add New Player" else "Create New Team",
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
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Player") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Team") }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (selectedTab == 0) {
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { playerName = it },
                        label = { Text("Player Name") },
                        placeholder = { Text("e.g. Suryakumar Yadav") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = selectedTeamName,
                        onValueChange = { selectedTeamName = it },
                        label = { Text("Team Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Player Role", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PlayerRole.entries.chunked(2).forEach { rowRoles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowRoles.forEach { role ->
                                    FilterChip(
                                        selected = selectedRole == role,
                                        onClick = { selectedRole = role },
                                        label = { Text(role.displayName) }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = battingStyle,
                        onValueChange = { battingStyle = it },
                        label = { Text("Batting Style") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = bowlingStyle,
                        onValueChange = { bowlingStyle = it },
                        label = { Text("Bowling Style") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = driveImageUrl,
                        onValueChange = { driveImageUrl = it },
                        label = { Text("Google Drive Photo Link") },
                        placeholder = { Text("https://drive.google.com/file/d/...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                } else {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = { Text("Team Full Name") },
                        placeholder = { Text("e.g. Kolkata Knight Riders") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = teamCode,
                        onValueChange = { teamCode = it },
                        label = { Text("Team Short Code") },
                        placeholder = { Text("e.g. KKR") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = teamLogoUrl,
                        onValueChange = { teamLogoUrl = it },
                        label = { Text("Google Drive Logo URL (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedTab == 0 && playerName.isNotBlank()) {
                        val newPlayer = Player(
                            id = "p_${UUID.randomUUID().toString().take(8)}",
                            name = playerName,
                            role = selectedRole,
                            battingStyle = battingStyle.ifBlank { "Right-hand bat" },
                            bowlingStyle = bowlingStyle.ifBlank { "Right-arm medium" },
                            driveImageUrl = driveImageUrl,
                            teamName = selectedTeamName
                        )
                        onConfirmPlayer(newPlayer)
                    } else if (selectedTab == 1 && teamName.isNotBlank()) {
                        onConfirmTeam(teamName, teamCode.ifBlank { teamName.take(3).uppercase() }, teamLogoUrl)
                    }
                },
                enabled = (selectedTab == 0 && playerName.isNotBlank()) || (selectedTab == 1 && teamName.isNotBlank())
            ) {
                Text(if (selectedTab == 0) "Add Player" else "Add Team")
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
