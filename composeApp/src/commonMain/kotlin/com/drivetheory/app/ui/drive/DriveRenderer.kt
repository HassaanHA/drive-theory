package com.drivetheory.app.ui.drive

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.drivetheory.app.domain.drive.ActorPose
import com.drivetheory.app.domain.drive.DriveTimeline
import com.drivetheory.app.domain.model.Actor
import com.drivetheory.app.domain.model.ActorKind
import com.drivetheory.app.domain.model.CentreLine
import com.drivetheory.app.domain.model.Facing
import com.drivetheory.app.domain.model.GiveWay
import com.drivetheory.app.domain.model.Junction
import com.drivetheory.app.domain.model.LightState
import com.drivetheory.app.domain.model.RailCrossing
import com.drivetheory.app.domain.model.RoadKind
import com.drivetheory.app.domain.model.RoadSection
import com.drivetheory.app.domain.model.RoadWorks
import com.drivetheory.app.domain.model.Roundabout
import com.drivetheory.app.domain.model.Side
import com.drivetheory.app.domain.model.SignPost
import com.drivetheory.app.domain.model.TrafficLight
import com.drivetheory.app.domain.model.Tramway
import com.drivetheory.app.domain.model.Tunnel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Draws one frame of a drive from the driver's seat, in the classic "pseudo-3D" way: the road is cut into slices across
 * it, drawn from the horizon towards the car, and everything standing on it (signs, trees, other road users) is drawn
 * between those slices by distance, so nearer things cover farther ones.
 *
 * World units are metres. A point `x` metres to the right of the road's centre line, `z` metres ahead of the car,
 * lands on screen at [sx]/[sy]. Bends shift the road sideways the farther ahead it is (see [centre]).
 */
