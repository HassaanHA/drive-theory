package com.drivetheory.app.data.dto

import kotlinx.serialization.Serializable

/** One drive of `bank.json`, written by `tools/build_content.py` from the scripts in `content/<cc>/drives/`. */
@Serializable
data class DriveDto(
    val id: String,
    val title: Map<String, String>,
    val description: Map<String, String>,
    val weather: String = "day",
    val length: Float,
    val roads: List<RoadDto>,
    val curves: List<CurveDto> = emptyList(),
    val speeds: List<SpeedDto> = emptyList(),
    val stops: List<StopDto> = emptyList(),
    val steers: List<SteerDto> = emptyList(),
    val cuts: List<CutDto> = emptyList(),
    val signs: List<SignPostDto> = emptyList(),
    val crossings: List<CrossingDto> = emptyList(),
    val junctions: List<JunctionDto> = emptyList(),
    val lights: List<LightDto> = emptyList(),
    val rails: List<RailDto> = emptyList(),
    val actors: List<ActorDto> = emptyList(),
    val cues: List<CueDto> = emptyList(),
    val beams: List<BeamDto> = emptyList(),
    val works: List<WorksDto> = emptyList(),
    val tunnels: List<TunnelDto> = emptyList(),
    val tramways: List<TramwayDto> = emptyList(),
    val roundabouts: List<RoundaboutDto> = emptyList(),
)

@Serializable
data class BeamDto(val s: Float, val high: Boolean)

@Serializable
data class WorksDto(val s: Float, val to: Float, val side: String = "right", val taper: Float = 20f)

@Serializable
data class TunnelDto(val s: Float, val to: Float)

@Serializable
data class TramwayDto(val s: Float, val to: Float, val x: Float)

@Serializable
data class RoundaboutDto(val s: Float, val radius: Float = 10f, val left: Boolean = true, val right: Boolean = true)

@Serializable
data class RoadDto(
    val s: Float,
    val kind: String,
    val lanes: Int = 1,
    val centre: String = "dashed",
    val cycle: Boolean = false,
    val merge: Boolean = false,
)

@Serializable
data class CurveDto(val s: Float, val length: Float, val degrees: Float)

@Serializable
data class SpeedDto(val s: Float, val kmh: Float)

@Serializable
data class StopDto(val s: Float, val seconds: Float)

@Serializable
data class SteerDto(val s: Float, val x: Float, val length: Float)

@Serializable
data class CutDto(val s: Float, val to: Float)

@Serializable
data class SignPostDto(val s: Float, val side: String, val codes: List<String>, val x: Float? = null)

@Serializable
data class CrossingDto(val s: Float)

@Serializable
data class JunctionDto(val s: Float, val left: Boolean, val right: Boolean, val give: String = "none", val tram: Boolean = false)

@Serializable
data class LightDto(val s: Float, val side: String = "right", val trigger: Float, val phases: List<PhaseDto>)

@Serializable
data class PhaseDto(val at: Float, val state: String)

@Serializable
data class RailDto(val s: Float, val barriers: Boolean = true, val trigger: Float, val down: Float, val up: Float)

@Serializable
data class ActorDto(
    val kind: String,
    val trigger: Float,
    val always: Boolean = false,
    val colour: Int = 0,
    val blink: String? = null,
    val face: String? = null,
    val start: SpotDto,
    val steps: List<StepDto> = emptyList(),
    val reflector: Boolean = false,
    val beacon: Boolean = false,
)

@Serializable
data class SpotDto(val x: Float, val s: Float)

/** A move to ([x], [s]) in [seconds], or a wait when [x] and [s] are absent. */
@Serializable
data class StepDto(val seconds: Float, val x: Float? = null, val s: Float? = null, val ease: Boolean = false)

@Serializable
data class CueDto(val s: Float, val questions: List<String>)
