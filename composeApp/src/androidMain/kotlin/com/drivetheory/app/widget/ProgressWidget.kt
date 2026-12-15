package com.drivetheory.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.drivetheory.app.MainActivity
import com.drivetheory.app.R
import com.drivetheory.app.domain.usecase.progress.ObserveStudySummaryUseCase
import com.drivetheory.app.ui.widget.WidgetSnapshot
import com.drivetheory.app.ui.widget.toWidgetSnapshot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.mp.KoinPlatform

/**
 * Home-screen widget: readiness as a car driving along a road, the countdown to the test, and (when there is room)
 * country, language and questions answered. Tapping it opens the app.
 *
 * Design: a frosted, see-through panel (the wallpaper shows through, the text stays readable on any wallpaper),
 * one big number to read at a glance, and less text the smaller the widget is. Light or dark follows the phone.
 */
class ProgressWidget : GlanceAppWidget() {

    // Exact: drawn for its real size, so the car stops at the right spot on the road and short widgets drop the title.
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val observe = KoinPlatform.getKoin().get<ObserveStudySummaryUseCase>()
        val lines = observe().map { WidgetLines(it.toWidgetSnapshot(), it.today.toString()) }
        val first = lines.first()
        provideContent {
            val current by lines.collectAsState(first)
            WidgetContent(current.snapshot, current.snapshot.countdownByDay[current.today] ?: current.snapshot.countdownFallback)
        }
    }

    private data class WidgetLines(val snapshot: WidgetSnapshot, val today: String)

    companion object {
        private val WIDE_FROM = 200.dp
        private val TITLE_FROM_HEIGHT = 140.dp
        private val PADDING = 16.dp
        private val CAR = 24.dp
        private val ROAD = 6.dp

        // Frosted glass: see-through enough to show the wallpaper, solid enough to read on any of them.
        private val Glass = ColorProvider(day = Color(0xC7FFFFFF), night = Color(0x99101624))
        private val Ink = ColorProvider(day = Color(0xFF101828), night = Color(0xFFFFFFFF))
        private val InkSoft = ColorProvider(day = Color(0xFF475467), night = Color(0xFFD0D5DD))
        private val Accent = ColorProvider(day = Color(0xFF1652A8), night = Color(0xFF9EC2FF))
        private val Track = ColorProvider(day = Color(0x24101828), night = Color(0x40FFFFFF))
        private val CarColor = ColorProvider(day = Color(0xFFE8590C), night = Color(0xFFFFA94D))

        @Composable
        private fun WidgetContent(snapshot: WidgetSnapshot, countdown: String) {
            val size = LocalSize.current
            val wide = size.width >= WIDE_FROM
            Column(
                verticalAlignment = Alignment.CenterVertically,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .appWidgetBackground()
                    .cornerRadius(24.dp)
                    .background(Glass)
                    .padding(horizontal = PADDING, vertical = 12.dp)
                    .clickable(actionStartActivity<MainActivity>()),
            ) {
                if (wide || size.height >= TITLE_FROM_HEIGHT) {
                    Text(
                        text = snapshot.title,
                        maxLines = 1,
                        style = TextStyle(color = InkSoft, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    )
                }
                if (wide) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth()) {
                        Readiness(snapshot, GlanceModifier.defaultWeight())
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = countdown,
                                maxLines = 2,
                                style = TextStyle(color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End),
                            )
                            if (snapshot.progress.isNotEmpty()) {
                                Text(
                                    text = snapshot.progress,
                                    maxLines = 1,
                                    style = TextStyle(color = InkSoft, fontSize = 12.sp, textAlign = TextAlign.End),
                                )
                            }
                        }
                    }
                } else {
                    Readiness(snapshot, GlanceModifier)
                }
                Spacer(GlanceModifier.height(4.dp))
                Road(snapshot.readinessPercent, size.width - PADDING * 2)
                if (!wide) {
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = countdown,
                        maxLines = 2,
                        style = TextStyle(color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        @Composable
        private fun Readiness(snapshot: WidgetSnapshot, modifier: GlanceModifier) {
            Row(verticalAlignment = Alignment.Bottom, modifier = modifier) {
                Text(
                    text = "${snapshot.readinessPercent}%",
                    style = TextStyle(color = Ink, fontSize = 32.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = " ${snapshot.readinessLabel}",
                    modifier = GlanceModifier.padding(bottom = 6.dp),
                    style = TextStyle(color = InkSoft, fontSize = 13.sp),
                )
            }
        }

        /** The readiness bar as a road; the car has driven as far along it as the member is ready. */
        @Composable
        private fun Road(percent: Int, width: Dp) {
            val fraction = percent.coerceIn(0, 100) / 100f
            val travel = (width - CAR).coerceAtLeast(0.dp) * fraction
            Box(contentAlignment = Alignment.BottomStart, modifier = GlanceModifier.fillMaxWidth().height(CAR)) {
                LinearProgressIndicator(
                    progress = fraction,
                    color = Accent,
                    backgroundColor = Track,
                    modifier = GlanceModifier.fillMaxWidth().height(ROAD).cornerRadius(ROAD / 2),
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    if (travel > 0.dp) Spacer(GlanceModifier.width(travel))
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_car),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(CarColor),
                        modifier = GlanceModifier.size(CAR),
                    )
                }
            }
        }
    }
}

class ProgressWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ProgressWidget()
}
