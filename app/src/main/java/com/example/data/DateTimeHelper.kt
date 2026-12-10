package com.example.data

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.example.i18n.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DateTimeSnapshot(
    val clockText: String,
    val periodText: String,
    val hijriDateText: String,
    val gregorianDateText: String,
)

object DateTimeHelper {

    private val arabicHijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val englishHijriMonths = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val frenchHijriMonths = listOf(
        "Mouharram", "Safar", "Rabi al-Awal", "Rabi al-Thani",
        "Joumada al-Oula", "Joumada al-Akhira", "Rajab", "Chaabane",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )

    fun snapshot(
        language: AppLanguage,
        use24Hour: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
    ): DateTimeSnapshot {
        val now = Date(nowMillis)
        val locale = when (language) {
            AppLanguage.ARABIC -> Locale("ar")
            AppLanguage.ENGLISH -> Locale.ENGLISH
            AppLanguage.FRENCH -> Locale.FRENCH
        }

        val clockFormat = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm", Locale.US)
        val clockText = clockFormat.format(now)

        val periodText = if (use24Hour) {
            ""
        } else {
            val hour = SimpleDateFormat("H", Locale.US).format(now).toIntOrNull() ?: 0
            when (language) {
                AppLanguage.ARABIC -> if (hour < 12) "ص" else "م"
                else -> if (hour < 12) "AM" else "PM"
            }
        }

        val gregorianPattern = when (language) {
            AppLanguage.ARABIC -> "EEEE، d MMMM yyyy"
            AppLanguage.ENGLISH -> "EEE, MMM d, yyyy"
            AppLanguage.FRENCH -> "EEE d MMMM yyyy"
        }
        val gregorianText = SimpleDateFormat(gregorianPattern, locale).format(now)

        val islamicCal = IslamicCalendar(ULocale.ENGLISH).apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            timeInMillis = nowMillis
        }
        val hDay = islamicCal.get(IslamicCalendar.DATE)
        val hMonthIndex = islamicCal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val hYear = islamicCal.get(IslamicCalendar.YEAR)

        val hijriText = when (language) {
            AppLanguage.ARABIC -> "$hDay ${arabicHijriMonths[hMonthIndex]} $hYear هـ"
            AppLanguage.ENGLISH -> "$hDay ${englishHijriMonths[hMonthIndex]} $hYear AH"
            AppLanguage.FRENCH -> "$hDay ${frenchHijriMonths[hMonthIndex]} $hYear H"
        }

        return DateTimeSnapshot(
            clockText = clockText,
            periodText = periodText,
            hijriDateText = hijriText,
            gregorianDateText = gregorianText
        )
    }
}
