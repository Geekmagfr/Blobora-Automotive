package org.blobora.automotive.launcher

/** Real startup steps only, in order: [label] is displayed, [event] is written to the local journal. */
enum class StartupStage(val label: String, val event: String) {
    STARTING("Démarrage", "écran affiché"),
    ENGINE("Préparation de l’affichage", "moteur web demandé"),
    PAGE("Chargement de l’accueil", "moteur web prêt"),
    LOADED("Accueil chargé", "page chargée")
}

/** Why the startup screen went away. Every safety has its own reason in the journal. */
enum class StartupEnd(val event: String, val fades: Boolean) {
    FIRST_IMAGE("première image affichée", true),
    NATIVE("écran natif affiché", true),
    TIMEOUT("délai de 10 s dépassé", true),
    TOUCH("écran touché", true),
    ENGINE_GONE("moteur web arrêté", false)
}

/** Pure record of one startup. Times come from the caller's monotonic clock. */
class StartupTrace(private val startedAt: Long) {
    private val reached = ArrayList<Pair<StartupStage, Long>>()
    var end: StartupEnd? = null
        private set
    private var endedAt = 0L

    val finished: Boolean get() = end != null
    val stage: StartupStage? get() = reached.lastOrNull()?.first

    /** Returns false for a step already passed, or after the end: the display never goes back. */
    fun reach(stage: StartupStage, now: Long): Boolean {
        val current = this.stage
        if (finished || (current != null && stage <= current)) return false
        reached.add(stage to now)
        return true
    }

    /** Only the first reason counts. */
    fun finish(reason: StartupEnd, now: Long): Boolean {
        if (finished) return false
        end = reason
        endedAt = now
        return true
    }

    fun summary(): String {
        val steps = reached.map { (stage, at) -> "${stage.event} ${at - startedAt} ms" }
        val last = end?.let { "fin ${endedAt - startedAt} ms : ${it.event}" } ?: "en cours"
        return (steps + last).joinToString(" · ")
    }

    companion object {
        const val MAX_MILLIS = 10_000L
    }
}
