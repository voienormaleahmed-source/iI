package com.example.data

import com.example.i18n.AppLanguage
import com.example.model.CityCoordinate
import com.example.model.PrayerKey
import com.example.model.PrayerSchedule
import com.example.model.PrayerSlot
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimesCalculator {

    fun calculateForToday(
        city: CityCoordinate,
        use24Hour: Boolean,
        language: AppLanguage,
        nowMillis: Long = System.currentTimeMillis(),
    ): PrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(nowMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd + 0.5)

        val dhuhrHours = fixHour(12.0 + tzHours - city.longitude / 15.0 - eqTime)
        val sunriseHours = dhuhrHours - sunAngleTime(0.833, city.latitude, declination)
        val sunsetHours = dhuhrHours + sunAngleTime(0.833, city.latitude, declination)

        val fajrAngle = if (city.isUmmAlQuraIsha) 18.5 else 18.0
        val fajrHours = dhuhrHours - sunAngleTime(fajrAngle, city.latitude, declination)

        val asrHours = dhuhrHours + asrTime(1.0, city.latitude, declination)
        val maghribHours = sunsetHours
        val ishaHours = if (city.isUmmAlQuraIsha) {
            maghribHours + 1.5 // Umm al-Qura 90 min after Maghrib
        } else {
            dhuhrHours + sunAngleTime(17.5, city.latitude, declination)
        }

        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val rawList = listOf(
            PrayerKey.FAJR to toMinutes(fajrHours),
            PrayerKey.SUNRISE to toMinutes(sunriseHours),
            PrayerKey.DHUHR to toMinutes(dhuhrHours),
            PrayerKey.ASR to toMinutes(asrHours),
            PrayerKey.MAGHRIB to toMinutes(maghribHours),
            PrayerKey.ISHA to toMinutes(ishaHours)
        )

        val nextEntry = rawList.firstOrNull { it.second > currentMinutes }
        val nextKey = nextEntry?.first ?: PrayerKey.FAJR
        val remainingMinutes = if (nextEntry != null) {
            nextEntry.second - currentMinutes
        } else {
            (24 * 60 - currentMinutes) + rawList.first().second
        }

        val slots = rawList.map { (key, mins) ->
            PrayerSlot(
                key = key,
                formattedTime = formatMinutes(mins, use24Hour, language),
                minutesFromMidnight = mins,
                isNext = key == nextKey
            )
        }

        val remHours = remainingMinutes / 60
        val remMins = remainingMinutes % 60
        val remainingFormatted = when (language) {
            AppLanguage.ARABIC -> if (remHours > 0) "$remHours س $remMins د" else "$remMins د"
            else -> if (remHours > 0) "${remHours}h ${remMins}m" else "${remMins}m"
        }

        return PrayerSchedule(
            cityId = city.id,
            slots = slots,
            nextPrayerKey = nextKey,
            remainingFormatted = remainingFormatted
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqt
    }

    private fun sunAngleTime(angleDeg: Double, latDeg: Double, declDeg: Double): Double {
        val numerator = -sinDeg(angleDeg) - sinDeg(latDeg) * sinDeg(declDeg)
        val denominator = cosDeg(latDeg) * cosDeg(declDeg)
        val cosVal = (numerator / denominator).coerceIn(-1.0, 1.0)
        return acosDeg(cosVal) / 15.0
    }

    private fun asrTime(factor: Double, latDeg: Double, declDeg: Double): Double {
        val altitudeDeg = Math.toDegrees(atan(1.0 / (factor + tanDeg(kotlin.math.abs(latDeg - declDeg)))))
        return sunAngleTime(-altitudeDeg, latDeg, declDeg)
    }

    private fun toMinutes(hours: Double): Int {
        val normalized = fixHour(hours)
        return (normalized * 60.0 + 0.5).toInt() % (24 * 60)
    }

    private fun formatMinutes(minutes: Int, use24Hour: Boolean, language: AppLanguage): String {
        val h24 = (minutes / 60) % 24
        val m = minutes % 60
        return if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", h24, m)
        } else {
            val h12 = when {
                h24 == 0 -> 12
                h24 > 12 -> h24 - 12
                else -> h24
            }
            val period = if (h24 < 12) {
                if (language == AppLanguage.ARABIC) "ص" else "AM"
            } else {
                if (language == AppLanguage.ARABIC) "م" else "PM"
            }
            String.format(Locale.US, "%d:%02d %s", h12, m, period)
        }
    }

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double): Double = a - 24.0 * floor(a / 24.0)
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun tanDeg(d: Double): Double = tan(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
