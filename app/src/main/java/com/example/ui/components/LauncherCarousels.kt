package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LauncherStrings
import com.example.model.AzkarDeckType
import com.example.model.CardThemeStyle
import com.example.model.LauncherAction
import com.example.model.LauncherCardItem
import com.example.model.PrayerKey
import com.example.model.PrayerSchedule
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmAmber

@Composable
fun CarouselSectionHeader(
    title: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(accentColor)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AppsCarouselRow(
    title: String,
    accentColor: Color,
    cards: List<LauncherCardItem>,
    cardThemeStyle: CardThemeStyle,
    firstItemFocusRequester: FocusRequester? = null,
    onCardClick: (LauncherCardItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        CarouselSectionHeader(title = title, accentColor = accentColor)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            itemsIndexed(cards, key = { _, item -> item.id }) { index, item ->
                val itemModifier = if (index == 0 && firstItemFocusRequester != null) {
                    Modifier.focusRequester(firstItemFocusRequester)
                } else {
                    Modifier
                }
                LauncherAppTileCard(
                    item = item,
                    cardThemeStyle = cardThemeStyle,
                    onClick = { onCardClick(item) },
                    modifier = itemModifier.testTag("card_${item.id}")
                )
            }
        }
    }
}

@Composable
fun LauncherAppTileCard(
    item: LauncherCardItem,
    cardThemeStyle: CardThemeStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconBitmap = remember(item.iconBitmap) { item.iconBitmap?.asImageBitmap() }

    TvGlassCard(
        onClick = onClick,
        cardThemeStyle = cardThemeStyle,
        accentGlowColor = item.accentColor,
        modifier = modifier
            .width(198.dp)
            .height(116.dp),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(14.dp)
    ) { isFocused ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle accent ambient glow in top corner
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.TopEnd)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                item.accentColor.copy(alpha = if (isFocused) 0.28f else 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            Icon(
                                imageVector = fallbackIconForAction(item.action),
                                contentDescription = item.title,
                                tint = item.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    if (item.isFavorite) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = WarmAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFocused) PureWhite.copy(alpha = 0.85f) else MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PrayerAndAzkarCarouselRow(
    title: String,
    strings: LauncherStrings,
    prayerSchedule: PrayerSchedule,
    cardThemeStyle: CardThemeStyle,
    firstItemFocusRequester: FocusRequester? = null,
    onPrayerWidgetClick: () -> Unit,
    onOpenAzkar: (AzkarDeckType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val azkarCards = remember(strings) {
        listOf(
            Triple(AzkarDeckType.MORNING, strings.azkarMorningTitle, WarmAmber to Icons.Rounded.WbSunny),
            Triple(AzkarDeckType.EVENING, strings.azkarEveningTitle, LuminousCyan to Icons.Rounded.Brightness4),
            Triple(AzkarDeckType.SLEEP, strings.azkarSleepTitle, SoftGold to Icons.Rounded.Bedtime),
            Triple(AzkarDeckType.TASBIH, strings.azkarTasbihTitle, EmeraldGlow to Icons.Rounded.TouchApp)
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        CarouselSectionHeader(title = title, accentColor = WarmAmber)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "prayer_times_widget") {
                val widgetMod = if (firstItemFocusRequester != null) {
                    Modifier.focusRequester(firstItemFocusRequester)
                } else {
                    Modifier
                }
                PrayerTimesWidgetCard(
                    strings = strings,
                    schedule = prayerSchedule,
                    cardThemeStyle = cardThemeStyle,
                    onClick = onPrayerWidgetClick,
                    modifier = widgetMod.testTag("prayer_times_widget_card")
                )
            }

            itemsIndexed(azkarCards, key = { _, item -> item.first.id }) { _, (deckType, cardTitle, visual) ->
                val (accent, icon) = visual
                TvGlassCard(
                    onClick = { onOpenAzkar(deckType) },
                    cardThemeStyle = cardThemeStyle,
                    accentGlowColor = accent,
                    modifier = Modifier
                        .width(198.dp)
                        .height(132.dp)
                        .testTag("azkar_card_${deckType.id}"),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(14.dp)
                ) { isFocused ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = cardTitle,
                                    tint = accent,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = accent.copy(alpha = if (isFocused) 0.9f else 0.45f),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = cardTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.azkarSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFocused) PureWhite.copy(alpha = 0.85f) else MutedText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesWidgetCard(
    strings: LauncherStrings,
    schedule: PrayerSchedule,
    cardThemeStyle: CardThemeStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cityLabel = strings.cityNames[schedule.cityId] ?: schedule.cityId

    TvGlassCard(
        onClick = onClick,
        cardThemeStyle = cardThemeStyle,
        accentGlowColor = WarmAmber,
        modifier = modifier
            .width(386.dp)
            .height(132.dp),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mosque,
                        contentDescription = null,
                        tint = WarmAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = cityLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WarmAmber.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${strings.remainingLabel}: ${schedule.remainingFormatted}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = WarmAmber,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                schedule.slots.forEach { slot ->
                    val name = when (slot.key) {
                        PrayerKey.FAJR -> strings.fajr
                        PrayerKey.SUNRISE -> strings.sunrise
                        PrayerKey.DHUHR -> strings.dhuhr
                        PrayerKey.ASR -> strings.asr
                        PrayerKey.MAGHRIB -> strings.maghrib
                        PrayerKey.ISHA -> strings.isha
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (slot.isNext) WarmAmber.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.05f)
                            )
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (slot.isNext) WarmAmber else MutedText,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = slot.formattedTime.substringBefore(" "),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (slot.isNext) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = PureWhite,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun fallbackIconForAction(action: LauncherAction): ImageVector = when (action) {
    LauncherAction.OpenAllApps -> Icons.Rounded.Apps
    LauncherAction.OpenAmbientClock -> Icons.Rounded.Schedule
    LauncherAction.OpenDisplaySettings -> Icons.Rounded.DisplaySettings
    LauncherAction.OpenSystemSettings -> Icons.Rounded.Settings
    LauncherAction.OpenWifiSettings -> Icons.Rounded.Wifi
    is LauncherAction.OpenAzkar -> Icons.Rounded.Favorite
    is LauncherAction.LaunchPackage -> Icons.Rounded.Apps
}
