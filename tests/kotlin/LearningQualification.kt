package org.blobora.automotive.launcher.headunit

private var checks = 0

private fun <T> same(actual: T, expected: T, label: String) {
    check(actual == expected) { "$label: expected $expected, got $actual" }
    checks++
}

/** A synthetic car: every value is published again at each tick, like a polled head unit. */
private class Car(steps: List<VehicleSignal>) {
    val learning = GuidedLearning(steps, 0)
    val texts = HashMap<String, String>()
    val frames = HashMap<String, ByteArray>()
    private val expander = RawExpander()
    var now = 0L

    fun run(millis: Long, every: (Long) -> Unit = {}) {
        val end = now + millis
        while (now < end) {
            now += 250
            every(now)
            texts.forEach { (key, value) -> learning.observe(RawAddress(key), value, now) }
            frames.forEach { (key, data) -> expander.expand(key, data).forEach { at -> at.read(data)?.let { learning.observe(at, it, now) } } }
            learning.tick(now)
        }
    }

    fun rule(signal: VehicleSignal) = learning.rules().firstOrNull { it.signal == signal }
}

fun main() {
    qualifyBits()
    qualifyNumberedOpenings()
    qualifySharedFlag()
    qualifyNoiseAndSkip()
    qualifyGeneralProperty()
    qualifyEventsOnly()
    qualifyMultiplexed()
    qualifyValues()
    println("Vehicle learning qualified: $checks checks")
}

private val doors = listOf(VehicleSignal.DOOR_FRONT_LEFT, VehicleSignal.DOOR_FRONT_RIGHT)

/** Bit field with a counter beside it and a general « a door is open » bit. */
private fun qualifyBits() {
    val car = Car(doors)
    fun state(bits: Int) { car.frames["T:door"] = byteArrayOf((if (bits == 0) 0 else bits or 0x01).toByte(), 5) }
    state(0)
    car.run(8_000) { car.texts["P:clock"] = it.toString() }
    same(car.learning.phase, GuidedLearning.Phase.ON, "rest over")
    state(0x40); car.run(4_000)
    same(car.learning.phase, GuidedLearning.Phase.OFF, "opening noticed alone")
    state(0); car.run(4_000)
    same(car.learning.step, VehicleSignal.DOOR_FRONT_RIGHT, "closing noticed alone")
    state(0x80); car.run(4_000)
    state(0); car.run(4_000)
    same(car.learning.phase, GuidedLearning.Phase.DONE, "all steps done")
    val left = car.rule(VehicleSignal.DOOR_FRONT_LEFT) ?: error("front left not learned")
    same(left.mask, 0x40, "the shared bit is removed")
    same(left.decode("65"), true, "front left open")
    same(left.decode("129"), false, "only front right open")
    same(car.rule(VehicleSignal.DOOR_FRONT_RIGHT)?.decode("193"), true, "both open")
}

private fun qualifyNumberedOpenings() {
    val car = Car(doors + VehicleSignal.DOOR_REAR_LEFT)
    car.texts["B:door/which"] = "0"
    car.run(8_000)
    for (number in 1..3) {
        car.texts["B:door/which"] = number.toString(); car.run(4_000)
        car.texts["B:door/which"] = "0"; car.run(4_000)
    }
    val rear = car.rule(VehicleSignal.DOOR_REAR_LEFT) ?: error("numbered opening not learned")
    same(rear.decode("3"), true, "third opening")
    same(rear.decode("1"), false, "another opening")
    same(car.rule(VehicleSignal.DOOR_FRONT_LEFT)?.decode("3"), false, "1 is not 3")
}

private fun qualifySharedFlag() {
    val car = Car(doors)
    car.texts["P:car.any"] = "closed"
    car.run(8_000)
    repeat(2) { car.texts["P:car.any"] = "open"; car.run(4_000); car.texts["P:car.any"] = "closed"; car.run(4_000) }
    same(car.learning.rules().size, 0, "a flag common to all doors identifies none")
}

private fun qualifyNoiseAndSkip() {
    val car = Car(doors)
    var flip = 0
    car.run(8_000) { flip = 1 - flip; car.texts["P:car.blink"] = flip.toString() }
    car.run(20_000) { flip = 1 - flip; car.texts["P:car.blink"] = flip.toString() }
    same(car.learning.phase, GuidedLearning.Phase.ON, "noise never advances a step")
    same(car.learning.needsHint(car.now), true, "hint after a while")
    car.learning.skip(car.now)
    same(car.learning.step, VehicleSignal.DOOR_FRONT_RIGHT, "skipped")
    car.learning.confirm(car.now); car.learning.confirm(car.now)
    same(car.learning.phase, GuidedLearning.Phase.DONE, "confirmed without detection")
    same(car.learning.rules().size, 0, "nothing is invented")
}

