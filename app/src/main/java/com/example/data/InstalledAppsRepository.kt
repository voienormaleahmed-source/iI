package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import com.example.i18n.LauncherStrings
import com.example.model.LauncherAction
import com.example.model.LauncherCardItem
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmAmber

data class InstalledAppRecord(
    val packageName: String,
    val label: String,
    val iconBitmap: Bitmap?,
    val category: Int,
    val isTvLeanback: Boolean,
)

class InstalledAppsRepository(private val context: Context) {

    private val mediaKeywords = listOf(
        "youtube", "netflix", "prime", "disney", "plex", "kodi", "vlc",
        "spotify", "shahid", "osn", "tod", "twitch", "video", "music",
        "player", "media", "tv", "stream", "iptv", "podcast", "radio", "photos", "gallery"
    )

    fun loadInstalledApps(): List<InstalledAppRecord> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val map = linkedMapOf<String, InstalledAppRecord>()

        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val leanbackResolved = queryActivitiesCompat(pm, leanbackIntent)
        val standardResolved = queryActivitiesCompat(pm, launcherIntent)

        (leanbackResolved.map { it to true } + standardResolved.map { it to false }).forEach { (resolveInfo, isLeanback) ->
            val pkg = resolveInfo.activityInfo?.packageName ?: return@forEach
            if (pkg == selfPkg || pkg in map) return@forEach
            val appInfo = resolveInfo.activityInfo.applicationInfo
            val label = resolveInfo.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
            val icon = runCatching { resolveInfo.loadIcon(pm)?.toSafeBitmap(128) }.getOrNull()
            val category = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appInfo.category
            } else {
                ApplicationInfo.CATEGORY_UNDEFINED
            }
            map[pkg] = InstalledAppRecord(
                packageName = pkg,
                label = label,
                iconBitmap = icon,
                category = category,
                isTvLeanback = isLeanback
            )
        }

        return map.values.sortedBy { it.label.lowercase() }
    }

    fun buildFavoriteRow(
        apps: List<InstalledAppRecord>,
        pinnedPackages: Set<String>,
        strings: LauncherStrings,
    ): List<LauncherCardItem> {
        val pinned = apps.filter { it.packageName in pinnedPackages }
        val nonPinned = apps.filter { it.packageName !in pinnedPackages }
        val displayedApps = (pinned + nonPinned).take(8).mapIndexed { index, app ->
            val isPinned = app.packageName in pinnedPackages
            LauncherCardItem(
                id = "fav_${app.packageName}",
                title = app.label,
                subtitle = if (isPinned) strings.pinToFavorites else strings.categoryInstalledSubtitle,
                packageName = app.packageName,
                iconBitmap = app.iconBitmap,
                accentColor = accentForIndex(index),
                isFavorite = isPinned,
                action = LauncherAction.LaunchPackage(app.packageName)
            )
        }

        val quickTools = listOf(
            LauncherCardItem(
                id = "tool_all_apps",
                title = strings.allAppsShortcut,
                subtitle = strings.allAppsSubtitle,
                accentColor = LuminousCyan,
                action = LauncherAction.OpenAllApps
            ),
            LauncherCardItem(
                id = "tool_ambient_clock",
                title = strings.ambientClockApp,
                subtitle = strings.openAppHint,
                accentColor = WarmAmber,
                action = LauncherAction.OpenAmbientClock
            ),
            LauncherCardItem(
                id = "tool_settings",
                title = strings.systemSettingsApp,
                subtitle = strings.categoryUtilitySubtitle,
                accentColor = EmeraldGlow,
                action = LauncherAction.OpenSystemSettings
            )
        )

        return displayedApps + quickTools
    }

    fun buildMediaRow(
        apps: List<InstalledAppRecord>,
        pinnedPackages: Set<String>,
        strings: LauncherStrings,
    ): List<LauncherCardItem> {
        val mediaApps = apps.filter { record ->
            val isMediaCat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                (record.category == ApplicationInfo.CATEGORY_VIDEO ||
                    record.category == ApplicationInfo.CATEGORY_AUDIO ||
                    record.category == ApplicationInfo.CATEGORY_IMAGE)
            val pkgLower = record.packageName.lowercase()
            val lblLower = record.label.lowercase()
            isMediaCat || mediaKeywords.any { pkgLower.contains(it) || lblLower.contains(it) }
        }

        val fallbackPool = if (mediaApps.isNotEmpty()) mediaApps else apps.drop(4).ifEmpty { apps }
        val mediaCards = fallbackPool.take(8).mapIndexed { idx, app ->
            LauncherCardItem(
                id = "media_${app.packageName}",
                title = app.label,
                subtitle = strings.categoryMediaSubtitle,
                packageName = app.packageName,
                iconBitmap = app.iconBitmap,
                accentColor = accentForIndex(idx + 2),
                isFavorite = app.packageName in pinnedPackages,
                action = LauncherAction.LaunchPackage(app.packageName)
            )
        }

        val utilityMedia = listOf(
            LauncherCardItem(
                id = "media_display_settings",
                title = strings.displaySettingsApp,
                subtitle = strings.categoryUtilitySubtitle,
                accentColor = LuminousCyan,
                action = LauncherAction.OpenDisplaySettings
            ),
            LauncherCardItem(
                id = "media_wifi_settings",
                title = strings.wifiSettingsApp,
                subtitle = strings.categoryUtilitySubtitle,
                accentColor = SoftGold,
                action = LauncherAction.OpenWifiSettings
            )
        )

        return mediaCards + utilityMedia
    }

    fun launchPackage(packageName: String): Boolean {
        val pm = context.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openSystemAction(action: String): Boolean {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val opened = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (opened) return true

        val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(fallback)
            true
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun queryActivitiesCompat(pm: PackageManager, intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            pm.queryIntentActivities(intent, 0)
        }

    private fun Drawable.toSafeBitmap(sizePx: Int): Bitmap {
        if (this is BitmapDrawable && bitmap != null) {
            return bitmap
        }
        val w = intrinsicWidth.takeIf { it > 0 } ?: sizePx
        val h = intrinsicHeight.takeIf { it > 0 } ?: sizePx
        val clampedW = w.coerceAtMost(sizePx)
        val clampedH = h.coerceAtMost(sizePx)
        val bmp = Bitmap.createBitmap(clampedW, clampedH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bmp
    }

    private fun accentForIndex(index: Int): Color {
        val palette = listOf(LuminousCyan, WarmAmber, EmeraldGlow, SoftGold)
        return palette[index % palette.size]
    }
}
