package com.example.lunar

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class VietnameseLunarDate(
    val lunarDay: Int,
    val lunarMonth: Int,
    val lunarYear: Int,
    val isLeapMonth: Boolean,
    val isFullMonth: Boolean,
    val julianDay: Int,
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val specialEvent: String?,
    val daysUntilTet: Int,
    val nextTetYearCanChi: String,
    val nextTetSolarDate: String,
) {
    val formattedDay: String
        get() = if (lunarDay in 1..10) "Mùng $lunarDay" else lunarDay.toString()

    val formattedMonth: String
        get() {
            val base = when (lunarMonth) {
                1 -> "Tháng Giêng"
                12 -> "Tháng Chạp"
                else -> "Tháng $lunarMonth"
            }
            return if (isLeapMonth) "$base (Nhuận)" else base
        }

    val formattedYear: String
        get() = "Năm $yearCanChi"

    val formattedTetCountdown: String
        get() = if (daysUntilTet == 0) {
            "Chúc mừng Tết $nextTetYearCanChi!"
        } else {
            "Còn $daysUntilTet ngày đến Tết $nextTetYearCanChi"
        }

    val compactTetCountdown: String
        get() = if (daysUntilTet == 0) {
            "Hôm nay là Tết!"
        } else {
            "Tết còn $daysUntilTet ngày"
        }
}

/**
 * Vietnamese Lunar Calendar converter based on the astronomical algorithm
 * standardized by Hồ Ngọc Đức (using Vietnam Standard Time UTC+7).
 */
object VietnameseLunarCalendar {

    private const val VIETNAM_TIMEZONE_HOURS = 7.0

    private val CAN = arrayOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu",
        "Kỷ", "Canh", "Tân", "Nhâm", "Quý",
    )

    private val CHI = arrayOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ",
        "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi",
    )

    fun getTodayLunarDate(nowMillis: Long = System.currentTimeMillis()): VietnameseLunarDate {
        val calendar = Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
            timeInMillis = nowMillis
        }
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)
        return fromSolarDate(day, month, year)
    }

    fun fromSolarDate(
        solarDay: Int,
        solarMonth: Int,
        solarYear: Int,
        timeZone: Double = VIETNAM_TIMEZONE_HOURS,
    ): VietnameseLunarDate {
        val dayNumber = jdFromDate(solarDay, solarMonth, solarYear)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStartIndex = k + 1
        var monthStart = getNewMoonDay(monthStartIndex, timeZone)
        if (monthStart > dayNumber) {
            monthStartIndex = k
            monthStart = getNewMoonDay(monthStartIndex, timeZone)
        }
        val nextMonthStart = getNewMoonDay(monthStartIndex + 1, timeZone)
        val isFullMonth = (nextMonthStart - monthStart) >= 30

        var a11 = getLunarMonth11(solarYear, timeZone)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = solarYear
            a11 = getLunarMonth11(solarYear - 1, timeZone)
        } else {
            lunarYear = solarYear + 1
            b11 = getLunarMonth11(solarYear + 1, timeZone)
        }

        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11

        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }

        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1
        }

        val yearCanChi = getYearCanChi(lunarYear)
        val monthCanChi = getMonthCanChi(lunarMonth, lunarYear)
        val dayCanChi = getDayCanChi(dayNumber)
        val event = VietnameseLunarEvents.findEvent(
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            isLeapMonth = lunarLeap,
            isFullMonth = isFullMonth,
        )

        val (daysUntilTet, nextTetYear, nextTetJd) = if (lunarDay == 1 && lunarMonth == 1 && !lunarLeap) {
            Triple(0, lunarYear, dayNumber)
        } else {
            val targetYear = lunarYear + 1
            val tetJd = getTetJulianDay(targetYear, timeZone)
            Triple((tetJd - dayNumber).coerceAtLeast(0), targetYear, tetJd)
        }
        val (tetSolarDay, tetSolarMonth, tetSolarYear) = jdToDate(nextTetJd)
        val formattedTetSolarDate = "%02d/%02d/%04d".format(tetSolarDay, tetSolarMonth, tetSolarYear)

        return VietnameseLunarDate(
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            lunarYear = lunarYear,
            isLeapMonth = lunarLeap,
            isFullMonth = isFullMonth,
            julianDay = dayNumber,
            yearCanChi = yearCanChi,
            monthCanChi = monthCanChi,
            dayCanChi = dayCanChi,
            specialEvent = event,
            daysUntilTet = daysUntilTet,
            nextTetYearCanChi = getYearCanChi(nextTetYear),
            nextTetSolarDate = formattedTetSolarDate,
        )
    }

    fun jdToDate(jd: Int): Triple<Int, Int, Int> {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return Triple(day, month, year)
    }

    fun getTetJulianDay(lunarYear: Int, timeZone: Double = VIETNAM_TIMEZONE_HOURS): Int {
        val a11 = getLunarMonth11(lunarYear - 1, timeZone)
        val b11 = getLunarMonth11(lunarYear, timeZone)
        val k11 = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        val hasLeapBeforeTet = (b11 - a11 > 365) && (getLeapMonthOffset(a11, timeZone) <= 2)
        val tetOffset = if (hasLeapBeforeTet) 3 else 2
        return getNewMoonDay(k11 + tetOffset, timeZone)
    }

    fun getYearCanChi(lunarYear: Int): String {
        val canIndex = Math.floorMod(lunarYear + 6, 10)
        val chiIndex = Math.floorMod(lunarYear + 8, 12)
        return "${CAN[canIndex]} ${CHI[chiIndex]}"
    }

    fun getMonthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val canIndex = Math.floorMod(lunarYear * 12 + lunarMonth + 3, 10)
        val chiIndex = Math.floorMod(lunarMonth + 1, 12)
        return "${CAN[canIndex]} ${CHI[chiIndex]}"
    }

    fun getDayCanChi(julianDay: Int): String {
        val canIndex = Math.floorMod(julianDay + 9, 10)
        val chiIndex = Math.floorMod(julianDay + 1, 12)
        return "${CAN[canIndex]} ${CHI[chiIndex]}"
    }

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    private fun newMoon(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 += -0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 += 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 += -0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 += -0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 += 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltaT
    }

    private fun getNewMoonDay(k: Int, timeZone: Double): Int {
        return floor(newMoon(k) + 0.5 + timeZone / 24.0).toInt()
    }

    private fun sunLongitude(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l
    }

    private fun getSunLongitude(dayNumber: Int, timeZone: Double): Int {
        return floor(sunLongitude(dayNumber - 0.5 - timeZone / 24.0) / PI * 6.0).toInt()
    }

    private fun getLunarMonth11(yy: Int, timeZone: Double): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitude(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int, timeZone: Double): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }
}