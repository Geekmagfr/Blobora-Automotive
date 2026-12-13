package org.blobora.automotive.launcher

import java.io.ByteArrayInputStream
import java.io.File

fun main(args: Array<String>) {
    check(args.size == 1) { "Expected the bundled .lkd clip directory" }
    val clips = File(args[0]).listFiles { file -> file.isFile && file.extension == "lkd" }
        ?.sortedBy { it.name }.orEmpty()
    check(clips.size == 83) { "Expected 83 .lkd clips, found ${clips.size}" }
    var totalFrames = 0
    val frameShapes = mutableSetOf<Pair<Int, Int>>()
    clips.forEach { file ->
        val clip = file.inputStream().use(OelLkdDecoder::decode)
        check(clip.width in 1..512 && clip.frameHeight in 1..512) { "${file.name}: invalid frame size" }
        check(clip.frames.isNotEmpty() && clip.frames.all { it.size == clip.width * clip.frameHeight }) {
            "${file.name}: malformed decoded frames"
        }
        totalFrames += clip.frames.size
        frameShapes.add(clip.width to clip.frameHeight)
    }
    check(totalFrames == 3592) { "Expected 3592 frames, found $totalFrames" }
    check(frameShapes.size > 1) { "Qualification did not exercise variable clip dimensions" }

    val damaged = clips.first().readBytes().also { it[0] = 0 }
    val rejected = runCatching { OelLkdDecoder.decode(ByteArrayInputStream(damaged)) }.isFailure
    check(rejected) { "Invalid .lkd magic was accepted" }
    println("83 .lkd clips, $totalFrames frames and ${frameShapes.size} frame sizes passed decoder qualification")
}
