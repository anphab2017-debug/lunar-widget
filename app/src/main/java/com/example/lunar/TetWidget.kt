package com.example.lunar

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.icu.util.ChineseCalendar
import android.icu.util.TimeZone
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar

data class Tet(val days: Int, val year: String, val solar: String)

fun tetInfo(): Tet {
    val tz = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
    val jtz = java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")

    val today = Calendar.getInstance(jtz).apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val t0 = today.timeInMillis

    fun tetMillis(y: Int): Long {
        val c = ChineseCalendar(tz)
        c.set(ChineseCalendar.EXTENDED_YEAR, y)
        c.set(ChineseCalendar.MONTH, 0)
        c.set(ChineseCalendar.IS_LEAP_MONTH, 0)
        c.set(ChineseCalendar.DAY_OF_MONTH, 1)
        c.set(ChineseCalendar.HOUR_OF_DAY, 0)
        c.set(ChineseCalendar.MINUTE, 0)
        c.set(ChineseCalendar.SECOND, 0)
        c.set(ChineseCalendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    var y = ChineseCalendar(tz).get(ChineseCalendar.EXTENDED_YEAR)
    var m = tetMillis(y)
    if (m < t0) { y++; m = tetMillis(y) }

    val days = Math.round((m - t0) / 86400000.0).toInt()
    val ly = y - 2637
    val can = listOf("Giáp","Ất","Bính","Đinh","Mậu","Kỷ","Canh","Tân","Nhâm","Quý")
    val chi = listOf("Tý","Sửu","Dần","Mão","Thìn","Tỵ","Ngọ","Mùi","Thân","Dậu","Tuất","Hợi")

    val d = Calendar.getInstance(jtz).apply { timeInMillis = m }
    val solar = String.format("%02d/%02d/%d",
        d.get(Calendar.DAY_OF_MONTH), d.get(Calendar.MONTH) + 1, d.get(Calendar.YEAR))

    return Tet(days, "Xuân ${can[(ly + 6) % 10]} ${chi[(ly + 8) % 12]}", solar)
}

class TetWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { draw(ctx, mgr, it) }
    }

    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, opts: Bundle) {
        draw(ctx, mgr, id)
    }

    private fun draw(ctx: Context, mgr: AppWidgetManager, id: Int) {
        val o = mgr.getAppWidgetOptions(id)
        val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
        val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        val k = (minOf(w, h) / 110f).coerceIn(0.6f, 2.2f)
        val big = w >= 150 && h >= 140

        val t = tetInfo()
        val v = RemoteViews(ctx.packageName, R.layout.widget_tet)
        v.setTextViewText(R.id.tvTitle, "Đếm ngược Tết Nguyên Đán")
        v.setTextViewText(R.id.tvDays, if (t.days == 0) "Tết!" else t.days.toString())
        v.setTextViewText(R.id.tvUnit, if (t.days == 0) "Hôm nay mùng 1" else "ngày nữa")
        v.setTextViewText(R.id.tvYear, t.year)
        v.setTextViewText(R.id.tvSolar, "Mùng 1 = ${t.solar} (dương lịch)")

        v.setTextViewTextSize(R.id.tvDays, TypedValue.COMPLEX_UNIT_SP, 48f * k)
        v.setTextViewTextSize(R.id.tvUnit, TypedValue.COMPLEX_UNIT_SP, 13f * k)
        v.setTextViewTextSize(R.id.tvYear, TypedValue.COMPLEX_UNIT_SP, 16f * k)
        v.setTextViewTextSize(R.id.tvTitle, TypedValue.COMPLEX_UNIT_SP, 13f * k)
        v.setTextViewTextSize(R.id.tvSolar, TypedValue.COMPLEX_UNIT_SP, 12f * k)

        val vis = if (big) View.VISIBLE else View.GONE
        v.setViewVisibility(R.id.tvTitle, vis)
        v.setViewVisibility(R.id.tvSolar, vis)
        mgr.updateAppWidget(id, v)
    }
}
