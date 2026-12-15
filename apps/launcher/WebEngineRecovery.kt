package org.blobora.automotive.launcher

/**
 * Bounds automatic restarts of the home screen after the web engine stops.
 * Pure model: callers provide a monotonic clock. Once the budget is spent, the
 * native home screen stays in place so the device never loops on a broken engine.
 */
class WebEngineRecovery(
    private val maxRestarts: Int = 3,
    private val windowMillis: Long = 5L * 60L * 1000L
) {
    private val restarts = ArrayDeque<Long>()

    /** Records one restart and returns true, or returns false when the budget is spent. */
    fun tryRestart(nowMillis: Long): Boolean {
        while (restarts.isNotEmpty() && nowMillis - restarts.first() >= windowMillis) restarts.removeFirst()
        if (restarts.size >= maxRestarts) return false
        restarts.addLast(nowMillis)
        return true
    }

    /** An explicit user request starts a new budget. */
    fun reset() = restarts.clear()

    companion object {
        /** Shared by successive HomeActivity instances of the same process. */
        val home = WebEngineRecovery()
    }
}
