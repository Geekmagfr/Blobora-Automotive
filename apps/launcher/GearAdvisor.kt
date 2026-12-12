package org.blobora.automotive.launcher

import kotlin.math.abs

/** Input to the read-only shift advisor. The caller must resolve quality and freshness first. */
internal data class GearAdviceInput(
    val speedKmh: Double?,
    val rpm: Double?,
    val gear: Int?,
    val engagementPercent: Int?,
    val throttlePercent: Int?,
    val brakePercent: Int?,
    val engineRunning: Boolean?,
    val drivelineStatus: String?,
    val ratiosKmhPer1000Rpm: List<Double>,
    val elapsedMs: Int,
    val valid: Boolean = true,
    val fresh: Boolean = true,
    val enabled: Boolean = true,
    val origin: String = "SIMULATED",
)

internal data class GearAdviceResult(
    val target: Int? = null,
    val direction: String? = null,
    /** A timing state, not a statistical probability or vehicle qualification. */
    val confidence: String? = null,
    val origin: String = "UNKNOWN",
)

/** Pure advisory logic aligned with simulator/gear_advisor.py. */
internal class GearAdvisor(
    private val upRpm: Int = 2500,
    private val downRpm: Int = 1500,
    private val projectedMin: Int = 1750,
    private val projectedMax: Int = 3000,
    private val highLoadPercent: Int = 65,
    private val hysteresisRpm: Int = 100,
    private val stableMs: Int = 1000,
) {
    private var gear: Int? = null
    private var pending: Int? = null
    private var durationMs = 0
    private var active: Int? = null

    fun clear() {
        pending = null
        active = null
        durationMs = 0
    }

    fun update(input: GearAdviceInput): GearAdviceResult {
        val changed = input.gear != gear
        gear = input.gear
        val speed = input.speedKmh
        val rpm = input.rpm
        val throttle = input.throttlePercent
        val brake = input.brakePercent
        val selectedGear = input.gear
        val ratios = input.ratiosKmhPer1000Rpm
        val validRatios = ratios.isNotEmpty() && ratios.all { it.isFinite() && it > 0.0 }
        if (!input.enabled || changed || !input.valid || !input.fresh || input.origin.isBlank()
            || input.engineRunning != true || input.drivelineStatus != "coupled"
            || input.engagementPercent != 100 || brake != 0
            || selectedGear == null || selectedGear !in 1..ratios.size || !validRatios
            || speed == null || rpm == null || throttle == null
            || !speed.isFinite() || !rpm.isFinite() || !throttle.isFinite()
            || speed <= 0 || rpm <= 0 || throttle !in 0..100
            || input.elapsedMs !in 1..1000
            || abs(speed * 1000.0 / ratios[selectedGear - 1] - rpm) > 100.0
        ) {
            clear()
            return result(input.origin)
        }

        val nextUp = upRpm - if (active == selectedGear + 1) hysteresisRpm else 0
        val nextDown = downRpm + if (active == selectedGear - 1) hysteresisRpm else 0
        var target: Int? = null
        if (selectedGear < ratios.size && throttle < highLoadPercent && rpm >= nextUp.toDouble()) {
            target = selectedGear + 1
        } else if (selectedGear > 1 && throttle > 0 && rpm <= nextDown.toDouble()) {
            target = selectedGear - 1
        }
        if (target != null) {
            val projectedRpm = speed * 1000.0 / ratios[target - 1]
            if (projectedRpm !in projectedMin.toDouble()..projectedMax.toDouble()) target = null
        }

        if (target == null) {
            clear()
        } else if (target != pending) {
            active = null
            pending = target
            durationMs = input.elapsedMs
        } else {
            durationMs += input.elapsedMs
        }
        if (pending != null && durationMs >= stableMs) active = pending
        return result(input.origin)
    }

    private fun result(origin: String): GearAdviceResult {
        val currentGear = gear
        val target = active
        return GearAdviceResult(
            target = target,
            direction = if (target == null || currentGear == null) null else if (target > currentGear) "up" else "down",
            confidence = if (target == null) null else "stable",
            origin = origin.ifBlank { "UNKNOWN" },
        )
    }
}
