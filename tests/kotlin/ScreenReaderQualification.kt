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
    same(ScreenReader.values(listOf(at("60 mph", 0, 0))).mapNotNull(ScreenReader::guess).size, 0, "miles are not kilometres")

    val range = values.first { it.value == 512.0 }
    val field = ScreenField(VehicleSignal.RANGE, 0, range.label, range.id, range.order, range.unit)
    val later = listOf(at("New", 0, 0), at("77 km", 200, 0), at("Autonomie", 0, 60), at("498", 200, 60, "app:id/range"), at("km", 310, 60))
    same(ScreenReader.find(field, ScreenReader.values(later)), 498.0, "found by its words after a move")
    same(ScreenReader.find(field.copy(label = "Absent"), ScreenReader.values(later)), 498.0, "found by its identifier")
    same(ScreenReader.find(field.copy(label = "Absent", id = ""), ScreenReader.values(later)), null, "never replaced by another number")
    same(ScreenReader.find(field, emptyList()), null, "empty page")
    println("Vehicle application reading qualified: $checks checks")
}
