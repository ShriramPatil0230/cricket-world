package com.example.cricketworld

import com.example.cricketworld.data.models.*
import com.example.cricketworld.domain.scoring.CricketScoringEngine
import com.example.cricketworld.domain.scoring.NRRCalculator
import org.junit.Assert.*
import org.junit.Test

class CricketScoringEngineTest {

    @Test
    fun testValidDeliveryChecking() {
        assertTrue(CricketScoringEngine.isValidDelivery(ExtraType.NONE))
        assertTrue(CricketScoringEngine.isValidDelivery(ExtraType.BYE))
        assertTrue(CricketScoringEngine.isValidDelivery(ExtraType.LEG_BYE))
        assertFalse(CricketScoringEngine.isValidDelivery(ExtraType.WIDE))
        assertFalse(CricketScoringEngine.isValidDelivery(ExtraType.NO_BALL))
    }

    @Test
    fun testNRRCalculator() {
        // NRR = (Runs Scored / Overs Faced) - (Runs Conceded / Overs Bowled)
        val nrr = NRRCalculator.calculateNRR(
            runsScored = 200,
            oversFaced = 20.0,
            runsConceded = 150,
            oversBowled = 20.0
        )
        // (200/20) - (150/20) = 10.0 - 7.5 = +2.5
        assertEquals(2.5, nrr, 0.001)
    }

    @Test
    fun testRecordBallAndUndo() {
        val initialMatch = Match(
            id = "m_test",
            tournamentId = "t1",
            teamA = "Team Alpha",
            teamB = "Team Beta",
            currentStriker = "Batsman 1",
            currentNonStriker = "Batsman 2",
            currentBowler = "Bowler 1"
        )

        val updatedMatch = CricketScoringEngine.recordBall(
            match = initialMatch,
            runs = 4,
            extraType = ExtraType.NONE,
            isWicket = false,
            wicketType = "N/A"
        )

        assertEquals(4, updatedMatch.scoreA)
        assertEquals(0.1, updatedMatch.oversA, 0.001)

        val undoneMatch = CricketScoringEngine.undoLastBall(updatedMatch)
        assertEquals(0, undoneMatch.scoreA)
        assertEquals(0.0, undoneMatch.oversA, 0.001)
    }
}
