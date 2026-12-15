package org.blobora.automotive.launcher

private var checks = 0

private fun expect(condition: Boolean, message: String) {
    check(condition) { message }
    checks++
}

fun main() {
    val complete = StartupTrace(1_000L)
    expect(complete.stage == null && !complete.finished, "nothing is claimed before the first frame")
    expect(complete.reach(StartupStage.STARTING, 1_100L), "first frame")
    expect(complete.reach(StartupStage.ENGINE, 1_150L), "engine requested")
    expect(!complete.reach(StartupStage.STARTING, 1_160L), "the display never goes back")
    expect(!complete.reach(StartupStage.ENGINE, 1_160L), "a step counts once")
    expect(complete.reach(StartupStage.PAGE, 1_400L), "engine ready")
    expect(complete.reach(StartupStage.LOADED, 1_700L), "page loaded")
    expect(complete.finish(StartupEnd.FIRST_IMAGE, 1_800L), "first image")
    expect(!complete.finish(StartupEnd.TIMEOUT, 11_000L), "only the first reason counts")
    expect(
        complete.summary() == "écran affiché 100 ms · moteur web demandé 150 ms · moteur web prêt 400 ms · " +
            "page chargée 700 ms · fin 800 ms : première image affichée",
        "journal line, got: ${complete.summary()}"
    )
    StartupEnd.values().forEach { reason ->
        val trace = StartupTrace(0L)
        trace.reach(StartupStage.STARTING, 10L)
        expect(trace.finish(reason, 20L), "$reason ends the startup")
        expect(!trace.reach(StartupStage.ENGINE, 30L), "no step after $reason")
        expect(trace.summary().endsWith("fin 20 ms : ${reason.event}"), "$reason is written")
    }
    expect(!StartupEnd.ENGINE_GONE.fades, "a stopped engine removes the screen at once")
    println("Startup trace qualified: $checks checks")
}
