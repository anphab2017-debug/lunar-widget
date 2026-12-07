package com.example.lunar

import android.icu.util.ChineseCalendar
import android.icu.util.TimeZone
import java.util.Calendar

val VN: java.util.TimeZone = java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
val UTC: java.util.TimeZone = java.util.TimeZone.getTimeZone("UTC")
private val CN = TimeZone.getTimeZone("Asia/Shanghai")
private val CN_J = java.util.TimeZone.getTimeZone("Asia/Shanghai")

// Lịch âm của ngày hôm nay (theo ngày ở Việt Nam), tính tại 12h trưa để tránh lệch ngày
fun lunarCalToday(): ChineseCalendar {
    val n = Calendar.getInstance(VN)
    val g = Calendar.getInstance(CN_J).apply {
        clear()
        set(n.get(Calendar.YEAR), n.get(Calendar.MONTH), n.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
    }
    val c = ChineseCalendar(CN)
    c.setTimeInMillis(g.timeInMillis)
    return c
}

data class Tet(val days: Int, val year: String, val solar: String)

fun tetInfo(): Tet {
    val n = Calendar.getInstance(VN)
    val todayUtc = Calendar.getInstance(UTC).apply {
        clear(); set(n.get(Calendar.YEAR), n.get(Calendar.MONTH), n.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis

    fun tet(y: Int): Calendar {
        val c = ChineseCalendar(CN)
        c.clear()
        c.set(ChineseCalendar.EXTENDED_YEAR, y)
        c.set(ChineseCalendar.MONTH, 0)
        c.set(ChineseCalendar.IS_LEAP_MONTH, 0)
        c.set(ChineseCalendar.DAY_OF_MONTH, 1)
        c.set(ChineseCalendar.HOUR_OF_DAY, 12)
        val g = Calendar.getInstance(CN_J)
        g.timeInMillis = c.getTimeInMillis()
        return g
    }
    fun utcDay(g: Calendar) = Calendar.getInstance(UTC).apply {
        clear(); set(g.get(Calendar.YEAR), g.get(Calendar.MONTH), g.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis

    var y = lunarCalToday().get(ChineseCalendar.EXTENDED_YEAR)
    var g = tet(y)
    if (utcDay(g) < todayUtc) { y++; g = tet(y) }

    val days = ((utcDay(g) - todayUtc) / 86400000L).toInt()
    val ly = y - 2637
    val can = listOf("Giáp","Ất","Bính","Đinh","Mậu","Kỷ","Canh","Tân","Nhâm","Quý")
    val chi = listOf("Tý","Sửu","Dần","Mão","Thìn","Tỵ","Ngọ","Mùi","Thân","Dậu","Tuất","Hợi")
    val solar = String.format("%02d/%02d/%d",
        g.get(Calendar.DAY_OF_MONTH), g.get(Calendar.MONTH) + 1, g.get(Calendar.YEAR))
    return Tet(days, "${can[(ly + 6) % 10]} ${chi[(ly + 8) % 12]}", solar)
}
