package org.blobora.automotive.launcher.headunit

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

private var checks = 0

private fun expect(condition: Boolean, message: () -> String) {
    check(condition, message)
    checks++
}

private fun <T> same(actual: T, expected: T, label: String) = expect(actual == expected) { "$label: expected $expected, got $actual" }

/** Every frame and value here is synthetic. */
fun main() {
    qualifyStore()
    qualifyVanPacketFreshness()
    qualifyProperties()
    qualifyTopWay()
    qualifySimpleSoft()
    qualifyJournalDoors()
    qualifyFyt()
    qualifyBroadcastFields()
    qualifyDiscovery()
    qualifyWording()
    println("Head unit reading qualified: $checks checks")
}

private fun qualifyVanPacketFreshness() {
    val store = VehicleStore()
    store.publish(VehicleSignal.SPEED, 42.0, HeadUnitSource.VAN_LIVE_CONNECT_PACKETS, 1_000L)
    store.publish(VehicleSignal.AC_ENABLED, 1.0, HeadUnitSource.VAN_LIVE_CONNECT_PACKETS, 14_000L)
    same(store.resolve(VehicleSignal.SPEED, 16_001L), null, "climate frames do not keep a lost dashboard signal alive")
    same(store.resolve(VehicleSignal.AC_ENABLED, 16_001L)?.value, 1.0, "the latest climate value remains current")

    val mixed = VehicleStore()
    mixed.publish(VehicleSignal.SPEED, 42.0, HeadUnitSource.VAN_LIVE_CONNECT_PACKETS, 1_000L)
    mixed.publish(VehicleSignal.AC_ENABLED, 1.0, HeadUnitSource.VAN_LIVE_CONNECT, 1_000L)
    mixed.touch(HeadUnitSource.VAN_LIVE_CONNECT, 15_000L)
    same(mixed.resolve(VehicleSignal.SPEED, 16_001L), null, "JSON activity does not keep a raw-packet reading alive")
}

private fun qualifyStore() {
    val store = VehicleStore()
    val door = VehicleSignal.DOOR_FRONT_LEFT
    same(store.resolve(door, 0), null, "no source means unknown")
    expect(store.publish(door, true, HeadUnitSource.BROADCAST, 1_000)) { "first value is a change" }
    expect(!store.publish(door, true, HeadUnitSource.BROADCAST, 1_100)) { "same value is not a change" }
    store.publish(door, false, HeadUnitSource.LEARNED, 1_200)
    same(store.resolve(door, 1_300)?.isOn, false, "the learned source wins")
    same(store.resolve(door, 20_000)?.source, HeadUnitSource.BROADCAST, "an expired source gives way")
    store.touch(HeadUnitSource.LEARNED, 20_000)
    same(store.resolve(door, 20_500)?.source, HeadUnitSource.LEARNED, "a living source keeps its last value")
    same(store.resolve(door, 2_000_000), null, "everything expires")
    val mixed = VehicleStore()
    mixed.publish(VehicleSignal.SPEED, 50.0, HeadUnitSource.SYSTEM_PROPERTIES, 0)
    mixed.publish(door, false, HeadUnitSource.SYSTEM_PROPERTIES, 6_000)
    same(mixed.resolve(VehicleSignal.SPEED, 6_100), null, "another signal does not keep a lost one alive")
    store.publish(door, true, HeadUnitSource.FYT, 2_000_000)
    store.forget(HeadUnitSource.FYT)
    same(store.resolve(door, 2_000_001), null, "a lost link leaves nothing behind")
    expect(!store.publish(VehicleSignal.SPEED, 999.0, HeadUnitSource.FYT, 0)) { "absurd speed refused" }
    expect(!store.publish(VehicleSignal.SPEED, Double.NaN, HeadUnitSource.FYT, 0)) { "NaN refused" }
    expect(!store.publish(door, 2.0, HeadUnitSource.FYT, 0)) { "a switch is 0 or 1" }
    same(VehicleSignal.values().map { it.key }.toSet().size, VehicleSignal.values().size, "unique keys")
}

