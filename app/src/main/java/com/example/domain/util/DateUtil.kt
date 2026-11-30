package com.example.domain.util

import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import java.util.Calendar
import java.util.TimeZone

data class SimpleDate(
  val year: Int,
  val month: Int, // 1..12
  val dayOfMonth: Int // 1..31
)

object DateUtil {

  fun todayEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = nowMillis
    return toEpochDay(
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH) + 1,
      cal.get(Calendar.DAY_OF_MONTH)
    )
  }

  /**
   * Howard Hinnant civil-from-days algorithm (UTC calendar day independent of DST jumps).
   */
  fun toEpochDay(year: Int, month: Int, dayOfMonth: Int): Long {
    var y = year.toLong()
    val m = month.toLong()
    val d = dayOfMonth.toLong()
    y -= if (m <= 2) 1 else 0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
  }

  fun fromEpochDay(epochDay: Long): SimpleDate {
    val z = epochDay + 719468
    val era = (if (z >= 0) z else z - 146096) / 146097
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    var y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + (if (mp < 10) 3 else -9)
    y += if (m <= 2) 1 else 0
    return SimpleDate(y.toInt(), m.toInt(), d.toInt())
  }

  /**
   * 1970-01-01 (epochDay 0) was Thursday (ISO 4).
   */
  fun dayOfWeekFromEpochDay(epochDay: Long): AppDayOfWeek {
    val mod = (((epochDay + 3) % 7 + 7) % 7).toInt() // 0 = Monday .. 6 = Sunday
    return AppDayOfWeek.fromIso(mod + 1)
  }

  fun startOfWeekEpochDay(epochDay: Long, weekStartDay: AppDayOfWeek): Long {
    val current = dayOfWeekFromEpochDay(epochDay).isoValue
    val start = weekStartDay.isoValue
    val diff = (current - start + 7) % 7
    return epochDay - diff
  }

  fun daysInMonth(year: Int, month: Int): Int {
    return when (month) {
      1, 3, 5, 7, 8, 10, 12 -> 31
      4, 6, 9, 11 -> 30
      2 -> if (isLeapYear(year)) 29 else 28
      else -> 30
    }
  }

  fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

  fun addMonths(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
    val totalMonths = year * 12 + (month - 1) + deltaMonths
    val newYear = Math.floorDiv(totalMonths, 12)
    val newMonth = Math.floorMod(totalMonths, 12) + 1
    return newYear to newMonth
  }

  fun epochDayToStartOfDayMillis(epochDay: Long): Long {
    val d = fromEpochDay(epochDay)
    val cal = Calendar.getInstance(TimeZone.getDefault())
    cal.set(d.year, d.month - 1, d.dayOfMonth, 0, 0, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun formatDate(epochDay: Long, language: AppLanguage): String {
    val d = fromEpochDay(epochDay)
    val dow = dayOfWeekFromEpochDay(epochDay)
    val dowName = dayOfWeekName(dow, language, short = false)
    val monthName = monthName(d.month, language)
    return if (language == AppLanguage.ARABIC) {
      "$dowName، ${d.dayOfMonth} $monthName ${d.year}"
    } else {
      "$dowName, $monthName ${d.dayOfMonth}, ${d.year}"
    }
  }

  fun formatShortDate(epochDay: Long, language: AppLanguage): String {
    val d = fromEpochDay(epochDay)
    val monthName = monthName(d.month, language)
    return if (language == AppLanguage.ARABIC) {
      "${d.dayOfMonth} $monthName"
    } else {
      "$monthName ${d.dayOfMonth}"
    }
  }

  fun formatMonthYear(year: Int, month: Int, language: AppLanguage): String {
    return "${monthName(month, language)} $year"
  }

  fun formatTimeOfDay(millis: Long, language: AppLanguage): String {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val hh = hour.toString().padStart(2, '0')
    val mm = minute.toString().padStart(2, '0')
    return "$hh:$mm"
  }

  fun formatHourMinute(hour: Int, minute: Int): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

  fun formatDurationClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hours > 0) {
      "${hours}:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    } else {
      "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    }
  }

  fun dayOfWeekName(day: AppDayOfWeek, language: AppLanguage, short: Boolean): String {
    return if (language == AppLanguage.ARABIC) {
      when (day) {
        AppDayOfWeek.SUNDAY -> if (short) "أحد" else "الأحد"
        AppDayOfWeek.MONDAY -> if (short) "إثنين" else "الإثنين"
        AppDayOfWeek.TUESDAY -> if (short) "ثلاثاء" else "الثلاثاء"
        AppDayOfWeek.WEDNESDAY -> if (short) "أربعاء" else "الأربعاء"
        AppDayOfWeek.THURSDAY -> if (short) "خميس" else "الخميس"
        AppDayOfWeek.FRIDAY -> if (short) "جمعة" else "الجمعة"
        AppDayOfWeek.SATURDAY -> if (short) "سبت" else "السبت"
      }
    } else {
      when (day) {
        AppDayOfWeek.SUNDAY -> if (short) "Sun" else "Sunday"
        AppDayOfWeek.MONDAY -> if (short) "Mon" else "Monday"
        AppDayOfWeek.TUESDAY -> if (short) "Tue" else "Tuesday"
        AppDayOfWeek.WEDNESDAY -> if (short) "Wed" else "Wednesday"
        AppDayOfWeek.THURSDAY -> if (short) "Thu" else "Thursday"
        AppDayOfWeek.FRIDAY -> if (short) "Fri" else "Friday"
        AppDayOfWeek.SATURDAY -> if (short) "Sat" else "Saturday"
      }
    }
  }

  fun monthName(month: Int, language: AppLanguage): String {
    return if (language == AppLanguage.ARABIC) {
      when (month) {
        1 -> "يناير"
        2 -> "فبراير"
        3 -> "مارس"
        4 -> "أبريل"
        5 -> "مايو"
        6 -> "يونيو"
        7 -> "يوليو"
        8 -> "أغسطس"
        9 -> "سبتمبر"
        10 -> "أكتوبر"
        11 -> "نوفمبر"
        else -> "ديسمبر"
      }
    } else {
      when (month) {
        1 -> "Jan"
        2 -> "Feb"
        3 -> "Mar"
        4 -> "Apr"
        5 -> "May"
        6 -> "Jun"
        7 -> "Jul"
        8 -> "Aug"
        9 -> "Sep"
        10 -> "Oct"
        11 -> "Nov"
        else -> "Dec"
      }
    }
  }
}
