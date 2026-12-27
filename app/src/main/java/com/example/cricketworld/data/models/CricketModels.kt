package com.example.cricketworld.data.models

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole(val displayName: String, val canScore: Boolean, val canManage: Boolean) {
    SUPER_ADMIN("Super Admin", canScore = true, canManage = true),
    ORGANIZER("Organizer", canScore = true, canManage = true),
    TEAM_MANAGER("Team Manager", canScore = false, canManage = true),
    SCORER("Scorer", canScore = true, canManage = false),
    UMPIRE("Umpire", canScore = false, canManage = false),
    PLAYER("Player", canScore = false, canManage = false),
    VIEWER("Viewer", canScore = false, canManage = false),
    ADMIN("Admin", canScore = true, canManage = true)
}

@Serializable
enum class PlayerRole(val displayName: String) {
    BATSMAN("Batsman"),
    BOWLER("Bowler"),
    ALL_ROUNDER("All-Rounder"),
    WICKET_KEEPER("Wicket-Keeper")
}

@Serializable
enum class MatchStatus(val displayName: String) {
    UPCOMING("Upcoming"),
    LIVE("LIVE"),
    COMPLETED("Completed")
}

@Serializable
enum class ExtraType(val code: String, val displayName: String) {
    NONE("NONE", "None"),
    WIDE("WD", "Wide"),
    NO_BALL("NB", "No Ball"),
    LEG_BYE("LB", "Leg Bye"),
    BYE("B", "Bye")
}

@Serializable
data class Player(
    val id: String,
    val name: String,
    val role: PlayerRole,
    val battingStyle: String = "Right-hand bat",
    val bowlingStyle: String = "Right-arm medium",
    val driveImageUrl: String = "",
    val matches: Int = 0,
    val runs: Int = 0,
    val wickets: Int = 0,
    val battingAverage: Double = 0.0,
    val strikeRate: Double = 0.0,
    val economyRate: Double = 0.0,
    val highScore: Int = 0,
    val bestBowling: String = "0/0",
    val teamName: String = "",
    val sixes: Int = 0,
    val fours: Int = 0,
    val fifties: Int = 0,
    val hundreds: Int = 0,
    val ballsFaced: Int = 0,
    val oversBowled: Double = 0.0,
    val runsConceded: Int = 0
)

@Serializable
data class Team(
    val id: String,
    val name: String,
    val code: String,
    val logoUrl: String = "",
    val players: List<Player> = emptyList()
)

@Serializable
data class PointsTableEntry(
    val teamId: String,
    val teamName: String,
    val played: Int = 0,
    val won: Int = 0,
    val lost: Int = 0,
    val tied: Int = 0,
    val points: Int = 0,
    val netRunRate: Double = 0.0,
    val runsScored: Int = 0,
    val oversFaced: Double = 0.0,
    val runsConceded: Int = 0,
    val oversBowled: Double = 0.0
)

@Serializable
data class BallEvent(
    val id: String,
    val matchId: String,
    val innings: Int,
    val over: Int,
    val ball: Int,
    val batsmanName: String,
    val bowlerName: String,
    val runs: Int,
    val extraType: ExtraType = ExtraType.NONE,
    val isWicket: Boolean = false,
    val wicketType: String = "N/A",
    val outBatsmanName: String = "",
    val fielderName: String = "",
    val strikerNameBefore: String = "",
    val nonStrikerNameBefore: String = "",
    val bowlerNameBefore: String = ""
)

@Serializable
data class Match(
    val id: String,
    val tournamentId: String,
    val teamA: String,
    val teamB: String,
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val oversA: Double = 0.0,
    val oversB: Double = 0.0,
    val wicketsA: Int = 0,
    val wicketsB: Int = 0,
    val totalOvers: Int = 20,
    val targetRuns: Int = 0,
    val status: MatchStatus = MatchStatus.UPCOMING,
    val tossWinner: String = "",
    val decision: String = "",
    val venue: String = "",
    val date: String = "",
    val currentInnings: Int = 1,
    val currentStriker: String = "",
    val currentNonStriker: String = "",
    val currentBowler: String = "",
    val currentBatsman1: String = "",
    val currentBatsman2: String = "",
    val ballEvents: List<BallEvent> = emptyList(),
    val result: String = ""
)

@Serializable
data class Tournament(
    val id: String,
    val name: String,
    val season: String,
    val format: String = "T20",
    val totalOvers: Int = 20,
    val ballType: String = "Leather Ball",
    val teamCount: Int = 4,
    val venue: String = "Main Stadium",
    val matches: List<Match> = emptyList(),
    val teams: List<Team> = emptyList(),
    val pointsTable: List<PointsTableEntry> = emptyList()
)

@Serializable
data class LeaderboardEntry(
    val playerId: String,
    val playerName: String,
    val teamName: String,
    val driveImageUrl: String,
    val statValue: String,
    val numericValue: Int,
    val subText: String
)
