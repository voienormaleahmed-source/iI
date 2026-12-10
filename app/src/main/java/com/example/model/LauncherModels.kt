package com.example.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.LauncherRowType

enum class CardThemeStyle(val id: String) {
    GLASS("glass"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): CardThemeStyle =
            entries.firstOrNull { it.id == id } ?: GLASS
    }
}

enum class VignetteLevel(val id: String, val alphaTop: Float, val alphaBottom: Float) {
    SUBTLE("subtle", 0.25f, 0.45f),
    BALANCED("balanced", 0.38f, 0.65f),
    DEEP("deep", 0.55f, 0.82f);

    companion object {
        fun fromId(id: String?): VignetteLevel =
            entries.firstOrNull { it.id == id } ?: BALANCED
    }
}

data class WallpaperOption(
    val id: String,
    @DrawableRes val drawableRes: Int?,
    val gradientColors: List<Color>,
    val accentColor: Color,
)

object WallpapersCatalog {
    val all: List<WallpaperOption> = listOf(
        WallpaperOption(
            id = "night_oasis",
            drawableRes = R.drawable.img_wallpaper_night_oasis,
            gradientColors = listOf(Color(0xFF0A1024), Color(0xFF1A2644)),
            accentColor = Color(0xFFF6C46D)
        ),
        WallpaperOption(
            id = "aurora_peaks",
            drawableRes = R.drawable.img_wallpaper_aurora_peaks,
            gradientColors = listOf(Color(0xFF07161B), Color(0xFF0E343B)),
            accentColor = Color(0xFF5EEAD4)
        ),
        WallpaperOption(
            id = "arabesque_obsidian",
            drawableRes = R.drawable.img_wallpaper_arabesque_obsidian,
            gradientColors = listOf(Color(0xFF0E1015), Color(0xFF1C2029)),
            accentColor = Color(0xFFE8B86D)
        ),
        WallpaperOption(
            id = "ocean_horizon",
            drawableRes = R.drawable.img_wallpaper_ocean_horizon,
            gradientColors = listOf(Color(0xFF071121), Color(0xFF152946)),
            accentColor = Color(0xFF7DD3FC)
        ),
        WallpaperOption(
            id = "silk_gradient",
            drawableRes = null,
            gradientColors = listOf(Color(0xFF060913), Color(0xFF131D36), Color(0xFF0D2832)),
            accentColor = Color(0xFF5EEAD4)
        ),
        WallpaperOption(
            id = "amber_dusk",
            drawableRes = null,
            gradientColors = listOf(Color(0xFF0C0A14), Color(0xFF281928), Color(0xFF1C1410)),
            accentColor = Color(0xFFF6C46D)
        )
    )

    fun byId(id: String?): WallpaperOption =
        all.firstOrNull { it.id == id } ?: all.first()
}

data class CityCoordinate(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isUmmAlQuraIsha: Boolean = false,
)

object CitiesCatalog {
    val all: List<CityCoordinate> = listOf(
        CityCoordinate("makkah", 21.3891, 39.8579, "Asia/Riyadh", isUmmAlQuraIsha = true),
        CityCoordinate("madinah", 24.5247, 39.5692, "Asia/Riyadh", isUmmAlQuraIsha = true),
        CityCoordinate("riyadh", 24.7136, 46.6753, "Asia/Riyadh", isUmmAlQuraIsha = true),
        CityCoordinate("cairo", 30.0444, 31.2357, "Africa/Cairo"),
        CityCoordinate("dubai", 25.2048, 55.2708, "Asia/Dubai"),
        CityCoordinate("casablanca", 33.5731, -7.5898, "Africa/Casablanca"),
        CityCoordinate("amman", 31.9454, 35.9284, "Asia/Amman"),
        CityCoordinate("istanbul", 41.0082, 28.9784, "Europe/Istanbul"),
        CityCoordinate("paris", 48.8566, 2.3522, "Europe/Paris"),
        CityCoordinate("london", 51.5072, -0.1276, "Europe/London")
    )

    fun byId(id: String?): CityCoordinate =
        all.firstOrNull { it.id == id } ?: all.first()
}

enum class PrayerKey {
    FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA
}

data class PrayerSlot(
    val key: PrayerKey,
    val formattedTime: String,
    val minutesFromMidnight: Int,
    val isNext: Boolean,
)

data class PrayerSchedule(
    val cityId: String,
    val slots: List<PrayerSlot>,
    val nextPrayerKey: PrayerKey,
    val remainingFormatted: String,
)

enum class AzkarDeckType(val id: String) {
    MORNING("morning"),
    EVENING("evening"),
    SLEEP("sleep"),
    TASBIH("tasbih")
}

