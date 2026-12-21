package com.drivetheory.app.content

import com.drivetheory.app.data.dto.BankDto
import com.drivetheory.app.data.mapper.toDomain
import com.drivetheory.app.domain.drive.DriveTimeline
import com.drivetheory.app.domain.model.ActorKind
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Drive
import com.drivetheory.app.domain.model.Facing
import com.drivetheory.app.domain.model.LightState
import com.drivetheory.app.domain.model.Side
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Checks the drawn drives in the real bundled banks: they load whole, every sign has a picture, every stop is
 * reached, and our car never drives into anyone, through a red light or under a lowered barrier.
 *
 * It also writes `build/drive-report.txt` (where the car is, how fast, and where everyone is at each stop), which
 * is what to read when tuning a drive script.
 */
class BundledDrivesTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val resources: File = listOf("src/commonMain/composeResources", "composeApp/src/commonMain/composeResources")
        .map(::File)
        .firstOrNull { it.isDirectory }
        ?: fail("composeResources folder not found from ${File(".").absolutePath}")

    private fun readDto(country: Country): BankDto =
        json.decodeFromString(BankDto.serializer(), File(resources, "files/${country.code}/bank.json").readText())

    private fun drives(country: Country): List<Drive> = readDto(country).toDomain(country).drives

    private fun assertNoProblems(what: String, problems: List<String>) {
        assertTrue(problems.isEmpty(), "$what: ${problems.size} problem(s)\n" + problems.take(30).joinToString("\n"))
    }

    @Test
    fun everyDriveLoadsWhole() {
        val problems = mutableListOf<String>()
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val bank = dto.toDomain(country)
            if (bank.drives.size != dto.drives.size) problems += "${country.code}: ${dto.drives.size - bank.drives.size} drive(s) dropped"
            dto.drives.forEach { d ->
                val drive = bank.drives.firstOrNull { it.id == d.id } ?: return@forEach
                if (drive.cues.size != d.cues.size) problems += "${d.id}: a stop lost all its questions"
                val asked = drive.cues.sumOf { it.questions.size }
                if (asked != d.cues.sumOf { it.questions.size }) problems += "${d.id}: questions missing from the bank"
                if (drive.actors.size != d.actors.size) problems += "${d.id}: an actor could not be read"
                drive.signCodes.forEach { code ->
                    if (!File(resources, "files/signs/${country.code}/$code.png").isFile) problems += "${d.id}: no picture for sign $code"
                }
            }
        }
        assertNoProblems("drives", problems)
    }

    @Test
    fun everyStopIsReachedInOrder() {
        val problems = mutableListOf<String>()
        Country.entries.forEach { country ->
            drives(country).forEach { drive ->
                val timeline = DriveTimeline(drive)
                if (timeline.duration <= 10f || timeline.duration > 15 * 60f) problems += "${drive.id}: lasts ${timeline.duration} s"
                timeline.cueTimes.forEachIndexed { i, t ->
                    if (t >= timeline.duration) problems += "${drive.id}: stop ${i + 1} is never reached"
                    if (i > 0 && t < timeline.cueTimes[i - 1]) problems += "${drive.id}: stop ${i + 1} comes before stop $i"
                }
            }
        }
        assertNoProblems("stops", problems)
    }

    @Test
    fun ourCarNeverHitsAnyoneOrRunsARedLight() {
        val problems = mutableListOf<String>()
        Country.entries.forEach { country ->
            drives(country).forEach { drive -> problems += conflicts(drive) }
        }
        assertNoProblems("driving", problems)
    }

    private fun conflicts(drive: Drive): List<String> {
        val timeline = DriveTimeline(drive)
        val problems = mutableListOf<String>()
        var t = 0f
        var previousS = timeline.egoS(0f)
        while (t <= timeline.duration) {
            val s = timeline.egoS(t)
            val x = timeline.egoX(s)
            for (actor in drive.actors) {
                if (actor.kind == ActorKind.TRAIN) continue
                val pose = timeline.actorPose(actor, t) ?: continue
                val sideways = pose.facing == Facing.LEFT || pose.facing == Facing.RIGHT
                val halfX = (if (sideways) actor.kind.length else actor.kind.width) / 2f
                val halfS = (if (sideways) actor.kind.width else actor.kind.length) / 2f
                // Our car: about 0.9 m each side of the driver's line, its front 2.3 m ahead, its back 2.2 m behind.
                val centreS = if (sideways) pose.s else if (pose.facing == Facing.BACK) pose.s + halfS else pose.s - halfS
                val overlapX = abs(pose.x - x) < halfX + 0.9f
                val overlapS = centreS + halfS > s - 2.2f && centreS - halfS < s + 2.3f
                if (overlapX && overlapS) {
                    problems += "${drive.id}: hits a ${actor.kind.name.lowercase()} at s=${s.r()} t=${t.r()}"
                    break
                }
            }
            for (light in drive.lights) {
                if (previousS + 2.3f < light.s && s + 2.3f >= light.s) {
                    val state = timeline.lightState(light, t)
                    if (state == LightState.RED || state == LightState.RED_AMBER) {
                        problems += "${drive.id}: drives through ${state.name} at s=${light.s}"
                    }
                }
            }
            for (rail in drive.rails) {
                if (abs(s - rail.s) < 4f && timeline.barrier(rail, t) > 0.02f && rail.barriers) {
                    problems += "${drive.id}: on the level crossing at s=${rail.s} with the barriers down"
                }
            }
            for (works in drive.works) {
                // Front and back of our car must both stay clear of the closed lane and its cones.
                for (end in floatArrayOf(s - 2.2f, s + 2.3f)) {
                    if (end <= works.s || end >= works.to) continue
                    val edge = works.edge(end, drive.roadAt(end).halfWidth) - 0.25f
                    val inside = if (works.side == Side.RIGHT) x + 0.9f > edge else x - 0.9f < -edge
                    if (inside) problems += "${drive.id}: drives into the road works at s=${end.r()} t=${t.r()}"
                }
            }
            previousS = s
            t += 0.05f
        }
        return problems.distinct().take(5)
    }

    /** Not a check: writes the timing report used to tune the drive scripts. */
    @Test
    fun writeReport() {
        val out = StringBuilder()
        Country.entries.forEach { country ->
            drives(country).forEach { drive ->
                val timeline = DriveTimeline(drive)
                out.appendLine("== ${drive.id}  ${timeline.duration.r()} s, ${drive.length} m")
                drive.cues.forEachIndexed { i, cue ->
                    val t = timeline.cueTimes[i]
                    out.appendLine("  stop ${i + 1} @${cue.s}  t=${t.r()}  ${timeline.egoKmh(t).r()} km/h  ${cue.questions.joinToString { it.id }}")
                    for (actor in drive.actors) {
                        val pose = timeline.actorPose(actor, t) ?: continue
                        val z = pose.s - timeline.egoS(t)
                        if (z < -5f || z > 200f) continue
                        out.appendLine("      ${actor.kind.name.lowercase()}@${actor.trigger}: x=${pose.x.r()} s=${pose.s.r()} (z=${z.r()}) ${pose.facing}")
                    }
                    drive.lights.forEach { out.appendLine("      light@${it.s}: ${timeline.lightState(it, t)}") }
                    drive.rails.forEach { out.appendLine("      rail@${it.s}: barrier ${timeline.barrier(it, t).r()}, flashing ${timeline.railFlashing(it, t)}") }
                }
            }
        }
        File("build").mkdirs()
        File("build/drive-report.txt").writeText(out.toString())
    }

    private fun Float.r() = (kotlin.math.round(this * 10f) / 10f).toString()
}
