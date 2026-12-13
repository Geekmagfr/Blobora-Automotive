package org.blobora.automotive.launcher

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private var checks = 0

private fun expect(condition: Boolean, message: () -> String) {
    check(condition, message)
    checks++
}

private fun near(actual: Double, expected: Double, tolerance: Double, label: String) =
    expect(abs(actual - expected) <= tolerance) { "$label: expected $expected ± $tolerance, got $actual" }

fun main() {
    qualifyScale()
    qualifyBallistics()
    qualifyPeakLamp()
    qualifyPcmAnalysis()
    qualifyFreshness()
    println("VU meter model qualified: $checks checks")
}

private fun qualifyScale() {
    near(VuScale.deflection(3.0), 1.0, 1e-9, "+3 VU is full scale")
    near(VuScale.deflection(0.0), 0.7079, 1e-3, "0 VU sits at 70.8 % of the arc")
    near(VuScale.deflection(-20.0), 0.0708, 1e-3, "-20 VU sits near the left end")
    near(VuScale.vuFromDbfs(-12.0), 0.0, 1e-9, "0 VU is aligned on -12 dBFS")
    near(VuScale.deflectionFromDbfs(VuScale.SILENCE_DBFS), 0.0, 1e-12, "silence rests on the peg")
    near(VuScale.deflection(Double.NaN), 0.0, 1e-12, "NaN never moves the needle")
    expect(VuScale.deflection(40.0) <= VuScale.MAX_DEFLECTION) { "over-range is pinned on the right peg" }
    var previous = -1.0
    var vu = -30.0
    while (vu <= 4.0) {
        val value = VuScale.deflection(vu)
        expect(value >= previous) { "deflection must be monotonic at $vu VU" }
        previous = value
        vu += 0.25
    }
}

private fun qualifyBallistics() {
    val needle = NeedleBallistics()
    val target = VuScale.deflection(0.0)
    var elapsed = 0.0
    var reached99: Double? = null
    var maximum = 0.0
    while (elapsed < 1.5) {
        needle.step(target, 1.0 / 60.0)
        elapsed += 1.0 / 60.0
        if (reached99 == null && needle.position >= 0.99 * target) reached99 = elapsed
        maximum = maxOf(maximum, needle.position)
    }
    val rise = reached99 ?: error("needle never reached 99 % of the step")
    expect(rise in 0.25..0.35) { "99 % of a step must take about 300 ms, got ${(rise * 1000).roundToInt()} ms" }
    val overshoot = maximum / target - 1.0
    expect(overshoot in 0.005..0.02) { "overshoot must stay between 0.5 % and 2 %, got ${overshoot * 100} %" }
    near(needle.position, target, 1e-3, "needle settles on the target")

    repeat(60) { needle.step(0.0, 1.0 / 60.0) }
    expect(needle.position < 0.01) { "needle returns to rest within one second of silence" }

    val paused = NeedleBallistics()
    paused.step(1.0, 30.0)
    expect(paused.position < 1.0) { "a long pause integrates at most ${NeedleBallistics.MAX_FRAME_SECONDS} s" }
    val before = paused.position
    paused.step(1.0, 0.0); paused.step(1.0, -1.0); paused.step(1.0, Double.NaN)
    near(paused.position, before, 0.0, "invalid frame durations are ignored")

    val pinned = NeedleBallistics()
    repeat(120) { pinned.step(10.0, 1.0 / 30.0) }
    expect(pinned.position <= VuScale.MAX_DEFLECTION) { "needle never passes the right peg" }
    val rest = NeedleBallistics()
    repeat(30) { rest.step(-5.0, 1.0 / 30.0) }
    expect(rest.position >= 0.0 && rest.isResting()) { "needle never passes the rest peg" }
}

private fun qualifyPeakLamp() {
    val lamp = PeakLamp()
    expect(!lamp.update(-10.0, 0.03)) { "lamp stays off below the threshold" }
    expect(lamp.update(-1.0, 0.03)) { "lamp lights at the threshold" }
    expect(lamp.update(-40.0, 0.3)) { "lamp is held after the peak" }
    expect(!lamp.update(-40.0, 0.2)) { "lamp turns off after the hold time" }
}

private fun qualifyPcmAnalysis() {
    val frames = 4800
    val square = ShortArray(frames * 2) { index ->
        if (index % 2 == 0) (if ((index / 2) % 2 == 0) Short.MAX_VALUE else Short.MIN_VALUE) else 0
    }
    val (left, right) = PcmLevels.analyzeStereo16(square, square.size)
    near(left.rmsDbfs, 0.0, 0.01, "full-scale square RMS")
    near(left.peakDbfs, 0.0, 0.01, "full-scale square peak")
    near(right.rmsDbfs, VuScale.SILENCE_DBFS, 1e-9, "silent right channel is silence, not a level")

    val sine = ShortArray(frames * 2) { index ->
        val frame = index / 2
        val amplitude = if (index % 2 == 0) 0.5 else 0.125
        (amplitude * 32767 * sin(2 * PI * 1000.0 * frame / 48000.0)).roundToInt().toShort()
    }
    val (sineLeft, sineRight) = PcmLevels.analyzeStereo16(sine, sine.size)
    near(sineLeft.rmsDbfs, -9.03, 0.05, "half-scale sine RMS")
    near(sineLeft.peakDbfs, -6.02, 0.05, "half-scale sine peak")
    near(sineRight.rmsDbfs, -21.07, 0.05, "left and right are measured independently")

    val odd = PcmLevels.analyzeStereo16(shortArrayOf(1000, 0, 32000), 3)
    expect(odd.first.peakDbfs < -30.0) { "trailing odd sample is ignored" }
    val empty = PcmLevels.analyzeStereo16(ShortArray(0), 10)
    expect(empty.first == ChannelLevel.SILENCE && empty.second == ChannelLevel.SILENCE) { "empty buffer is silence" }

    val visualizer = PcmLevels.fromMillibels(-1800, -600)
    near(visualizer.rmsDbfs, -18.0, 1e-9, "Visualizer RMS in millibels")
    near(visualizer.peakDbfs, -6.0, 1e-9, "Visualizer peak in millibels")
    near(PcmLevels.fromMillibels(-20000, -20000).rmsDbfs, VuScale.SILENCE_DBFS, 1e-9, "Visualizer floor")
}

private fun qualifyFreshness() {
    val sample = StereoLevelSample(ChannelLevel.SILENCE, ChannelLevel.SILENCE, VuSourceMode.STEREO, 1_000L)
    expect(sample.isFresh(1_400L)) { "recent sample is fresh" }
    expect(!sample.isFresh(1_600L)) { "stale sample is not used" }
    expect(!sample.isFresh(900L)) { "sample from the future is rejected" }

    VuLevelHub.clear()
    VuLevelHub.stereoCaptureRunning = false
    VuLevelHub.publish(sample)
    expect(VuLevelHub.freshStereo(1_100L) == null) { "no stereo sample while the capture is stopped" }
    VuLevelHub.stereoCaptureRunning = true
    expect(VuLevelHub.freshStereo(1_100L) == sample) { "stereo sample used while the capture runs" }
    expect(VuLevelHub.freshStereo(2_000L) == null) { "stale stereo sample falls back" }
    VuLevelHub.stereoCaptureRunning = false
    VuLevelHub.clear()
}
