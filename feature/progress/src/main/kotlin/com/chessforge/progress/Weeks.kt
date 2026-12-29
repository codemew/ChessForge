package com.chessforge.progress

import android.os.LocaleList
import java.time.DayOfWeek
import java.time.temporal.WeekFields

/** Where the device is, not in which language the app speaks: a language without a country does not know when a week begins. */
internal fun firstDayOfWeek(): DayOfWeek {
    val locales = LocaleList.getDefault().let { list -> List(list.size(), list::get) }
    return WeekFields.of(locales.firstOrNull { it.country.isNotEmpty() } ?: locales.first()).firstDayOfWeek
}
