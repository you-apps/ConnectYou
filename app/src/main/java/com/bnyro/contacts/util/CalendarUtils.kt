package com.bnyro.contacts.util

import android.annotation.SuppressLint
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.TimeZone

object CalendarUtils {
    private val dateOnlyTimeZone = TimeZone.getTimeZone("UTC")

    @SuppressLint("SimpleDateFormat")
    val isoDateFormat = SimpleDateFormat("yyyy-MM-dd").apply {
        timeZone = dateOnlyTimeZone
    }

    @SuppressLint("SimpleDateFormat")
    val isoDateFormatWithoutDash = SimpleDateFormat("yyyyMMdd").apply {
        timeZone = dateOnlyTimeZone
    }

    @SuppressLint("SimpleDateFormat")
    val isoTimeFormat = SimpleDateFormat("HH:mm:ss")

    @SuppressLint("SimpleDateFormat")
    val isoDateFormatWithoutYear = SimpleDateFormat("MM-dd").apply {
        timeZone = dateOnlyTimeZone
    }

    @SuppressLint("SimpleDateFormat")
    val isoDateTimeFormat = SimpleDateFormat("yyyy-MM-dd-HH:mm:ss")

    @SuppressLint("SimpleDateFormat")
    private val localIsoDateFormat = SimpleDateFormat("yyyy-MM-dd")

    private val localizedFormat get() = DateFormat.getDateInstance()

    fun millisToDate(milliSeconds: Long, formatter: DateFormat = localizedFormat): String {
        formatter.timeZone = dateOnlyTimeZone
        return formatter.format(Date(milliSeconds))
    }

    private fun parseDateString(dateStr: String): Date? {
        val isDateWithoutYear = dateStr.startsWith("--")
        val newIsoDate = dateStr.removePrefix("--")
        val formatter = when {
            isDateWithoutYear -> isoDateFormatWithoutYear
            !dateStr.contains("-") -> isoDateFormatWithoutDash
            else -> isoDateFormat
        }

        val dateObject = runCatching {
            formatter.parse(newIsoDate)
        }.getOrNull() ?: return null

        val timeObject = GregorianCalendar(dateOnlyTimeZone).apply {
            time = dateObject
        }
        if (isDateWithoutYear) {
            val currentYear = GregorianCalendar(dateOnlyTimeZone).get(Calendar.YEAR)
            timeObject.set(Calendar.YEAR, currentYear)
        }

        return timeObject.time
    }

    fun dateToMillis(date: String) = parseDateString(date)?.time

    fun localizeIsoDate(isoDate: String): String {
        val date = parseDateString(isoDate) ?: return isoDate

        return millisToDate(date.time)
    }

    fun getCurrentDateTime(): String {
        val calendar = Calendar.getInstance()
        return isoDateTimeFormat.format(calendar.time)
    }

    fun getCurrentDateAndTime(): Pair<String, String> {
        val calendar = Calendar.getInstance()

        return localIsoDateFormat.format(calendar.time) to isoTimeFormat.format(calendar.time)
    }
}
