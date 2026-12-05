package com.albazi.prayerclock

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PrayerCalculatorTest {
    @Test fun karachiTimesAreFiniteForBatkhela() {
        val t = PrayerCalculator.calculate(LocalDate.of(2026, 12, 5), 34.62, 71.97)
        assertTrue(t.fajr.isFinite())
        assertTrue(t.dhuhr.isFinite())
        assertTrue(t.asr.isFinite())
        assertTrue(t.maghrib.isFinite())
        assertTrue(t.isha.isFinite())
        assertTrue(t.fajr < t.dhuhr && t.dhuhr < t.maghrib && t.maghrib < t.isha)
    }
}
