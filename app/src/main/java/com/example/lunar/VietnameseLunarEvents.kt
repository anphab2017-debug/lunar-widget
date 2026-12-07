package com.example.lunar

/**
 * Lookup table for traditional Vietnamese Lunar holidays, full-moon days (Ngày Rằm),
 * first days of the lunar month (Mùng 1), and notable cultural/religious events.
 */
object VietnameseLunarEvents {

    private val FIXED_EVENTS: Map<Pair<Int, Int>, String> = mapOf(
        // Tháng Giêng (Tháng 1)
        (1 to 1) to "Mùng 1 Tết Nguyên Đán",
        (2 to 1) to "Mùng 2 Tết Nguyên Đán",
        (3 to 1) to "Mùng 3 Tết Nguyên Đán",
        (4 to 1) to "Mùng 4 Tết (Hóa vàng)",
        (7 to 1) to "Lễ Khai Hạ (Hạ nêu)",
        (10 to 1) to "Ngày Vía Thần Tài",
        (15 to 1) to "Rằm tháng Giêng (Nguyên Tiêu)",

        // Tháng 2
        (19 to 2) to "Ngày Vía Quán Thế Âm",

        // Tháng 3
        (3 to 3) to "Tết Hàn Thực",
        (10 to 3) to "Giỗ Tổ Hùng Vương",

        // Tháng 4
        (15 to 4) to "Lễ Phật Đản & Ngày Rằm",

        // Tháng 5
        (5 to 5) to "Tết Đoan Ngọ",

        // Tháng 6
        (19 to 6) to "Vía Quán Thế Âm thành đạo",

        // Tháng 7
        (7 to 7) to "Lễ Thất Tịch",
        (15 to 7) to "Lễ Vu Lan & Rằm tháng Bảy",

        // Tháng 8
        (15 to 8) to "Tết Trung Thu & Ngày Rằm",

        // Tháng 9
        (9 to 9) to "Tết Trùng Cửu",
        (19 to 9) to "Vía Quán Thế Âm xuất gia",

        // Tháng 10
        (10 to 10) to "Tết Trùng Thập (Cơm Mới)",
        (15 to 10) to "Tết Hạ Nguyên & Ngày Rằm",

        // Tháng 11
        (17 to 11) to "Vía Đức Phật A Di Đà",

        // Tháng Chạp (Tháng 12)
        (8 to 12) to "Lễ Phật Thành Đạo",
        (23 to 12) to "Ông Công Ông Táo",
    )

    fun findEvent(
        lunarDay: Int,
        lunarMonth: Int,
        isLeapMonth: Boolean,
        isFullMonth: Boolean,
    ): String? {
        if (!isLeapMonth) {
            // Check Giao Thừa / Tất Niên on the final day of tháng Chạp (29 in short month, 30 in full month)
            if (lunarMonth == 12 && ((isFullMonth && lunarDay == 30) || (!isFullMonth && lunarDay == 29))) {
                return "Tất Niên (Giao Thừa)"
            }
            FIXED_EVENTS[lunarDay to lunarMonth]?.let { return it }
        }

        return when (lunarDay) {
            1 -> "Mùng 1 đầu tháng"
            15 -> "Ngày Rằm"
            else -> null
        }
    }
}