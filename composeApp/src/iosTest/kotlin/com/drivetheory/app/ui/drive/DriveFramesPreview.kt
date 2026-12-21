package com.drivetheory.app.ui.drive

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.drivetheory.app.data.dto.BankDto
import com.drivetheory.app.data.mapper.toDomain
import com.drivetheory.app.domain.drive.DriveTimeline
import com.drivetheory.app.domain.model.Country
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.serialization.json.Json
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile
import platform.posix.getenv
import kotlin.test.Test

/**
 * Not a check: a developer tool that draws still frames of the drives to PNG files, to look at a scene without
 * running the app. It does nothing unless DRIVE_ROOT (the repo folder) and DRIVE_OUT (an output folder) are set; run
 * the test binary with `xcrun simctl spawn` and pass them as SIMCTL_CHILD_DRIVE_ROOT / SIMCTL_CHILD_DRIVE_OUT.
 * DRIVE_ONLY limits it to drive ids containing that text; DRIVE_TIMES (e.g. "12.5,40") draws those seconds as well
 * as every stop.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class DriveFramesPreview {

    private val json = Json { ignoreUnknownKeys = true }

    private fun env(name: String): String? = getenv(name)?.toKString()?.takeIf { it.isNotBlank() }

    private fun readBytes(path: String): ByteArray? {
        val data = NSData.dataWithContentsOfFile(path) ?: return null
        val length = data.length.toInt()
        if (length == 0) return ByteArray(0)
        return data.bytes!!.reinterpret<ByteVar>().readBytes(length)
    }

    private fun writeBytes(path: String, bytes: ByteArray) {
        bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong()).writeToFile(path, atomically = true)
        }
    }

    @Test
    fun renderFrames() {
        val root = env("DRIVE_ROOT") ?: return
        val out = env("DRIVE_OUT") ?: return
        val only = env("DRIVE_ONLY")
        val extraTimes = env("DRIVE_TIMES")?.split(",")?.mapNotNull { it.trim().toFloatOrNull() }.orEmpty()
        val resources = "$root/composeApp/src/commonMain/composeResources/files"
        val width = 960
        val height = 600
        Country.entries.forEach { country ->
            val text = NSString.stringWithContentsOfFile("$resources/${country.code}/bank.json", NSUTF8StringEncoding, null)
                ?: return@forEach
            val bank = json.decodeFromString(BankDto.serializer(), text).toDomain(country)
            bank.drives.filter { only == null || it.id.contains(only) }.forEach { drive ->
                val signs: Map<String, ImageBitmap> = drive.signCodes.mapNotNull { code ->
                    val bytes = readBytes("$resources/signs/${country.code}/$code.png") ?: return@mapNotNull null
                    code to Image.makeFromEncoded(bytes).toComposeImageBitmap()
                }.toMap()
                val timeline = DriveTimeline(drive)
                val renderer = DriveRenderer(timeline, CountryLook.of(country))
                val frames = timeline.cueTimes.mapIndexed { i, t -> "stop${i + 1}" to t } +
                    extraTimes.map { t -> "t$t" to t }
                frames.forEach { (name, t) ->
                    val bitmap = ImageBitmap(width, height)
                    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(width.toFloat(), height.toFloat())) {
                        renderer.draw(this, t, signs, frozen = name.startsWith("stop"))
                    }
                    val png = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG) ?: return@forEach
                    writeBytes("$out/${drive.id}_$name.png", png.bytes)
                }
            }
        }
    }
}
