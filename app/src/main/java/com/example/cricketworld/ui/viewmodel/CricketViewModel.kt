package com.example.cricketworld.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cricketworld.data.models.*
import com.example.cricketworld.data.repository.SupabaseRepository
import kotlinx.coroutines.flow.*

class CricketViewModel(
    private val repository: SupabaseRepository = SupabaseRepository()
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _currentUserRole = MutableStateFlow(UserRole.SUPER_ADMIN)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    val players: StateFlow<List<Player>> = repository.players
    val teams: StateFlow<List<Team>> = repository.teams
    val tournaments: StateFlow<List<Tournament>> = repository.tournaments
    val matches: StateFlow<List<Match>> = repository.matches

    private val _selectedTournamentId = MutableStateFlow("")
    val selectedTournamentId: StateFlow<String> = _selectedTournamentId.asStateFlow()

    private val _selectedMatch = MutableStateFlow<Match?>(null)
    val selectedMatch: StateFlow<Match?> = _selectedMatch.asStateFlow()

    private val _selectedPlayer = MutableStateFlow<Player?>(null)
    val selectedPlayer: StateFlow<Player?> = _selectedPlayer.asStateFlow()

    private val _playerSearchQuery = MutableStateFlow("")
    val playerSearchQuery: StateFlow<String> = _playerSearchQuery.asStateFlow()

    private val _playerRoleFilter = MutableStateFlow<PlayerRole?>(null)
    val playerRoleFilter: StateFlow<PlayerRole?> = _playerRoleFilter.asStateFlow()

    private val _showSupabaseConfig = MutableStateFlow(false)
    val showSupabaseConfig: StateFlow<Boolean> = _showSupabaseConfig.asStateFlow()

    val orangeCapLeaderboard: StateFlow<List<LeaderboardEntry>> = combine(players, _selectedTournamentId) { _, tourId ->
        repository.getOrangeCapLeaderboard(tourId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purpleCapLeaderboard: StateFlow<List<LeaderboardEntry>> = combine(players, _selectedTournamentId) { _, tourId ->
        repository.getPurpleCapLeaderboard(tourId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostSixesLeaderboard: StateFlow<List<LeaderboardEntry>> = combine(players, _selectedTournamentId) { _, tourId ->
        repository.getMostSixesLeaderboard(tourId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPlayers: StateFlow<List<Player>> = combine(
        players,
        playerSearchQuery,
        playerRoleFilter
    ) { allPlayers, query, role ->
        allPlayers.filter { player ->
            val matchesQuery = query.isBlank() || player.name.contains(query, ignoreCase = true) || player.teamName.contains(query, ignoreCase = true)
            val matchesRole = role == null || player.role == role
            matchesQuery && matchesRole
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectTournament(tournamentId: String) {
        _selectedTournamentId.value = tournamentId
    }

    fun selectMatch(match: Match?) {
        _selectedMatch.value = match
    }

    fun selectPlayer(player: Player?) {
        _selectedPlayer.value = player
    }

    fun setPlayerSearchQuery(query: String) {
        _playerSearchQuery.value = query
    }

    fun setPlayerRoleFilter(role: PlayerRole?) {
        _playerRoleFilter.value = role
    }

    fun switchRole(role: UserRole) {
        _currentUserRole.value = role
    }

    fun verifyAdminPin(pin: String): Boolean {
        return pin.trim() == "1234"
    }

    fun canUserScore(): Boolean = currentUserRole.value.canScore
    fun canUserManage(): Boolean = currentUserRole.value.canManage

    fun toggleSupabaseConfig(show: Boolean) {
        _showSupabaseConfig.value = show
    }

    fun configureSupabase(url: String, key: String) {
        repository.configureSupabase(url, key)
    }

    fun createTournament(
        name: String,
        season: String,
        format: String,
        totalOvers: Int = 20,
        ballType: String = "Leather Ball",
        teamCount: Int = 4,
        venue: String = "Main Stadium",
        selectedTeamNames: List<String>
    ) {
        if (!canUserManage()) return
        repository.createTournament(
            name = name,
            season = season,
            format = format,
            totalOvers = totalOvers,
            ballType = ballType,
            teamCount = teamCount,
            venue = venue,
            selectedTeamNames = selectedTeamNames
        )
    }

    fun createTeam(name: String, code: String, logoUrl: String = "") {
        if (!canUserManage()) return
        repository.createTeam(name, code, logoUrl)
    }

    fun createPlayer(player: Player) {
        if (!canUserManage()) return
        repository.createPlayer(player)
    }

    fun createMatch(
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
    ) {
        if (!canUserScore() && !canUserManage()) return
        repository.createMatch(
            tournamentId = tournamentId,
            teamA = teamA,
            teamB = teamB,
            totalOvers = totalOvers,
            venue = venue,
            date = date,
            tossWinner = tossWinner,
            decision = decision,
            openingStriker = openingStriker,
            openingNonStriker = openingNonStriker,
            openingBowler = openingBowler
        )
    }

    fun recordBall(
        matchId: String,
        runs: Int,
        extraType: ExtraType,
        isWicket: Boolean,
        wicketType: String,
        outBatsmanName: String = "",
        fielderName: String = "",
        newBatsmanName: String = "",
        nextBowlerName: String = ""
    ) {
        if (!canUserScore()) return
        repository.recordBall(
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
        refreshSelectedMatch(matchId)
    }

    fun undoLastBall(matchId: String) {
        if (!canUserScore()) return
        repository.undoLastBall(matchId)
        refreshSelectedMatch(matchId)
    }

    private fun refreshSelectedMatch(matchId: String) {
        val currentMatches = matches.value
        _selectedMatch.value = currentMatches.find { it.id == matchId }
    }
}
