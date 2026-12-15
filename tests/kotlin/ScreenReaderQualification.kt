package org.blobora.automotive.launcher.headunit

private var checks = 0
private fun <T> same(actual: T, expected: T, label: String) {
    check(actual == expected) { "$label: expected $expected, got $actual" }
    checks++
}

private fun at(text: String, left: Int, top: Int, id: String = "") = ScreenText(text, id, left, top, left + 100, top + 30)

fun main() {
    val page = listOf(
        at("Autonomie", 0, 0), at("512", 200, 0, "app:id/range"), at("km", 310, 0),
        at("Kilométrage total", 0, 50), at("184 532 km", 200, 50),
        at("Température extérieure", 0, 100), at("-3,5 °C", 200, 100),
        at("Vitesse moyenne : 47 km/h", 0, 150),
        at("12:45", 400, 0), at("Batterie", 0, 200), at("14.2V", 200, 200),
        at("Conso.", 0, 250), at("5.6 L/100km", 200, 250)
    )
    val values = ScreenReader.values(page)
    val guessed = values.mapNotNull { value -> ScreenReader.guess(value)?.let { it to value.value } }.toMap()
    same(guessed[VehicleSignal.RANGE], 512.0, "unit beside the number")
    same(guessed[VehicleSignal.ODOMETER], 184_532.0, "grouped thousands")
    same(guessed[VehicleSignal.OUTSIDE], -3.5, "signed decimal")
    same(guessed[VehicleSignal.AVERAGE_SPEED], 47.0, "label in the same text")
    same(guessed[VehicleSignal.BATTERY], 14.2, "volts")
    same(guessed[VehicleSignal.CONSUMPTION], 5.6, "consumption is not litres")
    same(values.size, 6, "the clock is not a value")
    val miles = ScreenReader.values(listOf(at("100 mph", 0, 0), at("212 °F", 0, 50)))
    same(miles.map { Math.round(it.value).toInt() to it.unit }, listOf(161 to "km/h", 100 to "°C"), "imperial units are converted")
    same(ScreenReader.compatible(VehicleSignal.BATTERY, "L"), false, "litres are not volts")

    val range = values.first { it.value == 512.0 }
    val field = ScreenField(VehicleSignal.RANGE, 0, range.label, range.id, range.order, range.unit)
    val later = listOf(at("New", 0, 0), at("77 km", 200, 0), at("Autonomie", 0, 60), at("498", 200, 60, "app:id/range"), at("km", 310, 60))
    same(ScreenReader.find(field, ScreenReader.values(later)), 498.0, "found by its words after a move")
    same(ScreenReader.find(field.copy(label = "Absent"), ScreenReader.values(later)), 498.0, "found by its identifier")
    same(ScreenReader.find(field.copy(label = "Absent", id = ""), ScreenReader.values(later)), null, "never replaced by another number")
    same(ScreenReader.find(field, emptyList()), null, "empty page")
    val twins = ScreenReader.values(listOf(at("Température", 0, 0), at("20 °C", 200, 0, "app:id/in"), at("Température", 0, 50), at("5 °C", 200, 50, "app:id/out")))
    val outside = twins.first { it.id == "app:id/out" }.let { ScreenField(VehicleSignal.OUTSIDE, 0, it.label, it.id, it.order, it.unit) }
    same(ScreenReader.find(outside, twins), 5.0, "same words, told apart by the identifier")
    same(ScreenReader.find(outside, twins.filter { it.id == "app:id/in" }), null, "the other temperature never replaces it")
    same(ScreenReader.find(outside.copy(id = ""), twins), null, "ambiguous words give nothing")
    println("Vehicle application reading qualified: $checks checks")
}
