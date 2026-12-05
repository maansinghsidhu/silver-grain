package io.appfactory.silvergrain.platform

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.appfactory.silvergrain.MainActivity
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.SilverGrainDatabase
import io.appfactory.silvergrain.domain.FilmStockCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class LoadedRollGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val activeRoll =
            withContext(Dispatchers.IO) {
                runCatching { SilverGrainDatabase.getInstance(context).filmRollDao().getActiveRollOnce() }.getOrNull()
            }
        val stockName =
            activeRoll?.let { FilmStockCatalog.findById(it.stockId).fullName }
                ?: context.getString(R.string.widget_no_roll_loaded)
        val cameraName = activeRoll?.cameraName ?: context.getString(R.string.widget_tap_to_load)
        val frameText =
            if (activeRoll != null) {
                context.getString(R.string.widget_frame_format, activeRoll.loggedFrames, activeRoll.totalFrames)
            } else {
                context.getString(R.string.widget_frame_format, 0, 36)
            }
        val isoText =
            activeRoll?.let { context.getString(R.string.widget_ei_format, it.ratedIso) }
                ?: context.getString(R.string.widget_default_iso)

        provideContent {
            LoadedRollWidgetContent(
                context = context,
                stockName = stockName,
                cameraName = cameraName,
                frameText = frameText,
                isoText = isoText,
            )
        }
    }
}

@Composable
private fun LoadedRollWidgetContent(
    context: Context,
    stockName: String,
    cameraName: String,
    frameText: String,
    isoText: String,
) {
    val openLogIntent =
        Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_START_ROUTE, MainActivity.ROUTE_LOGBOOK)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFF161616)))
                .padding(14.dp)
                .clickable(actionStartActivity(openLogIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_brand_header),
                style =
                    TextStyle(
                        color = ColorProvider(Color(0xFFE5484D)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = isoText,
                style =
                    TextStyle(
                        color = ColorProvider(Color(0xFFD4A11E)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = stockName,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFFF2EFE9)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
            maxLines = 1,
        )
        Text(
            text = cameraName,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFFACA69B)),
                    fontSize = 12.sp,
                ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Text(
            text = frameText,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFFF2EFE9)),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
            maxLines = 1,
        )
    }
}

class LoadedRollWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LoadedRollGlanceWidget()
}

internal suspend fun updateLoadedRollWidgetSafely(appContext: Context) {
    try {
        LoadedRollGlanceWidget().updateAll(appContext)
    } catch (err: CancellationException) {
        throw err
    } catch (_: IOException) {
        // Non-fatal widget refresh failure
    } catch (_: IllegalStateException) {
        // Non-fatal Glance state failure
    }
}
