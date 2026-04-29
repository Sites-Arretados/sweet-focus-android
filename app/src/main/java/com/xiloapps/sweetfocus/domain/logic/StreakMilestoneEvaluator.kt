package com.xiloapps.sweetfocus.domain.logic

object StreakMilestoneEvaluator {
    val supportedMilestones: Set<Int> = setOf(3, 7, 14, 30)

    fun newlyReachedMilestone(
        currentStreak: Int,
        acknowledgedMilestones: Set<Int>
    ): Int? {
        return currentStreak.takeIf {
            it in supportedMilestones && it !in acknowledgedMilestones
        }
    }
}