class DriveRenderer(
    private val timeline: DriveTimeline,
    private val look: CountryLook,
) {
    private val drive = timeline.drive
    private val pal = ScenePalette.of(drive.weather)

    /**
     * The signs a stop of this drive asks about: the sign shown with a question, or the right picture of a "which sign
     * means ...?" question. They are drawn [FEATURED_SIGN] times larger, so they can be read in the still frame.
     */
    private val featuredSigns: Set<String> = drive.cues.flatMap { cue ->
        cue.questions.flatMap { q ->
            listOfNotNull(q.image) + q.correct.mapNotNull { q.options.getOrNull(it)?.image }
        }
    }.map { it.substringAfterLast('/').removeSuffix(".png") }.toSet()
    private val path = Path()
    private val holePath = Path().apply { fillType = PathFillType.EvenOdd }

    /** How far one can see this frame (see [ScenePalette.visibility]); at night it follows the headlights. */
    private var visibility = VIEW
    private val fogTarget = if (pal.fogColor == Color.Unspecified) pal.skyBottom else pal.fogColor

    /** Drawing the inside of a tunnel: things fade into the tunnel's own dim air instead of the sky. */
    private var tunnelAir = false
    private var tunnelMouthZ = 0f

    /** The road centre's sideways offset at each metre ahead, relative to where the car points. */
    private val centre = FloatArray(VIEW.toInt() + 2)
    private val bounds = FloatArray(2048)
    private var boundCount = 0
    private val keep = FloatArray(64)
    private var keepCount = 0

    private val sprites = ArrayList<Sprite>(512)
    private val pool = ArrayList<Sprite>(512)
    private var poolUsed = 0
    private val drawnBands = HashSet<Any>()

    private var w = 0f
    private var h = 0f
    private var horizon = 0f
    private var focal = 0f
    private var egoS = 0f
    private var camX = 0f
    private var camH = CAM_HEIGHT
    private var time = 0f
    private var frozen = false
    private var signImages: Map<String, ImageBitmap> = emptyMap()

    /** [frozen]: the drive is stopped at a question, so indicators are drawn lit and can be seen in the still frame. */
    fun draw(scope: DrawScope, t: Float, signs: Map<String, ImageBitmap>, frozen: Boolean = false) = with(scope) {
        w = size.width
        h = size.height
        if (w <= 0f || h <= 0f) return@with
        time = t
        this@DriveRenderer.frozen = frozen
        signImages = signs
        focal = w * 0.92f
        horizon = h * 0.43f
        egoS = timeline.egoS(t)
        camX = timeline.egoX(egoS)
        val speed = timeline.egoSpeed(t)
        // A faint up-and-down from the road surface while moving.
        camH = CAM_HEIGHT + 0.012f * sin(egoS * 2.1f) * min(1f, speed / 8f)
        buildCentre()
        visibility = currentVisibility()

        drawSky()
        drawGroundBase()
        buildBounds()
        collectSprites()
        drawWorld()
        // No snow or rain falls inside a tunnel.
        val sheltered = drive.tunnels.any { egoS > it.s + 2f && egoS < it.to - 2f }
        if (pal.snowCover && !sheltered) drawSnowfall()
        if (pal.rain && !sheltered) drawRain(speed)
        if (pal.night) drawNightVignette()
        if (pal.rain) drawWipers()
        drawDashboard()
        val fade = timeline.cutFade(t)
        if (fade > 0f) drawRect(Color.Black.copy(alpha = fade))
    }

    // ---------------------------------------------------------------- projection

    private fun buildCentre() {
        val h0 = timeline.heading(egoS)
        var x = 0f
        for (i in centre.indices) {
            centre[i] = x
            x += sin(timeline.heading(egoS + i + 0.5f) - h0)
        }
    }

    private fun centreAt(z: Float): Float {
        val p = z.coerceIn(0f, (centre.size - 1).toFloat())
        val i = p.toInt().coerceAtMost(centre.size - 2)
        return centre[i] + (centre[i + 1] - centre[i]) * (p - i)
    }

    /** Pushes a strip's far edge about 1.5 pixels farther, so the next strip covers its soft edge: no seam lines. */
    private fun seam(z: Float): Float = z + 1.5f * z * z / (camH * focal)

    private fun sx(x: Float, z: Float): Float = w / 2f + (centreAt(z) + x - camX) * focal / z
    private fun sy(up: Float, z: Float): Float = horizon + (camH - up) * focal / z
    private fun scale(z: Float): Float = focal / z

    private fun outdoorFog(z: Float): Float {
        val f = (z / visibility).coerceIn(0f, 1f)
        return (if (pal.fogLinear) f else f * f) * pal.fogMax
    }

    private fun fogAmount(z: Float): Float {
        if (!tunnelAir) return outdoorFog(z)
        val f = (z / TUNNEL_REACH).coerceIn(0f, 1f)
        return f * f * 0.8f
    }

    private fun fog(color: Color, z: Float): Color {
        if (!tunnelAir) return lerp(color, fogTarget, outdoorFog(z))
        // Inside a tunnel things fade into its dim air; seen from outside, the mouth also fades into the weather.
        val inner = lerp(color, TUNNEL_AIR, fogAmount(z))
        return if (tunnelMouthZ > 0f) lerp(inner, fogTarget, outdoorFog(tunnelMouthZ)) else inner
    }

    private fun currentVisibility(): Float {
        if (!pal.night) return pal.visibility
        val beam = if (drive.beams.lastOrNull { it.s <= egoS }?.high == true) HIGH_BEAM else pal.visibility
        // Street lights: a town street is lit well beyond the dipped beam.
        return if (drive.roadAt(egoS).kind == RoadKind.TOWN) max(beam, LIT_STREET) else beam
    }

    /** The ground under everything: flat on a clear day, fading into fog or darkness towards the horizon otherwise. */
    private fun DrawScope.drawGroundBase() {
        if (visibility >= VIEW) {
            drawRect(pal.verge, topLeft = Offset(0f, horizon), size = Size(w, h - horizon))
            return
        }
        val span = h - horizon
        val far = ((sy(0f, visibility) - horizon) / span).coerceIn(0.001f, 0.98f)
        val mid = ((sy(0f, visibility * 0.45f) - horizon) / span).coerceIn(far + 0.001f, 0.99f)
        drawRect(
            brush = Brush.verticalGradient(
                0f to fogTarget,
                far to lerp(pal.verge, fogTarget, pal.fogMax),
                mid to lerp(pal.verge, fogTarget, outdoorFog(visibility * 0.45f)),
                1f to pal.verge,
                startY = horizon,
                endY = h,
            ),
            topLeft = Offset(0f, horizon),
            size = Size(w, span),
        )
    }

    // ---------------------------------------------------------------- sky and horizon

    private fun DrawScope.drawSky() {
        drawRect(
            brush = Brush.verticalGradient(listOf(pal.skyTop, pal.skyBottom), startY = 0f, endY = horizon),
            size = Size(w, horizon + 1f),
        )
        if (pal.night) {
            for (i in 0 until 70) {
                val star = Offset(hash(i * 5 + 1) * w, hash(i * 5 + 2) * horizon * 0.85f)
                drawCircle(Color.White.copy(alpha = 0.3f + 0.5f * hash(i * 5 + 3)), radius = max(0.8f, w * 0.0012f), center = star)
            }
        }
        // Hills or forest far away; they slide sideways as the road bends.
        val turn = timeline.heading(egoS)
        path.reset()
        path.moveTo(0f, horizon + 1f)
        var px = 0f
        val town = drive.roadAt(egoS).kind == RoadKind.TOWN
        while (px <= w + 8f) {
            val a = (px - w / 2f) / focal + turn
            val hill = 0.5f + 0.32f * sin(a * 5.3f) + 0.18f * sin(a * 13.7f + 1.3f)
            val tree = if (town) blocky(a) else 0.10f * abs(sin(a * 140f)) + 0.06f * abs(sin(a * 61f))
            path.lineTo(px, horizon - h * 0.045f * (hill + tree))
            px += 6f
        }
        path.lineTo(w, horizon + 1f)
        path.close()
        drawPath(path, pal.distant)
    }

    private fun blocky(a: Float): Float {
        val cell = floor(a * 40f).toInt()
        return 0.4f + 0.9f * hash(cell * 7 + 3)
    }

    // ---------------------------------------------------------------- slices

    private fun addZ(z: Float) {
        if (z > NEAR && z < VIEW && boundCount < bounds.size) bounds[boundCount++] = z
    }

    private fun addS(s: Float) = addZ(s - egoS)

    /** A strip that must not be cut by a slice edge, so markings inside it are drawn whole. */
    private fun keepWhole(sNear: Float, sFar: Float) {
        if (keepCount + 2 > keep.size) return
        keep[keepCount++] = sNear - egoS
        keep[keepCount++] = sFar - egoS
        addS(sNear)
        addS(sFar)
    }

    private fun buildBounds() {
        boundCount = 0
        keepCount = 0
        bounds[boundCount++] = NEAR
        var z = NEAR
        while (z < VIEW) {
            z += max(0.8f, z * 0.045f)
            addZ(z)
        }
        bounds[boundCount++] = VIEW
        val window = egoS - 5f..egoS + VIEW + 5f
        for (j in drive.junctions) {
            if (j.s !in window) continue
            addS(j.s - Junction.HALF_WIDTH - PAVEMENT)
            addS(j.s - Junction.HALF_WIDTH)
            addS(j.s + Junction.HALF_WIDTH)
            addS(j.s + Junction.HALF_WIDTH + PAVEMENT)
            when (j.giveWay) {
                GiveWay.US -> keepWhole(teethNear(j), teethNear(j) + TEETH)
                GiveWay.STOP -> keepWhole(teethNear(j), teethNear(j) + STOP_LINE)
                else -> Unit
            }
        }
        for (c in drive.crossings) if (c.s in window) {
            addS(c.s - CROSSING_HALF)
            addS(c.s + CROSSING_HALF)
        }
        for (r in drive.rails) if (r.s in window) {
            addS(r.s - RAIL_HALF)
            addS(r.s + RAIL_HALF)
        }
        for (l in drive.lights) if (l.s in window) keepWhole(l.s - STOP_LINE, l.s)
        for (road in drive.roads) if (road.s in window) addS(road.s)
        for (wk in drive.works) {
            addS(wk.s)
            addS(wk.s + wk.taper)
            addS(wk.to - wk.taper / 2f)
            addS(wk.to)
        }
        for (tn in drive.tunnels) {
            addS(tn.s)
            addS(tn.to)
        }
        for (tw in drive.tramways) {
            addS(tw.s)
            addS(tw.to)
        }
        for (ring in drive.roundabouts) {
            if (ring.s - ring.outer - SPLIT > window.endInclusive || ring.s + ring.outer < window.start) continue
            addS(ring.entry - SPLIT)
            addS(ring.entry)
            addS(ring.s + ring.outer)
            keepWhole(ringTeeth(ring), ringTeeth(ring) + TEETH)
        }
        bounds.sort(0, boundCount)
        // Drop edges that fall inside a strip kept whole, and edges too close to the previous one.
        var n = 0
        var last = -1f
        for (i in 0 until boundCount) {
            val b = bounds[i]
            if (b - last < 0.05f) continue
            if (insideKept(b)) continue
            bounds[n++] = b
            last = b
        }
        boundCount = n
    }

    private fun insideKept(z: Float): Boolean {
        var i = 0
        while (i < keepCount) {
            if (z > keep[i] + 0.01f && z < keep[i + 1] - 0.01f) return true
            i += 2
        }
        return false
    }

    private fun DrawScope.drawWorld() {
        drawnBands.clear()
        sprites.sortByDescending { it.z }
        var next = 0
        // Anything beyond the last slice first.
        while (next < sprites.size && sprites[next].z >= bounds[boundCount - 1]) drawSprite(sprites[next++])
        for (k in boundCount - 2 downTo 0) {
            val zn = bounds[k]
            val zf = bounds[k + 1]
            drawSlice(zn, zf)
            while (next < sprites.size && sprites[next].z >= zn) drawSprite(sprites[next++])
        }
        while (next < sprites.size) next++ // too close: behind the windscreen
    }

    private fun junctionNear(s: Float, reach: Float): Junction? =
        drive.junctions.firstOrNull { abs(s - it.s) < reach }

    private fun railNear(s: Float): RailCrossing? = drive.rails.firstOrNull { abs(s - it.s) < RAIL_HALF }

    private fun DrawScope.drawSlice(zn: Float, zf: Float) {
        val sn = egoS + zn
        val sf = egoS + zf
        val sm = (sn + sf) / 2f
        val road = drive.roadAt(sm)
        val ring = drive.roundabouts.firstOrNull { sm > it.entry && sm < it.s + it.outer }
        if (ring != null) {
            if (drawnBands.add(ring)) drawRoundaboutBand(ring, road)
            return
        }
        val tunnel = drive.tunnels.firstOrNull { sm > it.s && sm < it.to }
        if (tunnel != null) {
            tunnelAir = true
            tunnelMouthZ = max(0f, tunnel.s - egoS)
            drawCarriageway(road, sn, sf)
            drawMarkings(road, sn, sf)
            drawExtras(road, sn, sf)
            drawTunnelSides(road, sn, sf)
            tunnelAir = false
            return
        }
        val corner = junctionNear(sm, Junction.HALF_WIDTH + PAVEMENT)
        val inBand = corner != null && abs(sm - corner.s) < Junction.HALF_WIDTH
        val rail = railNear(sm)
        if (corner != null && inBand) {
            if (drawnBands.add(corner)) drawJunctionBand(corner, road)
        } else if (rail != null) {
            if (drawnBands.add(rail)) drawRailBand(rail, road)
        } else {
            drawCarriageway(road, sn, sf)
            drawMarkings(road, sn, sf)
            drawExtras(road, sn, sf)
        }
        drawSide(road, Side.RIGHT, sn, sf, corner, inBand)
        drawSide(road, Side.LEFT, sn, sf, corner, inBand)
    }

    /** A flat strip of ground from sideways [a] to [b], between route positions [s0] and [s1]. */
    private fun DrawScope.ground(
        a: Float, b: Float, s0: Float, s1: Float, color: Color, lift: Float = 0f,
        aFar: Float = a, bFar: Float = b,
    ) {
        val z0 = max(NEAR, s0 - egoS)
        val z1 = seam(s1 - egoS)
        if (z1 <= z0) return
        path.reset()
        path.moveTo(sx(a, z0), sy(lift, z0))
        path.lineTo(sx(b, z0), sy(lift, z0))
        path.lineTo(sx(bFar, z1), sy(lift, z1))
        path.lineTo(sx(aFar, z1), sy(lift, z1))
        path.close()
        drawPath(path, fog(color, z0))
    }

    /** An upright wall along the road at sideways [x], from height [y0] to [y1]. */
    private fun DrawScope.wall(
        x: Float, y0: Float, y1: Float, s0: Float, s1: Float, color: Color, y1Far: Float = y1, xFar: Float = x,
    ) {
        val z0 = max(NEAR, s0 - egoS)
        val z1 = seam(s1 - egoS)
        if (z1 <= z0) return
        path.reset()
        path.moveTo(sx(x, z0), sy(y0, z0))
        path.lineTo(sx(x, z0), sy(y1, z0))
        path.lineTo(sx(xFar, z1), sy(y1Far, z1))
        path.lineTo(sx(xFar, z1), sy(y0, z1))
        path.close()
        drawPath(path, fog(color, z0))
    }

    /**
     * How far an acceleration lane pushes our side of a motorway out at route position [s]: one lane's width,
     * narrowing to nothing over the last [TAPER] metres before the next road section.
     */
    private fun mergeOut(road: RoadSection, s: Float): Float {
        if (!road.merge) return 0f
        val end = drive.roads.firstOrNull { it.s > road.s }?.s ?: drive.length
        return road.kind.laneWidth * ((end - s) / TAPER).coerceIn(0f, 1f)
    }

    private fun DrawScope.drawCarriageway(road: RoadSection, sn: Float, sf: Float) {
        val hw = road.halfWidth
        when (road.kind) {
            RoadKind.TOWN -> ground(-hw, hw, sn, sf, pal.asphalt)
            RoadKind.RURAL -> {
                // Side by side, never stacked: a strip under another bleeds through its soft edges as thin lines.
                ground(-hw - SHOULDER, -hw, sn, sf, pal.gravel)
                ground(-hw, hw, sn, sf, pal.asphalt)
                ground(hw, hw + SHOULDER, sn, sf, pal.gravel)
            }
            RoadKind.MOTORWAY -> {
                ground(-0.7f, hw + 2.8f + mergeOut(road, sn), sn, sf, pal.asphalt, bFar = hw + 2.8f + mergeOut(road, sf))
                ground(-MEDIAN - hw - 2.8f, -MEDIAN + 0.7f, sn, sf, pal.asphalt)
            }
        }
    }

    private fun DrawScope.drawMarkings(road: RoadSection, sn: Float, sf: Float) {
        val hw = road.halfWidth
        val lane = road.kind.laneWidth
        when (road.kind) {
            RoadKind.MOTORWAY -> {
                line(0.05f, 0.2f, sn, sf, pal.marking)
                dashes(lane, 0.15f, 6f, 12f, sn, sf, pal.marking)
                if (road.merge) {
                    // Short wide dashes along the acceleration lane, and its edge line closing in at the taper.
                    dashes(hw - 0.05f, 0.3f, 3f, 3f, sn, sf, pal.marking)
                    val on = mergeOut(road, sn)
                    val of = mergeOut(road, sf)
                    if (on > 0.05f) ground(hw + on - 0.15f, hw + on + 0.05f, sn, sf, pal.marking, aFar = hw + of - 0.15f, bFar = hw + of + 0.05f)
                } else {
                    line(hw - 0.05f, 0.2f, sn, sf, pal.marking)
                }
                line(-MEDIAN + 0.05f - 0.2f, 0.2f, sn, sf, pal.marking)
                dashes(-MEDIAN - lane, 0.15f, 6f, 12f, sn, sf, pal.marking)
                line(-MEDIAN - hw + 0.1f, 0.2f, sn, sf, pal.marking)
            }
            else -> {
                val centreColour = if (pal.snowCover) lerp(look.centreLine, pal.asphalt, 0.25f) else look.centreLine
                when (road.centre) {
                    CentreLine.DASHED -> dashes(0f, 0.12f, 3f, if (road.kind == RoadKind.TOWN) 3f else 9f, sn, sf, centreColour)
                    CentreLine.SOLID -> line(0f, 0.12f, sn, sf, centreColour)
                    CentreLine.NONE -> Unit
                }
                if (road.lanes == 2) {
                    dashes(lane, 0.12f, 3f, 9f, sn, sf, pal.marking)
                    dashes(-lane, 0.12f, 3f, 9f, sn, sf, pal.marking)
                }
                if (road.kind == RoadKind.RURAL) {
                    dashes(hw - 0.15f, 0.1f, 1f, 2f, sn, sf, pal.marking)
                    dashes(-hw + 0.15f, 0.1f, 1f, 2f, sn, sf, pal.marking)
                }
            }
        }
        for (c in drive.crossings) {
            val a = max(sn, c.s - CROSSING_HALF)
            val b = min(sf, c.s + CROSSING_HALF)
            if (b <= a) continue
            var x = -hw + 0.3f
            while (x + 0.5f <= hw - 0.2f) {
                ground(x, x + 0.5f, a, b, pal.marking)
                x += 1.0f
            }
        }
        for (j in drive.junctions) {
            val near = teethNear(j)
            when (j.giveWay) {
                GiveWay.US -> if (sn <= near + 0.01f && sf >= near + TEETH - 0.01f) teeth(j, road)
                GiveWay.STOP -> if (sn <= near + 0.01f && sf >= near + STOP_LINE - 0.01f) {
                    ground(0.1f, road.halfWidth - 0.1f, near, near + STOP_LINE, pal.marking)
                }
                else -> Unit
            }
        }
        for (l in drive.lights) {
            if (sn <= l.s - STOP_LINE + 0.01f && sf >= l.s - 0.01f) ground(0.1f, road.halfWidth - 0.1f, l.s - STOP_LINE, l.s, pal.marking)
        }
        for (ring in drive.roundabouts) {
            val near = ringTeeth(ring)
            if (sn <= near + 0.01f && sf >= near + TEETH - 0.01f) teethAt(near, road)
        }
    }

    private fun DrawScope.line(x: Float, width: Float, sn: Float, sf: Float, color: Color) =
        ground(x - width / 2f, x + width / 2f, sn, sf, color)

    /** World-anchored dashes, so they stream past as the car drives. */
    private fun DrawScope.dashes(x: Float, width: Float, dash: Float, gap: Float, sn: Float, sf: Float, color: Color) {
        val period = dash + gap
        var k = floor(sn / period)
        while (k * period < sf) {
            val a = max(sn, k * period)
            val b = min(sf, k * period + dash)
            if (b > a) line(x, width, a, b, color)
            k += 1f
        }
    }

    private fun teethNear(j: Junction) = j.s - Junction.HALF_WIDTH - 1.5f

    /** Shark's teeth across our lane: triangles pointing at us, the driver who must give way. */
    private fun DrawScope.teeth(j: Junction, road: RoadSection) = teethAt(teethNear(j), road)

    private fun DrawScope.teethAt(nearS: Float, road: RoadSection) {
        val near = nearS - egoS
        val far = near + TEETH
        if (near <= NEAR) return
        var x = 0.25f
        while (x + 0.45f <= road.halfWidth - 0.15f) {
            path.reset()
            path.moveTo(sx(x, far), sy(0f, far))
            path.lineTo(sx(x + 0.45f, far), sy(0f, far))
            path.lineTo(sx(x + 0.225f, near), sy(0f, near))
            path.close()
            drawPath(path, fog(pal.marking, near))
            x += 0.6f
        }
    }

    private fun DrawScope.drawJunctionBand(j: Junction, road: RoadSection) {
        val hw = road.halfWidth
        val s0 = j.s - Junction.HALF_WIDTH
        val s1 = j.s + Junction.HALF_WIDTH
        val left = if (j.left) -FAR_SIDE else -hw
        val right = if (j.right) FAR_SIDE else hw
        ground(left, right, s0, s1, pal.asphalt)
        // The side roads' own centre lines.
        if (j.right) sideDashes(hw + 1f, FAR_SIDE, j.s)
        if (j.left) sideDashes(-FAR_SIDE, -hw - 1f, j.s)
        if (j.tram) {
            // A double tram track along the crossing road: one track in each half.
            for (track in floatArrayOf(-1.7f, 1.7f)) for (rail in floatArrayOf(-0.72f, 0.72f)) {
                val at = j.s + track + rail
                ground(left, right, at - 0.045f, at + 0.045f, RAIL_STEEL)
            }
        }
        if (j.giveWay == GiveWay.THEM) {
            // Traffic from the right drives on the far half of its road, traffic from the left on the near half.
            if (j.right) sideTeeth(hw + 0.8f, 1f, j.s, s1)
            if (j.left) sideTeeth(-hw - 0.8f, -1f, s0, j.s)
        }
    }

    private fun DrawScope.sideDashes(a: Float, b: Float, s: Float) {
        var x = a
        while (x < b) {
            ground(x, min(b, x + 3f), s - 0.07f, s + 0.07f, pal.marking)
            x += 6f
        }
    }

    /** Shark's teeth across a side road, pointing out at the traffic that must give way to us. */
    private fun DrawScope.sideTeeth(x: Float, dir: Float, s0: Float, s1: Float) {
        var s = s0 + 0.2f
        while (s + 0.45f <= s1 - 0.1f) {
            val z0 = s - egoS
            val z1 = s + 0.45f - egoS
            if (z0 > NEAR) {
                path.reset()
                path.moveTo(sx(x, z0), sy(0f, z0))
                path.lineTo(sx(x, z1), sy(0f, z1))
                path.lineTo(sx(x + dir * 0.7f, (z0 + z1) / 2f), sy(0f, (z0 + z1) / 2f))
                path.close()
                drawPath(path, fog(pal.marking, z0))
            }
            s += 0.6f
        }
    }

    private fun DrawScope.drawRailBand(r: RailCrossing, road: RoadSection) {
        val hw = road.halfWidth
        ground(-FAR_SIDE, FAR_SIDE, r.s - RAIL_HALF, r.s + RAIL_HALF, pal.gravel)
        ground(-hw - 0.5f, hw + 0.5f, r.s - RAIL_HALF, r.s + RAIL_HALF, lerp(pal.asphalt, Color.Black, 0.15f))
        val steel = Color(0xFF8A8E93)
        for (offset in floatArrayOf(-0.72f, 0.72f)) {
            ground(-FAR_SIDE, FAR_SIDE, r.s + offset - 0.05f, r.s + offset + 0.05f, steel, lift = 0.15f)
        }
    }

    private fun DrawScope.drawSide(road: RoadSection, side: Side, sn: Float, sf: Float, corner: Junction?, inBand: Boolean) {
        val dir = if (side == Side.RIGHT) 1f else -1f
        val hw = road.halfWidth
        val sm = (sn + sf) / 2f
        val sideRoadHere = corner != null && (if (side == Side.RIGHT) corner.right else corner.left)
        if (sideRoadHere && inBand) return
        val inRail = railNear(sm) != null
        when (road.kind) {
            RoadKind.TOWN -> {
                if (sideRoadHere) {
                    // The pavement turns the corner and runs along the side street.
                    ground(min(dir * hw, dir * FAR_SIDE), max(dir * hw, dir * FAR_SIDE), sn, sf, pal.pavement)
                    return
                }
                // Flat strips (a lifted strip would leave a gap at its edge) with a kerb face drawn on the road edge.
                val kerbEnd = hw + KERB
                ground(span(dir, hw, kerbEnd), spanEnd(dir, hw, kerbEnd), sn, sf, pal.kerb)
                var edge = kerbEnd
                if (road.cycleTrack) {
                    ground(span(dir, edge, edge + CYCLE), spanEnd(dir, edge, edge + CYCLE), sn, sf, pal.cycleTrack)
                    edge += CYCLE
                    ground(span(dir, edge, edge + KERB), spanEnd(dir, edge, edge + KERB), sn, sf, pal.kerb)
                    edge += KERB
                }
                val wallX = edge + WALK
                ground(span(dir, edge, wallX), spanEnd(dir, edge, wallX), sn, sf, pal.pavement)
                wall(dir * hw, 0f, 0.13f, sn, sf, lerp(pal.kerb, Color.Black, 0.12f))
                if (!inRail) drawFacade(dir * wallX, sn, sf)
            }
            RoadKind.RURAL, RoadKind.MOTORWAY -> {
                if (road.kind == RoadKind.MOTORWAY) {
                    if (side == Side.RIGHT) {
                        wall(hw + 3.1f + mergeOut(road, sn), 0.35f, 0.8f, sn, sf, Color(0xFFA9AEB3), xFar = hw + 3.1f + mergeOut(road, sf))
                    } else {
                        ground(-MEDIAN + 0.7f, -0.7f, sn, sf, lerp(pal.verge, pal.gravel, 0.25f))
                        wall(-MEDIAN / 2f, 0.35f, 0.8f, sn, sf, Color(0xFFA9AEB3))
                    }
                }
                if (sideRoadHere || inRail) return
                val outer = if (road.kind == RoadKind.MOTORWAY) hw + 14f else hw + 11f
                if (look.forest) {
                    val cell = floor(sm / 3f).toInt() * 2 + if (side == Side.RIGHT) 1 else 0
                    val top = 10f + 6f * hash(cell)
                    val far = outer + 3f * hash(floor(sm / 40f).toInt() + if (side == Side.RIGHT) 977 else 0)
                    wall(dir * far, 0f, top * 0.8f, sn, sf, pal.forest)
                    wall(dir * far, top * 0.8f, top, sn, sf, pal.forestTop)
                } else {
                    val stretch = floor(sm / 60f).toInt() * 2 + if (side == Side.RIGHT) 1 else 0
                    if (hash(stretch + 31) > 0.45f) {
                        val top = 2.6f + 1.6f * hash(floor(sm / 4f).toInt() * 3 + stretch)
                        wall(dir * (outer + 9f), 0f, top, sn, sf, pal.leaves)
                    }
                }
            }
        }
    }

    private fun span(dir: Float, a: Float, b: Float) = min(dir * a, dir * b)
    private fun spanEnd(dir: Float, a: Float, b: Float) = max(dir * a, dir * b)

    /** House fronts along a town street: one colour and height per house, rows of windows, shop windows below. */
    private fun DrawScope.drawFacade(x: Float, sn: Float, sf: Float) {
        val sm = (sn + sf) / 2f
        val index = floor(sm / HOUSE).toInt() * 2 + if (x > 0) 1 else 0
        val height = 9f + 8f * hash(index)
        val colour = nightShade(look.facades[(hash(index + 101) * look.facades.size).toInt().coerceIn(0, look.facades.size - 1)])
        wall(x, 0f, height, sn, sf, colour)
        // A darker line under the roof.
        wall(x, height - 0.5f, height, sn, sf, lerp(colour, Color.Black, 0.25f))
        if (sn - egoS > 140f) return
        val glass = if (pal.dusk) Color(0xFFE9C46A) else lerp(Color(0xFF34424F), pal.skyTop, 0.25f)
        // Windows: 1.6 m wide every 3 m along the house, one row per floor.
        val period = 3f
        var k = floor(sn / period)
        while (k * period < sf) {
            val a = max(sn, k * period + 0.7f)
            val b = min(sf, k * period + 2.3f)
            if (b > a) {
                var floorY = 3.6f
                while (floorY + 1.5f < height - 0.9f) {
                    wall(x, floorY, floorY + 1.4f, a, b, glass)
                    floorY += 3.1f
                }
                wall(x, 0.5f, 2.6f, a, b, lerp(glass, colour, 0.2f))
            }
            k += 1f
        }
    }

    // ---------------------------------------------------------------- road works, trams, tunnels, roundabouts

    /** What lies on an ordinary stretch of road besides its markings: closed lanes, tram rails, a splitter island. */
    private fun DrawScope.drawExtras(road: RoadSection, sn: Float, sf: Float) {
        val hw = road.halfWidth
        for (wk in drive.works) {
            val a = max(sn, wk.s)
            val b = min(sf, wk.to)
            if (b <= a) continue
            val ea = wk.edge(a, hw)
            val eb = wk.edge(b, hw)
            val dug = lerp(pal.asphalt, pal.gravel, 0.45f)
            if (wk.side == Side.RIGHT) ground(ea, hw, a, b, dug, aFar = eb) else ground(-hw, -ea, a, b, dug, bFar = -eb)
        }
        for (tw in drive.tramways) {
            val a = max(sn, tw.s)
            val b = min(sf, tw.to)
            if (b <= a) continue
            line(tw.x - 0.72f, 0.09f, a, b, RAIL_STEEL)
            line(tw.x + 0.72f, 0.09f, a, b, RAIL_STEEL)
            wall(tw.x, 5.9f, 5.97f, a, b, WIRE)
        }
        for (ring in drive.roundabouts) {
            val s0 = ring.entry - SPLIT
            val a = max(sn, s0)
            val b = min(sf, ring.entry)
            if (b <= a) continue
            // The splitter island between the lanes into and out of the roundabout widens towards the ring.
            val wa = 0.15f + 0.35f * (a - s0) / SPLIT
            val wb = 0.15f + 0.35f * (b - s0) / SPLIT
            ground(-wa, wa, a, b, pal.kerb, lift = 0.12f, aFar = -wb, bFar = wb)
            if (wb > 0.3f) ground(-wa + 0.12f, wa - 0.12f, a, b, islandGreen(), lift = 0.13f, aFar = -wb + 0.12f, bFar = wb - 0.12f)
        }
    }

    private fun islandGreen() = if (pal.snowCover) pal.verge else lerp(pal.verge, pal.leaves, 0.4f)

    private fun tunnelEdge(road: RoadSection, side: Side): Float {
        val hw = road.halfWidth
        val right = when (road.kind) {
            RoadKind.TOWN -> hw
            RoadKind.RURAL -> hw + SHOULDER
            RoadKind.MOTORWAY -> hw + 2.8f
        }
        val left = if (road.kind == RoadKind.MOTORWAY) -0.7f else -right
        return if (side == Side.RIGHT) right else left
    }

    private fun tunnelWall(road: RoadSection, side: Side): Float =
        tunnelEdge(road, side) + if (side == Side.RIGHT) TUNNEL_WALK else -TUNNEL_WALK

    /** Inside a tunnel: a walkway and a tiled wall on each side, the ceiling with its lamps, an emergency phone. */
    private fun DrawScope.drawTunnelSides(road: RoadSection, sn: Float, sf: Float) {
        val el = tunnelEdge(road, Side.LEFT)
        val er = tunnelEdge(road, Side.RIGHT)
        val xl = el - TUNNEL_WALK
        val xr = er + TUNNEL_WALK
        ground(er, xr, sn, sf, TUNNEL_WALKWAY)
        ground(xl, el, sn, sf, TUNNEL_WALKWAY)
        wall(xr, 0f, 4.3f, sn, sf, TUNNEL_TILES)
        wall(xr, 4.3f, TUNNEL_HEIGHT, sn, sf, TUNNEL_UPPER)
        wall(xl, 0f, 4.3f, sn, sf, TUNNEL_TILES)
        wall(xl, 4.3f, TUNNEL_HEIGHT, sn, sf, TUNNEL_UPPER)
        ground(xl, xr, sn, sf, TUNNEL_CEILING, lift = TUNNEL_HEIGHT)
        var k = floor(sn / 7f)
        while (k * 7f < sf) {
            val a = max(sn, k * 7f)
            val b = min(sf, k * 7f + 2.5f)
            if (b > a) {
                ground(xr - 0.9f, xr - 0.35f, a, b, TUNNEL_LAMP, lift = TUNNEL_HEIGHT - 0.05f)
                ground(xl + 0.35f, xl + 0.9f, a, b, TUNNEL_LAMP, lift = TUNNEL_HEIGHT - 0.05f)
            }
            k += 1f
        }
        // An emergency niche with a phone (a green panel and a white sign) every 150 metres on the right.
        k = floor(sn / 150f)
        while (k * 150f < sf) {
            val a = max(sn, k * 150f + 60f)
            val b = min(sf, k * 150f + 61.8f)
            if (b > a) {
                wall(xr - 0.01f, 0.7f, 2.6f, a, b, Color(0xFF1E8E3E))
                wall(xr - 0.02f, 2.0f, 2.35f, max(a, k * 150f + 60.4f), min(b, k * 150f + 61.4f), Color(0xFFF2F2F2))
            }
            k += 1f
        }
    }

    private fun ringTeeth(ring: Roundabout) = ring.entry - 1.2f

    /** The roundabout seen from its entry: the ring, the island in the middle, and the roads leaving it. */
    private fun DrawScope.drawRoundaboutBand(ring: Roundabout, road: RoadSection) {
        val c = ring.s
        val o = ring.outer
        val hw = road.halfWidth
        if (road.kind == RoadKind.TOWN) ground(-(o + 6f), o + 6f, ring.entry, c + o, pal.pavement)
        if (ring.left) ground(-FAR_SIDE, -o + 2f, c - Junction.HALF_WIDTH, c + Junction.HALF_WIDTH, pal.asphalt)
        if (ring.right) ground(o - 2f, FAR_SIDE, c - Junction.HALF_WIDTH, c + Junction.HALF_WIDTH, pal.asphalt)
        ground(-hw, hw, ring.entry - 0.2f, ring.entry + 2f, pal.asphalt)
        ground(-hw, hw, c + o - 2f, c + o + 0.2f, pal.asphalt)
        disc(c, o, 0f, pal.asphalt)
        disc(c, ring.radius, 0.12f, pal.kerb)
        disc(c, ring.radius - 0.5f, 0.13f, islandGreen())
    }

    /** A flat disc on the ground (or lifted a little) around route position [cs] on the centre line. */
    private fun DrawScope.disc(cs: Float, radius: Float, lift: Float, color: Color) {
        path.reset()
        val n = 48
        for (i in 0..n) {
            val a = i * 2f * PI.toFloat() / n
            val x = radius * cos(a)
            val z = max(NEAR, cs + radius * sin(a) - egoS)
            if (i == 0) path.moveTo(sx(x, z), sy(lift, z)) else path.lineTo(sx(x, z), sy(lift, z))
        }
        path.close()
        drawPath(path, fog(color, max(NEAR, cs - radius - egoS)))
    }

    // ---------------------------------------------------------------- sprites

    private class Sprite {
        var z = 0f
        var type = 0
        var x = 0f
        var ref: Any? = null
        var pose: ActorPose? = null
        var variant = 0
    }

    private fun sprite(type: Int, x: Float, z: Float, ref: Any? = null, variant: Int = 0, pose: ActorPose? = null) {
        if (z <= NEAR * 1.6f || z >= VIEW) return
        val s = if (poolUsed < pool.size) pool[poolUsed] else Sprite().also { pool += it }
        poolUsed++
        s.type = type
        s.x = x
        s.z = z
        s.ref = ref
        s.variant = variant
        s.pose = pose
        sprites += s
    }

    private fun clearOfFeatures(s: Float): Boolean =
        drive.junctions.none { abs(s - it.s) < Junction.HALF_WIDTH + PAVEMENT + 1.5f } &&
            drive.rails.none { abs(s - it.s) < RAIL_HALF + 3f } &&
            drive.crossings.none { abs(s - it.s) < CROSSING_HALF + 1f } &&
            drive.tunnels.none { s > it.s - 4f && s < it.to + 1f } &&
            drive.roundabouts.none { abs(s - it.s) < it.outer + 4f }

    private fun signX(post: SignPost): Float {
        post.x?.let { return it }
        val road = drive.roadAt(post.s)
        val off = when (road.kind) {
            RoadKind.TOWN -> KERB + (if (road.cycleTrack) CYCLE + KERB else 0f) + 0.5f
            RoadKind.RURAL -> SHOULDER + 1.0f
            RoadKind.MOTORWAY -> 3.6f
        }
        return if (post.side == Side.RIGHT) road.halfWidth + mergeOut(road, post.s) + off else -(road.halfWidth + off + if (road.kind == RoadKind.MOTORWAY) MEDIAN else 0f)
    }

    private fun collectSprites() {
        sprites.clear()
        poolUsed = 0
        val end = egoS + VIEW
        for (post in drive.signs) if (post.s > egoS && post.s < end) sprite(T_SIGN, signX(post), post.s - egoS, post)
        for (light in drive.lights) {
            val hw = drive.roadAt(light.s).halfWidth
            val x = if (light.side == Side.RIGHT) hw + 0.9f else -hw - 0.9f
            if (light.s > egoS && light.s < end) sprite(T_LIGHT, x, light.s + 0.6f - egoS, light)
            // A second signal across the junction, as at real crossings: it can still be seen while waiting at the line.
            val junction = drive.junctions.firstOrNull { it.s > light.s && it.s - light.s < 15f } ?: continue
            val farS = junction.s + Junction.HALF_WIDTH + 1.2f
            if (farS > egoS && farS < end) sprite(T_LIGHT, x, farS - egoS, light)
        }
        for (r in drive.rails) if (r.s > egoS - 10f && r.s < end && r.barriers) {
            val hw = drive.roadAt(r.s).halfWidth
            sprite(T_BARRIER, hw + 0.9f, r.s - RAIL_HALF - 0.6f - egoS, r, variant = 1)
            sprite(T_BARRIER, -hw - 0.9f, r.s + RAIL_HALF + 0.6f - egoS, r, variant = -1)
        }
        for (j in drive.junctions) {
            if (j.s < egoS - 10f || j.s > end) continue
            val road = drive.roadAt(j.s)
            if (road.kind != RoadKind.TOWN) continue
            val facadeZ = j.s + Junction.HALF_WIDTH + PAVEMENT - egoS
            val wallX = wallX(road)
            if (j.right) sprite(T_FACADE, wallX, facadeZ, j.s, variant = 1)
            if (j.left) sprite(T_FACADE, -wallX, facadeZ, j.s, variant = -1)
        }
        collectFeatures(end)
        collectProps(end)
        for (actor in drive.actors) {
            val pose = timeline.actorPose(actor, time) ?: continue
            if (!isLong(actor, pose)) {
                sprite(T_ACTOR, pose.x, pose.s - egoS, actor, pose = pose)
                continue
            }
            // A long vehicle stays in view while its far end is ahead, even once we are alongside it. Its side is drawn
            // in short pieces, each sorted by its own distance, so a pedestrian beside it is not covered by it.
            val near = nearEnd(actor, pose) - egoS
            val pieces = kotlin.math.ceil(actor.kind.length / SIDE_PIECE).toInt()
            for (k in 0 until pieces) {
                val far = near + min(actor.kind.length, (k + 1) * SIDE_PIECE)
                if (far > NEAR * 1.7f) sprite(T_SIDE, pose.x, max(near + k * SIDE_PIECE, NEAR * 1.7f), actor, variant = k, pose = pose)
            }
            if (near > NEAR * 1.6f) sprite(T_ACTOR, pose.x, near, actor, pose = pose)
        }
    }

    private fun wallX(road: RoadSection) = road.halfWidth + KERB + (if (road.cycleTrack) CYCLE + KERB else 0f) + WALK

    private fun collectProps(end: Float) {
        // Lamps and posts on a fixed grid along the route, trees and houses where a hash of the spot says so.
        var s = ceilTo(egoS + 2f, 5f)
        while (s < end) {
            val road = drive.roadAt(s)
            val hw = road.halfWidth
            val cell = (s / 5f).toInt()
            if (clearOfFeatures(s)) {
                when (road.kind) {
                    RoadKind.TOWN -> {
                        if (cell % 6 == 0) sprite(T_LAMP, hw + KERB + 0.35f, s - egoS, variant = 1)
                        if (cell % 6 == 3) sprite(T_LAMP, -hw - KERB - 0.35f, s - egoS, variant = -1)
                        if (!road.cycleTrack && cell % 4 == 1 && hash(cell) > 0.4f) sprite(T_TREE, hw + 1.6f, s - egoS, variant = 0)
                    }
                    RoadKind.RURAL -> {
                        if (cell % 10 == 0) {
                            sprite(T_POST, hw + SHOULDER + 0.4f, s - egoS)
                            sprite(T_POST, -hw - SHOULDER - 0.4f, s - egoS)
                        }
                        treeAt(cell, s, hw)
                        if (cell % 34 == 17 && hash(cell + 7) > 0.35f) {
                            val side = if (hash(cell + 8) > 0.5f) 1f else -1f
                            sprite(T_HOUSE, side * (hw + 24f + 8f * hash(cell + 9)), s - egoS)
                        }
                    }
                    RoadKind.MOTORWAY -> {
                        val out = mergeOut(road, s)
                        if (cell % 10 == 0) sprite(T_POST, hw + out + 2.6f, s - egoS)
                        treeAt(cell, s, hw + out + 6f)
                    }
                }
            }
            s += 5f
        }
    }

    private fun treeAt(cell: Int, s: Float, hw: Float) {
        val chance = if (look.forest) 0.35f else 0.72f
        for (side in intArrayOf(1, -1)) {
            val key = cell * 2 + if (side > 0) 0 else 1
            if (hash(key + 500) > chance) {
                val x = side * (hw + 3.5f + 5f * hash(key + 900))
                val kind = when {
                    !look.forest -> 0
                    look.birches && hash(key + 1300) > 0.6f -> 2
                    else -> 1
                }
                sprite(T_TREE, x, s + 2.5f * hash(key + 77) - egoS, variant = kind)
            }
        }
    }

    private fun DrawScope.drawSprite(sp: Sprite) {
        when (sp.type) {
            T_SIGN -> drawSign(sp.ref as SignPost, sp.x, sp.z)
            T_LIGHT -> drawTrafficLight(sp.ref as TrafficLight, sp.x, sp.z)
            T_BARRIER -> drawBarrier(sp.ref as RailCrossing, sp.x, sp.z, sp.variant)
            T_FACADE -> drawCrossFacade(sp.ref as Float, sp.x, sp.z, sp.variant)
            T_CONE -> drawCone(sp.x, sp.z)
            T_BOARD -> drawWorksBoard(sp.ref as RoadWorks, sp.x, sp.z, sp.variant)
            T_PORTAL -> drawPortal(sp.ref as Tunnel, sp.z)
            T_MAST -> drawMast(sp.ref as Tramway, sp.x, sp.z)
            T_ISLAND -> drawIsland(sp.z)
            T_SIDE -> drawLongSide(sp.ref as Actor, sp.pose ?: return, sp.variant)
            T_LAMP -> drawLamp(sp.x, sp.z, sp.variant)
            T_TREE -> drawTree(sp.x, sp.z, sp.variant)
            T_POST -> drawPost(sp.x, sp.z)
            T_HOUSE -> drawHouse(sp.x, sp.z)
            T_ACTOR -> drawActor(sp.ref as Actor, sp.pose ?: return, sp.z)
        }
    }

    private fun DrawScope.box(x0: Float, x1: Float, y0: Float, y1: Float, z: Float, color: Color) {
        val l = sx(x0, z)
        val t = sy(y1, z)
        drawRect(fog(color, z), topLeft = Offset(l, t), size = Size(max(1f, sx(x1, z) - l), max(1f, sy(y0, z) - t)))
    }

    private fun DrawScope.drawSign(post: SignPost, x: Float, z: Float) {
        val k = scale(z)
        // Sizes in metres: see signSize.
        var stack = 0f
        for (code in post.codes) stack += signSize(code).second + SIGN_GAP
        var top = SIGN_BOTTOM + stack
        box(x - 0.04f, x + 0.04f, 0f, top - 0.1f, z, Color(0xFF7D8388))
        // Signs reflect our headlights: at night they can be seen about twice as far as unlit things.
        val alpha = if (visibility >= VIEW) 1f - (z / VIEW).coerceIn(0f, 1f) * 0.5f else 1f - fogAmount(if (pal.night) z * 0.55f else z)
        for (code in post.codes) {
            val (wM, hM) = signSize(code)
            val img = signImages[code]
            val l = sx(x - wM / 2f, z)
            val t = sy(top, z)
            val wPx = (wM * k).roundToInt()
            val hPx = (hM * k).roundToInt()
            if (img == null) {
                box(x - wM / 2f, x + wM / 2f, top - hM, top, z, Color(0xFFDDDDDD))
            } else if (wPx >= 1 && hPx >= 1) {
                drawImage(
                    image = img,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(img.width, img.height),
                    dstOffset = IntOffset(l.roundToInt(), t.roundToInt()),
                    dstSize = IntSize(wPx, hPx),
                    alpha = alpha,
                    // The images are much larger than the sign on screen: shrink them smoothly, not blurred.
                    filterQuality = FilterQuality.High,
                )
            }
            top -= hM + SIGN_GAP
        }
    }

    private fun signSize(code: String): Pair<Float, Float> {
        val img = signImages[code] ?: return 0.7f to 0.7f
        val aspect = img.width.toFloat() / img.height.toFloat()
        // A little larger than life, so a sign can be read on a phone from 20-30 m away.
        var hM = if (aspect > 1.6f) 0.8f else 1.05f
        var wM = hM * aspect
        if (wM > 2.1f) {
            wM = 2.1f
            hM = wM / aspect
        }
        return if (code in featuredSigns) wM * FEATURED_SIGN to hM * FEATURED_SIGN else wM to hM
    }

    private fun DrawScope.drawTrafficLight(light: TrafficLight, x: Float, z: Float) {
        val state = timeline.lightState(light, time)
        // Like the signs, a little larger than life so the colour can be read on a phone.
        box(x - 0.07f, x + 0.07f, 0f, 2.3f, z, Color(0xFF3A3D40))
        box(x - 0.36f, x + 0.36f, 2.25f, 4.05f, z, Color(0xFFF2F2F2))
        box(x - 0.29f, x + 0.29f, 2.32f, 3.98f, z, Color(0xFF15171A))
        val k = scale(z)
        val cx = sx(x, z)
        val r = 0.2f * k
        fun lamp(y: Float, on: Boolean, colour: Color) {
            val c = Offset(cx, sy(y, z))
            if (on) {
                drawCircle(colour.copy(alpha = 0.35f), radius = r * 2.2f, center = c)
                drawCircle(colour, radius = r, center = c)
            } else {
                drawCircle(lerp(colour, Color.Black, 0.78f), radius = r, center = c)
            }
        }
        lamp(3.7f, state == LightState.RED || state == LightState.RED_AMBER, Color(0xFFFF3B30))
        lamp(3.15f, state == LightState.AMBER || state == LightState.RED_AMBER, Color(0xFFFFB000))
        lamp(2.6f, state == LightState.GREEN, Color(0xFF34C759))
    }

    private fun DrawScope.drawBarrier(r: RailCrossing, x: Float, z: Float, dir: Int) {
        val down = timeline.barrier(r, time)
        box(x - 0.1f, x + 0.1f, 0f, 1.2f, z, Color(0xFFE8E8E8))
        // Flashing red lights on the post.
        val flashing = timeline.railFlashing(r, time)
        val k = scale(z)
        val phase = frozen || (time * 1.6f) % 1f < 0.5f
        for ((i, offset) in listOf(-0.22f, 0.22f).withIndex()) {
            val on = flashing && (phase == (i == 0))
            val c = Offset(sx(x + offset, z), sy(1.9f, z))
            drawCircle(Color(0xFF1C1C1C), radius = 0.17f * k, center = c)
            drawCircle(if (on) Color(0xFFFF3B30) else Color(0xFF5A1A16), radius = 0.12f * k, center = c)
            if (on) drawCircle(Color(0x55FF3B30), radius = 0.3f * k, center = c)
        }
        box(x - 0.05f, x + 0.05f, 1.2f, 2.2f, z, Color(0xFF3A3D40))
        // The arm swings from upright to across our half of the road.
        val length = drive.roadAt(r.s).halfWidth + 0.6f
        val angle = (1f - down) * 1.45f
        val endX = x - dir * length * kotlin.math.cos(angle)
        val endY = 1.0f + length * sin(angle)
        val segments = 7
        for (i in 0 until segments) {
            val f0 = i.toFloat() / segments
            val f1 = (i + 1f) / segments
            val ax = x + (endX - x) * f0
            val bx = x + (endX - x) * f1
            val ay = 1.0f + (endY - 1.0f) * f0
            val by = 1.0f + (endY - 1.0f) * f1
            drawLine(
                color = if (i % 2 == 0) Color(0xFFE53935) else Color(0xFFF5F5F5),
                start = Offset(sx(ax, z), sy(ay, z)),
                end = Offset(sx(bx, z), sy(by, z)),
                strokeWidth = max(1.5f, 0.11f * k),
            )
        }
    }

    /** Walls that only the street lights reach at night. */
    private fun nightShade(colour: Color): Color = if (pal.night) lerp(colour, Color.Black, 0.6f) else colour

    private fun DrawScope.drawCrossFacade(seed: Float, x: Float, z: Float, dir: Int) {
        val from = x
        val to = dir * FAR_SIDE
        val l = min(sx(from, z), sx(to, z))
        val r = max(sx(from, z), sx(to, z))
        val index = (seed / 7f).toInt() * 2 + if (dir > 0) 1 else 0
        val height = 10f + 7f * hash(index)
        val colour = nightShade(look.facades[(hash(index + 3) * look.facades.size).toInt().coerceIn(0, look.facades.size - 1)])
        val top = sy(height, z)
        val bottom = sy(0f, z)
        drawRect(fog(colour, z), topLeft = Offset(l, top), size = Size(r - l, bottom - top))
        val glass = fog(if (pal.dusk) Color(0xFFE9C46A) else Color(0xFF3B4650), z)
        var y = 3.4f
        while (y + 1.6f < height - 0.6f) {
            drawRect(glass, topLeft = Offset(l, sy(y + 1.5f, z)), size = Size(r - l, sy(y, z) - sy(y + 1.5f, z)))
            y += 3.1f
        }
    }

    private fun DrawScope.drawLamp(x: Float, z: Float, dir: Int) {
        val grey = Color(0xFF5B6168)
        box(x - 0.07f, x + 0.07f, 0f, 7f, z, grey)
        val armEnd = x - dir * 1.6f
        drawLine(fog(grey, z), Offset(sx(x, z), sy(7f, z)), Offset(sx(armEnd, z), sy(7.2f, z)), strokeWidth = max(1f, 0.1f * scale(z)))
        box(min(armEnd, armEnd - dir * 0.5f), max(armEnd, armEnd - dir * 0.5f), 7.0f, 7.25f, z, Color(0xFF3B3F44))
        val bulb = Offset(sx(armEnd, z), sy(6.9f, z))
        if (pal.night) {
            // A warm glow that fades out, with a bright bulb in the middle.
            val r = max(1.4f * scale(z), 3f)
            drawCircle(Brush.radialGradient(listOf(Color(0x99FFD98A), Color(0x00FFD98A)), center = bulb, radius = r), radius = r, center = bulb)
            drawCircle(Color(0xFFFFF1C8), radius = max(0.14f * scale(z), 1f), center = bulb)
        } else if (pal.dusk) drawCircle(Color(0x66FFE7A8), radius = 0.8f * scale(z), center = bulb)
    }

    private fun DrawScope.drawTree(x: Float, z: Float, kind: Int) {
        val k = scale(z)
        when (kind) {
            1 -> { // spruce
                box(x - 0.12f, x + 0.12f, 0f, 1.2f, z, Color(0xFF4A3426))
                val green = fog(pal.forest, z)
                val snow = fog(pal.forestTop, z)
                for (i in 0 until 4) {
                    val base = 0.8f + i * 2.3f
                    val half = 1.9f - i * 0.4f
                    path.reset()
                    path.moveTo(sx(x - half, z), sy(base, z))
                    path.lineTo(sx(x + half, z), sy(base, z))
                    path.lineTo(sx(x, z), sy(base + 3.6f, z))
                    path.close()
                    drawPath(path, if (pal.snowCover && i % 2 == 1) snow else green)
                }
            }
            2 -> { // birch
                box(x - 0.1f, x + 0.1f, 0f, 5.5f, z, nightShade(Color(0xFFEDEBE6)))
                for (i in 1..4) box(x - 0.1f, x + 0.03f, i * 1.1f, i * 1.1f + 0.12f, z, Color(0xFF2B2B2B))
                if (!pal.snowCover) {
                    drawOval(fog(nightShade(Color(0xFF7FA650)), z), topLeft = Offset(sx(x - 1.6f, z), sy(8f, z)), size = Size(3.2f * k, 4f * k))
                }
            }
            else -> { // leafy tree
                box(x - 0.15f, x + 0.15f, 0f, 2.4f, z, Color(0xFF5A4030))
                val crown = nightShade(if (pal.snowCover) Color(0xFF6E6A66) else pal.leaves)
                drawCircle(fog(crown, z), radius = 2.0f * k, center = Offset(sx(x, z), sy(4.2f, z)))
                drawCircle(fog(lerp(crown, Color.White, 0.08f), z), radius = 1.3f * k, center = Offset(sx(x - 0.6f, z), sy(4.9f, z)))
            }
        }
    }

    private fun DrawScope.drawPost(x: Float, z: Float) {
        box(x - 0.06f, x + 0.06f, 0f, 1.0f, z, Color(0xFFF2F2F2))
        box(x - 0.06f, x + 0.06f, 0.75f, 1.0f, z, Color(0xFF1E1E1E))
        box(x - 0.03f, x + 0.03f, 0.82f, 0.93f, z, Color(0xFFFFB000))
    }

    private fun DrawScope.drawHouse(x: Float, z: Float) {
        val half = 4.5f
        box(x - half, x + half, 0f, 4.6f, z, nightShade(look.houseWall))
        box(x - half, x - half + 0.25f, 0f, 4.6f, z, nightShade(look.houseTrim))
        box(x + half - 0.25f, x + half, 0f, 4.6f, z, nightShade(look.houseTrim))
        path.reset()
        path.moveTo(sx(x - half - 0.4f, z), sy(4.6f, z))
        path.lineTo(sx(x + half + 0.4f, z), sy(4.6f, z))
        path.lineTo(sx(x, z), sy(7.4f, z))
        path.close()
        drawPath(path, fog(if (pal.snowCover) Color(0xFFF1F4F6) else look.houseRoof, z))
        for (wx in floatArrayOf(-2.6f, 0f, 2.6f)) box(x + wx - 0.6f, x + wx + 0.6f, 1.6f, 3.0f, z, Color(0xFF39434D))
    }

    /** Cones and boards at road works, tunnel mouths, tram masts and roundabout islands. */
    private fun collectFeatures(end: Float) {
        for (wk in drive.works) {
            if (wk.to < egoS || wk.s > end) continue
            val hw = drive.roadAt(wk.s).halfWidth
            val dir = if (wk.side == Side.RIGHT) 1f else -1f
            var s = wk.s
            while (s <= wk.to + 0.01f) {
                if (s > egoS && s < end) sprite(T_CONE, dir * min(wk.edge(s, hw), hw - 0.2f), s - egoS)
                val taper = s < wk.s + wk.taper || s > wk.to - wk.taper / 2f
                s += if (taper) 2.5f else 6f
            }
            val board = wk.s + wk.taper + 1.5f
            if (board < wk.to && board > egoS && board < end) {
                sprite(T_BOARD, dir * (RoadWorks.INNER + hw) / 2f, board - egoS, wk, variant = dir.toInt())
            }
        }
        for (tn in drive.tunnels) if (tn.s > egoS && tn.s < end) sprite(T_PORTAL, 0f, tn.s - egoS, tn)
        for (tw in drive.tramways) {
            var s = ceilTo(max(tw.s, egoS + 2f), 35f)
            while (s < min(tw.to, end)) {
                val side = if (tw.x >= 0f) 1f else -1f
                sprite(T_MAST, side * (drive.roadAt(s).halfWidth + KERB + 0.9f), s - egoS, tw)
                s += 35f
            }
        }
        for (ring in drive.roundabouts) {
            if (ring.s < egoS || ring.s > end) continue
            sprite(T_ISLAND, 0f, ring.s - egoS, ring)
            val road = drive.roadAt(ring.entry - 1f)
            if (road.kind == RoadKind.TOWN) {
                val z = ring.s + ring.outer + 6f - egoS
                sprite(T_FACADE, ring.outer + 6f, z, ring.s, variant = 1)
                sprite(T_FACADE, -ring.outer - 6f, z, ring.s, variant = -1)
            }
        }
    }

    private fun DrawScope.drawCone(x: Float, z: Float) {
        box(x - 0.24f, x + 0.24f, 0f, 0.07f, z, Color(0xFF1E1E1E))
        path.reset()
        path.moveTo(sx(x - 0.19f, z), sy(0.07f, z))
        path.lineTo(sx(x + 0.19f, z), sy(0.07f, z))
        path.lineTo(sx(x, z), sy(0.95f, z))
        path.close()
        drawPath(path, fog(Color(0xFFF26B1D), z))
        // The white band reflects headlights.
        val band = if (pal.night) Color(0xFFF4F4F4).copy(alpha = 1f - fogAmount(z * 0.55f)) else fog(Color(0xFFF4F4F4), z)
        box(x - 0.085f, x + 0.085f, 0.42f, 0.56f, z, band)
    }

    /** A red and white striped board across the closed lane, with a flashing amber lamp. */
    private fun DrawScope.drawWorksBoard(wk: RoadWorks, x: Float, z: Float, dir: Int) {
        val half = (drive.roadAt(wk.s).halfWidth - RoadWorks.INNER) / 2f - 0.2f
        box(x - half + 0.1f, x - half + 0.18f, 0f, 0.8f, z, Color(0xFF3A3D40))
        box(x + half - 0.18f, x + half - 0.1f, 0f, 0.8f, z, Color(0xFF3A3D40))
        val stripes = 8
        val step = 2f * half / stripes
        for (i in 0 until stripes) {
            val colour = if (i % 2 == 0) Color(0xFFE53935) else Color(0xFFF5F5F5)
            box(x - half + i * step, x - half + (i + 1) * step, 0.8f, 1.15f, z, colour)
        }
        val on = frozen || (time * 1.4f) % 1f < 0.5f
        val c = Offset(sx(x - dir * (half - 0.15f), z), sy(1.32f, z))
        val k = scale(z)
        drawCircle(if (on) Color(0xFFFFB000) else Color(0xFF6B4A00), radius = max(1.5f, 0.12f * k), center = c)
        if (on) drawCircle(Color(0x55FFB000), radius = max(3f, 0.3f * k), center = c)
    }

    /** The tunnel mouth: a hill (or rock) with a concrete frame around the opening. */
    private fun DrawScope.drawPortal(tn: Tunnel, z: Float) {
        val road = drive.roadAt(tn.s + 1f)
        val xl = tunnelWall(road, Side.LEFT)
        val xr = tunnelWall(road, Side.RIGHT)
        val hill = when {
            pal.snowCover -> pal.verge
            look.forest -> pal.forest
            else -> lerp(pal.leaves, Color.Black, 0.3f)
        }
        holePath.reset()
        val outline = floatArrayOf(-95f, 0f, -48f, 7f, -22f, 12f, -7f, 16f, 9f, 17f, 26f, 13f, 52f, 7f, 95f, 0f)
        holePath.moveTo(sx(outline[0], z), sy(outline[1], z))
        var i = 2
        while (i < outline.size) {
            holePath.lineTo(sx(outline[i], z), sy(outline[i + 1], z))
            i += 2
        }
        holePath.close()
        holePath.moveTo(sx(xl, z), sy(0f, z))
        holePath.lineTo(sx(xl, z), sy(TUNNEL_HEIGHT, z))
        holePath.lineTo(sx(xr, z), sy(TUNNEL_HEIGHT, z))
        holePath.lineTo(sx(xr, z), sy(0f, z))
        holePath.close()
        drawPath(holePath, fog(hill, z))
        val frame = Color(0xFF9EA2A7)
        box(xl - 1.1f, xl, 0f, TUNNEL_HEIGHT + 1.1f, z, frame)
        box(xr, xr + 1.1f, 0f, TUNNEL_HEIGHT + 1.1f, z, frame)
        box(xl - 1.1f, xr + 1.1f, TUNNEL_HEIGHT, TUNNEL_HEIGHT + 1.1f, z, frame)
        if (road.kind == RoadKind.MOTORWAY) {
            // The other tube, for the oncoming carriageway.
            val ol = -MEDIAN - road.halfWidth - 2.8f - TUNNEL_WALK
            val or = -MEDIAN + 0.7f + TUNNEL_WALK
            box(ol, or, 0f, TUNNEL_HEIGHT, z, Color(0xFF1C1E21))
            box(ol - 1.1f, or + 1.1f, TUNNEL_HEIGHT, TUNNEL_HEIGHT + 1.1f, z, frame)
            box(ol - 1.1f, ol, 0f, TUNNEL_HEIGHT, z, frame)
        }
    }

    /** A mast at the kerb with an arm holding the tram's contact wire. */
    private fun DrawScope.drawMast(tw: Tramway, x: Float, z: Float) {
        val grey = Color(0xFF4F555C)
        box(x - 0.09f, x + 0.09f, 0f, 6.6f, z, grey)
        drawLine(fog(grey, z), Offset(sx(x, z), sy(6.3f, z)), Offset(sx(tw.x, z), sy(6.1f, z)), strokeWidth = max(1f, 0.06f * scale(z)))
    }

    /** Low bushes and a tree in the middle of a roundabout's island. */
    private fun DrawScope.drawIsland(z: Float) {
        val green = if (pal.snowCover) Color(0xFFE6ECEF) else pal.leaves
        val k = scale(z)
        for (i in -2..2) {
            val c = Offset(sx(i * 1.7f, z), sy(0.6f, z))
            drawCircle(fog(lerp(green, Color.Black, 0.06f * (i + 2)), z), radius = 0.95f * k, center = c)
        }
        drawTree(0.3f, z, if (look.forest) 1 else 0)
    }

    // ---------------------------------------------------------------- road users

    /** A bus, lorry or tram seen from behind or in front: drawn with its side, as it can be beside us. */
    private fun isLong(actor: Actor, pose: ActorPose): Boolean =
        actor.kind.length >= 8f && actor.kind != ActorKind.TRAIN && (pose.facing == Facing.BACK || pose.facing == Facing.FRONT)

    /** The end nearest to us: a pose's `s` is a vehicle's rear, so an oncoming one reaches [ActorKind.length] closer. */
    private fun nearEnd(actor: Actor, pose: ActorPose): Float =
        if (pose.facing == Facing.FRONT) pose.s - actor.kind.length else pose.s

    /** One [SIDE_PIECE]-metre piece ([piece] from the near end) of a long vehicle's side. */
    private fun DrawScope.drawLongSide(actor: Actor, pose: ActorPose, piece: Int) {
        val kind = actor.kind
        val start = nearEnd(actor, pose) - egoS + piece * SIDE_PIECE
        val zNear = max(NEAR, start)
        // Each piece reaches a little into the next, so no seam shows between them.
        val zFar = min(start + SIDE_PIECE + 0.15f, nearEnd(actor, pose) - egoS + kind.length)
        if (zFar <= zNear) return
        // The side facing us.
        val x = if (pose.x > camX - centreAt(zNear)) pose.x - kind.width / 2f else pose.x + kind.width / 2f
        val body = when {
            kind == ActorKind.TRAM && actor.colour == 0 -> look.train
            kind == ActorKind.BUS && actor.colour == 0 -> Color(0xFFE0B032)
            else -> CarColours[actor.colour.mod(CarColours.size)]
        }
        fun quad(y0: Float, y1: Float, colour: Color) {
            path.reset()
            path.moveTo(sx(x, zNear), sy(y0, zNear))
            path.lineTo(sx(x, zNear), sy(y1, zNear))
            path.lineTo(sx(x, zFar), sy(y1, zFar))
            path.lineTo(sx(x, zFar), sy(y0, zFar))
            path.close()
            drawPath(path, fog(colour, zNear))
        }
        quad(0.35f, kind.height * 0.95f, lerp(nightShade(body), Color.Black, 0.18f))
        if (kind != ActorKind.TRUCK) quad(kind.height * 0.5f, kind.height * 0.82f, Color(0xFF26313B))
        if (kind == ActorKind.TRAM) quad(kind.height * 0.4f, kind.height * 0.45f, look.trainStripe)
        quad(0.1f, 0.45f, Color(0xFF1C1E21))
    }

    private fun DrawScope.drawActor(actor: Actor, pose: ActorPose, z: Float) {
        val kind = actor.kind
        val side = pose.facing == Facing.LEFT || pose.facing == Facing.RIGHT
        val half = (if (side) kind.length else kind.width) / 2f
        val l = sx(pose.x - half, z)
        val r = sx(pose.x + half, z)
        val top = sy(kind.height, z)
        val bottom = sy(0f, z)
        if (r < -50f || l > w + 50f) return
        // Soft shadow under everything.
        drawOval(Color(0x33000000), topLeft = Offset(l - (r - l) * 0.04f, bottom - (r - l) * 0.05f), size = Size((r - l) * 1.08f, (r - l) * 0.1f))
        val colour = fog(CarColours[actor.colour.mod(CarColours.size)], z)
        val coat = fog(CoatColours[actor.colour.mod(CoatColours.size)], z)
        when (kind) {
            ActorKind.CAR, ActorKind.VAN, ActorKind.AMBULANCE, ActorKind.BUS, ActorKind.TRUCK, ActorKind.TRACTOR, ActorKind.TRAM -> {
                val body = when (kind) {
                    ActorKind.AMBULANCE -> fog(Color(0xFFF4F4F0), z)
                    ActorKind.BUS -> fog(if (actor.colour == 0) Color(0xFFE0B032) else CarColours[actor.colour.mod(CarColours.size)], z)
                    ActorKind.TRACTOR -> fog(Color(0xFF3E8E41), z)
                    ActorKind.TRAM -> fog(if (actor.colour == 0) look.train else CarColours[actor.colour.mod(CarColours.size)], z)
                    else -> colour
                }
                when (pose.facing) {
                    Facing.BACK -> vehicleBack(kind, l, top, r, bottom, body, pose, actor)
                    Facing.FRONT -> vehicleFront(kind, l, top, r, bottom, body, pose, actor)
                    Facing.LEFT, Facing.RIGHT -> vehicleSide(kind, l, top, r, bottom, body, pose, actor)
                }
                if (kind == ActorKind.AMBULANCE) {
                    val on = (pose.clock * 3f) % 1f < 0.5f
                    val cx = (l + r) / 2f
                    val wpx = r - l
                    drawRect(if (on) Color(0xFF2F6BFF) else Color(0xFF173A8A), Offset(cx - wpx * 0.22f, top - wpx * 0.06f), Size(wpx * 0.18f, wpx * 0.07f))
                    drawRect(if (!on) Color(0xFF2F6BFF) else Color(0xFF173A8A), Offset(cx + wpx * 0.04f, top - wpx * 0.06f), Size(wpx * 0.18f, wpx * 0.07f))
                    if (on) drawCircle(Color(0x442F6BFF), radius = wpx * 0.35f, center = Offset(cx - wpx * 0.13f, top))
                }
                if (kind == ActorKind.TRAM) tramDetails(l, top, r, bottom, pose, z)
                if (actor.beacon) {
                    val on = frozen || (time * 2.2f) % 1f < 0.5f
                    val wpx = r - l
                    val c = Offset((l + r) / 2f, top - wpx * 0.03f)
                    drawRect(if (on) Color(0xFFFFB000) else Color(0xFF7A5200), Offset(c.x - wpx * 0.07f, c.y - wpx * 0.05f), Size(wpx * 0.14f, wpx * 0.07f))
                    if (on) drawCircle(Color(0x55FFB000), radius = max(4f, wpx * 0.3f), center = c)
                }
                if (pal.rain && pose.moving && pose.facing == Facing.BACK) {
                    // Spray thrown up from the wet road behind the wheels.
                    val wpx = r - l
                    drawOval(Color(0x48DCE2E7), topLeft = Offset(l - wpx * 0.12f, bottom - wpx * 0.2f), size = Size(wpx * 1.24f, wpx * 0.26f))
                }
            }
            ActorKind.BIKE -> cyclist(l, top, r, bottom, coat, pose)
            ActorKind.PEDESTRIAN, ActorKind.CHILD -> person(l, top, r, bottom, coat, pose)
            ActorKind.BALL -> {
                // It bounces while it rolls.
                val hop = if (pose.moving) kotlin.math.abs(sin(pose.clock * 8f)) * (r - l) * 0.8f else 0f
                val c = Offset((l + r) / 2f, (top + bottom) / 2f - hop)
                drawCircle(fog(Color(0xFFE53935), z), radius = (r - l) / 2f, center = c)
                drawCircle(fog(Color(0xFFFFFFFF), z), radius = (r - l) / 5f, center = c)
            }
            ActorKind.MOOSE, ActorKind.DEER, ActorKind.REINDEER -> animal(kind, l, top, r, bottom, pose, z)
            ActorKind.TRAIN -> train(l, top, r, bottom, z)
        }
        if (actor.reflector) reflector(l, top, r, bottom, z)
    }

    /** A reflector at hip height: at night it shines in our headlights long before the person can be seen. */
    private fun DrawScope.reflector(l: Float, t: Float, r: Float, b: Float, z: Float) {
        val c = Offset(l + (r - l) * 0.7f, t + (b - t) * 0.52f)
        val radius = max(1.6f, (r - l) * 0.16f)
        val reach = if (pal.night) visibility * 2.4f else VIEW
        val alpha = (1f - ((z - reach * 0.6f) / (reach * 0.4f)).coerceIn(0f, 1f))
        if (alpha <= 0f) return
        if (pal.night) drawCircle(Color.White.copy(alpha = 0.3f * alpha), radius = radius * 3f, center = c)
        drawCircle(Color(0xFFF4F7FA).copy(alpha = alpha), radius = radius, center = c)
    }

    /** The pantograph on the roof and the coloured band along a tram. */
    private fun DrawScope.tramDetails(l: Float, t: Float, r: Float, b: Float, pose: ActorPose, z: Float) {
        val wd = r - l
        val ht = b - t
        val side = pose.facing == Facing.LEFT || pose.facing == Facing.RIGHT
        val band = fog(look.trainStripe, z)
        if (side) {
            rect(l, t + ht * 0.5f, r, t + ht * 0.56f, band)
            // Joints between the tram's sections.
            for (f in floatArrayOf(0.33f, 0.66f)) rect(l + wd * f - wd * 0.004f, t, l + wd * f + wd * 0.004f, b - ht * 0.1f, Color(0xFF2A2C30))
        } else {
            rect(l, t + ht * 0.47f, r, t + ht * 0.53f, band)
        }
        val cx = if (side) l + wd * 0.5f else (l + r) / 2f
        val half = if (side) ht * 0.35f else wd * 0.28f
        val rise = ht * 0.2f
        val dark = Color(0xFF2A2C30)
        val stroke = max(1f, ht * 0.02f)
        drawLine(dark, Offset(cx - half * 0.4f, t), Offset(cx, t - rise), strokeWidth = stroke)
        drawLine(dark, Offset(cx + half * 0.4f, t), Offset(cx, t - rise), strokeWidth = stroke)
        drawLine(dark, Offset(cx - half, t - rise), Offset(cx + half, t - rise), strokeWidth = stroke * 1.4f)
    }

    private fun DrawScope.rect(l: Float, t: Float, r: Float, b: Float, color: Color) {
        if (r > l && b > t) drawRect(color, topLeft = Offset(l, t), size = Size(r - l, b - t))
    }

    private fun DrawScope.vehicleBack(kind: ActorKind, l: Float, t: Float, r: Float, b: Float, body: Color, pose: ActorPose, actor: Actor) {
        val wd = r - l
        val ht = b - t
        val glass = Color(0xFF1E2833)
        val tall = kind != ActorKind.CAR
        rect(l + wd * 0.06f, b - ht * 0.16f, l + wd * 0.22f, b, Color(0xFF151515))
        rect(r - wd * 0.22f, b - ht * 0.16f, r - wd * 0.06f, b, Color(0xFF151515))
        drawRoundRect(body, Offset(l, t + ht * (if (tall) 0.02f else 0.36f)), Size(wd, ht * (if (tall) 0.86f else 0.5f)), CornerRadius(wd * 0.06f))
        if (!tall) {
            path.reset()
            path.moveTo(l + wd * 0.14f, t + ht * 0.4f)
            path.lineTo(l + wd * 0.24f, t)
            path.lineTo(r - wd * 0.24f, t)
            path.lineTo(r - wd * 0.14f, t + ht * 0.4f)
            path.close()
            drawPath(path, body)
            path.reset()
            path.moveTo(l + wd * 0.19f, t + ht * 0.38f)
            path.lineTo(l + wd * 0.27f, t + ht * 0.07f)
            path.lineTo(r - wd * 0.27f, t + ht * 0.07f)
            path.lineTo(r - wd * 0.19f, t + ht * 0.38f)
            path.close()
            drawPath(path, glass)
        } else {
            rect(l + wd * 0.1f, t + ht * 0.08f, r - wd * 0.1f, t + ht * 0.36f, glass)
        }
        val lampTop = t + ht * (if (tall) 0.62f else 0.46f)
        val lampH = ht * 0.1f
        // In the dark, rain or fog the rear lights are on all the time; the brake lights are brighter still.
        val red = when {
            pose.braking -> Color(0xFFFF2D2D)
            pal.lampsLit -> Color(0xFFE03A2C)
            else -> Color(0xFF9E1B1B)
        }
        rect(l + wd * 0.03f, lampTop, l + wd * 0.2f, lampTop + lampH, red)
        rect(r - wd * 0.2f, lampTop, r - wd * 0.03f, lampTop + lampH, red)
        if (pose.braking || pal.lampsLit) {
            val glow = if (pal.night) Color(0x55FF2D2D) else Color(0x33FF2D2D)
            val radius = wd * (if (pal.night) 0.2f else 0.12f)
            drawCircle(glow, radius = radius, center = Offset(l + wd * 0.11f, lampTop + lampH / 2f))
            drawCircle(glow, radius = radius, center = Offset(r - wd * 0.11f, lampTop + lampH / 2f))
        }
        if (pal.fogLamps) {
            // The rear fog light: one bright lamp low on the driver's side.
            val c = Offset(l + wd * 0.26f, b - ht * 0.24f)
            drawCircle(Color(0x66FF2D2D), radius = wd * 0.13f, center = c)
            drawCircle(Color(0xFFFF4A3A), radius = wd * 0.045f, center = c)
        }
        blinker(actor, pose, l + wd * 0.11f, r - wd * 0.11f, lampTop + lampH / 2f, wd)
        rect(l + wd * 0.38f, t + ht * 0.66f, r - wd * 0.38f, t + ht * 0.76f, Color(0xFFF2F2F2))
        rect(l, t + ht * 0.8f, r, t + ht * 0.88f, Color(0xFF202225))
    }

    private fun DrawScope.vehicleFront(kind: ActorKind, l: Float, t: Float, r: Float, b: Float, body: Color, pose: ActorPose, actor: Actor) {
        val wd = r - l
        val ht = b - t
        val tall = kind != ActorKind.CAR
        rect(l + wd * 0.06f, b - ht * 0.16f, l + wd * 0.22f, b, Color(0xFF151515))
        rect(r - wd * 0.22f, b - ht * 0.16f, r - wd * 0.06f, b, Color(0xFF151515))
        drawRoundRect(body, Offset(l, t + ht * (if (tall) 0.02f else 0.36f)), Size(wd, ht * (if (tall) 0.86f else 0.5f)), CornerRadius(wd * 0.06f))
        if (!tall) {
            path.reset()
            path.moveTo(l + wd * 0.12f, t + ht * 0.4f)
            path.lineTo(l + wd * 0.25f, t)
            path.lineTo(r - wd * 0.25f, t)
            path.lineTo(r - wd * 0.12f, t + ht * 0.4f)
            path.close()
            drawPath(path, body)
        }
        val glassTop = t + ht * (if (tall) 0.08f else 0.05f)
        val glassBottom = t + ht * (if (tall) 0.42f else 0.38f)
        rect(l + wd * 0.17f, glassTop, r - wd * 0.17f, glassBottom, Color(0xFF2A3A48))
        val lampY = t + ht * (if (tall) 0.62f else 0.5f)
        val lit = pal.dusk || pal.lampsLit
        val head = if (lit || kind == ActorKind.AMBULANCE) Color(0xFFFFF6D0) else Color(0xFFE8E4D2)
        rect(l + wd * 0.04f, lampY, l + wd * 0.22f, lampY + ht * 0.08f, head)
        rect(r - wd * 0.22f, lampY, r - wd * 0.04f, lampY + ht * 0.08f, head)
        if (lit) {
            // At night oncoming headlights dazzle: a soft glare around each lamp.
            for (cx in floatArrayOf(l + wd * 0.13f, r - wd * 0.13f)) {
                val c = Offset(cx, lampY + ht * 0.04f)
                // Far away at night the lamps still shine as bright points.
                val radius = if (pal.night) max(wd * 0.4f, w * 0.008f) else wd * 0.24f
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x99FFF6D0), Color(0x00FFF6D0)), center = c, radius = radius),
                    radius = radius,
                    center = c,
                )
            }
        }
        blinker(actor, pose, l + wd * 0.13f, r - wd * 0.13f, lampY + ht * 0.04f, wd, mirrored = true)
        rect(l + wd * 0.3f, lampY, r - wd * 0.3f, lampY + ht * 0.12f, Color(0xFF2A2C30))
        rect(l, t + ht * 0.8f, r, t + ht * 0.88f, Color(0xFF202225))
    }

    private fun DrawScope.vehicleSide(kind: ActorKind, l: Float, t: Float, r: Float, b: Float, body: Color, pose: ActorPose, actor: Actor) {
        val wd = r - l
        val ht = b - t
        val toRight = pose.facing == Facing.RIGHT
        fun fx(f: Float) = if (toRight) l + wd * f else r - wd * f
        val glass = Color(0xFF2A3A48)
        val wheelR = ht * (if (kind == ActorKind.TRACTOR) 0.3f else 0.17f)
        when (kind) {
            ActorKind.CAR -> {
                rect(l, t + ht * 0.42f, r, b - ht * 0.14f, body)
                path.reset()
                path.moveTo(fx(0.18f), t + ht * 0.44f)
                path.lineTo(fx(0.3f), t)
                path.lineTo(fx(0.7f), t)
                path.lineTo(fx(0.84f), t + ht * 0.44f)
                path.close()
                drawPath(path, body)
                path.reset()
                path.moveTo(fx(0.24f), t + ht * 0.42f)
                path.lineTo(fx(0.33f), t + ht * 0.08f)
                path.lineTo(fx(0.67f), t + ht * 0.08f)
                path.lineTo(fx(0.78f), t + ht * 0.42f)
                path.close()
                drawPath(path, glass)
                drawLine(body, Offset(fx(0.5f), t + ht * 0.06f), Offset(fx(0.5f), t + ht * 0.44f), strokeWidth = max(1f, wd * 0.015f))
            }
            ActorKind.BUS, ActorKind.TRUCK, ActorKind.VAN, ActorKind.AMBULANCE, ActorKind.TRAM -> {
                rect(l, t, r, b - ht * 0.1f, body)
                if (kind == ActorKind.BUS || kind == ActorKind.TRAM) {
                    rect(l + wd * 0.04f, t + ht * 0.12f, r - wd * 0.04f, t + ht * 0.45f, glass)
                } else {
                    rect(fx(0.82f).coerceAtMost(fx(0.97f)), t + ht * 0.12f, fx(0.82f).coerceAtLeast(fx(0.97f)), t + ht * 0.4f, glass)
                }
                if (kind == ActorKind.AMBULANCE) rect(l, t + ht * 0.55f, r, t + ht * 0.66f, Color(0xFF2E7D32))
            }
            ActorKind.TRACTOR -> {
                rect(l + wd * 0.1f, t + ht * 0.35f, r - wd * 0.05f, b - ht * 0.3f, body)
                rect(fx(0.15f).coerceAtMost(fx(0.5f)), t, fx(0.15f).coerceAtLeast(fx(0.5f)), t + ht * 0.4f, glass)
            }
            else -> Unit
        }
        val back = if (kind == ActorKind.BUS) 0.16f else 0.2f
        val front = if (kind == ActorKind.BUS) 0.84f else 0.8f
        for (f in floatArrayOf(back, front)) {
            val radius = if (kind == ActorKind.TRACTOR && f == back) wheelR else min(wheelR, ht * 0.2f)
            val c = Offset(fx(f), b - radius)
            drawCircle(Color(0xFF151515), radius = radius, center = c)
            drawCircle(Color(0xFF8C9096), radius = radius * 0.45f, center = c)
        }
        val head = if (pal.dusk) Color(0xFFFFF6D0) else Color(0xFFE8E4D2)
        rect(fx(0.97f).coerceAtMost(fx(1f)), t + ht * 0.5f, fx(0.97f).coerceAtLeast(fx(1f)), t + ht * 0.6f, head)
        rect(fx(0f).coerceAtMost(fx(0.03f)), t + ht * 0.5f, fx(0f).coerceAtLeast(fx(0.03f)), t + ht * 0.6f, Color(0xFFB71C1C))
        blinker(actor, pose, fx(0.99f), fx(0.99f), t + ht * 0.55f, wd * 0.3f)
    }

    private fun DrawScope.blinker(actor: Actor, pose: ActorPose, leftX: Float, rightX: Float, y: Float, width: Float, mirrored: Boolean = false) {
        val side = actor.blink ?: return
        // A driver indicates while waiting and moving off or turning, then switches it off.
        val waiting = actor.steps.takeWhile { it.to == null }.fold(0f) { sum, step -> sum + step.seconds }
        if (pose.clock - waiting > BLINK_SECONDS) return
        if (!frozen && (time * 1.5f) % 1f > 0.5f) return
        // From behind, its left is on our left; from the front it is mirrored.
        val onLeft = (side == Side.LEFT) != mirrored
        val x = if (onLeft) leftX else rightX
        drawCircle(Color(0x55FFA000), radius = max(4f, width * 0.09f), center = Offset(x, y))
        drawCircle(Color(0xFFFFA000), radius = max(2f, width * 0.05f), center = Offset(x, y))
    }

    private fun DrawScope.person(l: Float, t: Float, r: Float, b: Float, coat: Color, pose: ActorPose) {
        val wd = r - l
        val ht = b - t
        val cx = (l + r) / 2f
        val swing = if (pose.moving) sin(pose.clock * 9f) * wd * 0.35f else 0f
        val legs = Color(0xFF2B2F3A)
        val stroke = max(1.5f, wd * 0.22f)
        drawLine(legs, Offset(cx, t + ht * 0.55f), Offset(cx - swing, b), strokeWidth = stroke)
        drawLine(legs, Offset(cx, t + ht * 0.55f), Offset(cx + swing, b), strokeWidth = stroke)
        drawRoundRect(coat, Offset(l + wd * 0.15f, t + ht * 0.17f), Size(wd * 0.7f, ht * 0.42f), CornerRadius(wd * 0.2f))
        drawLine(coat, Offset(cx, t + ht * 0.22f), Offset(cx + swing * 0.8f, t + ht * 0.52f), strokeWidth = stroke * 0.8f)
        drawCircle(Color(0xFFE5B89A), radius = wd * 0.27f, center = Offset(cx, t + ht * 0.09f))
        drawCircle(Color(0xFF4A3426), radius = wd * 0.27f, center = Offset(cx, t + ht * 0.06f))
    }

    private fun DrawScope.cyclist(l: Float, t: Float, r: Float, b: Float, coat: Color, pose: ActorPose) {
        val wd = r - l
        val ht = b - t
        val dark = Color(0xFF222222)
        if (pose.facing == Facing.LEFT || pose.facing == Facing.RIGHT) {
            val wheel = ht * 0.2f
            val back = Offset(l + wheel, b - wheel)
            val front = Offset(r - wheel, b - wheel)
            drawCircle(dark, radius = wheel, center = back, style = Stroke(max(1f, wheel * 0.18f)))
            drawCircle(dark, radius = wheel, center = front, style = Stroke(max(1f, wheel * 0.18f)))
            val seat = Offset((l + r) / 2f - wd * 0.08f, b - ht * 0.48f)
            drawLine(Color(0xFF1565C0), back, seat, strokeWidth = max(1f, wheel * 0.2f))
            drawLine(Color(0xFF1565C0), seat, front, strokeWidth = max(1f, wheel * 0.2f))
            drawRoundRect(coat, Offset(seat.x - wd * 0.08f, t + ht * 0.14f), Size(wd * 0.22f, ht * 0.38f), CornerRadius(wd * 0.06f))
            drawCircle(Color(0xFFE5B89A), radius = ht * 0.07f, center = Offset(seat.x + wd * 0.04f, t + ht * 0.08f))
            drawCircle(Color(0xFFF2F2F2), radius = ht * 0.07f, center = Offset(seat.x + wd * 0.04f, t + ht * 0.05f))
        } else {
            val cx = (l + r) / 2f
            drawLine(dark, Offset(cx, b - ht * 0.42f), Offset(cx, b), strokeWidth = max(1.5f, wd * 0.12f))
            rect(l + wd * 0.1f, b - ht * 0.46f, r - wd * 0.1f, b - ht * 0.42f, dark)
            drawRoundRect(coat, Offset(l + wd * 0.12f, t + ht * 0.14f), Size(wd * 0.76f, ht * 0.4f), CornerRadius(wd * 0.25f))
            val pedal = sin(pose.clock * 7f) * ht * 0.06f
            drawLine(Color(0xFF2B2F3A), Offset(cx - wd * 0.15f, t + ht * 0.52f), Offset(cx - wd * 0.15f, b - ht * 0.25f + pedal), strokeWidth = max(1.5f, wd * 0.14f))
            drawLine(Color(0xFF2B2F3A), Offset(cx + wd * 0.15f, t + ht * 0.52f), Offset(cx + wd * 0.15f, b - ht * 0.25f - pedal), strokeWidth = max(1.5f, wd * 0.14f))
            drawCircle(Color(0xFFF2F2F2), radius = wd * 0.26f, center = Offset(cx, t + ht * 0.08f))
            if (pose.facing == Facing.FRONT && (pal.dusk || pal.lampsLit)) {
                // The front lamp of an oncoming cyclist.
                val lamp = Offset(cx, b - ht * 0.45f)
                if (pal.night) drawCircle(Color(0x77FFF6D0), radius = max(w * 0.007f, wd * 0.5f), center = lamp)
                drawCircle(Color(0xFFFFF6D0), radius = max(w * 0.0025f, wd * 0.09f), center = lamp)
            } else if (pal.dusk || pal.snowCover || pal.lampsLit) {
                drawCircle(Color(0xFFFF3B30), radius = max(1.5f, wd * 0.07f), center = Offset(cx, b - ht * 0.5f))
            }
        }
    }

    private fun DrawScope.animal(kind: ActorKind, l: Float, t: Float, r: Float, b: Float, pose: ActorPose, z: Float) {
        val wd = r - l
        val ht = b - t
        val fur = fog(
            when (kind) {
                ActorKind.MOOSE -> Color(0xFF3E2A1E)
                ActorKind.REINDEER -> Color(0xFF8A7B6B)
                else -> Color(0xFF9A6A43)
            },
            z,
        )
        val sideways = pose.facing == Facing.LEFT || pose.facing == Facing.RIGHT
        val stroke = max(1.5f, (if (sideways) wd * 0.045f else wd * 0.18f))
        if (!sideways) {
            val cx = (l + r) / 2f
            drawOval(fur, Offset(l, t + ht * 0.25f), Size(wd, ht * 0.38f))
            drawLine(fur, Offset(cx - wd * 0.25f, t + ht * 0.55f), Offset(cx - wd * 0.25f, b), strokeWidth = stroke)
            drawLine(fur, Offset(cx + wd * 0.25f, t + ht * 0.55f), Offset(cx + wd * 0.25f, b), strokeWidth = stroke)
            drawOval(fur, Offset(cx - wd * 0.3f, t), Size(wd * 0.6f, ht * 0.3f))
            if (kind != ActorKind.DEER) {
                val antler = fog(Color(0xFFCDB89A), z)
                drawLine(antler, Offset(cx - wd * 0.15f, t + ht * 0.04f), Offset(cx - wd * 0.75f, t - ht * 0.16f), strokeWidth = stroke * 0.5f)
                drawLine(antler, Offset(cx + wd * 0.15f, t + ht * 0.04f), Offset(cx + wd * 0.75f, t - ht * 0.16f), strokeWidth = stroke * 0.5f)
            }
            return
        }
        val toRight = pose.facing == Facing.RIGHT
        fun fx(f: Float) = if (toRight) l + wd * f else r - wd * f
        fun oval(f0: Float, f1: Float, top: Float, bottom: Float, c: Color = fur) {
            val a = fx(f0)
            val e = fx(f1)
            drawOval(c, Offset(min(a, e), top), Size(abs(e - a), bottom - top))
        }
        val step = if (pose.moving) sin(pose.clock * 8f) * wd * 0.05f else 0f
        val bodyTop = t + ht * 0.32f
        val bodyBottom = t + ht * 0.62f
        for ((i, f) in floatArrayOf(0.2f, 0.28f, 0.68f, 0.76f).withIndex()) {
            val swing = if (i % 2 == 0) step else -step
            drawLine(fur, Offset(fx(f), bodyBottom - ht * 0.05f), Offset(fx(f) + swing, b), strokeWidth = stroke * 1.3f)
        }
        oval(0.08f, 0.84f, bodyTop, bodyBottom)
        // The neck leans forward (short and thick on a moose) and the head is long, pointing forward and down.
        val neck = stroke * if (kind == ActorKind.MOOSE) 4.2f else 3f
        drawLine(fur, Offset(fx(0.72f), bodyTop + ht * 0.1f), Offset(fx(0.85f), t + ht * 0.2f), strokeWidth = neck, cap = StrokeCap.Round)
        oval(0.8f, 1.0f, t + ht * 0.13f, t + ht * 0.27f)
        drawLine(fur, Offset(fx(0.83f), t + ht * 0.16f), Offset(fx(0.79f), t + ht * 0.06f), strokeWidth = stroke)
        if (kind == ActorKind.DEER) oval(0.05f, 0.14f, bodyTop + ht * 0.02f, bodyTop + ht * 0.16f, fog(Color(0xFFF1E6D6), z))
        if (kind != ActorKind.DEER) {
            val antler = fog(Color(0xFFCDB89A), z)
            drawLine(antler, Offset(fx(0.84f), t + ht * 0.14f), Offset(fx(0.78f), t - ht * 0.04f), strokeWidth = stroke)
            drawLine(antler, Offset(fx(0.86f), t + ht * 0.14f), Offset(fx(0.94f), t - ht * 0.05f), strokeWidth = stroke)
            if (kind == ActorKind.MOOSE) oval(0.74f, 0.88f, t - ht * 0.08f, t - ht * 0.01f, antler)
        }
    }

    private fun DrawScope.train(l: Float, t: Float, r: Float, b: Float, z: Float) {
        val wd = r - l
        val ht = b - t
        val cars = 3
        val gap = wd * 0.012f
        val carW = (wd - gap * (cars - 1)) / cars
        val body = fog(look.train, z)
        val stripe = fog(look.trainStripe, z)
        val glass = fog(Color(0xFF2A3A48), z)
        for (i in 0 until cars) {
            val cl = l + i * (carW + gap)
            drawRoundRect(body, Offset(cl, t), Size(carW, ht * 0.85f), CornerRadius(carW * 0.03f))
            rect(cl, t + ht * 0.6f, cl + carW, t + ht * 0.68f, stripe)
            var wx = cl + carW * 0.05f
            while (wx + carW * 0.06f < cl + carW * 0.95f) {
                rect(wx, t + ht * 0.2f, wx + carW * 0.06f, t + ht * 0.45f, glass)
                wx += carW * 0.09f
            }
            rect(cl + carW * 0.04f, b - ht * 0.15f, cl + carW * 0.96f, b - ht * 0.05f, Color(0xFF26282B))
        }
    }

    // ---------------------------------------------------------------- weather and the car itself

    private fun DrawScope.drawSnowfall() {
        // Flakes in a box around the car stream outwards as the car moves through them.
        for (i in 0 until 140) {
            val depth = 28f
            val zf = ((hash(i * 3 + 1) * depth - egoS * 0.9f - time * 1.2f) % depth + depth) % depth + 1.2f
            val xw = (hash(i * 3 + 2) - 0.5f) * 14f
            val fall = ((hash(i * 3 + 3) * 5f - time * (0.6f + hash(i) * 0.6f)) % 5f + 5f) % 5f
            val px = w / 2f + (xw + sin(time * 0.8f + i) * 0.2f) * focal / zf
            val py = horizon + (CAM_HEIGHT - fall) * focal / zf
            // Flakes right in front of the windscreen would be big blobs: keep them small.
            val rad = (0.035f * focal / zf).coerceIn(1f, w * 0.006f)
            if (px in 0f..w && py in 0f..h) drawCircle(Color(0xCCFFFFFF), radius = rad, center = Offset(px, py))
        }
    }

    private fun DrawScope.drawRain(speed: Float) {
        // Streaks fall fast and, as the car drives, stream outwards from the middle of the view.
        val spread = 0.15f + min(0.6f, speed / 35f)
        val colour = Color(0x5ADDE6EE)
        val stroke = max(1f, w * 0.0014f)
        for (i in 0 until 170) {
            val x0 = hash(i * 7 + 1) * w
            val period = 0.45f + hash(i * 7 + 2) * 0.35f
            val phase = (hash(i * 7 + 3) + time / period) % 1f
            val y = phase * h * 1.1f - h * 0.05f
            val length = h * (0.035f + 0.03f * hash(i * 7 + 4))
            val x = x0 + (x0 - w / 2f) * phase * spread
            drawLine(colour, Offset(x, y), Offset(x + (x - w / 2f) * 0.025f, y + length), strokeWidth = stroke)
        }
    }

    private fun DrawScope.drawWipers() {
        // A sweep up and back every 2.2 seconds; at rest (and in a still frame) they lie hidden below the windscreen.
        if (frozen) return
        val phase = (time % 2.2f) / 0.9f
        if (phase >= 1f) return
        val angle = 0.12f + 1.9f * sin(phase * PI.toFloat())
        val blade = Color(0xFF101215)
        for (pivotX in floatArrayOf(w * 0.2f, w * 0.6f)) {
            val pivot = Offset(pivotX, h * 0.95f)
            val length = h * 0.92f
            val tip = Offset(pivot.x + length * cos(angle), pivot.y - length * sin(angle))
            drawLine(blade, pivot, tip, strokeWidth = h * 0.012f, cap = StrokeCap.Round)
        }
    }

    /** Our own headlights: the middle of the road ahead is lit, the edges of the view stay dark. */
    private fun DrawScope.drawNightVignette() {
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color.Transparent, Color(0x9A000000)),
                center = Offset(w / 2f, h * 0.68f),
                radius = w * 0.72f,
            ),
        )
    }

    private fun DrawScope.drawDashboard() {
        val top = h * 0.865f
        path.reset()
        path.moveTo(0f, h)
        path.lineTo(0f, top + h * 0.02f)
        path.cubicTo(w * 0.3f, top - h * 0.035f, w * 0.7f, top - h * 0.035f, w, top + h * 0.02f)
        path.lineTo(w, h)
        path.close()
        drawPath(path, Color(0xFF16191D))
        drawPath(path, Color(0x22FFFFFF), style = Stroke(width = h * 0.006f))
        // Steering wheel on the left, as in a Nordic car.
        drawCircle(
            color = Color(0xFF0C0E11),
            radius = h * 0.24f,
            center = Offset(w * 0.3f, h * 1.1f),
            style = Stroke(width = h * 0.045f),
        )
        // Rear-view mirror.
        drawRoundRect(Color(0xFF1A1D21), Offset(w * 0.41f, -h * 0.02f), Size(w * 0.18f, h * 0.085f), CornerRadius(h * 0.03f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(lerp(pal.skyBottom, Color.Black, 0.35f), lerp(pal.asphalt, Color.Black, 0.3f)), startY = 0f, endY = h * 0.06f),
            topLeft = Offset(w * 0.42f, -h * 0.005f),
            size = Size(w * 0.16f, h * 0.06f),
            cornerRadius = CornerRadius(h * 0.022f),
        )
    }

    companion object {
        private const val VIEW = 320f
        private const val NEAR = 0.9f
        private const val CAM_HEIGHT = 1.25f
        private const val FAR_SIDE = 90f
        private const val PAVEMENT = 3.2f
        private const val KERB = 0.25f
        private const val CYCLE = 2.0f
        private const val WALK = 3.0f
        private const val HOUSE = 16f
        private const val SHOULDER = 0.7f
        private const val MEDIAN = 4.0f
        private const val CROSSING_HALF = 2.0f
        private const val RAIL_HALF = 2.5f
        private const val TEETH = 0.65f
        private const val STOP_LINE = 0.45f
        private const val SIGN_BOTTOM = 1.7f
        private const val TAPER = 70f
        private const val BLINK_SECONDS = 4.5f
        private const val SIGN_GAP = 0.06f
        private const val HIGH_BEAM = 210f
        private const val LIT_STREET = 150f
        private const val SPLIT = 14f
        private const val TUNNEL_WALK = 1.0f
        private const val TUNNEL_HEIGHT = 5.6f
        private const val TUNNEL_REACH = 180f
        private val TUNNEL_AIR = Color(0xFF26292D)
        private val TUNNEL_TILES = Color(0xFFC3C6C9)
        private val TUNNEL_UPPER = Color(0xFF5A5E63)
        private val TUNNEL_CEILING = Color(0xFF3A3D42)
        private val TUNNEL_WALKWAY = Color(0xFF8C8F94)
        private val TUNNEL_LAMP = Color(0xFFFFE7A6)
        private val RAIL_STEEL = Color(0xFF9A9EA3)
        private val WIRE = Color(0xFF26292C)

        private const val T_SIGN = 1
        private const val FEATURED_SIGN = 1.6f
        private const val T_LIGHT = 2
        private const val T_BARRIER = 3
        private const val T_FACADE = 4
        private const val T_LAMP = 5
        private const val T_TREE = 6
        private const val T_POST = 7
        private const val T_HOUSE = 8
        private const val T_ACTOR = 9
        private const val T_CONE = 10
        private const val T_BOARD = 11
        private const val T_PORTAL = 12
        private const val T_MAST = 13
        private const val T_ISLAND = 14
        private const val T_SIDE = 15
        private const val SIDE_PIECE = 3f

        private fun ceilTo(value: Float, step: Float) = kotlin.math.ceil(value / step) * step

        /** A stable pseudo-random number in 0..1 for an integer: the same spot always gets the same tree. */
        fun hash(i: Int): Float {
            var x = i * 374761393 + 668265263
            x = (x xor (x ushr 13)) * 1274126177
            x = x xor (x ushr 16)
            return (x and 0xFFFFFF) / 16777215f
        }
    }
}
