package com.drivetheory.app.ui.drive

import androidx.compose.ui.graphics.Color
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Weather

/** What makes a drive look like its country: line colours, houses, forest or open fields, trains. */
data class CountryLook(
    /** The line between the two directions of traffic: yellow in Finland and Norway, white in Sweden, Denmark, Germany and France. */
    val centreLine: Color,
    val facades: List<Color>,
    val houseWall: Color,
    val houseTrim: Color,
    val houseRoof: Color,
    /** Sweden and Finland: spruce forest along country roads. Denmark and Germany: open fields and hedgerows. */
    val forest: Boolean,
    val birches: Boolean,
    val train: Color,
    val trainStripe: Color,
) {
    companion object {
        fun of(country: Country): CountryLook = when (country) {
            Country.SE -> CountryLook(
                centreLine = Color(0xFFF4F4F0),
                facades = listOf(Color(0xFFD9B26F), Color(0xFFB9643C), Color(0xFFE6D8B8), Color(0xFF9FA98E), Color(0xFFCF8C5A)),
                houseWall = Color(0xFF8E2B1F), houseTrim = Color(0xFFF2F0EA), houseRoof = Color(0xFF3B3B3D),
                forest = true, birches = false,
                train = Color(0xFFE9E7E2), trainStripe = Color(0xFF1E4E9A),
            )
            Country.DK -> CountryLook(
                centreLine = Color(0xFFF4F4F0),
                facades = listOf(Color(0xFFB5553C), Color(0xFFE2C07A), Color(0xFFEDE6D6), Color(0xFF8F4A3A), Color(0xFFD7A96B)),
                houseWall = Color(0xFFF1E6C8), houseTrim = Color(0xFFFFFFFF), houseRoof = Color(0xFFA8432C),
                forest = false, birches = false,
                train = Color(0xFFE7E5E0), trainStripe = Color(0xFFB3202A),
            )
            Country.FI -> CountryLook(
                centreLine = Color(0xFFF2C230),
                facades = listOf(Color(0xFFE8D69A), Color(0xFFF1EEE6), Color(0xFFB9C2C7), Color(0xFFD99D6C), Color(0xFFC8B79A)),
                houseWall = Color(0xFFE3B341), houseTrim = Color(0xFFF7F5EF), houseRoof = Color(0xFF4A4A4E),
                forest = true, birches = true,
                train = Color(0xFFEDEDED), trainStripe = Color(0xFF2E9E46),
            )
            Country.DE -> CountryLook(
                centreLine = Color(0xFFF4F4F0),
                facades = listOf(Color(0xFFEDE3CF), Color(0xFFB4533E), Color(0xFFD9CBA8), Color(0xFFA9B3B8), Color(0xFFE3B98A)),
                houseWall = Color(0xFFF3EFE6), houseTrim = Color(0xFF6B4A33), houseRoof = Color(0xFF9B3A2A),
                forest = false, birches = false,
                train = Color(0xFFD8131E), trainStripe = Color(0xFFEDEDED),
            )
            Country.NO -> CountryLook(
                centreLine = Color(0xFFF2C230),
                facades = listOf(Color(0xFFF1EEE6), Color(0xFFB0472F), Color(0xFFE6D8B0), Color(0xFF8DA3B0), Color(0xFFD9A15E)),
                houseWall = Color(0xFF9E2F22), houseTrim = Color(0xFFF7F5EF), houseRoof = Color(0xFF2F3033),
                forest = true, birches = true,
                train = Color(0xFFD8D9DB), trainStripe = Color(0xFFB3202A),
            )
            Country.FR -> CountryLook(
                centreLine = Color(0xFFF4F4F0),
                facades = listOf(Color(0xFFEDE4D3), Color(0xFFD9C7A6), Color(0xFFF2EEE6), Color(0xFFC9B593), Color(0xFFE4D2B5)),
                houseWall = Color(0xFFEFE6D6), houseTrim = Color(0xFF5B6F86), houseRoof = Color(0xFFB4573A),
                forest = false, birches = false,
                train = Color(0xFFE4E5E8), trainStripe = Color(0xFF0B3D91),
            )
        }
    }
}

