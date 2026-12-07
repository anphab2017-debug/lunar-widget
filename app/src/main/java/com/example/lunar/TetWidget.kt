package com.example.lunar

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.icu.util.ChineseCalendar
import android.icu.util.TimeZone
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar

data class Tet(val days: Int, val canChi: String, val solar: String)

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
    return Tet(days, "${can[(ly + 6) % 10]} ${chi[(ly + 8) % 12]}", solar)
}

class TetWidget : AppWidgetProvider() {
    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            Midnight.ACTION, Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_BOOT_COMPLETED -> Midnight.refreshAll(ctx)
            else -> super.onReceive(ctx, intent)
        }
    }

    override fun onEnabled(ctx: Context) { Midnight.schedule(ctx) }

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        Midnight.schedule(ctx)
        ids.forEach { draw(ctx, mgr, it) }
    }

    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, opts: Bundle) {
        draw(ctx, mgr, id)
    }

    private fun draw(ctx: Context, mgr: AppWidgetManager, id: Int) {
        val o = mgr.getAppWidgetOptions(id)
        val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).let { if (it == 0) 60 else it }
        val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0).let { if (it == 0) 60 else it }
        // 0 = nhỏ (1x1), 1 = vừa (2x2), 2 = lớn
        val size = when {
            w >= 180 && h >= 110 -> 2
            w >= 110 && h >= 110 -> 1
            w >= 180 -> 1
            else -> 0
        }

        val t = tetInfo()
        val tetDay = t.days == 0
        val v = RemoteViews(ctx.packageName, R.layout.widget_tet)

        fun put(viewId: Int, text: String?, sp: Float) {
            if (text == null) { v.setViewVisibility(viewId, View.GONE); return }
            v.setViewVisibility(viewId, View.VISIBLE)
            v.setTextViewText(viewId, text)
            v.setTextViewTextSize(viewId, TypedValue.COMPLEX_UNIT_SP, sp)
        }

        val n = t.days.toString()
        when (size) {
            0 -> if (tetDay) {
                put(R.id.tvTitle, "Chúc mừng", 10f); put(R.id.tvDays, "Tết", 28f)
                put(R.id.tvUnit, "năm mới", 10f); put(R.id.tvYear, null, 0f); put(R.id.tvSolar, null, 0f)
            } else {
                put(R.id.tvTitle, "Tết còn", 10f); put(R.id.tvDays, n, 30f)
                put(R.id.tvUnit, "ngày", 10f); put(R.id.tvYear, null, 0f); put(R.id.tvSolar, null, 0f)
            }
            1 -> if (tetDay) {
                put(R.id.tvTitle, "Chúc mừng năm mới", 12f); put(R.id.tvDays, "Tết", 44f)
                put(R.id.tvUnit, "Xuân ${t.canChi}", 14f); put(R.id.tvYear, null, 0f); put(R.id.tvSolar, null, 0f)
            } else {
                put(R.id.tvTitle, "Còn", 13f); put(R.id.tvDays, n, 44f)
                put(R.id.tvUnit, "ngày đến Tết", 13f); put(R.id.tvYear, t.canChi, 16f); put(R.id.tvSolar, null, 0f)
            }
            else -> if (tetDay) {
                put(R.id.tvTitle, "Chúc mừng năm mới", 15f); put(R.id.tvDays, "Tết", 54f)
                put(R.id.tvUnit, "Xuân ${t.canChi} - An khang thịnh vượng", 14f)
                put(R.id.tvYear, null, 0f); put(R.id.tvSolar, "Mùng 1 Tết: ${t.solar}", 13f)
            } else {
                put(R.id.tvTitle, "Còn", 15f); put(R.id.tvDays, n, 54f)
                put(R.id.tvUnit, "ngày đến Tết ${t.canChi}", 15f)
                put(R.id.tvYear, null, 0f); put(R.id.tvSolar, "Mùng 1 Tết: ${t.solar} (dương lịch)", 13f)
            }
        }

        v.setViewVisibility(R.id.ivMaiSmall, if (size == 0) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.ivMaiBig, if (size == 0) View.GONE else View.VISIBLE)
        v.setViewVisibility(R.id.ivMaiBottom, if (size == 2) View.VISIBLE else View.GONE)
        mgr.updateAppWidget(id, v)
    }
}