data class DhikrItem(
    val arabicText: String,
    val englishNote: String,
    val frenchNote: String,
    val targetCount: Int,
)

object AzkarCatalog {
    fun itemsFor(type: AzkarDeckType): List<DhikrItem> = when (type) {
        AzkarDeckType.MORNING -> listOf(
            DhikrItem(
                arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
                englishNote = "We have reached the morning and at this very time all sovereignty belongs to Allah.",
                frenchNote = "Nous voici au matin et la royauté appartient à Allah, louange à Allah.",
                targetCount = 1
            ),
            DhikrItem(
                arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
                englishNote = "In the Name of Allah, with whose Name nothing on earth or in heaven can cause harm.",
                frenchNote = "Au nom d'Allah, nul ne peut nuire en Sa présence sur terre comme au ciel.",
                targetCount = 3
            ),
            DhikrItem(
                arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ: عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ",
                englishNote = "Glory and praise be to Allah by the number of His creation and His pleasure.",
                frenchNote = "Gloire et louange à Allah autant que le nombre de Ses créatures.",
                targetCount = 3
            )
        )

        AzkarDeckType.EVENING -> listOf(
            DhikrItem(
                arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
                englishNote = "We have reached the evening and all sovereignty belongs to Allah.",
                frenchNote = "Nous voici au soir et la royauté appartient à Allah.",
                targetCount = 1
            ),
            DhikrItem(
                arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
                englishNote = "I seek refuge in the perfect words of Allah from the evil of what He created.",
                frenchNote = "Je cherche refuge auprès des paroles parfaites d'Allah contre le mal de Sa création.",
                targetCount = 3
            ),
            DhikrItem(
                arabicText = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
                englishNote = "Allah is sufficient for me; there is no deity except Him. Upon Him I rely.",
                frenchNote = "Allah me suffit, point de divinité que Lui, en Lui je place ma confiance.",
                targetCount = 7
            )
        )

        AzkarDeckType.SLEEP -> listOf(
            DhikrItem(
                arabicText = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا",
                englishNote = "In Your Name, my Lord, I lie down, and in Your Name I rise.",
                frenchNote = "En Ton nom, Seigneur, je me couche et en Ton nom je me lève.",
                targetCount = 1
            ),
            DhikrItem(
                arabicText = "سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (34)",
                englishNote = "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (34) before sleep.",
                frenchNote = "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (34) avant de dormir.",
                targetCount = 33
            )
        )

        AzkarDeckType.TASBIH -> listOf(
            DhikrItem(
                arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                englishNote = "Glory be to Allah and praise Him; Glory be to Allah the Almighty.",
                frenchNote = "Gloire et louange à Allah, gloire à Allah le Tout-Puissant.",
                targetCount = 33
            ),
            DhikrItem(
                arabicText = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
                englishNote = "None has the right to be worshipped except Allah alone without partner.",
                frenchNote = "Nulle divinité n'est digne d'adoration sauf Allah seul sans associé.",
                targetCount = 33
            ),
            DhikrItem(
                arabicText = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
                englishNote = "I seek forgiveness from Allah the Almighty and repent to Him.",
                frenchNote = "Je demande pardon à Allah l'Immense et je me repens à Lui.",
                targetCount = 100
            )
        )
    }
}

sealed interface LauncherAction {
    data class LaunchPackage(val packageName: String) : LauncherAction
    data object OpenWifiSettings : LauncherAction
    data object OpenSystemSettings : LauncherAction
    data object OpenDisplaySettings : LauncherAction
    data object OpenAllApps : LauncherAction
    data object OpenAmbientClock : LauncherAction
    data class OpenAzkar(val deckType: AzkarDeckType) : LauncherAction
}

data class LauncherCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val packageName: String? = null,
    val iconBitmap: Bitmap? = null,
    val accentColor: Color,
    val badgeText: String? = null,
    val isFavorite: Boolean = false,
    val action: LauncherAction,
)

enum class NetworkTransport {
    WIFI, ETHERNET, CELLULAR, OFFLINE
}

data class LauncherPreferences(
    val language: AppLanguage = AppLanguage.ARABIC,
    val wallpaperId: String = "night_oasis",
    val cardThemeStyle: CardThemeStyle = CardThemeStyle.GLASS,
    val vignetteLevel: VignetteLevel = VignetteLevel.BALANCED,
    val use24HourClock: Boolean = true,
    val salatModeEnabled: Boolean = true,
    val selectedCityId: String = "makkah",
    val rowOrder: List<LauncherRowType> = LauncherRowType.defaultOrder,
    val hiddenRows: Set<LauncherRowType> = emptySet(),
    val pinnedPackages: Set<String> = emptySet(),
)