/** The light and the ground for a kind of weather. */
data class ScenePalette(
    val skyTop: Color,
    val skyBottom: Color,
    val distant: Color,
    val verge: Color,
    val asphalt: Color,
    val gravel: Color,
    val pavement: Color,
    val kerb: Color,
    val cycleTrack: Color,
    val marking: Color,
    val forest: Color,
    val forestTop: Color,
    val leaves: Color,
    val snowCover: Boolean,
    /** Street lamps and windows are lit, and oncoming headlights glow. */
    val dusk: Boolean,
    /** Dark beyond our headlights (see [visibility]), with stars in the sky. */
    val night: Boolean = false,
    /** Rain streaks, wipers and spray behind other vehicles. */
    val rain: Boolean = false,
    /** Other vehicles drive with their lights on: their rear lights are lit too. */
    val lampsLit: Boolean = false,
    /** Vehicles ahead show a rear fog light. */
    val fogLamps: Boolean = false,
    /** What things fade into with distance; unspecified means the sky's lowest colour. */
    val fogColor: Color = Color.Unspecified,
    /** Metres at which things have faded the most ([fogMax]): the whole view on a clear day, the beam at night. */
    val visibility: Float = 320f,
    val fogMax: Float = 0.75f,
    /** Thick fog: things fade evenly with distance instead of mostly far away. */
    val fogLinear: Boolean = false,
) {
    companion object {
        fun of(weather: Weather): ScenePalette = when (weather) {
            Weather.DAY -> ScenePalette(
                skyTop = Color(0xFF4F8FD0), skyBottom = Color(0xFFCFE4F3), distant = Color(0xFF7E9A8A),
                verge = Color(0xFF6E9A45), asphalt = Color(0xFF5C6065), gravel = Color(0xFF9A9388),
                pavement = Color(0xFFB8B4AB), kerb = Color(0xFFD6D3CC), cycleTrack = Color(0xFF6E6A69),
                marking = Color(0xFFF4F4F0), forest = Color(0xFF2E4A2B), forestTop = Color(0xFF3B5E36),
                leaves = Color(0xFF4F7F37), snowCover = false, dusk = false,
            )
            Weather.DUSK -> ScenePalette(
                skyTop = Color(0xFF283A6B), skyBottom = Color(0xFFE79A62), distant = Color(0xFF39404F),
                verge = Color(0xFF34482A), asphalt = Color(0xFF393C41), gravel = Color(0xFF5C5852),
                pavement = Color(0xFF6F6C66), kerb = Color(0xFF85827C), cycleTrack = Color(0xFF45413F),
                marking = Color(0xFFD8D8D2), forest = Color(0xFF1B2A1B), forestTop = Color(0xFF223422),
                leaves = Color(0xFF2E4A24), snowCover = false, dusk = true,
            )
            Weather.SNOW -> ScenePalette(
                skyTop = Color(0xFF9EABB8), skyBottom = Color(0xFFE2E7EC), distant = Color(0xFFA7B2B3),
                verge = Color(0xFFEDF1F4), asphalt = Color(0xFF6E7378), gravel = Color(0xFFC9CED2),
                pavement = Color(0xFFDCE1E5), kerb = Color(0xFFF3F5F7), cycleTrack = Color(0xFFC7CCD0),
                marking = Color(0xFFE9ECEE), forest = Color(0xFF26372C), forestTop = Color(0xFFDCE4E6),
                leaves = Color(0xFF55705A), snowCover = true, dusk = false,
            )
            // At night the colours are those lit by our dipped headlights; beyond the beam everything goes black.
            Weather.NIGHT -> ScenePalette(
                skyTop = Color(0xFF05080F), skyBottom = Color(0xFF151C2B), distant = Color(0xFF0A0E14),
                verge = Color(0xFF26331F), asphalt = Color(0xFF52565C), gravel = Color(0xFF6E6960),
                pavement = Color(0xFF6C6A64), kerb = Color(0xFF8C8982), cycleTrack = Color(0xFF4C4846),
                marking = Color(0xFFF2F2EC), forest = Color(0xFF16221A), forestTop = Color(0xFF1B2A1F),
                leaves = Color(0xFF34502B), snowCover = false, dusk = true, night = true, lampsLit = true,
                fogColor = Color(0xFF030406), visibility = 85f, fogMax = 0.97f,
            )
            Weather.RAIN -> ScenePalette(
                skyTop = Color(0xFF66717D), skyBottom = Color(0xFFAEB6BE), distant = Color(0xFF87918F),
                verge = Color(0xFF5A7A42), asphalt = Color(0xFF45494E), gravel = Color(0xFF7C766C),
                pavement = Color(0xFF8E8B85), kerb = Color(0xFFAEABA4), cycleTrack = Color(0xFF575352),
                marking = Color(0xFFDADAD4), forest = Color(0xFF263E2A), forestTop = Color(0xFF2F4C30),
                leaves = Color(0xFF436C39), snowCover = false, dusk = false, rain = true, lampsLit = true,
                visibility = 240f, fogMax = 0.85f,
            )
            Weather.FOG -> ScenePalette(
                skyTop = Color(0xFFC6CBCF), skyBottom = Color(0xFFD8DCDF), distant = Color(0xFFD3D7DA),
                verge = Color(0xFF8A9C78), asphalt = Color(0xFF686C71), gravel = Color(0xFFA5A199),
                pavement = Color(0xFFB9B6B0), kerb = Color(0xFFCFCDC7), cycleTrack = Color(0xFF7A7675),
                marking = Color(0xFFEDEDE8), forest = Color(0xFF4C5C4E), forestTop = Color(0xFF58685B),
                leaves = Color(0xFF67805E), snowCover = false, dusk = false, lampsLit = true, fogLamps = true,
                visibility = 95f, fogMax = 1f, fogLinear = true,
            )
        }
    }
}

/** Body colours of the other cars, picked by an actor's `colour` number. */
val CarColours = listOf(
    Color(0xFFB8BEC4), // silver
    Color(0xFF1F5FA8), // blue
    Color(0xFFB3261E), // red
    Color(0xFFF2F2EE), // white
    Color(0xFF26292D), // black
    Color(0xFF2F6B3A), // green
    Color(0xFFE0A526), // yellow
    Color(0xFF6B4A8F), // purple
)

/** Coat colours of pedestrians and cyclists, by the same `colour` number. */
val CoatColours = listOf(
    Color(0xFF2B5D9B), Color(0xFFC0392B), Color(0xFF3C3C3C), Color(0xFFE2B33C),
    Color(0xFF3E7D4E), Color(0xFFE07A2E), Color(0xFF7B4F9D), Color(0xFFF0F0F0),
)
