package com.albazi.prayerclock

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.*

data class PrayerTimes(
    val fajr: Double, val sunrise: Double, val dhuhr: Double,
    val asr: Double, val maghrib: Double, val isha: Double
) {
    fun asMap() = linkedMapOf(
        "Fajr" to fajr, "Dhuhr" to dhuhr, "Asr" to asr,
        "Maghrib" to maghrib, "Isha" to isha
    )
}

/**
 * Compact offline solar calculation implementation.
 * Karachi angles: Fajr 18°, Isha 18°. Hanafi Asr shadow factor = 2.
 * This is a practical baseline; compare against a locally authoritative timetable
 * before relying on it for formal religious timekeeping.
 */
object PrayerCalculator {
    private const val DTR = Math.PI / 180.0
    private fun norm(x: Double) = ((x % 360.0) + 360.0) % 360.0
    private fun julianDay(date: LocalDate): Double {
        var y = date.year
        var m = date.monthValue
        val d = date.dayOfMonth
        if (m <= 2) { y--; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + d + b - 1524.5
    }
    private fun solar(jd: Double): Triple<Double, Double, Double> {
        val d = jd - 2451545.0
        val g = norm(357.529 + 0.98560028 * d) * DTR
        val q = norm(280.459 + 0.98564736 * d)
        val l = norm(q + 1.915 * sin(g) + 0.020 * sin(2*g))
        val e = (23.439 - 0.00000036*d) * DTR
        val ra = atan2(cos(e)*sin(l*DTR), cos(l*DTR)) / DTR
        val decl = asin(sin(e)*sin(l*DTR)) / DTR
        val eq = q/15.0 - norm(ra)/15.0
        return Triple(decl, eq, l)
    }
    private fun hourAngle(lat: Double, decl: Double, altitude: Double): Double {
        val x = (sin(altitude*DTR) - sin(lat*DTR)*sin(decl*DTR)) /
                (cos(lat*DTR)*cos(decl*DTR))
        return if (x !in -1.0..1.0) Double.NaN else acos(x) / DTR / 15.0
    }
    fun calculate(
        date: LocalDate, latitude: Double, longitude: Double,
        zone: ZoneId = ZoneId.systemDefault(), hanafi: Boolean = true,
        fajrAngle: Double = 18.0, ishaAngle: Double = 18.0,
        minuteAdjustments: Map<String, Int> = emptyMap()
    ): PrayerTimes {
        val jd = julianDay(date) - longitude / 360.0
        val (decl, eq, _) = solar(jd)
        val noon = 12.0 - eq
        val fajr = noon - hourAngle(latitude, decl, -fajrAngle)
        val sunrise = noon - hourAngle(latitude, decl, -0.833)
        val sunset = noon + hourAngle(latitude, decl, -0.833)
        val maghrib = sunset
        val isha = noon + hourAngle(latitude, decl, -ishaAngle)
        val factor = if (hanafi) 2.0 else 1.0
        val angle = atan(1.0 / (factor + tan(abs(latitude-decl)*DTR)))
        val asr = noon + hourAngle(latitude, decl, angle / DTR)
        fun adj(name: String, value: Double) = value + (minuteAdjustments[name] ?: 0) / 60.0
        return PrayerTimes(
            adj("Fajr", fajr), sunrise, adj("Dhuhr", noon),
            adj("Asr", asr), adj("Maghrib", maghrib), adj("Isha", isha)
        )
    }
    fun format(hours: Double): String {
        if (!hours.isFinite()) return "--:--"
        val mins = ((hours * 60).roundToInt() % 1440 + 1440) % 1440
        return "%02d:%02d".format(mins / 60, mins % 60)
    }
}
