package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateTimeSnapshot
import com.example.i18n.LauncherStrings
import com.example.model.CardThemeStyle
import com.example.model.NetworkTransport
import com.example.model.PrayerKey
import com.example.model.PrayerSchedule
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.WarmAmber

@Composable
fun TopStatusBar(
    strings: LauncherStrings,
    dateTime: DateTimeSnapshot,
    networkTransport: NetworkTransport,
    prayerSchedule: PrayerSchedule,
    showNextPrayer: Boolean,
    cardThemeStyle: CardThemeStyle,
    settingsFocusRequester: FocusRequester,
    onWifiClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNextPrayerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Start Group (Right side in Arabic RTL, Left in EN/FR): Settings + Wi-Fi + Next Prayer Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TvStatusPill(
                onClick = onSettingsClick,
                cardThemeStyle = cardThemeStyle,
                modifier = Modifier
                    .focusRequester(settingsFocusRequester)
                    .testTag("settings_button"),
                horizontalPadding = 12.dp,
                verticalPadding = 10.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.settingsTitle,
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        maxLines = 1
                    )
                }
            }

            TvStatusPill(
                onClick = onWifiClick,
                cardThemeStyle = cardThemeStyle,
                modifier = Modifier.testTag("wifi_status_button"),
                horizontalPadding = 12.dp,
                verticalPadding = 10.dp
            ) {
                val (icon, tint, label) = when (networkTransport) {
                    NetworkTransport.WIFI -> Triple(Icons.Rounded.Wifi, EmeraldGlow, strings.wifiConnected)
                    NetworkTransport.ETHERNET -> Triple(Icons.Rounded.SettingsEthernet, LuminousCyan, strings.ethernetConnected)
                    NetworkTransport.CELLULAR -> Triple(Icons.Rounded.SignalCellularAlt, LuminousCyan, strings.wifiConnected)
                    NetworkTransport.OFFLINE -> Triple(Icons.Rounded.WifiOff, CoralAlert, strings.offlineStatus)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(tint)
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (showNextPrayer) {
                TvStatusPill(
                    onClick = onNextPrayerClick,
                    cardThemeStyle = cardThemeStyle,
                    modifier = Modifier.testTag("next_prayer_pill"),
                    horizontalPadding = 12.dp,
                    verticalPadding = 10.dp
                ) {
                    val nextName = when (prayerSchedule.nextPrayerKey) {
                        PrayerKey.FAJR -> strings.fajr
                        PrayerKey.SUNRISE -> strings.sunrise
                        PrayerKey.DHUHR -> strings.dhuhr
                        PrayerKey.ASR -> strings.asr
                        PrayerKey.MAGHRIB -> strings.maghrib
                        PrayerKey.ISHA -> strings.isha
                    }
                    val nextTime = prayerSchedule.slots.firstOrNull { it.isNext }?.formattedTime.orEmpty()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = strings.nextPrayerPrefix,
                            tint = WarmAmber,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "$nextName $nextTime",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            maxLines = 1
                        )
                        Text(
                            text = "• ${prayerSchedule.remainingFormatted}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmAmber,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // End Group (Left side in Arabic RTL, Right in EN/FR): Crisp Digital Clock & Hijri/Gregorian Date
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.testTag("clock_date_header")
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = dateTime.clockText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 42.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = PureWhite,
                    maxLines = 1
                )
                if (dateTime.periodText.isNotBlank()) {
                    Text(
                        text = dateTime.periodText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MutedText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = dateTime.hijriDateText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = WarmAmber,
                    maxLines = 1
                )
                Spacer(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                )
                Text(
                    text = dateTime.gregorianDateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                    maxLines = 1
                )
            }
        }
    }
}
