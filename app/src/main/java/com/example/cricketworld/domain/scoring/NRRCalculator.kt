package com.example.cricketworld.domain.scoring

import kotlin.math.roundToInt

object NRRCalculator {

    /**
     * Converts overs formatted as 3.4 to decimal overs (3 + 4/6 = 3.6667).
     */
    fun oversToDecimal(overs: Double): Double {
        val completedOvers = overs.toInt()
        val balls = ((overs - completedOvers) * 10).roundToInt()
        return completedOvers + (balls / 6.0)
    }

    /**
     * Calculates Net Run Rate (NRR) formula:
     * NRR = (Runs Scored / Overs Faced) - (Runs Conceded / Overs Bowled)
     */
    fun calculateNRR(
        runsScored: Int,
        oversFaced: Double,
        isAllOutFaced: Boolean = false,
        maxOversPerMatch: Int = 20,
        runsConceded: Int,
        oversBowled: Double,
        isAllOutBowled: Boolean = false
    ): Double {
        val effectiveOversFaced = if (isAllOutFaced) maxOversPerMatch.toDouble() else oversToDecimal(oversFaced)
        val effectiveOversBowled = if (isAllOutBowled) maxOversPerMatch.toDouble() else oversToDecimal(oversBowled)

        val runRateFor = if (effectiveOversFaced > 0.0) runsScored / effectiveOversFaced else 0.0
        val runRateAgainst = if (effectiveOversBowled > 0.0) runsConceded / effectiveOversBowled else 0.0

        val nrr = runRateFor - runRateAgainst
        return (nrr * 1000.0).roundToInt() / 1000.0
    }
}
