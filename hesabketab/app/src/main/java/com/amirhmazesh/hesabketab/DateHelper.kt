package com.amirhmazesh.hesabketab

import android.icu.util.Calendar
import android.icu.util.ULocale

object DateHelper {
    private val locale = ULocale("fa_IR@calendar=persian")

    fun getCurrentPersianDate(): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance(locale)
        return Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun persianToEpochDay(year: Int, month: Int, day: Int): Long {
        val cal = Calendar.getInstance(locale)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, day)
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis / (24 * 60 * 60 * 1000)
    }

    fun epochDayToPersianString(epochDay: Long): String {
        val cal = Calendar.getInstance(locale)
        cal.timeInMillis = epochDay * 24 * 60 * 60 * 1000
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d/%02d/%02d".format(year, month, day)
    }
}
