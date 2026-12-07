package com.example.lunar

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.icu.util.ChineseCalendar
import android.icu.util.TimeZone
import android.view.View
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import java.util.Calendar

data class Lunar(val day: String, val month: String, val year: String, val note: String)

private val lunarHolidays = mapOf(
    (1 to 1) to "Tết Nguyên Đán", (1 to 2) to "Mùng 2 Tết", (1 to 3) to "Mùng 3 Tết",
    (1 to 15) to "Rằm tháng Giêng", (3 to 3) to "Tết Hàn Thực",
    (3 to 10) to "Giỗ Tổ Hùng Vương", (4 to 15) to "Lễ Phật Đản",
    (5 to 5) to "Tết Đoan Ngọ", (7 to 15) to "Rằm Vu Lan",
    (8 to 15) to "Tết Trung Thu", (12 to 23) to "Ông Táo chầu trời"
)

private val solarHolidays = mapOf(
    (1 to 1) to "Tết Dương lịch", (2 to 14) to "Valentine",
    (3 to 8) to "Quốc tế Phụ nữ", (4 to 30) to "Giải phóng miền Nam",
    (5 to 1) to "Quốc tế Lao động", (9 to 2) to "Quốc khánh",
    (10 to 20) to "Phụ nữ Việt Nam", (11 to 20) to "Nhà giáo Việt Nam",
    (12 to 25) to "Giáng sinh"
)

fun lunarInfo(): Lunar {
    val c = ChineseCalendar(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
    val day = c.get(ChineseCalendar.DAY_OF_MONTH)
    val month = c.get(ChineseCalendar.MONTH) + 1
    val leap = c.get(ChineseCalendar.IS_LEAP_MONTH) == 1
    val year = c.get(ChineseCalendar.EXTENDED_YEAR) - 2637

    val can = listOf("Giáp","Ất","Bính","Đinh","Mậu","Kỷ","Canh","Tân","Nhâm","Quý")
    val chi = listOf("Tý","Sửu","Dần","Mão","Thìn","Tỵ","Ngọ","Mùi","Thân","Dậu","Tuất","Hợi")

    val s = Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
    val sKey = (s.get(Calendar.MONTH) + 1) to s.get(Calendar.DAY_OF_MONTH)

    val notes = mutableListOf<String>()
    if (!leap) {
        if (month == 12 && day == c.getActualMaximum(ChineseCalendar.DAY_OF_MONTH)) notes += "Giao thừa"
        lunarHolidays[month to day]?.let { notes += it }
        if (notes.isEmpty()) {
            if (day == 1) notes += "Mùng 1"
            if (day == 15) notes += "Rằm"
        }
    }
    solarHolidays[sKey]?.let { notes += it }

    return Lunar(
        "$day",
        "Tháng $month${if (leap) " nhuận" else ""}",
        "Năm ${can[(year + 6) % 10]} ${chi[(year + 8) % 12]}",
        notes.joinToString(" • ")
    )
}

class LunarWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        Midnight.schedule(ctx); ids.forEach { draw(ctx, mgr, it) }
    }

    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, opts: Bundle) {
        draw(ctx, mgr, id)
    }

    private fun draw(ctx: Context, mgr: AppWidgetManager, id: Int) {
        val o = mgr.getAppWidgetOptions(id)
        val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
        val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        val k = (minOf(w, h) / 110f).coerceIn(0.5f, 2.5f)

        val l = lunarInfo()
        val v = RemoteViews(ctx.packageName, R.layout.widget_lunar)
        v.setTextViewText(R.id.tvDay, l.day)
        v.setTextViewText(R.id.tvMonth, l.month)
        v.setTextViewText(R.id.tvYear, l.year)
        v.setTextViewText(R.id.tvNote, l.note)
        v.setTextViewTextSize(R.id.tvDay, TypedValue.COMPLEX_UNIT_SP, 44f * k)
        v.setTextViewTextSize(R.id.tvMonth, TypedValue.COMPLEX_UNIT_SP, 15f * k)
        v.setTextViewTextSize(R.id.tvYear, TypedValue.COMPLEX_UNIT_SP, 15f * k)
        v.setTextViewTextSize(R.id.tvNote, TypedValue.COMPLEX_UNIT_SP, 11f * k)
        v.setViewVisibility(R.id.tvNote, if (l.note.isEmpty()) View.GONE else View.VISIBLE)
        mgr.updateAppWidget(id, v)
    }
}
