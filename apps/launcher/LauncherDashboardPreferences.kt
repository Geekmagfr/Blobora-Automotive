package org.blobora.automotive.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Local, offline layout state for the Android dashboard. */
internal object LauncherDashboardPreferences {
    private const val PREFS = "launcher-dashboard"
    private const val STATE = "state-v1"

    const val LEFT_LARGE = "left-large"
    const val SINGLE = "single"
    const val TWO_LARGE = "two-large"
    const val LEFT_STACKED_RIGHT_FOUR = "left-stacked-right-four"
    const val FOUR_RECTANGLES = "four-rectangles"
    const val EQUAL = "equal"
    const val ANDROID_AUTO = "android-auto"

    val layouts = listOf(LEFT_LARGE, SINGLE, TWO_LARGE, LEFT_STACKED_RIGHT_FOUR, FOUR_RECTANGLES, EQUAL)
    val widgetTypes = listOf("speed", "rpm", "fuel", "temperature", "vehicle", "odometer", "trip", "brand", ANDROID_AUTO)

    data class Widget(val type: String, val zone: String)
    data class Page(val layout: String, val widgets: List<Widget>)
    data class State(val activePage: Int, val pages: List<Page>)

    fun state(context: Context): State {
        val raw = preferences(context).getString(STATE, null) ?: return defaultState()
        return try {
            val root = JSONObject(raw)
            val pagesJson = root.optJSONArray("pages") ?: return defaultState()
            val pages = (0 until pagesJson.length()).mapNotNull { index ->
                val page = pagesJson.optJSONObject(index) ?: return@mapNotNull null
                val layout = page.optString("layout").takeIf { it in layouts } ?: LEFT_LARGE
                val zones = zonesFor(layout)
                val widgetArray = page.optJSONArray("widgets") ?: JSONArray()
                val widgets = (0 until widgetArray.length()).mapNotNull { widgetIndex ->
                    val item = widgetArray.optJSONObject(widgetIndex) ?: return@mapNotNull null
                    val type = item.optString("type")
                    val zone = item.optString("zone")
                    if (type in widgetTypes && zone in zones) Widget(type, zone) else null
                }.distinctBy { it.zone }
                Page(layout, widgets)
            }.ifEmpty { defaultState().pages }
            State(root.optInt("activePage", 0).coerceIn(pages.indices), pages)
        } catch (_: Exception) {
            defaultState()
        }
    }

    fun zonesFor(layout: String): List<String> = when (layout) {
        SINGLE -> listOf("full")
        TWO_LARGE -> listOf("left-large", "right-large")
        LEFT_STACKED_RIGHT_FOUR -> listOf("left-top", "left-bottom", "right-top-left", "right-top-right", "right-bottom-left", "right-bottom-right")
        FOUR_RECTANGLES -> listOf("rect-1", "rect-2", "rect-3", "rect-4")
        EQUAL -> (1..8).map { "cell-$it" }
        else -> listOf("large", "small-1", "small-2", "small-3", "small-4")
    }

    fun setActivePage(context: Context, index: Int) {
        val current = state(context)
        save(context, current.copy(activePage = index.coerceIn(current.pages.indices)))
    }

    fun addPage(context: Context) {
        val current = state(context)
        val layout = current.pages[current.activePage].layout
        save(context, State(current.pages.size, current.pages + Page(layout, emptyList())))
    }

    fun removeActivePage(context: Context): Boolean {
        val current = state(context)
        if (current.pages.size <= 1 || current.pages[current.activePage].widgets.isNotEmpty()) return false
        val pages = current.pages.toMutableList().apply { removeAt(current.activePage) }
        save(context, State((current.activePage - 1).coerceAtLeast(0), pages))
        return true
    }

    fun setLayout(context: Context, layout: String) {
        if (layout !in layouts) return
        val current = state(context)
        val pages = current.pages.toMutableList()
        val widgets = pages[current.activePage].widgets
        val zones = zonesFor(layout)
        pages[current.activePage] = Page(layout, widgets.take(zones.size).mapIndexed { index, widget -> widget.copy(zone = zones[index]) })
        var overflow = widgets.drop(zones.size)
        var index = current.activePage + 1
        while (overflow.isNotEmpty()) {
            val batch = overflow.take(zones.size)
            overflow = overflow.drop(zones.size)
            if (index < pages.size && pages[index].widgets.isEmpty()) {
                pages[index] = Page(layout, batch.mapIndexed { itemIndex, widget -> widget.copy(zone = zones[itemIndex]) })
            } else {
                pages.add(index, Page(layout, batch.mapIndexed { itemIndex, widget -> widget.copy(zone = zones[itemIndex]) }))
            }
            index++
        }
        save(context, State(current.activePage, pages))
    }

    fun addWidget(context: Context, type: String, zone: String) {
        if (type !in widgetTypes) return
        val current = state(context)
        val pages = current.pages.toMutableList()
        val page = pages[current.activePage]
        val zones = zonesFor(page.layout)
        val target = if (zone in zones && page.widgets.none { it.zone == zone }) zone
            else zones.firstOrNull { candidate -> page.widgets.none { it.zone == candidate } }
        if (target == null) {
            pages.add(current.activePage + 1, Page(page.layout, listOf(Widget(type, zones.first()))))
            save(context, State(current.activePage + 1, pages))
            return
        }
        val widgets = page.widgets.filterNot { it.type == type || it.zone == target } + Widget(type, target)
        pages[current.activePage] = page.copy(widgets = widgets)
        save(context, current.copy(pages = pages))
    }

    fun moveWidget(context: Context, type: String, zone: String) {
        if (type !in widgetTypes) return
        val current = state(context)
        val page = current.pages[current.activePage]
        val zones = zonesFor(page.layout)
        if (zone !in zones) return
        val source = page.widgets.firstOrNull { it.type == type }?.zone
        val occupant = page.widgets.firstOrNull { it.zone == zone }
        val widgets = page.widgets.filterNot { it.type == type || it.zone == zone }.toMutableList()
        if (source != null && occupant != null && occupant.type != type) widgets += occupant.copy(zone = source)
        widgets += Widget(type, zone)
        val pages = current.pages.toMutableList().apply { this[current.activePage] = page.copy(widgets = widgets) }
        save(context, current.copy(pages = pages))
    }

    fun removeWidget(context: Context, type: String) {
        val current = state(context)
        val pages = current.pages.toMutableList()
        pages[current.activePage] = pages[current.activePage].copy(widgets = pages[current.activePage].widgets.filterNot { it.type == type })
        save(context, current.copy(pages = pages))
    }

    private fun defaultState() = State(0, listOf(Page(LEFT_LARGE, listOf(
        Widget("speed", "large"), Widget("rpm", "small-1"), Widget("fuel", "small-2"),
        Widget("temperature", "small-3"), Widget("vehicle", "small-4")
    ))))

    private fun save(context: Context, state: State) {
        val pages = JSONArray()
        state.pages.forEach { page ->
            val widgets = JSONArray()
            page.widgets.forEach { widget -> widgets.put(JSONObject().put("type", widget.type).put("zone", widget.zone)) }
            pages.put(JSONObject().put("layout", page.layout).put("widgets", widgets))
        }
        preferences(context).edit().putString(STATE, JSONObject().put("activePage", state.activePage).put("pages", pages).toString()).apply()
    }

    private fun preferences(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
