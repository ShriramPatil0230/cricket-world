package com.example.cricketworld.data.repository

import com.example.cricketworld.core.image.SupabaseStorageService
import com.example.cricketworld.data.models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class SupabaseRepository {

    companion object {
        const val DEFAULT_SUPABASE_URL = "https://ogfzoghulnaogigqmtlr.supabase.co"
        const val DEFAULT_SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9nZnpvZ2h1bG5hb2dpZ3FtdGxyIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTc3MjkzODksImV4cCI6MjExMzMwNTM4OX0.FJrIDhYU1LE-WJNKPRnJnA5Am88asJBKYJmp0nE4zBI"
    }

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val client = OkHttpClient()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _supabaseUrl = MutableStateFlow(DEFAULT_SUPABASE_URL)
    val supabaseUrl: StateFlow<String> = _supabaseUrl.asStateFlow()

    private val _supabaseKey = MutableStateFlow(DEFAULT_SUPABASE_KEY)
    val supabaseKey: StateFlow<String> = _supabaseKey.asStateFlow()

    private val _players = MutableStateFlow<List<Player>>(emptyList())
    val players: StateFlow<List<Player>> = _players.asStateFlow()

    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _tournaments = MutableStateFlow<List<Tournament>>(emptyList())
    val tournaments: StateFlow<List<Tournament>> = _tournaments.asStateFlow()

    private val _matches = MutableStateFlow<List<Match>>(emptyList())
    val matches: StateFlow<List<Match>> = _matches.asStateFlow()

    init {
        // Clean slate init for fresh user creation
        _players.value = emptyList()
        _teams.value = emptyList()
        _matches.value = emptyList()
        _tournaments.value = emptyList()

        SupabaseStorageService.configure(DEFAULT_SUPABASE_URL, DEFAULT_SUPABASE_KEY)
        scope.launch {
            syncAllFromSupabase()
        }
    }

    fun configureSupabase(url: String, key: String) {
        val targetUrl = url.ifBlank { DEFAULT_SUPABASE_URL }.trim()
        val targetKey = key.ifBlank { DEFAULT_SUPABASE_KEY }.trim()
        _supabaseUrl.value = targetUrl
        _supabaseKey.value = targetKey
        SupabaseStorageService.configure(targetUrl, targetKey)
        scope.launch {
            syncAllFromSupabase()
        }
    }

    fun isSupabaseConfigured(): Boolean {
        return _supabaseUrl.value.isNotBlank() && _supabaseKey.value.isNotBlank()
    }

    suspend fun syncAllFromSupabase() {
        val url = _supabaseUrl.value
        val key = _supabaseKey.value
        if (url.isBlank() || key.isBlank()) return

        try {
            fetchTeams(url, key)
            fetchPlayers(url, key)
            fetchTournaments(url, key)
            fetchMatches(url, key)
            recalculateAllPointsTables()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun fetchTeams(url: String, key: String) {
        val request = Request.Builder()
            .url("$url/rest/v1/teams?select=*")
            .addHeader("apikey", key)
            .addHeader("Authorization", "Bearer $key")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: return
                val jsonArr = json.parseToJsonElement(bodyStr).jsonArray
                val list = jsonArr.mapNotNull { element ->
                    try {
                        val obj = element.jsonObject
                        Team(
                            id = obj["id"]?.jsonPrimitive?.content ?: UUID.randomUUID().toString(),
                            name = obj["name"]?.jsonPrimitive?.content ?: "Team",
                            code = obj["code"]?.jsonPrimitive?.content ?: "TM",
                            logoUrl = obj["logo_url"]?.jsonPrimitive?.content ?: ""
                        )
                    } catch (e: Exception) { null }
                }
                if (list.isNotEmpty()) {
                    _teams.value = list
                }
            }
        }
    }

    private fun fetchPlayers(url: String, key: String) {
        val request = Request.Builder()
            .url("$url/rest/v1/players?select=*")
            .addHeader("apikey", key)
            .addHeader("Authorization", "Bearer $key")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: return
                val jsonArr = json.parseToJsonElement(bodyStr).jsonArray
                val list = jsonArr.mapNotNull { element ->
                    try {
                        val obj = element.jsonObject
                        val roleStr = obj["role"]?.jsonPrimitive?.content ?: "BATSMAN"
                        val pRole = PlayerRole.entries.find { it.name.equals(roleStr, ignoreCase = true) || it.displayName.equals(roleStr, ignoreCase = true) } ?: PlayerRole.BATSMAN
                        Player(
                            id = obj["id"]?.jsonPrimitive?.content ?: UUID.randomUUID().toString(),
                            name = obj["name"]?.jsonPrimitive?.content ?: "Player",
                            role = pRole,
                            battingStyle = obj["batting_style"]?.jsonPrimitive?.content ?: "Right-hand bat",
                            bowlingStyle = obj["bowling_style"]?.jsonPrimitive?.content ?: "Right-arm medium",
                            driveImageUrl = obj["drive_image_url"]?.jsonPrimitive?.content ?: "",
                            matches = obj["matches"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            runs = obj["runs"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            wickets = obj["wickets"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            battingAverage = obj["batting_average"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                            strikeRate = obj["strike_rate"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                            economyRate = obj["economy_rate"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                            highScore = obj["high_score"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            bestBowling = obj["best_bowling"]?.jsonPrimitive?.content ?: "0/0",
                            teamName = obj["team_name"]?.jsonPrimitive?.content ?: "",
                            sixes = obj["sixes"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            fours = obj["fours"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0
                        )
                    } catch (e: Exception) { null }
                }
                if (list.isNotEmpty()) {
                    _players.value = list
                }
            }
        }
    }

    private fun fetchTournaments(url: String, key: String) {
        val request = Request.Builder()
            .url("$url/rest/v1/tournaments?select=*")
            .addHeader("apikey", key)
            .addHeader("Authorization", "Bearer $key")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: return
                val jsonArr = json.parseToJsonElement(bodyStr).jsonArray
                val list = jsonArr.mapNotNull { element ->
                    try {
                        val obj = element.jsonObject
                        Tournament(
                            id = obj["id"]?.jsonPrimitive?.content ?: UUID.randomUUID().toString(),
                            name = obj["name"]?.jsonPrimitive?.content ?: "Tournament",
                            season = obj["season"]?.jsonPrimitive?.content ?: "2026",
                            format = obj["format"]?.jsonPrimitive?.content ?: "T20",
                            totalOvers = obj["total_overs"]?.jsonPrimitive?.content?.toIntOrNull() ?: 20,
                            ballType = obj["ball_type"]?.jsonPrimitive?.content ?: "Leather Ball",
                            teamCount = obj["team_count"]?.jsonPrimitive?.content?.toIntOrNull() ?: 4,
                            venue = obj["venue"]?.jsonPrimitive?.content ?: "Stadium",
                            matches = emptyList(),
                            teams = _teams.value,
                            pointsTable = emptyList()
                        )
                    } catch (e: Exception) { null }
                }
                if (list.isNotEmpty()) {
                    _tournaments.value = list
                }
            }
        }
    }

    private fun fetchMatches(url: String, key: String) {
        val request = Request.Builder()
            .url("$url/rest/v1/matches?select=*")
            .addHeader("apikey", key)
            .addHeader("Authorization", "Bearer $key")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: return
                val jsonArr = json.parseToJsonElement(bodyStr).jsonArray
                val list = jsonArr.mapNotNull { element ->
                    try {
                        val obj = element.jsonObject
                        val statusStr = obj["status"]?.jsonPrimitive?.content ?: "UPCOMING"
                        val mStatus = MatchStatus.entries.find { it.name.equals(statusStr, ignoreCase = true) } ?: MatchStatus.UPCOMING
                        Match(
                            id = obj["id"]?.jsonPrimitive?.content ?: UUID.randomUUID().toString(),
                            tournamentId = obj["tournament_id"]?.jsonPrimitive?.content ?: "",
                            teamA = obj["team_a"]?.jsonPrimitive?.content ?: "Team A",
                            teamB = obj["team_b"]?.jsonPrimitive?.content ?: "Team B",
                            scoreA = obj["score_a"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            scoreB = obj["score_b"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            oversA = obj["overs_a"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                            oversB = obj["overs_b"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                            wicketsA = obj["wickets_a"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            wicketsB = obj["wickets_b"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            totalOvers = obj["total_overs"]?.jsonPrimitive?.content?.toIntOrNull() ?: 20,
                            targetRuns = obj["target_runs"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                            status = mStatus,
                            tossWinner = obj["toss_winner"]?.jsonPrimitive?.content ?: "",
                            decision = obj["decision"]?.jsonPrimitive?.content ?: "",
                            venue = obj["venue"]?.jsonPrimitive?.content ?: "",
                            date = obj["date"]?.jsonPrimitive?.content ?: "",
                            currentInnings = obj["current_innings"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1,
                            currentStriker = obj["current_striker"]?.jsonPrimitive?.content ?: "",
                            currentNonStriker = obj["current_non_striker"]?.jsonPrimitive?.content ?: "",
                            currentBowler = obj["current_bowler"]?.jsonPrimitive?.content ?: "",
                            result = obj["result"]?.jsonPrimitive?.content ?: ""
                        )
                    } catch (e: Exception) { null }
                }
                if (list.isNotEmpty()) {
                    _matches.value = list
                }
            }
        }
    }

    private fun postToSupabase(endpoint: String, jsonBody: String) {
        val url = _supabaseUrl.value
        val key = _supabaseKey.value
        if (url.isBlank() || key.isBlank()) return

        scope.launch {
            try {
                val mediaType = "application/json; charset=utf-8".toMediaType()
                val request = Request.Builder()
                    .url("$url/rest/v1/$endpoint")
                    .addHeader("apikey", key)
                    .addHeader("Authorization", "Bearer $key")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "resolution=merge-duplicates")
                    .post(jsonBody.toRequestBody(mediaType))
                    .build()

                client.newCall(request).execute().use { response ->
                    // Network log
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun recalculateAllPointsTables() {
        val currentTournaments = _tournaments.value
        val allMatches = _matches.value
        if (currentTournaments.isEmpty()) return

        val updatedTournaments = currentTournaments.map { tournament ->
            val tourMatches = allMatches.filter { it.tournamentId == tournament.id }
            val pointsTable = calculatePointsTableForTournament(tournament, tourMatches)
            tournament.copy(matches = tourMatches, pointsTable = pointsTable)
        }
        _tournaments.value = updatedTournaments
    }

    private fun calculatePointsTableForTournament(tournament: Tournament, tourMatches: List<Match>): List<PointsTableEntry> {
        val teamMap = mutableMapOf<String, PointsTableEntry>()

        val teamList = if (tournament.teams.isNotEmpty()) tournament.teams.map { it.name } else tourMatches.flatMap { listOf(it.teamA, it.teamB) }.distinct()

        for (tName in teamList) {
            val teamObj = _teams.value.find { it.name == tName }
            val tId = teamObj?.id ?: UUID.randomUUID().toString()
            teamMap[tName] = PointsTableEntry(teamId = tId, teamName = tName)
        }

        for (match in tourMatches) {
            if (match.status == MatchStatus.COMPLETED || (match.status == MatchStatus.LIVE && (match.oversA > 0 || match.oversB > 0))) {
                val teamA = match.teamA
                val teamB = match.teamB

                val entryA = teamMap[teamA] ?: PointsTableEntry(teamId = teamA, teamName = teamA)
                val entryB = teamMap[teamB] ?: PointsTableEntry(teamId = teamB, teamName = teamB)

                val oversAFaced = if (match.wicketsA >= 10) match.totalOvers.toDouble() else match.oversA
                val oversBFaced = if (match.wicketsB >= 10) match.totalOvers.toDouble() else match.oversB

                var wonA = 0
                var lostA = 0
                var tiedA = 0
                var pointsA = 0

                var wonB = 0
                var lostB = 0
                var tiedB = 0
                var pointsB = 0

                if (match.status == MatchStatus.COMPLETED) {
                    if (match.scoreA > match.scoreB) {
                        wonA = 1; pointsA = 2
                        lostB = 1
                    } else if (match.scoreB > match.scoreA) {
                        wonB = 1; pointsB = 2
                        lostA = 1
                    } else {
                        tiedA = 1; pointsA = 1
                        tiedB = 1; pointsB = 1
                    }
                }

                teamMap[teamA] = entryA.copy(
                    played = entryA.played + if (match.status == MatchStatus.COMPLETED) 1 else 0,
                    won = entryA.won + wonA,
                    lost = entryA.lost + lostA,
                    tied = entryA.tied + tiedA,
                    points = entryA.points + pointsA,
                    runsScored = entryA.runsScored + match.scoreA,
                    oversFaced = entryA.oversFaced + oversAFaced,
                    runsConceded = entryA.runsConceded + match.scoreB,
                    oversBowled = entryA.oversBowled + oversBFaced
                )

                teamMap[teamB] = entryB.copy(
                    played = entryB.played + if (match.status == MatchStatus.COMPLETED) 1 else 0,
                    won = entryB.won + wonB,
                    lost = entryB.lost + lostB,
                    tied = entryB.tied + tiedB,
                    points = entryB.points + pointsB,
                    runsScored = entryB.runsScored + match.scoreB,
                    oversFaced = entryB.oversFaced + oversBFaced,
                    runsConceded = entryB.runsConceded + match.scoreA,
                    oversBowled = entryB.oversBowled + oversAFaced
                )
            }
        }

        return teamMap.values.map { entry ->
            val runRateFor = if (entry.oversFaced > 0) entry.runsScored / entry.oversFaced else 0.0
            val runRateAgainst = if (entry.oversBowled > 0) entry.runsConceded / entry.oversBowled else 0.0
            val nrr = runRateFor - runRateAgainst
            entry.copy(netRunRate = nrr)
        }.sortedWith(compareByDescending<PointsTableEntry> { it.points }.thenByDescending { it.netRunRate })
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
        val currentTeams = _teams.value
        val finalTeams = selectedTeamNames.map { teamName ->
            currentTeams.find { it.name.equals(teamName, ignoreCase = true) }
                ?: Team(
                    id = "team_${UUID.randomUUID().toString().take(8)}",
                    name = teamName,
                    code = if (teamName.length >= 3) teamName.take(3).uppercase() else teamName.uppercase()
                ).also { newTeam ->
                    _teams.update { teams -> teams + newTeam }
                    createTeam(newTeam.name, newTeam.code)
                }
        }
        val tourId = "tour_${UUID.randomUUID().toString().take(8)}"
        val newTour = Tournament(
            id = tourId,
            name = name.ifBlank { "Custom Tournament" },
            season = season.ifBlank { "2026" },
            format = format,
            totalOvers = totalOvers,
            ballType = ballType,
            teamCount = finalTeams.size,
            venue = venue,
            teams = finalTeams,
            matches = emptyList(),
            pointsTable = finalTeams.map { PointsTableEntry(teamId = it.id, teamName = it.name) }
        )
        _tournaments.update { listOf(newTour) + it }

        val jsonStr = """
            {
                "id": "$tourId",
                "name": "${newTour.name.replace("\"", "\\\"")}",
                "season": "${newTour.season}",
                "format": "${newTour.format}",
                "total_overs": ${newTour.totalOvers},
                "ball_type": "${newTour.ballType}",
                "team_count": ${newTour.teamCount},
                "venue": "${newTour.venue.replace("\"", "\\\"")}"
            }
        """.trimIndent()
        postToSupabase("tournaments", jsonStr)
    }

    fun createTeam(name: String, code: String, logoUrl: String = "") {
        val teamId = "team_${UUID.randomUUID().toString().take(8)}"
        val newTeam = Team(
            id = teamId,
            name = name,
            code = code.ifBlank { name.take(3).uppercase() },
            logoUrl = logoUrl
        )
        _teams.update { listOf(newTeam) + it }

        val jsonStr = """
            {
                "id": "$teamId",
                "name": "${name.replace("\"", "\\\"")}",
                "code": "${code.ifBlank { name.take(3).uppercase() }}",
                "logo_url": "${logoUrl.replace("\"", "\\\"")}"
            }
        """.trimIndent()
        postToSupabase("teams", jsonStr)
    }

    fun createPlayer(player: Player) {
        _players.update { listOf(player) + it }
        if (player.teamName.isNotBlank()) {
            _teams.update { currentTeams ->
                currentTeams.map { team ->
                    if (team.name.equals(player.teamName, ignoreCase = true)) {
                        team.copy(players = listOf(player) + team.players)
                    } else team
                }
            }
        }

        val jsonStr = """
            {
                "id": "${player.id}",
                "name": "${player.name.replace("\"", "\\\"")}",
                "role": "${player.role.name}",
                "batting_style": "${player.battingStyle}",
                "bowling_style": "${player.bowlingStyle}",
                "drive_image_url": "${player.driveImageUrl}",
                "team_name": "${player.teamName.replace("\"", "\\\"")}",
                "runs": ${player.runs},
                "wickets": ${player.wickets}
            }
        """.trimIndent()
        postToSupabase("players", jsonStr)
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
        val matchId = "m_${UUID.randomUUID().toString().take(8)}"
        val newMatch = Match(
            id = matchId,
            tournamentId = tournamentId,
            teamA = teamA,
            teamB = teamB,
            totalOvers = totalOvers,
            venue = venue.ifBlank { "Home Ground" },
            date = date.ifBlank { "Today" },
            tossWinner = tossWinner,
            decision = decision,
            status = MatchStatus.LIVE,
            currentInnings = 1,
            currentStriker = openingStriker.ifBlank { "Striker" },
            currentNonStriker = openingNonStriker.ifBlank { "Non-Striker" },
            currentBowler = openingBowler.ifBlank { "Bowler" },
            currentBatsman1 = openingStriker.ifBlank { "Striker" },
            currentBatsman2 = openingNonStriker.ifBlank { "Non-Striker" },
            result = "Match in progress"
        )
        _matches.update { listOf(newMatch) + it }
        recalculateAllPointsTables()

        val jsonStr = """
            {
                "id": "$matchId",
                "tournament_id": "$tournamentId",
                "team_a": "${teamA.replace("\"", "\\\"")}",
                "team_b": "${teamB.replace("\"", "\\\"")}",
                "total_overs": $totalOvers,
                "status": "LIVE",
                "toss_winner": "${tossWinner.replace("\"", "\\\"")}",
                "decision": "$decision",
                "venue": "${venue.replace("\"", "\\\"")}",
                "date": "$date",
                "current_striker": "${openingStriker.replace("\"", "\\\"")}",
                "current_non_striker": "${openingNonStriker.replace("\"", "\\\"")}",
                "current_bowler": "${openingBowler.replace("\"", "\\\"")}"
            }
        """.trimIndent()
        postToSupabase("matches", jsonStr)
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
        _matches.update { currentMatches ->
            currentMatches.map { match ->
                if (match.id == matchId) {
                    processBallEvent(
                        match = match,
                        runs = runs,
                        extraType = extraType,
                        isWicket = isWicket,
                        wicketType = wicketType,
                        outBatsmanName = outBatsmanName,
                        fielderName = fielderName,
                        newBatsmanName = newBatsmanName,
                        nextBowlerName = nextBowlerName
                    )
                } else match
            }
        }
        recalculateAllPointsTables()
    }

    private fun processBallEvent(
        match: Match,
        runs: Int,
        extraType: ExtraType,
        isWicket: Boolean,
        wicketType: String,
        outBatsmanName: String,
        fielderName: String,
        newBatsmanName: String,
        nextBowlerName: String
    ): Match {
        val currentInnings = match.currentInnings
        val isTeamAInnings = currentInnings == 1
        val currentRuns = if (isTeamAInnings) match.scoreA else match.scoreB
        val currentWickets = if (isTeamAInnings) match.wicketsA else match.wicketsB
        val currentOvers = if (isTeamAInnings) match.oversA else match.oversB

        val isLegalBall = extraType != ExtraType.WIDE && extraType != ExtraType.NO_BALL
        val extraRuns = if (extraType == ExtraType.WIDE || extraType == ExtraType.NO_BALL) 1 else 0
        val totalBallRuns = runs + extraRuns

        val newScore = currentRuns + totalBallRuns
        val newWickets = currentWickets + if (isWicket) 1 else 0

        var wholeOvers = currentOvers.toInt()
        var ballsInOver = ((currentOvers - wholeOvers) * 10).toInt()
        var overEnded = false

        if (isLegalBall) {
            ballsInOver += 1
            if (ballsInOver >= 6) {
                wholeOvers += 1
                ballsInOver = 0
                overEnded = true
            }
        }

        val newOvers = wholeOvers + (ballsInOver / 10.0)

        var striker = match.currentStriker.ifBlank { "Striker" }
        var nonStriker = match.currentNonStriker.ifBlank { "Non-Striker" }
        var bowler = match.currentBowler.ifBlank { "Bowler" }

        val strikerBefore = striker
        val nonStrikerBefore = nonStriker
        val bowlerBefore = bowler

        val actualOutBatsman = if (isWicket) {
            outBatsmanName.ifBlank { striker }
        } else ""

        if (isWicket && actualOutBatsman.isNotBlank()) {
            val replacement = newBatsmanName.ifBlank { "Batsman ${newWickets + 2}" }
            if (actualOutBatsman.equals(striker, ignoreCase = true)) {
                striker = replacement
            } else if (actualOutBatsman.equals(nonStriker, ignoreCase = true)) {
                nonStriker = replacement
            } else {
                striker = replacement
            }
        }

        if (runs % 2 != 0 || (extraType == ExtraType.WIDE && runs % 2 != 0)) {
            val temp = striker
            striker = nonStriker
            nonStriker = temp
        }

        if (overEnded) {
            val temp = striker
            striker = nonStriker
            nonStriker = temp
            if (nextBowlerName.isNotBlank()) {
                bowler = nextBowlerName
            }
        }

        val ballId = UUID.randomUUID().toString()
        val newBall = BallEvent(
            id = ballId,
            matchId = match.id,
            innings = currentInnings,
            over = wholeOvers,
            ball = if (isLegalBall) ballsInOver else maxOf(1, ballsInOver),
            batsmanName = strikerBefore,
            bowlerName = bowlerBefore,
            runs = runs,
            extraType = extraType,
            isWicket = isWicket,
            wicketType = wicketType,
            outBatsmanName = actualOutBatsman,
            fielderName = fielderName,
            strikerNameBefore = strikerBefore,
            nonStrikerNameBefore = nonStrikerBefore,
            bowlerNameBefore = bowlerBefore
        )

        val delivJson = """
            {
                "id": "$ballId",
                "match_id": "${match.id}",
                "innings": $currentInnings,
                "over_num": $wholeOvers,
                "ball_num": ${newBall.ball},
                "batsman_name": "${strikerBefore.replace("\"", "\\\"")}",
                "bowler_name": "${bowlerBefore.replace("\"", "\\\"")}",
                "runs": $runs,
                "extra_type": "${extraType.name}",
                "is_wicket": $isWicket,
                "wicket_type": "${wicketType.replace("\"", "\\\"")}",
                "out_batsman_name": "${actualOutBatsman.replace("\"", "\\\"")}"
            }
        """.trimIndent()
        postToSupabase("deliveries", delivJson)

        var newStatus = match.status
        var newResult = match.result
        var updatedInnings = currentInnings
        var targetRuns = match.targetRuns

        if (currentInnings == 1) {
            if (newWickets >= 10 || newOvers >= match.totalOvers) {
                updatedInnings = 2
                targetRuns = newScore + 1
                newResult = "Innings break. Target: $targetRuns"
                striker = "${match.teamB} Opener 1"
                nonStriker = "${match.teamB} Opener 2"
            } else {
                newResult = "${match.teamA} $newScore/$newWickets (${String.format("%.1f", newOvers)} ov)"
            }
        } else {
            if (targetRuns > 0 && newScore >= targetRuns) {
                newStatus = MatchStatus.COMPLETED
                val wksLeft = 10 - newWickets
                newResult = "${match.teamB} won by $wksLeft wickets"
            } else if (newWickets >= 10 || newOvers >= match.totalOvers) {
                newStatus = MatchStatus.COMPLETED
                val margin = match.scoreA - newScore
                newResult = if (margin > 0) "${match.teamA} won by $margin runs" else if (margin < 0) "${match.teamB} won by ${-margin} runs" else "Match Tied"
            } else {
                val runsNeeded = targetRuns - newScore
                newResult = "${match.teamB} need $runsNeeded runs from ${((match.totalOvers * 6) - (wholeOvers * 6 + ballsInOver))} balls"
            }
        }

        return if (isTeamAInnings) {
            match.copy(
                scoreA = newScore,
                wicketsA = newWickets,
                oversA = newOvers,
                targetRuns = targetRuns,
                status = newStatus,
                currentInnings = updatedInnings,
                currentStriker = striker,
                currentNonStriker = nonStriker,
                currentBowler = bowler,
                currentBatsman1 = "$striker*",
                currentBatsman2 = "$nonStriker",
                ballEvents = listOf(newBall) + match.ballEvents,
                result = newResult
            )
        } else {
            match.copy(
                scoreB = newScore,
                wicketsB = newWickets,
                oversB = newOvers,
                targetRuns = targetRuns,
                status = newStatus,
                currentInnings = updatedInnings,
                currentStriker = striker,
                currentNonStriker = nonStriker,
                currentBowler = bowler,
                currentBatsman1 = "$striker*",
                currentBatsman2 = "$nonStriker",
                ballEvents = listOf(newBall) + match.ballEvents,
                result = newResult
            )
        }
    }

    fun undoLastBall(matchId: String) {
        _matches.update { currentMatches ->
            currentMatches.map { match ->
                if (match.id == matchId && match.ballEvents.isNotEmpty()) {
                    val eventsToReplay = match.ballEvents.drop(1).reversed()
                    var resetMatch = match.copy(
                        scoreA = 0,
                        scoreB = 0,
                        oversA = 0.0,
                        oversB = 0.0,
                        wicketsA = 0,
                        wicketsB = 0,
                        targetRuns = 0,
                        currentInnings = 1,
                        status = MatchStatus.LIVE,
                        ballEvents = emptyList(),
                        currentStriker = match.teamA + " Opener 1",
                        currentNonStriker = match.teamA + " Opener 2",
                        currentBowler = "Bowler 1"
                    )

                    for (event in eventsToReplay) {
                        resetMatch = processBallEvent(
                            match = resetMatch,
                            runs = event.runs,
                            extraType = event.extraType,
                            isWicket = event.isWicket,
                            wicketType = event.wicketType,
                            outBatsmanName = event.outBatsmanName,
                            fielderName = event.fielderName,
                            newBatsmanName = event.batsmanName,
                            nextBowlerName = event.bowlerName
                        )
                    }
                    resetMatch
                } else match
            }
        }
        recalculateAllPointsTables()
    }

    fun getOrangeCapLeaderboard(tournamentId: String? = null): List<LeaderboardEntry> {
        return _players.value
            .sortedByDescending { it.runs }
            .take(10)
            .map { p ->
                LeaderboardEntry(
                    playerId = p.id,
                    playerName = p.name,
                    teamName = p.teamName,
                    driveImageUrl = p.driveImageUrl,
                    statValue = "${p.runs} Runs",
                    numericValue = p.runs,
                    subText = "Avg: ${String.format("%.2f", p.battingAverage)} | SR: ${String.format("%.2f", p.strikeRate)}"
                )
            }
    }

    fun getPurpleCapLeaderboard(tournamentId: String? = null): List<LeaderboardEntry> {
        return _players.value
            .sortedByDescending { it.wickets }
            .take(10)
            .map { p ->
                LeaderboardEntry(
                    playerId = p.id,
                    playerName = p.name,
                    teamName = p.teamName,
                    driveImageUrl = p.driveImageUrl,
                    statValue = "${p.wickets} Wkts",
                    numericValue = p.wickets,
                    subText = "Best: ${p.bestBowling} | Econ: ${String.format("%.2f", p.economyRate)}"
                )
            }
    }

    fun getMostSixesLeaderboard(tournamentId: String? = null): List<LeaderboardEntry> {
        return _players.value
            .sortedByDescending { it.sixes }
            .take(10)
            .map { p ->
                LeaderboardEntry(
                    playerId = p.id,
                    playerName = p.name,
                    teamName = p.teamName,
                    driveImageUrl = p.driveImageUrl,
                    statValue = "${p.sixes} Sixes",
                    numericValue = p.sixes,
                    subText = "4s: ${p.fours} | High: ${p.highScore}"
                )
            }
    }
}
