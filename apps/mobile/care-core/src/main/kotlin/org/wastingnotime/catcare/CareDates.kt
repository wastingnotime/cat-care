package org.wastingnotime.catcare

import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Locale controls presentation; all persisted dates/times remain ISO with explicit zones. */
object CareDates {
    fun date(value: String, locale: Locale): String =
        if (value.isEmpty()) ""
        else
            LocalDate.parse(value)
                .format(
                    DateTimeFormatter.ofPattern(
                        if (locale.language == "pt") "dd/MM/uuuu" else "MM/dd/uuuu",
                        locale,
                    )
                )

    fun time(value: String, locale: Locale, use24Hour: Boolean): String =
        if (value.isEmpty()) ""
        else
            LocalTime.parse(value)
                .format(DateTimeFormatter.ofPattern(if (use24Hour) "HH:mm" else "h:mm a", locale))

    fun moment(value: Instant, locale: Locale, zone: ZoneId, use24Hour: Boolean): String {
        val local = value.atZone(zone)
        val pattern =
            (if (locale.language == "pt") "dd/MM/uuuu" else "MM/dd/uuuu") +
                if (use24Hour) " HH:mm" else " h:mm a"
        return local.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

