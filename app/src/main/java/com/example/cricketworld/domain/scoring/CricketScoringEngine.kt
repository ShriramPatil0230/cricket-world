package com.example.cricketworld.domain.scoring

import com.example.cricketworld.data.models.BallEvent
import com.example.cricketworld.data.models.ExtraType
import com.example.cricketworld.data.models.Match
import com.example.cricketworld.data.models.MatchStatus
import java.util.UUID
import kotlin.math.roundToInt

object CricketScoringEngine {

    /**
     * Checks if a delivery is valid (not a Wide or No Ball).
     */
    fun isValidDelivery(extraType: ExtraType): Boolean {
        return extraType != ExtraType.WIDE && extraType != ExtraType.NO_BALL
    }

    /**
     * Calculates total runs added to team score for a single delivery.
     */
    fun calculateTotalRuns(runs: Int, extraType: ExtraType): Int {
        val penalty = if (extraType == ExtraType.WIDE || extraType == ExtraType.NO_BALL) 1 else 0
        return runs + penalty
    }

    /**
     * Increments overs formatted as Double (e.g. 0.5 + 1 valid ball = 1.0).
     */
    fun incrementOvers(currentOvers: Double, isValidDelivery: Boolean): Double {
        if (!isValidDelivery) return currentOvers
        val completedOvers = currentOvers.toInt()
        var balls = ((currentOvers - completedOvers) * 10).roundToInt()
        balls += 1
        return if (balls >= 6) {
            (completedOvers + 1).toDouble()
        } else {
            completedOvers + (balls / 10.0)
        }
    }

    /**
     * Records a new ball event, updating match score, overs, wickets, strike rotation, and status.
     */
    fun recordBall(
        match: Match,
        runs: Int,
        extraType: ExtraType,
        isWicket: Boolean,
        wicketType: String,
        outBatsmanName: String = "",
        fielderName: String = "",
        newBatsmanName: String = "",
        nextBowlerName: String = ""
    ): Match {
        if (match.status == MatchStatus.COMPLETED) return match

        val isFirstInnings = match.currentInnings == 1
        val currentScore = if (isFirstInnings) match.scoreA else match.scoreB
        val currentOvers = if (isFirstInnings) match.oversA else match.oversB
        val currentWickets = if (isFirstInnings) match.wicketsA else match.wicketsB

        val validBall = isValidDelivery(extraType)
        val runsAdded = calculateTotalRuns(runs, extraType)
        val newScore = currentScore + runsAdded
        val newOvers = incrementOvers(currentOvers, validBall)
        val newWickets = if (isWicket) currentWickets + 1 else currentWickets

        // Strike rotation logic
        var striker = match.currentStriker.ifBlank { match.currentBatsman1 }
        var nonStriker = match.currentNonStriker.ifBlank { match.currentBatsman2 }
        var bowler = match.currentBowler

        val strikerBefore = striker
        val nonStrikerBefore = nonStriker
        val bowlerBefore = bowler

        // 1. Rotate strike if odd runs scored
        if (runs % 2 != 0) {
            val temp = striker
            striker = nonStriker
            nonStriker = temp
        }

        // 2. Handle Wicket
        if (isWicket) {
            val outPlayer = if (outBatsmanName.isNotBlank()) outBatsmanName else strikerBefore
            val incoming = newBatsmanName.ifBlank { "Batsman ${newWickets + 2}" }
            if (outPlayer == striker || outPlayer == strikerBefore) {
                striker = incoming
            } else {
                nonStriker = incoming
            }
        }

        // 3. Over completion check
        val isOverComplete = validBall && ((newOvers * 10).roundToInt() % 10 == 0)
        if (isOverComplete) {
            // Swap strike on over completion
            val temp = striker
            striker = nonStriker
            nonStriker = temp

            if (nextBowlerName.isNotBlank()) {
                bowler = nextBowlerName
            }
        }

        val completedOverNum = newOvers.toInt()
        val currentBallNum = ((newOvers - completedOverNum) * 10).roundToInt()

        val ballEvent = BallEvent(
            id = UUID.randomUUID().toString(),
            matchId = match.id,
            innings = match.currentInnings,
            over = completedOverNum,
            ball = currentBallNum,
            batsmanName = strikerBefore,
            bowlerName = bowlerBefore,
            runs = runs,
            extraType = extraType,
            isWicket = isWicket,
            wicketType = wicketType,
            outBatsmanName = outBatsmanName,
            fielderName = fielderName,
            strikerNameBefore = strikerBefore,
            nonStrikerNameBefore = nonStrikerBefore,
            bowlerNameBefore = bowlerBefore
        )

        val updatedEvents = match.ballEvents + ballEvent

        // Check Innings and Match status updates
        var newInnings = match.currentInnings
        var newStatus = MatchStatus.LIVE
        var targetRuns = match.targetRuns
        var resultText = match.result

        if (isFirstInnings) {
            if (newWickets >= 10 || newOvers >= match.totalOvers) {
                newInnings = 2
                targetRuns = newScore + 1
            }
            return match.copy(
                scoreA = newScore,
                oversA = newOvers,
                wicketsA = newWickets,
                currentInnings = newInnings,
                targetRuns = targetRuns,
                currentStriker = striker,
                currentNonStriker = nonStriker,
                currentBowler = bowler,
                status = newStatus,
                ballEvents = updatedEvents
            )
        } else {
            if (newScore >= targetRuns) {
                newStatus = MatchStatus.COMPLETED
                val remainingWickets = 10 - newWickets
                resultText = "${match.teamB} won by $remainingWickets wickets"
            } else if (newWickets >= 10 || newOvers >= match.totalOvers) {
                newStatus = MatchStatus.COMPLETED
                val margin = (targetRuns - 1) - newScore
                resultText = if (margin > 0) {
                    "${match.teamA} won by $margin runs"
                } else if (margin == 0) {
                    "Match Tied"
                } else {
                    "${match.teamB} won"
                }
            }
            return match.copy(
                scoreB = newScore,
                oversB = newOvers,
                wicketsB = newWickets,
                currentInnings = newInnings,
                status = newStatus,
                result = resultText,
                currentStriker = striker,
                currentNonStriker = nonStriker,
                currentBowler = bowler,
                ballEvents = updatedEvents
            )
        }
    }

    /**
     * Undoes the last recorded ball by replaying all previous ball events from base match state.
     */
    fun undoLastBall(match: Match): Match {
        if (match.ballEvents.isEmpty()) return match

        val remainingEvents = match.ballEvents.dropLast(1)
        val baseMatch = match.copy(
            scoreA = 0,
            scoreB = 0,
            oversA = 0.0,
            oversB = 0.0,
            wicketsA = 0,
            wicketsB = 0,
            currentInnings = 1,
            targetRuns = 0,
            status = MatchStatus.LIVE,
            result = "",
            ballEvents = emptyList()
        )

        var restoredMatch = baseMatch
        for (event in remainingEvents) {
            restoredMatch = recordBall(
                match = restoredMatch,
                runs = event.runs,
                extraType = event.extraType,
                isWicket = event.isWicket,
                wicketType = event.wicketType,
                outBatsmanName = event.outBatsmanName,
                fielderName = event.fielderName,
                newBatsmanName = "",
                nextBowlerName = ""
            )
        }

        return restoredMatch
    }
}