private fun qualifyProperties() {
    val table = mutableMapOf("persist.vendor.cem.cardoor1" to "2", "persist.vendor.cem.cardoor2" to "1",
        "persist.vendor.cem.cardoor3" to "0", "persist.vendor.cem.speed" to "57")
    val read = HeadUnitDecoders.properties(table::get)
    same(read[VehicleSignal.DOOR_FRONT_LEFT], 1.0, "property 2 is open")
    same(read[VehicleSignal.DOOR_FRONT_RIGHT], 0.0, "property 1 is closed")
    expect(VehicleSignal.DOOR_REAR_LEFT !in read) { "other property values are unknown" }
    expect(VehicleSignal.SPEED !in read) { "speed needs its CAN flag" }
    table[HeadUnitDecoders.SPEED_FROM_CAN] = "1"
    same(HeadUnitDecoders.properties(table::get)[VehicleSignal.SPEED], 57.0, "speed from CAN")
    same(HeadUnitDecoders.properties { null }.size, 0, "other units give nothing")
}

private fun qualifyTopWay() {
    val open = HeadUnitDecoders.topWay(0x0501, 0x24, byteArrayOf(0xC0.toByte(), 0, 0, 0, 0, 0))
    same(open[VehicleSignal.DOOR_FRONT_LEFT], 1.0, "bit 40")
    same(open[VehicleSignal.DOOR_FRONT_RIGHT], 1.0, "bit 80")
    same(open[VehicleSignal.DOOR_REAR_LEFT], 0.0, "rear left closed")
    same(HeadUnitDecoders.topWay(0x0505, 0, byteArrayOf(0x20))[VehicleSignal.DOOR_REAR_RIGHT], 1.0, "short door message")
    same(HeadUnitDecoders.topWay(0x9F1C.toShort().toInt(), 1, null)[VehicleSignal.REVERSE], 1.0, "reverse, signed number")
    same(HeadUnitDecoders.topWay(0x0501, 0x41, byteArrayOf(1)).size, 0, "other commands ignored")
    same(HeadUnitDecoders.topWay(0x0501, 0x24, byteArrayOf()).size, 0, "empty frame ignored")
}

private fun frame(command: Int, data: ByteArray): String {
    val body = byteArrayOf(command.toByte(), data.size.toByte()) + data
    val sum = body.sumOf { it.toInt() and 0xFF } and 0xFF
    return (byteArrayOf(0x2E) + body + byteArrayOf((sum xor 0xFF).toByte())).joinToString("") { "%02X".format(it) }
}

private fun qualifySimpleSoft() {
    // 850 rpm, 12.50 km/h, 14.20 V, -3.5 °C, 123456 km, 37 L
    val data = byteArrayOf(2, 0x03, 0x52, 0x04, 0xE2.toByte(), 0x05, 0x8C.toByte(), 0xFF.toByte(), 0xDD.toByte(), 0x01, 0xE2.toByte(), 0x40, 37)
    val read = HeadUnitDecoders.simpleSoft(frame(0x41, data)) ?: error("valid frame refused")
    fun near(signal: VehicleSignal, value: Double) = expect(abs((read[signal] ?: -999.0) - value) < 1e-6) { "$signal: ${read[signal]}" }
    near(VehicleSignal.RPM, 850.0)
    near(VehicleSignal.SPEED, 12.5)
    near(VehicleSignal.BATTERY, 14.2)
    near(VehicleSignal.OUTSIDE, -3.5)
    near(VehicleSignal.ODOMETER, 123_456.0)
    near(VehicleSignal.FUEL_LITRES, 37.0)
    val damaged = frame(0x41, data).dropLast(2) + "00"
    same(HeadUnitDecoders.simpleSoft(damaged), null, "bad checksum")
    same(HeadUnitDecoders.simpleSoft("2E41"), null, "short frame")
    same(HeadUnitDecoders.simpleSoft("not hex"), null, "text")
    same(HeadUnitDecoders.simpleSoft(frame(0x20, byteArrayOf(1, 2)))?.size, 0, "other command")
}

private fun qualifyJournalDoors() {
    val read = HeadUnitDecoders.reglinkDoors("车门状态变化:左前门关,右前门开,左后门关,右后门关,引擎盖关,后备箱开")
    same(read[VehicleSignal.DOOR_FRONT_LEFT], 0.0, "front left closed")
    same(read[VehicleSignal.DOOR_FRONT_RIGHT], 1.0, "front right open")
    same(read[VehicleSignal.TAILGATE], 1.0, "tailgate open")
    same(read.size, 6, "six openings")
    same(HeadUnitDecoders.reglinkDoors("后备箱开启方式").size, 0, "a setting is not a state")
}

