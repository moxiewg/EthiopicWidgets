package app.ethiopic.widgets

import java.time.LocalDate
import java.time.LocalTime

/** Pure logic: Ethiopian calendar, Geez numerals, Ethiopian 12-hour time. No Android imports. */
object Ethiopic {

    data class EthDate(val year: Int, val month: Int, val day: Int)

    val MONTHS = listOf(
        "መስከረም", "ጥቅምት", "ኅዳር", "ታኅሣሥ", "ጥር", "የካቲት", "መጋቢት",
        "ሚያዝያ", "ግንቦት", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜን",
    )

    /** Index 0 = Sunday. */
    val WEEKDAYS_LONG = listOf("እሑድ", "ሰኞ", "ማክሰኞ", "ረቡዕ", "ሐሙስ", "ዓርብ", "ቅዳሜ")
    val WEEKDAYS_SHORT = listOf("እሑ", "ሰኞ", "ማክ", "ረቡ", "ሐሙ", "ዓር", "ቅዳ")

    private const val EPOCH = 1723856
    private const val UNIX_EPOCH_JDN = 2440588L

    private fun jdn(date: LocalDate): Long = date.toEpochDay() + UNIX_EPOCH_JDN

    fun fromGregorian(date: LocalDate): EthDate {
        val j = jdn(date)
        val r = Math.floorMod(j - EPOCH, 1461L).toInt()
        val n = r % 365 + 365 * (r / 1460)
        val year = (4 * Math.floorDiv(j - EPOCH, 1461L) + r / 365 - r / 1460).toInt()
        return EthDate(year, n / 30 + 1, n % 30 + 1)
    }

    fun isLeapYear(year: Int) = Math.floorMod(year, 4) == 3

    fun daysInMonth(year: Int, month: Int): Int = when {
        month < 13 -> 30
        isLeapYear(year) -> 6
        else -> 5
    }

    /** Weekday of the Ethiopian date, 0 = Sunday. */
    fun weekday(year: Int, month: Int, day: Int): Int {
        val j = EPOCH + 365L + 365L * (year - 1) + Math.floorDiv(year, 4) + 30L * month + day - 31
        return Math.floorMod(j + 1, 7L).toInt()
    }

    /** Move a (year, month) pair by [delta] months, 13 months per year. */
    fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
        val idx = year * 13 + (month - 1) + delta
        return Math.floorDiv(idx, 13) to Math.floorMod(idx, 13) + 1
    }

    private const val ONES = "፩፪፫፬፭፮፯፰፱"
    private const val TENS = "፲፳፴፵፶፷፸፹፺"

    /** Geez numeral for n >= 1. There is no Geez zero, so 0 returns "0". */
    fun geez(n: Int): String {
        if (n <= 0) return "0"
        if (n >= 10000) {
            val h = n / 10000
            val r = n % 10000
            return (if (h == 1) "" else geez(h)) + "፼" + (if (r > 0) geez(r) else "")
        }
        if (n >= 100) {
            val h = n / 100
            val r = n % 100
            return (if (h == 1) "" else geez(h)) + "፻" + (if (r > 0) geez(r) else "")
        }
        val t = n / 10
        val o = n % 10
        return (if (t > 0) TENS[t - 1].toString() else "") + (if (o > 0) ONES[o - 1].toString() else "")
    }

    data class EthTime(val hour: Int, val minute: Int, val period: String)

    /** Ethiopian clock: day starts at 6:00 local, so 7:30 shows as 1:30. */
    fun time(t: LocalTime): EthTime {
        val eh = Math.floorMod(t.hour - 6, 24) % 12
        val period = when (t.hour) {
            in 6..11 -> "ጠዋት"
            in 12..17 -> "ቀን"
            in 18..20 -> "ማታ"
            else -> "ሌሊት"
        }
        return EthTime(if (eh == 0) 12 else eh, t.minute, period)
    }

    /** "፲፪:፬" style. Minute 0 reads as "፲፪ ሰዓት" because Geez has no zero. */
    fun formatTime(t: EthTime): String =
        if (t.minute == 0) "${geez(t.hour)} ሰዓት" else "${geez(t.hour)}:${geez(t.minute)}"
}
