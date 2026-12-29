package foss.pragmaticlogic.app.core.engine

import foss.pragmaticlogic.app.core.model.MemoryProgress
import foss.pragmaticlogic.app.core.model.StationSpec

data class SessionPlan(
    val dayEpoch: Long,
    val stations: List<StationSpec>,
    val targetCorrect: Int
)

object SessionEngine {
    fun buildDailySession(
        allStations: List<StationSpec>,
        progressByStation: Map<Int, MemoryProgress>,
        dayEpoch: Long,
        maxItems: Int = 5
    ): SessionPlan {
        val ordered = allStations.sortedWith(
            compareBy<StationSpec> { progressByStation[it.number]?.stampUnlocked == true }
                .thenBy { progressByStation[it.number]?.lastReviewedEpochDay ?: -1L }
                .thenBy { it.number }
        )
        val picked = ordered.take(maxItems)
        return SessionPlan(dayEpoch, picked, picked.size)
    }

    fun recordAttempt(
        current: MemoryProgress,
        passed: Boolean,
        dayEpoch: Long,
        masteryThreshold: Int = 3
    ): MemoryProgress {
        val nextCorrect = if (passed) current.correct + 1 else current.correct
        return current.copy(
            attempts = current.attempts + 1,
            correct = nextCorrect,
            stampUnlocked = current.stampUnlocked || nextCorrect >= masteryThreshold,
            lastReviewedEpochDay = dayEpoch
        )
    }
}
