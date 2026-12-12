package org.blobora.automotive.launcher

import java.io.File

fun main(args: Array<String>) {
    check(args.size == 1) { "Expected shared vector CSV path" }
    val rows = File(args[0]).readLines().drop(1).filter { it.isNotBlank() }
    check(rows.isNotEmpty()) { "No shared gear advisor vectors" }
    for (line in rows) {
        val columns = line.split(',')
        check(columns.size == 14) { "Malformed vector: $line" }
        val advisor = GearAdvisor()
        val input = GearAdviceInput(
            speedKmh = columns[1].toDouble(),
            rpm = columns[2].toDouble(),
            gear = columns[3].toInt(),
            engagementPercent = columns[4].toInt(),
            throttlePercent = columns[5].toInt(),
            brakePercent = columns[6].toInt(),
            engineRunning = columns[7] == "true",
            drivelineStatus = columns[8],
            ratiosKmhPer1000Rpm = listOf(10.0, 18.0, 28.0, 38.0, 48.0),
            elapsedMs = 100,
            valid = columns[9] == "true",
            fresh = columns[10] == "true",
            enabled = columns[11] == "true",
            origin = columns[12],
        )
        var result = GearAdviceResult()
        repeat(11) { result = advisor.update(input) }
        val expected = columns[13].toInt().takeIf { it > 0 }
        check(result.target == expected) { "${columns[0]}: expected $expected, got ${result.target}" }
        check(result.origin == input.origin) { "${columns[0]}: origin changed" }
        check(result.confidence == if (expected == null) null else "stable") {
            "${columns[0]}: stability label mismatch"
        }
    }

    val timed = GearAdvisor()
    val input = GearAdviceInput(78.4, 2800.0, 3, 100, 40, 0, true, "coupled",
        listOf(10.0, 18.0, 28.0, 38.0, 48.0), 100)
    repeat(10) { check(timed.update(input).target == null) }
    check(timed.update(input).target == 4) { "Advice should appear only after the stable interval" }
    val withinHysteresis = input.copy(speedKmh = 68.6, rpm = 2450.0)
    check(timed.update(withinHysteresis).target == 4) { "Upshift hysteresis should retain a stable suggestion" }
    val outsideHysteresis = input.copy(speedKmh = 66.92, rpm = 2390.0)
    check(timed.update(outsideHysteresis).target == null) { "Advice should clear beyond the hysteresis band" }
    val changedGear = input.copy(gear = 4, speedKmh = 76.0, rpm = 2000.0)
    check(timed.update(changedGear).target == null) { "Gear changes must reset pending advice" }
    println("${rows.size} shared gear advisor vectors passed; timer and reset checks passed")
}
