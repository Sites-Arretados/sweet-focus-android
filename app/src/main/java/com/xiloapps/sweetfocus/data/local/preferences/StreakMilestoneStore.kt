package com.xiloapps.sweetfocus.data.local.preferences

interface StreakMilestoneStore {
    fun getAcknowledgedMilestones(): Set<Int>
    fun acknowledgeMilestone(milestone: Int)
}

object NoOpStreakMilestoneStore : StreakMilestoneStore {
    override fun getAcknowledgedMilestones(): Set<Int> = emptySet()

    override fun acknowledgeMilestone(milestone: Int) = Unit
}
