package net.barribob.parkour.runtime

/** Runs short, cancelable actions on server ticks. */
class ServerActionScheduler {
    private val activeActions = mutableListOf<ScheduledAction>()
    private val pendingActions = linkedSetOf<ScheduledAction>()

    fun schedule(
        callback: () -> Unit,
        delayTicks: Int = 0,
        durationTicks: Int = 1,
        shouldCancel: () -> Boolean = { false }
    ) {
        require(delayTicks >= 0) { "delayTicks must be non-negative" }
        require(durationTicks > 0) { "durationTicks must be positive" }
        pendingActions += ScheduledAction(callback, delayTicks, durationTicks, shouldCancel)
    }

    fun updateEvents() {
        activeActions.addAll(pendingActions)
        pendingActions.clear()

        activeActions.forEach { action ->
            if (action.shouldRunThisTick()) action.callback()
        }
        activeActions.removeAll { action -> action.isFinished() }
    }

    private class ScheduledAction(
        val callback: () -> Unit,
        private val delayTicks: Int,
        private val durationTicks: Int,
        private val shouldCancel: () -> Boolean
    ) {
        private var age = 0

        fun shouldRunThisTick(): Boolean = age++ >= delayTicks && !shouldCancel()

        fun isFinished(): Boolean = shouldCancel() || age >= delayTicks + durationTicks
    }
}
