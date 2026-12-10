package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.i18n.LauncherRowType
import com.example.model.CardThemeStyle
import com.example.model.LauncherPreferences
import com.example.model.VignetteLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "qamar_tv_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CARD_THEME_STYLE = stringPreferencesKey("card_theme_style")
        val VIGNETTE_LEVEL = stringPreferencesKey("vignette_level")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour_clock")
        val SALAT_MODE_ENABLED = booleanPreferencesKey("salat_mode_enabled")
        val CITY_ID = stringPreferencesKey("selected_city_id")
        val ROW_ORDER = stringPreferencesKey("row_order")
        val HIDDEN_ROWS = stringSetPreferencesKey("hidden_rows")
        val PINNED_PACKAGES = stringSetPreferencesKey("pinned_packages")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        val rawOrder = prefs[Keys.ROW_ORDER]
        val parsedOrder = rawOrder
            ?.split(",")
            ?.mapNotNull { LauncherRowType.fromId(it.trim()) }
            ?.distinct()
            ?.let { existing ->
                val missing = LauncherRowType.defaultOrder.filterNot { it in existing }
                existing + missing
            }
            ?: LauncherRowType.defaultOrder

        val hidden = prefs[Keys.HIDDEN_ROWS]
            ?.mapNotNull { LauncherRowType.fromId(it) }
            ?.toSet()
            ?: emptySet()

        LauncherPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: "night_oasis",
            cardThemeStyle = CardThemeStyle.fromId(prefs[Keys.CARD_THEME_STYLE]),
            vignetteLevel = VignetteLevel.fromId(prefs[Keys.VIGNETTE_LEVEL]),
            use24HourClock = prefs[Keys.USE_24_HOUR] ?: true,
            salatModeEnabled = prefs[Keys.SALAT_MODE_ENABLED] ?: true,
            selectedCityId = prefs[Keys.CITY_ID] ?: "makkah",
            rowOrder = parsedOrder,
            hiddenRows = hidden,
            pinnedPackages = prefs[Keys.PINNED_PACKAGES] ?: emptySet()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.launcherDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setWallpaper(wallpaperId: String) {
        context.launcherDataStore.edit { it[Keys.WALLPAPER_ID] = wallpaperId }
    }

    suspend fun setCardThemeStyle(style: CardThemeStyle) {
        context.launcherDataStore.edit { it[Keys.CARD_THEME_STYLE] = style.id }
    }

    suspend fun setVignetteLevel(level: VignetteLevel) {
        context.launcherDataStore.edit { it[Keys.VIGNETTE_LEVEL] = level.id }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun setSalatModeEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.SALAT_MODE_ENABLED] = enabled }
    }

    suspend fun setCity(cityId: String) {
        context.launcherDataStore.edit { it[Keys.CITY_ID] = cityId }
    }

    suspend fun toggleRowVisibility(rowType: LauncherRowType) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_ROWS]?.toMutableSet() ?: mutableSetOf()
            if (rowType.id in current) {
                current.remove(rowType.id)
            } else {
                // Keep at least one row visible
                val visibleCount = LauncherRowType.entries.count { it.id !in current }
                if (visibleCount > 1) {
                    current.add(rowType.id)
                }
            }
            prefs[Keys.HIDDEN_ROWS] = current
        }
    }

    suspend fun moveRow(rowType: LauncherRowType, moveUp: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val raw = prefs[Keys.ROW_ORDER]
            val order = raw
                ?.split(",")
                ?.mapNotNull { LauncherRowType.fromId(it.trim()) }
                ?.distinct()
                ?.toMutableList()
                ?: LauncherRowType.defaultOrder.toMutableList()

            LauncherRowType.defaultOrder.forEach {
                if (it !in order) order.add(it)
            }

            val salatEnabled = prefs[Keys.SALAT_MODE_ENABLED] ?: true
            val idx = order.indexOf(rowType)
            if (idx != -1) {
                val step = if (moveUp) -1 else 1
                var target = idx + step
                while (target in order.indices && !salatEnabled && order[target] == LauncherRowType.PRAYER_AZKAR) {
                    target += step
                }
                if (target in order.indices) {
                    val swapped = order[target]
                    order[target] = rowType
                    order[idx] = swapped
                    prefs[Keys.ROW_ORDER] = order.joinToString(",") { it.id }
                }
            }
        }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (packageName in current) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = current
        }
    }
}
