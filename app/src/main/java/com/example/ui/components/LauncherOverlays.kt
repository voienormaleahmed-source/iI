package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateTimeSnapshot
import com.example.data.InstalledAppRecord
import com.example.i18n.AppLanguage
import com.example.i18n.LauncherStrings
import com.example.model.AzkarCatalog
import com.example.model.AzkarDeckType
import com.example.model.CardThemeStyle
import com.example.model.PrayerKey
import com.example.model.PrayerSchedule
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.WarmAmber

@Composable
fun AzkarModalOverlay(
    deckType: AzkarDeckType,
    itemIndex: Int,
    currentCount: Int,
    language: AppLanguage,
    strings: LauncherStrings,
    cardThemeStyle: CardThemeStyle,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onStep: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val items = remember(deckType) { AzkarCatalog.itemsFor(deckType) }
    val safeIndex = itemIndex.coerceIn(0, items.lastIndex)
    val item = items[safeIndex]
    val title = when (deckType) {
        AzkarDeckType.MORNING -> strings.azkarMorningTitle
        AzkarDeckType.EVENING -> strings.azkarEveningTitle
        AzkarDeckType.SLEEP -> strings.azkarSleepTitle
        AzkarDeckType.TASBIH -> strings.azkarTasbihTitle
    }
    val completed = currentCount >= item.targetCount
    val countFocusRequester = remember { FocusRequester() }

    LaunchedEffect(deckType) {
        runCatching { countFocusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(ObsidianContainer.copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmAmber
                    )
                    Text(
                        text = "${safeIndex + 1} / ${items.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedText
                    )
                }

                TvGlassCard(
                    onClick = onClose,
                    cardThemeStyle = cardThemeStyle,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("azkar_close_button")
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeDrawer,
                            tint = PureWhite
                        )
                    }
                }
            }

            Text(
                text = item.arabicText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = PureWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (language != AppLanguage.ARABIC) {
                Text(
                    text = if (language == AppLanguage.FRENCH) item.frenchNote else item.englishNote,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LinearProgressIndicator(
                progress = { (currentCount.toFloat() / item.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = if (completed) EmeraldGlow else WarmAmber,
                trackColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvGlassCard(
                    onClick = { onStep(-1) },
                    cardThemeStyle = cardThemeStyle,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = PureWhite
                        )
                    }
                }

                TvGlassCard(
                    onClick = onIncrement,
                    cardThemeStyle = cardThemeStyle,
                    accentGlowColor = if (completed) EmeraldGlow else WarmAmber,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
                    modifier = Modifier
                        .focusRequester(countFocusRequester)
                        .testTag("azkar_count_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = if (completed) EmeraldGlow else WarmAmber
                        )
                        Text(
                            text = if (completed) strings.azkarCompleted else "$currentCount / ${item.targetCount}",
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            color = PureWhite
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvGlassCard(
                        onClick = onReset,
                        cardThemeStyle = cardThemeStyle,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.azkarReset,
                                tint = MutedText
                            )
                        }
                    }

                    TvGlassCard(
                        onClick = { onStep(1) },
                        cardThemeStyle = cardThemeStyle,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhite
                            )
                        }
                    }
                }
            }

            Text(
                text = strings.azkarTapHint,
                style = MaterialTheme.typography.labelMedium,
                color = MutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AllAppsModalOverlay(
    apps: List<InstalledAppRecord>,
    pinnedPackages: Set<String>,
    strings: LauncherStrings,
    cardThemeStyle: CardThemeStyle,
    onLaunchApp: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onClose: () -> Unit,
) {
    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { closeFocusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
                .background(ObsidianContainer.copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.allAppsModalTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )

                TvGlassCard(
                    onClick = onClose,
                    cardThemeStyle = cardThemeStyle,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(44.dp)
                        .focusRequester(closeFocusRequester)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeDrawer,
                            tint = PureWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 190.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(apps, key = { it.packageName }) { app ->
                    val isPinned = app.packageName in pinnedPackages
                    val bmp = remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TvGlassCard(
                            onClick = { onLaunchApp(app.packageName) },
                            cardThemeStyle = cardThemeStyle,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = app.label,
                                        tint = LuminousCyan,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        TvGlassCard(
                            onClick = { onTogglePin(app.packageName) },
                            cardThemeStyle = cardThemeStyle,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = if (isPinned) strings.unpinFromFavorites else strings.pinToFavorites,
                                    tint = if (isPinned) WarmAmber else MutedText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AmbientClockOverlay(
    dateTime: DateTimeSnapshot,
    prayerSchedule: PrayerSchedule,
    showNextPrayer: Boolean,
    strings: LauncherStrings,
    cardThemeStyle: CardThemeStyle,
    onDismiss: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val nextPrayerName = when (prayerSchedule.nextPrayerKey) {
        PrayerKey.FAJR -> strings.fajr
        PrayerKey.SUNRISE -> strings.sunrise
        PrayerKey.DHUHR -> strings.dhuhr
        PrayerKey.ASR -> strings.asr
        PrayerKey.MAGHRIB -> strings.maghrib
        PrayerKey.ISHA -> strings.isha
    }
    val nextTime = prayerSchedule.slots.firstOrNull { it.isNext }?.formattedTime.orEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(48.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = dateTime.clockText,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 104.sp, lineHeight = 110.sp),
                    color = PureWhite
                )
                if (dateTime.periodText.isNotBlank()) {
                    Text(
                        text = dateTime.periodText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MutedText,
                        modifier = Modifier.padding(bottom = 18.dp)
                    )
                }
            }
            Text(
                text = "${dateTime.hijriDateText}  •  ${dateTime.gregorianDateText}",
                style = MaterialTheme.typography.titleLarge,
                color = WarmAmber
            )
            if (showNextPrayer) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${strings.nextPrayerPrefix}: $nextPrayerName $nextTime (${prayerSchedule.remainingFormatted})",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftWhite
                )
            }
        }

        TvStatusPill(
            onClick = onDismiss,
            cardThemeStyle = cardThemeStyle,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .focusRequester(focusRequester)
                .testTag("ambient_clock_dismiss")
        ) {
            Text(
                text = strings.ambientClockHint,
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite
            )
        }
    }
}
