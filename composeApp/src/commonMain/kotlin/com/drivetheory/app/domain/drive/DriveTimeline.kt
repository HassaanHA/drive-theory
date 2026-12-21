package com.drivetheory.app.domain.drive

import com.drivetheory.app.domain.model.Actor
import com.drivetheory.app.domain.model.ActorKind
import com.drivetheory.app.domain.model.Drive
import com.drivetheory.app.domain.model.Facing
import com.drivetheory.app.domain.model.LightState
import com.drivetheory.app.domain.model.RailCrossing
import com.drivetheory.app.domain.model.TrafficLight
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Where an actor is at one moment, and how to draw it. */
data class ActorPose(
    val x: Float,
    val s: Float,
    val facing: Facing,
    val moving: Boolean,
    /** Brake lights on: the actor is slowing down or standing still. */
    val braking: Boolean,
    /** Seconds since the actor started moving: drives walking legs and blinking lights. */
    val clock: Float,
)

/**
 * The whole drive worked out in advance, like a film: for any moment `t` (seconds from the start) it gives where our
 * car is, how fast it goes, and where everyone else is. The car's movement is simulated once from the script's speed
 * marks and stops, so playing, pausing and seeking all give the same picture.
 */
class DriveTimeline(val drive: Drive) {

    private val samples: FloatArray
    private val speeds: FloatArray

    /** Seconds the drive lasts (without the pauses at the cues). */
    val duration: Float

    /** When the car reaches each cue, in the order of [Drive.cues]. */
    val cueTimes: List<Float>

    private val cutTimes: List<Float>
    private val triggerTimes: Map<Float, Float>

    init {
        val s = ArrayList<Float>(8192)
        val v = ArrayList<Float>(8192)
        val stops = drive.stops.sortedBy { it.s }
        val marks = drive.speeds.sortedBy { it.s }
        val cuts = drive.cuts.sortedBy { it.s }
        val cutAt = ArrayList<Float>()
        var pos = 0f
        var speed = kmh(marks.firstOrNull()?.kmh ?: 50f)
        var nextStop = 0
        var waited = 0f
        var nextCut = 0
        var steps = 0
        while (pos < drive.length && steps < MAX_STEPS) {
            s += pos
            v += speed
            steps++
            val stop = stops.getOrNull(nextStop)
            if (stop != null && stop.s - pos <= STOP_SLACK) {
                // Standing at the stop.
                speed = 0f
                waited += DT
                if (waited >= stop.seconds) {
                    nextStop++
                    waited = 0f
                }
                continue
            }
            var target = kmh(marks.lastOrNull { it.s <= pos }?.kmh ?: 50f)
            for (mark in marks) {
                if (mark.s <= pos || mark.s - pos > LOOK_AHEAD) continue
                val limit = sqrt(kmh(mark.kmh).let { it * it } + 2 * BRAKE * (mark.s - pos))
                target = min(target, limit)
            }
            if (stop != null) target = min(target, sqrt(2 * BRAKE * max(0f, stop.s - pos - STOP_SLACK)) + 0.4f)
            speed = if (speed < target) min(target, speed + ACCEL * DT) else max(target, speed - HARD_BRAKE * DT)
            pos += speed * DT
            val cut = cuts.getOrNull(nextCut)
            if (cut != null && pos >= cut.s) {
                cutAt += steps * DT
                pos = cut.to
                nextCut++
            }
        }
        s += pos
        v += speed
        samples = s.toFloatArray()
        speeds = v.toFloatArray()
        duration = (samples.size - 1) * DT
        cutTimes = cutAt
        cueTimes = drive.cues.map { timeAt(it.s) }
        triggerTimes = (drive.actors.map { it.trigger } + drive.lights.map { it.trigger } + drive.rails.map { it.trigger })
            .distinct()
            .associateWith { timeAt(it) }
    }

    /** The first moment the car is at or past [s]; the end of the drive if it never gets there. */
    fun timeAt(s: Float): Float {
        // The route only moves forward (a cut jumps ahead), so the first sample at or past [s] is found by bisection.
        var lo = 0
        var hi = samples.size - 1
        if (samples[hi] < s) return duration
        while (lo < hi) {
            val mid = (lo + hi) / 2
            if (samples[mid] >= s) hi = mid else lo = mid + 1
        }
        return lo * DT
    }

    fun egoS(t: Float): Float = sample(samples, t)

    /** Metres per second. */
    fun egoSpeed(t: Float): Float = sample(speeds, t)

    fun egoKmh(t: Float): Float = egoSpeed(t) * 3.6f

    /** The car's sideways position: its lane, or where a steer mark has moved it. */
    fun egoX(s: Float): Float {
        var x = drive.roadAt(0f).ownLaneX
        val keys = laneKeys
        for (key in keys) {
            if (key.s > s) break
            val f = if (key.length <= 0f) 1f else ((s - key.s) / key.length).coerceIn(0f, 1f)
            x += (key.x - x) * smooth(f)
        }
        return x
    }

    private data class LaneKey(val s: Float, val x: Float, val length: Float)

    // A new road kind moves the car into that road's own lane, unless a steer mark at the same place says otherwise.
    private val laneKeys: List<LaneKey> = (
        drive.roads.drop(1).map { LaneKey(it.s, it.ownLaneX, LANE_BLEND) } +
            drive.steers.map { LaneKey(it.s, it.x, it.length) }
        ).sortedBy { it.s }

