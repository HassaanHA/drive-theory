package com.drivetheory.app.domain.model

import kotlin.math.min

/**
 * A drawn drive seen from the driver's seat, written as a script in `content/<cc>/drives/`.
 *
 * Everything is placed along the route by distance `s` (metres from the start). A sideways position `x` is in metres
 * from the road's centre line: positive to the right, so our own lane is at a positive `x`. The drive stops at each
 * [Cue] and asks the bank questions that belong to that moment.
 */
data class Drive(
    val id: String,
    val title: Localized,
    val description: Localized,
    val weather: Weather,
    val length: Float,
    val roads: List<RoadSection>,
    val curves: List<Curve>,
    val speeds: List<SpeedMark>,
    val stops: List<StopMark>,
    val steers: List<SteerMark>,
    val cuts: List<Cut>,
    val signs: List<SignPost>,
    val crossings: List<Crossing>,
    val junctions: List<Junction>,
    val lights: List<TrafficLight>,
    val rails: List<RailCrossing>,
    val actors: List<Actor>,
    val cues: List<Cue>,
    val beams: List<BeamMark> = emptyList(),
    val works: List<RoadWorks> = emptyList(),
    val tunnels: List<Tunnel> = emptyList(),
    val tramways: List<Tramway> = emptyList(),
    val roundabouts: List<Roundabout> = emptyList(),
) {
    /** The sign codes the drive shows, so their pictures can be loaded before it starts. */
    val signCodes: Set<String> get() = signs.flatMap { it.codes }.toSet()

    fun roadAt(s: Float): RoadSection = roads.lastOrNull { it.s <= s } ?: roads.first()
}

enum class Weather { DAY, DUSK, SNOW, NIGHT, RAIN, FOG }

enum class RoadKind(
    /** Width of one lane, metres. */
    val laneWidth: Float,
) {
    TOWN(3.2f),
    RURAL(3.5f),
    MOTORWAY(3.6f),
}

enum class CentreLine { DASHED, SOLID, NONE }

enum class Side { LEFT, RIGHT }

/** The road from [s] on: [lanes] lanes in each direction, a centre line, and in town an optional cycle track. */
data class RoadSection(
    val s: Float,
    val kind: RoadKind,
    val lanes: Int,
    val centre: CentreLine,
    val cycleTrack: Boolean,
    /** Motorway only: an acceleration lane on our right that tapers away before the next section. */
    val merge: Boolean = false,
) {
    /** The edge of the carriageway on our side (the opposite edge is at `-halfWidth`). */
    val halfWidth: Float get() = lanes * kind.laneWidth

    /** Where we drive by default: the middle of the rightmost lane. */
    val ownLaneX: Float get() = halfWidth - kind.laneWidth / 2f
}

/** The road turns by [degrees] (positive = right) evenly over [length] metres from [s]. */
data class Curve(val s: Float, val length: Float, val degrees: Float)

/** From [s] on the car drives at [kmh]. It slows down in time for a lower speed ahead. */
data class SpeedMark(val s: Float, val kmh: Float)

/** The car stops at [s] and waits [seconds] before it drives on. */
data class StopMark(val s: Float, val seconds: Float)

/** From [s] the car moves sideways to [x] over [length] metres (a lane change, or pulling in). */
data class SteerMark(val s: Float, val x: Float, val length: Float)

/** A film cut: at [s] the picture fades out and comes back at [to], further along the route. */
data class Cut(val s: Float, val to: Float)

/** A post with one or more signs on top of each other (the first code is on top). */
data class SignPost(val s: Float, val side: Side, val codes: List<String>, val x: Float?)

/** A zebra crossing across the whole road. */
data class Crossing(val s: Float)

enum class GiveWay { NONE, US, THEM, STOP }

/**
 * Side roads at [s]: to the left, the right or both. [giveWay] says who has the shark's teeth (or a stop line).
 * With [tram], a double tram track runs along the crossing road.
 */
data class Junction(val s: Float, val left: Boolean, val right: Boolean, val giveWay: GiveWay, val tram: Boolean = false) {
    companion object {
        /** Half the width of a side road. */
        const val HALF_WIDTH = 3.4f
    }
}

enum class LightState { RED, RED_AMBER, GREEN, AMBER, OFF }

/** A traffic light at [s]. Its clock starts when the car passes [trigger]; [phases] are in seconds on that clock. */
data class TrafficLight(val s: Float, val side: Side, val trigger: Float, val phases: List<LightPhase>)

