package org.blobora.automotive.launcher

fun main() {
    val recovery = WebEngineRecovery(maxRestarts = 3, windowMillis = 1_000L)
    check(recovery.tryRestart(0L)) { "first restart is allowed" }
    check(recovery.tryRestart(100L)) { "second restart is allowed" }
    check(recovery.tryRestart(200L)) { "third restart is allowed" }
    check(!recovery.tryRestart(999L)) { "the budget is spent inside the window" }
    check(recovery.tryRestart(1_000L)) { "the oldest restart leaves the window" }
    check(!recovery.tryRestart(1_050L)) { "a refused restart is not recorded, the window still holds three" }
    recovery.reset()
    check(recovery.tryRestart(1_060L)) { "an explicit request starts a new budget" }
    println("Web engine recovery qualified: 7 checks")
}
