package com.example.cricketworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cricketworld.data.models.MatchStatus
import com.example.cricketworld.data.models.UserRole
import androidx.compose.material.icons.rounded.AutoAwesome
import com.example.cricketworld.ui.components.CreateTeamPlayerDialog
import com.example.cricketworld.ui.components.CreateTournamentDialog
import com.example.cricketworld.ui.components.MatchSetupDialog
import com.example.cricketworld.ui.components.SupabaseConfigDialog
import com.example.cricketworld.ui.screens.LiveMatchesScreen
import com.example.cricketworld.ui.screens.LiveScorerScreen
import com.example.cricketworld.ui.screens.PlayerDirectoryScreen
import com.example.cricketworld.ui.screens.SmartAnalyticsScreen
import com.example.cricketworld.ui.screens.TournamentsScreen
import com.example.cricketworld.ui.theme.CricketWorldTheme
import com.example.cricketworld.ui.viewmodel.CricketViewModel

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    object LiveMatches : NavigationItem("live_matches", "Matches", Icons.Rounded.SportsCricket)
    object Tournaments : NavigationItem("tournaments", "Standings", Icons.Rounded.EmojiEvents)
    object Players : NavigationItem("players", "Players", Icons.Rounded.Person)
    object LiveScorer : NavigationItem("live_scorer", "Scorer", Icons.Rounded.Bolt)
    object SmartAnalytics : NavigationItem("smart_analytics", "Smart UI", Icons.Rounded.AutoAwesome)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CricketWorldTheme {
                CricketWorldApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CricketWorldApp(
    viewModel: CricketViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val matches by viewModel.matches.collectAsState()
    val teams by viewModel.teams.collectAsState()
    val tournaments by viewModel.tournaments.collectAsState()
    val selectedTournamentId by viewModel.selectedTournamentId.collectAsState()
    val filteredPlayers by viewModel.filteredPlayers.collectAsState()
    val searchQuery by viewModel.playerSearchQuery.collectAsState()
    val selectedRole by viewModel.playerRoleFilter.collectAsState()
    val showSupabaseConfig by viewModel.showSupabaseConfig.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()

    val orangeCapLeaderboard by viewModel.orangeCapLeaderboard.collectAsState()
    val purpleCapLeaderboard by viewModel.purpleCapLeaderboard.collectAsState()
    val mostSixesLeaderboard by viewModel.mostSixesLeaderboard.collectAsState()

    var showCreateTournamentDialog by remember { mutableStateOf(false) }
    var showCreateTeamPlayerDialog by remember { mutableStateOf(false) }
    var showMatchSetupDialog by remember { mutableStateOf(false) }

    // Admin PIN Modal state
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var targetRoleToSwitch by remember { mutableStateOf<UserRole?>(null) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var showRoleMenu by remember { mutableStateOf(false) }

    val navItems = listOf(
        NavigationItem.Tournaments,
        NavigationItem.LiveScorer,
        NavigationItem.Players,
        NavigationItem.LiveMatches,
        NavigationItem.SmartAnalytics
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SportsCricket,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Cricket World",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                actions = {
                    Box {
                        FilterChip(
                            selected = currentUserRole.canManage || currentUserRole.canScore,
                            onClick = { showRoleMenu = true },
                            label = {
                                Text(
                                    text = if (currentUserRole.canManage || currentUserRole.canScore) "👑 Admin Mode" else "👤 Player Mode",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (currentUserRole.canManage) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )

                        DropdownMenu(
                            expanded = showRoleMenu,
                            onDismissRequest = { showRoleMenu = false }
                        ) {
                            UserRole.entries.filter { it != UserRole.ADMIN }.forEach { role ->
                                DropdownMenuItem(
                                    text = { Text(role.displayName, fontWeight = if (role == currentUserRole) FontWeight.Bold else FontWeight.Normal) },
                                    onClick = {
                                        showRoleMenu = false
                                        if (role.canScore || role.canManage) {
                                            if (currentUserRole.canScore || currentUserRole.canManage) {
                                                viewModel.switchRole(role)
                                            } else {
                                                targetRoleToSwitch = role
                                                showAdminPinDialog = true
                                            }
                                        } else {
                                            viewModel.switchRole(role)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { viewModel.selectTab(index) },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Smart Header Summary Bar
            HeaderSummaryBar(
                currentUserRole = currentUserRole,
                tournamentsCount = tournaments.size,
                activeMatchesCount = matches.count { it.status == MatchStatus.LIVE },
                playersCount = filteredPlayers.size,
                onRoleBadgeClick = { showRoleMenu = true }
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> TournamentsScreen(
                        tournaments = tournaments,
                        selectedTournamentId = selectedTournamentId,
                        currentUserRole = currentUserRole,
                        onSelectTournament = { viewModel.selectTournament(it) },
                        onSelectMatch = { match ->
                            viewModel.selectMatch(match)
                            viewModel.selectTab(1) // switch to Scorer
                        },
                        orangeCapList = orangeCapLeaderboard,
                        purpleCapList = purpleCapLeaderboard,
                        mostSixesList = mostSixesLeaderboard,
                        onOpenCreateTournament = { showCreateTournamentDialog = true }
                    )
                    1 -> LiveScorerScreen(
                        matches = matches,
                        currentUserRole = currentUserRole,
                        onRecordBall = { matchId, runs, extraType, isWicket, wicketType, outBatsmanName, fielderName, newBatsmanName, nextBowlerName ->
                            viewModel.recordBall(
                                matchId = matchId,
                                runs = runs,
                                extraType = extraType,
                                isWicket = isWicket,
                                wicketType = wicketType,
                                outBatsmanName = outBatsmanName,
                                fielderName = fielderName,
                                newBatsmanName = newBatsmanName,
                                nextBowlerName = nextBowlerName
                            )
                        },
                        onUndoLastBall = { matchId ->
                            viewModel.undoLastBall(matchId)
                        },
                        onOpenMatchSetup = { showMatchSetupDialog = true }
                    )
                    2 -> PlayerDirectoryScreen(
                        players = filteredPlayers,
                        searchQuery = searchQuery,
                        currentUserRole = currentUserRole,
                        onSearchQueryChange = { viewModel.setPlayerSearchQuery(it) },
                        selectedRole = selectedRole,
                        onRoleSelected = { viewModel.setPlayerRoleFilter(it) },
                        onSelectPlayer = { viewModel.selectPlayer(it) },
                        onOpenAddPlayer = { showCreateTeamPlayerDialog = true }
                    )
                    3 -> LiveMatchesScreen(
                        matches = matches,
                        onSelectMatch = { match ->
                            viewModel.selectMatch(match)
                            viewModel.selectTab(1) // Go to scorer
                        },
                        onConfigureSupabase = { viewModel.toggleSupabaseConfig(true) },
                        onOpenMatchSetup = { showMatchSetupDialog = true }
                    )
                    4 -> SmartAnalyticsScreen(
                        matches = matches,
                        players = filteredPlayers,
                        onSelectMatch = { match ->
                            viewModel.selectMatch(match)
                            viewModel.selectTab(1)
                        }
                    )
                }
            }
        }

        if (showAdminPinDialog) {
            AlertDialog(
                onDismissRequest = {
                    showAdminPinDialog = false
                    enteredPin = ""
                    pinError = false
                    targetRoleToSwitch = null
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Enter Admin PIN", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Enter the 4-digit PIN to switch to privileged role (Default PIN: 1234):",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = enteredPin,
                            onValueChange = {
                                enteredPin = it
                                pinError = false
                            },
                            label = { Text("Admin PIN") },
                            singleLine = true,
                            isError = pinError,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (pinError) {
                            Text(
                                text = "Incorrect PIN. Please enter '1234'.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (viewModel.verifyAdminPin(enteredPin)) {
                                val target = targetRoleToSwitch ?: UserRole.SUPER_ADMIN
                                viewModel.switchRole(target)
                                showAdminPinDialog = false
                                enteredPin = ""
                                pinError = false
                                targetRoleToSwitch = null
                            } else {
                                pinError = true
                            }
                        }
                    ) {
                        Text("Unlock Role")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showAdminPinDialog = false
                            enteredPin = ""
                            pinError = false
                            targetRoleToSwitch = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showCreateTournamentDialog) {
            CreateTournamentDialog(
                availableTeams = teams,
                onConfirm = { name, season, format, totalOvers, ballType, teamCount, venue, selectedTeams ->
                    viewModel.createTournament(
                        name = name,
                        season = season,
                        format = format,
                        totalOvers = totalOvers,
                        ballType = ballType,
                        teamCount = teamCount,
                        venue = venue,
                        selectedTeamNames = selectedTeams
                    )
                    showCreateTournamentDialog = false
                },
                onDismiss = { showCreateTournamentDialog = false }
            )
        }

        if (showCreateTeamPlayerDialog) {
            CreateTeamPlayerDialog(
                availableTeams = teams,
                onConfirmPlayer = { player ->
                    viewModel.createPlayer(player)
                    showCreateTeamPlayerDialog = false
                },
                onConfirmTeam = { name, code, logoUrl ->
                    viewModel.createTeam(name, code, logoUrl)
                    showCreateTeamPlayerDialog = false
                },
                onDismiss = { showCreateTeamPlayerDialog = false }
            )
        }

        if (showMatchSetupDialog) {
            MatchSetupDialog(
                tournaments = tournaments,
                teams = teams,
                onConfirm = { tournamentId, teamA, teamB, totalOvers, venue, date, tossWinner, decision, openingStriker, openingNonStriker, openingBowler ->
                    viewModel.createMatch(
                        tournamentId,
                        teamA,
                        teamB,
                        totalOvers,
                        venue,
                        date,
                        tossWinner,
                        decision,
                        openingStriker,
                        openingNonStriker,
                        openingBowler
                    )
                    showMatchSetupDialog = false
                    viewModel.selectTab(1) // Navigate to scorer
                },
                onDismiss = { showMatchSetupDialog = false }
            )
        }

        if (showSupabaseConfig) {
            SupabaseConfigDialog(
                currentUrl = "",
                currentKey = "",
                onConfirm = { url, key ->
                    viewModel.configureSupabase(url, key)
                },
                onDismiss = {
                    viewModel.toggleSupabaseConfig(false)
                }
            )
        }
    }
}

@Composable
fun HeaderSummaryBar(
    currentUserRole: UserRole,
    tournamentsCount: Int,
    activeMatchesCount: Int,
    playersCount: Int,
    onRoleBadgeClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Quick role switcher badge
            Surface(
                onClick = onRoleBadgeClick,
                shape = RoundedCornerShape(50),
                color = if (currentUserRole.canManage || currentUserRole.canScore)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentUserRole.canManage || currentUserRole.canScore) "👑 Admin Mode" else "👤 Player Mode",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (currentUserRole.canManage || currentUserRole.canScore)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Switch Role",
                        modifier = Modifier.size(18.dp),
                        tint = if (currentUserRole.canManage || currentUserRole.canScore)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Stats Counters
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$tournamentsCount",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Leagues",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$activeMatchesCount",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Live",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$playersCount",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Players",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