    /** The road's heading at [s] in radians, relative to the start. Positive turns right. */
    fun heading(s: Float): Float {
        var h = 0f
        for (curve in drive.curves) {
            if (s <= curve.s) continue
            val f = ((s - curve.s) / curve.length).coerceIn(0f, 1f)
            h += f * curve.degrees * (PI.toFloat() / 180f)
        }
        return h
    }

    /** 0 when the picture is clear, up to 1 at the black middle of a film cut. */
    fun cutFade(t: Float): Float {
        for (cut in cutTimes) {
            val d = abs(t - cut)
            if (d < CUT_FADE) return 1f - d / CUT_FADE
        }
        return 0f
    }

    /** Seconds since the car passed [trigger]; negative before that. */
    fun since(trigger: Float, t: Float): Float = t - (triggerTimes[trigger] ?: timeAt(trigger))

    fun lightState(light: TrafficLight, t: Float): LightState {
        val clock = since(light.trigger, t)
        var state = light.phases.firstOrNull()?.state ?: LightState.OFF
        for (phase in light.phases) if (clock >= phase.at) state = phase.state
        return state
    }

    /** How far the barriers are down: 0 = up, 1 = down. */
    fun barrier(rail: RailCrossing, t: Float): Float {
        val clock = since(rail.trigger, t)
        val lowering = ((clock - rail.down) / BARRIER_SECONDS).coerceIn(0f, 1f)
        val raising = ((clock - rail.up) / BARRIER_SECONDS).coerceIn(0f, 1f)
        return lowering - raising
    }

    /** The crossing's red lights flash from the moment the barriers start to go down until they are up again. */
    fun railFlashing(rail: RailCrossing, t: Float): Boolean {
        val clock = since(rail.trigger, t)
        return clock >= rail.down - 2f && clock < rail.up + BARRIER_SECONDS
    }

    /** Where [actor] is at [t], or null while it is hidden. */
    fun actorPose(actor: Actor, t: Float): ActorPose? {
        val clock = since(actor.trigger, t)
        val still = actor.face ?: Facing.BACK
        // A vehicle with no steps is parked: no brake lights. One that waits to move off holds its brakes.
        val holding = actor.steps.any { it.to != null }
        if (clock < 0f) {
            if (!actor.alwaysVisible) return null
            return ActorPose(actor.start.x, actor.start.s, firstFacing(actor) ?: still, moving = false, braking = holding, clock = 0f)
        }
        var from = actor.start
        var elapsed = clock
        var facing: Facing = firstFacing(actor) ?: still
        for (step in actor.steps) {
            val to = step.to
            if (elapsed <= step.seconds) {
                if (to == null) return ActorPose(from.x, from.s, facing, moving = false, braking = true, clock = clock)
                val raw = if (step.seconds <= 0f) 1f else elapsed / step.seconds
                val f = if (step.ease) smooth(raw) else raw
                val braking = step.ease && raw > 0.5f
                return ActorPose(
                    x = from.x + (to.x - from.x) * f,
                    s = from.s + (to.s - from.s) * f,
                    facing = facingOf(from.x, from.s, to.x, to.s) ?: facing,
                    moving = true,
                    braking = braking,
                    clock = clock,
                )
            }
            elapsed -= step.seconds
            if (to != null) {
                facing = facingOf(from.x, from.s, to.x, to.s) ?: facing
                from = to
            }
        }
        // After the last step the actor stays where it ended. A train or an animal that has left the road is gone.
        if (actor.kind == ActorKind.TRAIN && elapsed > 0.5f) return null
        return ActorPose(from.x, from.s, facing, moving = false, braking = holding, clock = clock)
    }

    private fun firstFacing(actor: Actor): Facing? {
        var from = actor.start
        for (step in actor.steps) {
            val to = step.to ?: continue
            facingOf(from.x, from.s, to.x, to.s)?.let { return actor.face ?: it }
            from = to
        }
        return actor.face
    }

    private fun sample(array: FloatArray, t: Float): Float {
        val p = (t / DT).coerceIn(0f, (array.size - 1).toFloat())
        val i = p.toInt()
        if (i >= array.size - 1) return array.last()
        val f = p - i
        // A cut jumps between two samples: never blend across it.
        if (abs(array[i + 1] - array[i]) > CUT_JUMP && array === samples) return if (f < 0.5f) array[i] else array[i + 1]
        return array[i] + (array[i + 1] - array[i]) * f
    }

    companion object {
        const val DT = 1f / 30f
        private const val ACCEL = 1.6f
        private const val BRAKE = 1.9f
        private const val HARD_BRAKE = 4.5f
        private const val LOOK_AHEAD = 250f
        private const val STOP_SLACK = 0.25f
        private const val LANE_BLEND = 40f
        private const val CUT_FADE = 0.45f
        private const val CUT_JUMP = 5f
        private const val BARRIER_SECONDS = 4f

        /** A runaway script (a stop that never ends) cannot hang the app: about 33 minutes at most. */
        private const val MAX_STEPS = 60_000

        private fun kmh(value: Float) = value / 3.6f

        fun smooth(f: Float): Float = f * f * (3f - 2f * f)

        private fun facingOf(x0: Float, s0: Float, x1: Float, s1: Float): Facing? {
            val dx = x1 - x0
            val ds = s1 - s0
            if (abs(dx) < 0.01f && abs(ds) < 0.01f) return null
            return if (abs(ds) >= abs(dx)) {
                if (ds > 0) Facing.BACK else Facing.FRONT
            } else {
                if (dx > 0) Facing.RIGHT else Facing.LEFT
            }
        }
    }
}
