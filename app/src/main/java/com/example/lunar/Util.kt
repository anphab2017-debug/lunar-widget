package com.example.lunar

data class Tet(val days: Int, val year: String, val solar: String)

fun tetInfo(): Tet {
    val l = VietnameseLunarCalendar.getTodayLunarDate()
    return Tet(l.daysUntilTet, l.nextTetYearCanChi, l.nextTetSolarDate)
}
