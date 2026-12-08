package com.frauto.launcher.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DayNightScheduleTest {

    @Test
    fun defaultWindow_wrapsMidnight() {
        assertTrue(DayNightSchedule.isNightHour(19))
        assertTrue(DayNightSchedule.isNightHour(23))
        assertTrue(DayNightSchedule.isNightHour(0))
        assertTrue(DayNightSchedule.isNightHour(6))
        assertFalse(DayNightSchedule.isNightHour(7))
        assertFalse(DayNightSchedule.isNightHour(12))
        assertFalse(DayNightSchedule.isNightHour(18))
    }

    @Test
    fun nonWrappingWindow() {
        assertTrue(DayNightSchedule.isNightHour(2, nightStart = 1, dayStart = 5))
        assertFalse(DayNightSchedule.isNightHour(5, nightStart = 1, dayStart = 5))
        assertFalse(DayNightSchedule.isNightHour(0, nightStart = 1, dayStart = 5))
    }

    @Test
    fun resolve_respectsMode() {
        assertEquals(true, DayNightSchedule.resolveNight(ThemeMode.AUTO_TIME, 22))
        assertEquals(false, DayNightSchedule.resolveNight(ThemeMode.AUTO_TIME, 10))
        assertEquals(true, DayNightSchedule.resolveNight(ThemeMode.NIGHT, 10))
        assertEquals(false, DayNightSchedule.resolveNight(ThemeMode.DAY, 22))
        assertNull(DayNightSchedule.resolveNight(ThemeMode.SYSTEM, 22))
    }

    @Test
    fun fromName_fallsBackToDefault() {
        assertEquals(ThemeMode.NIGHT, ThemeMode.fromName("NIGHT"))
        assertEquals(ThemeMode.DEFAULT, ThemeMode.fromName(null))
        assertEquals(ThemeMode.DEFAULT, ThemeMode.fromName("bogus"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidHour_throws() {
        DayNightSchedule.isNightHour(24)
    }
}