private fun qualifyFyt() {
    val plain = FytOpenings()
    same(plain.update(1, 0).size, 0, "nothing until the profile announces doors")
    same(plain.update(1004, 1)[VehicleSignal.DOOR_FRONT_LEFT], 0.0, "announced by the profile")
    same(plain.update(1, 1)[VehicleSignal.DOOR_FRONT_LEFT], 1.0, "front left opens")
    // Profile where codes 0..5 carry trip data instead.
    val other = FytOpenings()
    other.update(1004, 1)
    same(other.update(1, 1)[VehicleSignal.DOOR_FRONT_LEFT], 1.0, "first reading looks like a door")
    other.update(1, 155)
    same(other.disproved, true, "the door already published must be withdrawn")
    same(other.update(2, 1).size, 0, "codes holding other data are never doors")
    same(other.disproved, false, "withdrawn once")
    val additional = FytOpenings()
    additional.update(550, 1)
    same(additional.update(554, 1)[VehicleSignal.DOOR_FRONT_LEFT], 1.0, "additional table")
    additional.reset()
    same(additional.update(554, 0).size, 0, "reset forgets")
}

private fun qualifyBroadcastFields() {
    same(HeadUnitDecoders.broadcastField("door_fl", true), VehicleSignal.DOOR_FRONT_LEFT to 1.0, "door_fl")
    same(HeadUnitDecoders.broadcastField("isRightRearDoorOpen", 1), null, "unknown wording is not guessed")
    same(HeadUnitDecoders.broadcastField("rightRearDoor", 0), VehicleSignal.DOOR_REAR_RIGHT to 0.0, "rightRearDoor")
    same(HeadUnitDecoders.broadcastField("trunk", "open"), VehicleSignal.TAILGATE to 1.0, "trunk")
    same(HeadUnitDecoders.broadcastField("door_fl", 7), null, "a switch is not 7")
    same(HeadUnitDecoders.broadcastField("speed", "88"), VehicleSignal.SPEED to 88.0, "speed")
    same(HeadUnitDecoders.broadcastField("battery", 85), null, "a phone battery is not the vehicle's")
}

private fun dex(vararg strings: String): ByteArray {
    val table = 0x70
    val buffer = ByteBuffer.allocate(2_048).order(ByteOrder.LITTLE_ENDIAN)
    buffer.put("dex\n035".toByteArray()).put(0)
    buffer.putInt(0x38, strings.size).putInt(0x3C, table)
    var at = table + strings.size * 4
    strings.forEachIndexed { index, text ->
        buffer.putInt(table + index * 4, at)
        buffer.position(at)
        buffer.put(text.length.toByte()).put(text.toByteArray()).put(0)
        at = buffer.position()
    }
    return buffer.array().copyOf(at)
}

private fun qualifyDiscovery() {
    val code = dex("com.maker.canbus.DOOR_STATE", "hello world", "com.maker.phone.CAR_CALL", "java.util.Scanner")
    same(BroadcastDiscovery.inDex(code), setOf("com.maker.canbus.DOOR_STATE"), "dex actions, personal topics excluded")
    same(BroadcastDiscovery.inDex(ByteArray(300) + code), setOf("com.maker.canbus.DOOR_STATE"), "dex inside a vdex")
    same(BroadcastDiscovery.inDex(code.copyOf(0x74)), emptySet<String>(), "truncated dex")
    same(BroadcastDiscovery.inDex(ByteArray(10)), emptySet<String>(), "not a dex")
    val manifest = byteArrayOf(3, 0) + "\u0015com.maker.car.REVERSE\u0000".toByteArray(Charsets.UTF_16LE)
    same(BroadcastDiscovery.inManifest(manifest), setOf("com.maker.car.REVERSE"), "manifest actions")
}

private fun qualifyWording() {
    val now = 1_000L
    fun reading(signal: VehicleSignal, value: Double) = signal to VehicleReading(signal, value, HeadUnitSource.FYT, now)
    same(VehicleText.summary(emptyMap()), VehicleText.NOTHING, "nothing known")
    same(VehicleText.summary(mapOf(reading(VehicleSignal.DOOR_FRONT_LEFT, 1.0))), "Véhicule · Porte avant gauche ouverte", "open door")
    same(VehicleText.summary(mapOf(reading(VehicleSignal.HOOD, 1.0))), "Véhicule · Capot ouvert", "open hood")
    same(VehicleText.summary(mapOf(reading(VehicleSignal.HOOD, 0.0))), "Véhicule · Ouvrants suivis fermés (1 sur 6)", "partial knowledge is said")
    same(VehicleText.summary(VehicleSignal.openings.associate { reading(it, 0.0) }), "Véhicule · Tout est fermé", "all closed")
    same(VehicleText.number(null), "—", "unknown is not zero")
    same(VehicleText.value(reading(VehicleSignal.OUTSIDE, -3.46).second), "-3,5 °C", "one decimal")
}
