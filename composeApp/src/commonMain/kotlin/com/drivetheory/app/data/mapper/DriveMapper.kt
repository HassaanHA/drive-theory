package com.drivetheory.app.data.mapper

import com.drivetheory.app.data.dto.ActorDto
import com.drivetheory.app.data.dto.DriveDto
import com.drivetheory.app.domain.model.Actor
import com.drivetheory.app.domain.model.ActorKind
import com.drivetheory.app.domain.model.ActorStep
import com.drivetheory.app.domain.model.BeamMark
import com.drivetheory.app.domain.model.CentreLine
import com.drivetheory.app.domain.model.Crossing
import com.drivetheory.app.domain.model.Cue
import com.drivetheory.app.domain.model.Curve
import com.drivetheory.app.domain.model.Cut
import com.drivetheory.app.domain.model.Drive
import com.drivetheory.app.domain.model.Facing
import com.drivetheory.app.domain.model.GiveWay
import com.drivetheory.app.domain.model.Junction
import com.drivetheory.app.domain.model.LightPhase
import com.drivetheory.app.domain.model.LightState
import com.drivetheory.app.domain.model.Localized
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.model.RailCrossing
import com.drivetheory.app.domain.model.RoadKind
import com.drivetheory.app.domain.model.RoadSection
import com.drivetheory.app.domain.model.RoadWorks
import com.drivetheory.app.domain.model.Roundabout
import com.drivetheory.app.domain.model.Side
import com.drivetheory.app.domain.model.SignPost
import com.drivetheory.app.domain.model.SpeedMark
import com.drivetheory.app.domain.model.Spot
import com.drivetheory.app.domain.model.SteerMark
import com.drivetheory.app.domain.model.StopMark
import com.drivetheory.app.domain.model.TrafficLight
import com.drivetheory.app.domain.model.Tramway
import com.drivetheory.app.domain.model.Tunnel
import com.drivetheory.app.domain.model.Weather

/**
 * A drive whose script cannot be read (no road, an unknown road kind) is dropped. Inside a readable drive, an unknown
 * actor or a cue question missing from the bank is skipped, so one bad line never blanks the whole drive.
 */
fun DriveDto.toDomainOrNull(questions: Map<String, Question>): Drive? {
    val roadSections = roads.mapNotNull { road ->
        val kind = enumOrNull<RoadKind>(road.kind) ?: return@mapNotNull null
        RoadSection(
            s = road.s,
            kind = kind,
            lanes = road.lanes.coerceIn(1, 2),
            centre = enumOrNull<CentreLine>(road.centre) ?: CentreLine.DASHED,
            cycleTrack = road.cycle,
            merge = road.merge && kind == RoadKind.MOTORWAY,
        )
    }.sortedBy { it.s }
    if (roadSections.isEmpty() || length <= 0f) return null
    return Drive(
        id = id,
        title = Localized(title),
        description = Localized(description),
        weather = enumOrNull<Weather>(weather) ?: Weather.DAY,
        length = length,
        roads = roadSections,
        curves = curves.filter { it.length > 0f }.map { Curve(it.s, it.length, it.degrees) },
        speeds = speeds.map { SpeedMark(it.s, it.kmh) },
        stops = stops.map { StopMark(it.s, it.seconds) },
        steers = steers.map { SteerMark(it.s, it.x, it.length) },
        cuts = cuts.filter { it.to > it.s }.map { Cut(it.s, it.to) },
        signs = signs.map { SignPost(it.s, sideOf(it.side), it.codes, it.x) },
        crossings = crossings.map { Crossing(it.s) },
        junctions = junctions.map {
            Junction(it.s, it.left, it.right, enumOrNull<GiveWay>(it.give) ?: GiveWay.NONE, it.tram)
        },
        lights = lights.map { light ->
            TrafficLight(
                s = light.s,
                side = sideOf(light.side),
                trigger = light.trigger,
                phases = light.phases
                    .map { LightPhase(it.at, enumOrNull<LightState>(it.state) ?: LightState.OFF) }
                    .sortedBy { it.at },
            )
        },
        rails = rails.map { RailCrossing(it.s, it.barriers, it.trigger, it.down, it.up) },
        actors = actors.mapNotNull { it.toDomainOrNull() },
        cues = cues
            .map { cue -> Cue(cue.s, cue.questions.mapNotNull { questions[it] }) }
            .filter { it.questions.isNotEmpty() }
            .sortedBy { it.s },
        beams = beams.map { BeamMark(it.s, it.high) }.sortedBy { it.s },
        works = works.filter { it.to > it.s }.map { RoadWorks(it.s, it.to, sideOf(it.side), it.taper.coerceAtMost(it.to - it.s).coerceAtLeast(1f)) },
        tunnels = tunnels.filter { it.to > it.s }.map { Tunnel(it.s, it.to) },
        tramways = tramways.filter { it.to > it.s }.map { Tramway(it.s, it.to, it.x) },
        roundabouts = roundabouts.map { Roundabout(it.s, it.radius.coerceIn(4f, 30f), it.left, it.right) },
    )
}

private fun ActorDto.toDomainOrNull(): Actor? {
    val actorKind = enumOrNull<ActorKind>(kind) ?: return null
    return Actor(
        kind = actorKind,
        trigger = trigger,
        alwaysVisible = always,
        colour = colour,
        blink = blink?.let(::sideOf),
        face = face?.let { enumOrNull<Facing>(it) },
        start = Spot(start.x, start.s),
        steps = steps.map { step ->
            val x = step.x
            val s = step.s
            ActorStep(
                seconds = step.seconds.coerceAtLeast(0f),
                to = if (x != null && s != null) Spot(x, s) else null,
                ease = step.ease,
            )
        },
        reflector = reflector,
        beacon = beacon,
    )
}

private fun sideOf(value: String): Side = if (value.equals("left", ignoreCase = true)) Side.LEFT else Side.RIGHT

private inline fun <reified T : Enum<T>> enumOrNull(value: String): T? =
    enumValues<T>().firstOrNull { it.name.equals(value.replace('-', '_'), ignoreCase = true) }
