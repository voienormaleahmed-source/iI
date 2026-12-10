package com.example

import com.example.data.PrayerTimesCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LauncherRowType
import com.example.i18n.StringsRepository
import com.example.model.CitiesCatalog
import com.example.model.PrayerKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherLogicTest {

    @Test
    fun `prayer times are ordered chronologically for Makkah`() {
        val makkah = CitiesCatalog.byId("makkah")
        val schedule = PrayerTimesCalculator.calculateForToday(
            city = makkah,
            use24Hour = true,
            language = AppLanguage.ARABIC
        )

        assertEquals(6, schedule.slots.size)
        val fajr = schedule.slots.first { it.key == PrayerKey.FAJR }.minutesFromMidnight
        val sunrise = schedule.slots.first { it.key == PrayerKey.SUNRISE }.minutesFromMidnight
        val dhuhr = schedule.slots.first { it.key == PrayerKey.DHUHR }.minutesFromMidnight
        val asr = schedule.slots.first { it.key == PrayerKey.ASR }.minutesFromMidnight
        val maghrib = schedule.slots.first { it.key == PrayerKey.MAGHRIB }.minutesFromMidnight
        val isha = schedule.slots.first { it.key == PrayerKey.ISHA }.minutesFromMidnight

        assertTrue(fajr < sunrise)
        assertTrue(sunrise < dhuhr)
        assertTrue(dhuhr < asr)
        assertTrue(asr < maghrib)
        assertTrue(maghrib < isha)
    }

    @Test
    fun `trilingual strings cover all rows and RTL settings`() {
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.FRENCH.isRtl)

        AppLanguage.entries.forEach { lang ->
            val strings = StringsRepository.forLanguage(lang)
            LauncherRowType.entries.forEach { row ->
                assertFalse(strings.rowTitles[row].isNullOrBlank())
            }
        }
    }
}