data class LightPhase(val at: Float, val state: LightState)

/** A level crossing at [s]. Seconds after the car passes [trigger], the barriers go [down] and later [up]. */
data class RailCrossing(val s: Float, val barriers: Boolean, val trigger: Float, val down: Float, val up: Float)

/** From [s] on, our headlights are on main beam ([high]) or dipped. It only shows at night. */
data class BeamMark(val s: Float, val high: Boolean)

/**
 * Road works from [s] to [to] that close one lane: ours ([Side.RIGHT]) or the oncoming one. A row of cones leads in
 * from the road edge over [taper] metres, runs along the centre line and leads back out at the end.
 */
data class RoadWorks(val s: Float, val to: Float, val side: Side, val taper: Float) {
    /** How far from the centre line the closed area starts at route position [at]: the road edge outside the works. */
    fun edge(at: Float, halfWidth: Float): Float {
        if (at <= s || at >= to) return halfWidth
        val into = ((at - s) / taper).coerceIn(0f, 1f)
        val out = ((to - at) / (taper / 2f)).coerceIn(0f, 1f)
        return halfWidth + (INNER - halfWidth) * min(into, out)
    }

    companion object {
        /** The cones stand this far from the centre line, on the closed side. */
        const val INNER = 0.25f
    }
}

/** A tunnel from [s] to [to]: walls, a lit ceiling and nothing at the roadside. */
data class Tunnel(val s: Float, val to: Float)

/** Tram rails from [s] to [to], centred at sideways [x], with the contact wire above them. */
data class Tramway(val s: Float, val to: Float, val x: Float)

/**
 * A roundabout whose island's centre is at [s], with an island of [radius] metres and one circulating lane around it.
 * Side roads leave it to the [left] and [right]. Our car cannot drive round it: a film cut must skip the ring.
 */
data class Roundabout(val s: Float, val radius: Float, val left: Boolean, val right: Boolean) {
    /** The outer edge of the circulating lane. */
    val outer: Float get() = radius + RING

    /** Where our road meets the ring: the give-way line. */
    val entry: Float get() = s - outer

    companion object {
        const val RING = 7f
    }
}

enum class ActorKind(
    /** Width seen from behind or in front, metres. */
    val width: Float,
    val height: Float,
    /** Length seen from the side, metres. */
    val length: Float,
) {
    CAR(1.8f, 1.45f, 4.4f),
    VAN(2.0f, 2.3f, 5.2f),
    BUS(2.55f, 3.1f, 12f),
    TRUCK(2.5f, 3.6f, 10f),
    TRACTOR(2.3f, 2.8f, 4.2f),
    AMBULANCE(2.1f, 2.6f, 5.8f),
    BIKE(0.65f, 1.75f, 1.8f),
    PEDESTRIAN(0.55f, 1.75f, 0.5f),
    CHILD(0.45f, 1.2f, 0.4f),
    BALL(0.4f, 0.4f, 0.4f), // larger than life, so it can be seen on a phone
    MOOSE(0.9f, 2.0f, 3.0f),
    DEER(0.5f, 1.1f, 1.4f),
    REINDEER(0.6f, 1.3f, 1.8f),
    TRAIN(3.0f, 3.9f, 66f),
    TRAM(2.65f, 3.5f, 30f),
}

enum class Facing { BACK, FRONT, LEFT, RIGHT }

/**
 * Another road user. It waits at [start] (hidden unless [alwaysVisible]) until the car passes [trigger], then follows
 * [steps]: each one moves to a point or waits, for a number of seconds.
 */
data class Actor(
    val kind: ActorKind,
    val trigger: Float,
    val alwaysVisible: Boolean,
    val colour: Int,
    val blink: Side?,
    val face: Facing?,
    val start: Spot,
    val steps: List<ActorStep>,
    /** A pedestrian or cyclist wearing a reflector: it shines in our headlights at night. */
    val reflector: Boolean = false,
    /** A flashing amber light on the roof: road works vehicles, snowploughs, slow tractors. */
    val beacon: Boolean = false,
)

data class Spot(val x: Float, val s: Float)

/** Moves to [to] in [seconds] (eased at both ends if [ease]); a null [to] means wait. */
data class ActorStep(val seconds: Float, val to: Spot?, val ease: Boolean)

/** The drive stops when the car reaches [s] and asks [questions] (bank questions, in order). */
data class Cue(val s: Float, val questions: List<Question>)
