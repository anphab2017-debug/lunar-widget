package com.example.lunar

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

data class Lunar(val day: String, val month: String, val year: String, val yearShort: String)

fun lunarInfo(): Lunar {
    val l = VietnameseLunarCalendar.getTodayLunarDate()
    val month = if (l.isLeapMonth) "Tháng ${l.lunarMonth} nhuận" else "Tháng ${l.lunarMonth}"
    return Lunar("${l.lunarDay}", month, "Năm ${l.yearCanChi}", l.yearCanChi)
}

private val C_DAY = ColorProvider(Color(0xFFFFFFFF))
private val C_MONTH = ColorProvider(Color(0xFFE0E7FF))
private val C_YEAR = ColorProvider(Color(0xFFC4B5FD))

private fun style(c: ColorProvider, sp: Float, bold: Boolean, align: TextAlign) =
    TextStyle(color = c, fontSize = sp.sp, textAlign = align,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)

class LunarGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val l = lunarInfo()
        provideContent {
            Box(
                GlanceModifier.fillMaxSize().background(ImageProvider(R.drawable.widget_bg)),
                contentAlignment = Alignment.Center
            ) { LunarContent(l) }
        }
    }
}

@Composable
private fun LunarContent(l: Lunar) {
    val s = LocalSize.current
    val w = s.width.value
    val h = s.height.value
    val pad = if (minOf(w, h) < 80f) 4f else 8f
    val availW = (w - 2 * pad).coerceAtLeast(20f)
    val availH = (h - 2 * pad).coerceAtLeast(20f)
    val tiny = w < 100f
    val yearText = if (tiny) l.yearShort else l.year
    val n = maxOf(l.month.length, yearText.length)

    if (w > h * 2f) {
        // Dạng ngang: số ngày bên trái, tháng + năm bên phải
        val d = (availH * 0.8f).coerceAtMost(availW * 0.4f)
        val dayW = d * 1.25f + 10f
        val m = minOf(availH / 2.7f, (availW - dayW) / (0.58f * n)).coerceIn(8f, 48f)
        Row(GlanceModifier.fillMaxSize().padding(pad.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(l.day, style = style(C_DAY, d, true, TextAlign.Center), maxLines = 1)
            Spacer(GlanceModifier.width(10.dp))
            Column {
                Text(l.month, style = style(C_MONTH, m, false, TextAlign.Start), maxLines = 1)
                Text(yearText, style = style(C_YEAR, m, false, TextAlign.Start), maxLines = 1)
            }
        }
    } else {
        // Dạng dọc / vuông
        val m = minOf(availH / 4.9f, availW / (0.58f * n)).coerceIn(8f, 48f)
        val d = minOf(m * 2.2f, availW / 1.4f)
        Column(GlanceModifier.fillMaxSize().padding(pad.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(l.day, style = style(C_DAY, d, true, TextAlign.Center), maxLines = 1)
            Text(l.month, style = style(C_MONTH, m, false, TextAlign.Center), maxLines = 1)
            Text(yearText, style = style(C_YEAR, m, false, TextAlign.Center), maxLines = 1)
        }
    }
}

class LunarWidget : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LunarGlanceWidget()

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        Midnight.schedule(context)
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }
}