/** An Android property that moves and comes back while nobody touched a door. */
private fun qualifyGeneralProperty() {
    val car = Car(doors)
    car.texts["P:sys.usb.state"] = "0"
    car.run(8_000)
    car.texts["P:sys.usb.state"] = "1"; car.run(4_000)
    car.texts["P:sys.usb.state"] = "0"; car.run(4_000)
    same(car.learning.phase, GuidedLearning.Phase.ON, "a general property does not advance the step")
    same(car.learning.step, VehicleSignal.DOOR_FRONT_LEFT, "still the first door")
    val confirmed = Car(listOf(VehicleSignal.DOOR_FRONT_LEFT))
    confirmed.texts["P:sys.unnamed"] = "0"
    confirmed.run(8_000)
    confirmed.texts["P:sys.unnamed"] = "1"; confirmed.run(3_000); confirmed.learning.confirm(confirmed.now)
    confirmed.texts["P:sys.unnamed"] = "0"; confirmed.run(3_000); confirmed.learning.confirm(confirmed.now)
    same(confirmed.rule(VehicleSignal.DOOR_FRONT_LEFT)?.decode("1"), true, "learned once the user confirmed")
}

/** A broadcast sent only on change: never seen at rest. */
private fun qualifyEventsOnly() {
    val car = Car(listOf(VehicleSignal.TAILGATE))
    car.run(8_000)
    car.texts["B:trunk"] = "true"; car.run(4_000)
    car.texts["B:trunk"] = "false"; car.run(4_000)
    val rule = car.rule(VehicleSignal.TAILGATE) ?: error("event not learned")
    same(rule.decode("true"), true, "open")
    same(rule.decode("other"), null, "unknown text stays unknown")
}

private fun qualifyMultiplexed() {
    val car = Car(listOf(VehicleSignal.HOOD))
    var turn = 0
    var hood = 0
    val feed: (Long) -> Unit = {
        turn++
        car.frames["L:41"] = if (turn % 2 == 0) byteArrayOf(1, 0, hood.toByte()) else byteArrayOf(2, turn.toByte(), 77)
    }
    car.run(8_000, feed)
    hood = 4; car.run(5_000, feed)
    hood = 0; car.run(5_000, feed)
    val rule = car.rule(VehicleSignal.HOOD) ?: error("sub-message not learned")
    same(rule.address, RawAddress("L:41", 1, 2), "address of the sub-message")
    same(rule.address.read(byteArrayOf(2, 0, 4)), null, "another sub-message is not read")
}

private fun qualifyValues() {
    fun frame(km: Int, temperature: Int) = byteArrayOf((km shr 16).toByte(), (km shr 8).toByte(), km.toByte(), (temperature + 40).toByte())
    val first = mapOf("Y:F/41" to listOf(frame(184_532, 12)))
    val km = ValueFinder.search(VehicleSignal.ODOMETER, 184_532.0, emptyMap(), first, null)
    same(km.state, ValueState.FOUND, "exact odometer")
    same(km.encodings.first().decode(frame(184_600, 0)), 184_600.0, "odometer follows")
    val warm = ValueFinder.search(VehicleSignal.OUTSIDE, 12.0, emptyMap(), first, null)
    same(warm.state, ValueState.PROBABLE, "one reading is only probable")
    val again = ValueFinder.search(VehicleSignal.OUTSIDE, 12.0, emptyMap(), first, warm)
    same(again.state, ValueState.PROBABLE, "the same value proves nothing more")
    val cold = ValueFinder.search(VehicleSignal.OUTSIDE, -3.0, emptyMap(), mapOf("Y:F/41" to listOf(frame(184_700, -3))), again)
    same(cold.state, ValueState.FOUND, "second reading with another value")
    same(cold.encodings.map { it.decode(frame(0, 21)) }.toSet(), setOf<Double?>(21.0), "temperature follows")
    val wrong = ValueFinder.search(VehicleSignal.OUTSIDE, 30.0, emptyMap(), mapOf("Y:F/41" to listOf(byteArrayOf(0, 0, 0, 0))), cold)
    same(wrong.state, ValueState.NOT_FOUND, "contradicted")
    same(ValueFinder.search(VehicleSignal.RANGE, 500.0, emptyMap(), emptyMap(), null).state, ValueState.NOTHING_READ, "nothing published")
    val text = ValueFinder.search(VehicleSignal.BATTERY, 14.2, mapOf("B:x/volt" to "142"), emptyMap(), null)
    same(text.encodings.single().factor, 0.1, "text scale")
    val multiplexed = mapOf("L:41" to listOf(byteArrayOf(1, 0, 9, 9), byteArrayOf(2, 1, 0xF4.toByte(), 9)))
    val range = ValueFinder.search(VehicleSignal.RANGE, 500.0, emptyMap(), multiplexed, null)
    same(range.encodings.first().address, RawAddress("L:41", 2, 1), "value in a sub-message")
    val moving = mapOf("Y:F/50" to listOf(byteArrayOf(2, -1, -1), byteArrayOf(3, 0, 0)))
    val large = ValueFinder.search(VehicleSignal.ODOMETER, 196_608.0, emptyMap(), moving, null)
    same(large.encodings.first().address, RawAddress("Y:F/50", null, 0), "first byte that belongs to the value")
}
