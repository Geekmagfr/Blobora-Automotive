package org.blobora.automotive.launcher

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/*
 * Pure model of the stereo VU meter widget (LCH-17). No Android dependency so the
 * scale, the needle ballistics and the PCM analysis are qualified on the JVM.
 */

/**
 * Classic VU dial: −20…+3 VU, linear in voltage. 0 VU sits at −12 dBFS RMS: the broadcast
 * alignment (−18 dBFS) would keep the needles pinned with today's loud music masters.
 */
internal object VuScale {
    const val MIN_VU = -20.0
    const val MAX_VU = 3.0
    const val REFERENCE_DBFS = -12.0
    const val SILENCE_DBFS = -96.0
    /** The needle may slightly pass +3 VU before hitting the right peg, and stays visible there. */
    const val MAX_DEFLECTION = 1.03
    val MAJOR_MARKS: List<Int> = listOf(-20, -10, -7, -5, -3, -2, -1, 0, 1, 2, 3)
    val MINOR_MARKS: List<Double> = listOf(-15.0, -8.5, -6.0, -4.0, -2.5, -1.5, -0.5, 0.5, 1.5, 2.5)

    fun vuFromDbfs(dbfs: Double): Double = dbfs - REFERENCE_DBFS

    /** Fraction of the scale arc (0 = rest peg, 1 = +3 VU). */
    fun deflection(vu: Double): Double {
        if (vu.isNaN()) return 0.0
        return 10.0.pow((min(vu, MAX_VU + 1.0) - MAX_VU) / 20.0).coerceIn(0.0, MAX_DEFLECTION)
    }

    fun deflectionFromDbfs(dbfs: Double): Double =
        if (dbfs.isNaN() || dbfs <= SILENCE_DBFS) 0.0 else deflection(vuFromDbfs(dbfs))
}

/**
 * Second-order needle movement close to the VU standard: about 300 ms to reach 99 % of a
 * step, slight overshoot (≈ 1 %). Integrated in small sub-steps so long frames stay stable.
 */
internal class NeedleBallistics(
    private val omega: Double = OMEGA,
    private val damping: Double = DAMPING,
) {
    var position = 0.0
        private set
    private var velocity = 0.0

    fun step(target: Double, dtSeconds: Double): Double {
        if (dtSeconds.isNaN() || dtSeconds <= 0.0) return position
        val goal = if (target.isNaN()) 0.0 else target.coerceIn(0.0, VuScale.MAX_DEFLECTION)
        var remaining = min(dtSeconds, MAX_FRAME_SECONDS)
        while (remaining > 0.0) {
            val h = min(remaining, SUBSTEP_SECONDS)
            val acceleration = omega * omega * (goal - position) - 2.0 * damping * omega * velocity
            velocity += acceleration * h
            position += velocity * h
            remaining -= h
        }
        if (position < 0.0) { position = 0.0; if (velocity < 0.0) velocity = 0.0 }
        if (position > VuScale.MAX_DEFLECTION) { position = VuScale.MAX_DEFLECTION; if (velocity > 0.0) velocity = 0.0 }
        return position
    }

    fun isResting(): Boolean = position < 1e-4 && abs(velocity) < 1e-3

    fun reset() { position = 0.0; velocity = 0.0 }

    companion object {
        const val OMEGA = 13.6
        const val DAMPING = 0.81
        const val SUBSTEP_SECONDS = 0.002
        /** After a pause the needle does not jump: at most a quarter second is integrated. */
        const val MAX_FRAME_SECONDS = 0.25
    }
}

/** Red PEAK lamp: lit when a sample peak reaches the threshold, then held briefly. */
internal class PeakLamp(
    private val thresholdDbfs: Double = THRESHOLD_DBFS,
    private val holdSeconds: Double = HOLD_SECONDS,
) {
    private var remaining = 0.0
    val lit: Boolean get() = remaining > 0.0

    fun update(peakDbfs: Double, dtSeconds: Double): Boolean {
        if (!dtSeconds.isNaN() && dtSeconds > 0.0) remaining = max(0.0, remaining - dtSeconds)
        if (!peakDbfs.isNaN() && peakDbfs >= thresholdDbfs) remaining = holdSeconds
        return lit
    }

    fun reset() { remaining = 0.0 }

    companion object {
        const val THRESHOLD_DBFS = -2.0
        const val HOLD_SECONDS = 0.4
    }
}

/** RMS and peak of one channel, in dBFS (full-scale square wave = 0 dBFS). */
internal data class ChannelLevel(val rmsDbfs: Double, val peakDbfs: Double) {
    companion object {
        val SILENCE = ChannelLevel(VuScale.SILENCE_DBFS, VuScale.SILENCE_DBFS)
    }
}

internal object PcmLevels {
    private const val FULL_SCALE = 32768.0

    fun toDbfs(linear: Double): Double =
        if (linear.isNaN() || linear <= 0.0) VuScale.SILENCE_DBFS
        else max(VuScale.SILENCE_DBFS, 20.0 * log10(linear))

    /** Interleaved 16-bit stereo (L, R, L, R…). A trailing odd sample is ignored. */
    fun analyzeStereo16(samples: ShortArray, count: Int): Pair<ChannelLevel, ChannelLevel> {
        val usable = min(count, samples.size).coerceAtLeast(0) and 1.inv()
        if (usable == 0) return ChannelLevel.SILENCE to ChannelLevel.SILENCE
        var sumLeft = 0.0; var sumRight = 0.0
        var peakLeft = 0.0; var peakRight = 0.0
        var index = 0
        while (index < usable) {
            val left = samples[index] / FULL_SCALE
            val right = samples[index + 1] / FULL_SCALE
            sumLeft += left * left; sumRight += right * right
            peakLeft = max(peakLeft, abs(left)); peakRight = max(peakRight, abs(right))
            index += 2
        }
        val frames = usable / 2.0
        return ChannelLevel(toDbfs(sqrt(sumLeft / frames)), toDbfs(peakLeft)) to
            ChannelLevel(toDbfs(sqrt(sumRight / frames)), toDbfs(peakRight))
    }

    /** Android Visualizer measurements are expressed in millibels (−9600…0). */
    fun fromMillibels(rmsMb: Int, peakMb: Int): ChannelLevel =
        ChannelLevel(max(VuScale.SILENCE_DBFS, rmsMb / 100.0), max(VuScale.SILENCE_DBFS, peakMb / 100.0))
}

/** Where the needles get their level from. Absence of a source is never shown as silence. */
internal enum class VuSourceMode { INACTIVE, MONO, STEREO, UNAVAILABLE }

internal data class StereoLevelSample(
    val left: ChannelLevel,
    val right: ChannelLevel,
    val mode: VuSourceMode,
    val atMillis: Long,
) {
    fun isFresh(nowMillis: Long, ttlMillis: Long = TTL_MILLIS): Boolean =
        nowMillis >= atMillis && nowMillis - atMillis <= ttlMillis

    companion object {
        const val TTL_MILLIS = 500L
    }
}

/** In-process mailbox between the stereo capture service and the widget. */
internal object VuLevelHub {
    @Volatile private var latest: StereoLevelSample? = null
    @Volatile var stereoCaptureRunning: Boolean = false
    @Volatile var lastError: String? = null

    fun publish(sample: StereoLevelSample) { latest = sample }

    fun freshStereo(nowMillis: Long): StereoLevelSample? =
        latest?.takeIf { stereoCaptureRunning && it.mode == VuSourceMode.STEREO && it.isFresh(nowMillis) }

    fun clear() { latest = null }
}
