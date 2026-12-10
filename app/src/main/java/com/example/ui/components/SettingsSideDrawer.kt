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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LauncherRowType
import com.example.i18n.LauncherStrings
import com.example.model.CardThemeStyle
import com.example.model.CitiesCatalog
import com.example.model.LauncherPreferences
import com.example.model.VignetteLevel
import com.example.model.WallpapersCatalog
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.WarmAmber

@Composable
fun SettingsSideDrawer(
    preferences: LauncherPreferences,
    strings: LauncherStrings,
    closeFocusRequester: FocusRequester,
    onClose: () -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onSelectCardTheme: (CardThemeStyle) -> Unit,
    onSelectVignette: (VignetteLevel) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectClock24h: (Boolean) -> Unit,
    onSelectSalatMode: (Boolean) -> Unit,
    onSelectCity: (String) -> Unit,
    onToggleRowVisibility: (LauncherRowType) -> Unit,
    onMoveRow: (LauncherRowType, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val panelColor = if (preferences.cardThemeStyle == CardThemeStyle.GLASS) {
        Color(0xD90E1420)
    } else {
        ObsidianContainer.copy(alpha = 0.96f)
    }

    Box(
        modifier = modifier
            .width(410.dp)
            .fillMaxHeight()
            .background(panelColor)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.16f)
            )
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .testTag("settings_side_drawer")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Drawer Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Text(
                        text = strings.settingsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                }

                TvGlassCard(
                    onClick = onClose,
                    cardThemeStyle = preferences.cardThemeStyle,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(44.dp)
                        .focusRequester(closeFocusRequester)
                        .testTag("drawer_close_button")
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeDrawer,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 1. Dynamic Wallpaper Picker
                item {
                    DrawerSectionLabel(strings.wallpaperSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(WallpapersCatalog.all, key = { it.id }) { wp ->
                            val isSelected = wp.id == preferences.wallpaperId
                            TvGlassCard(
                                onClick = { onSelectWallpaper(wp.id) },
                                cardThemeStyle = preferences.cardThemeStyle,
                                accentGlowColor = wp.accentColor,
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(74.dp)
                                    .testTag("wallpaper_option_${wp.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (wp.drawableRes != null) {
                                        Image(
                                            painter = painterResource(id = wp.drawableRes),
                                            contentDescription = strings.wallpaperNames[wp.id] ?: wp.id,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Brush.linearGradient(wp.gradientColors))
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                                )
                                            )
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldGlow),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = strings.wallpaperNames[wp.id] ?: wp.id,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Theme Mode: Glass vs Dark
                item {
                    DrawerSectionLabel(strings.themeSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DrawerChoiceChip(
                            label = strings.themeGlass,
                            selected = preferences.cardThemeStyle == CardThemeStyle.GLASS,
                            cardThemeStyle = preferences.cardThemeStyle,
                            onClick = { onSelectCardTheme(CardThemeStyle.GLASS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_glass_option")
                        )
                        DrawerChoiceChip(
                            label = strings.themeDark,
                            selected = preferences.cardThemeStyle == CardThemeStyle.DARK,
                            cardThemeStyle = preferences.cardThemeStyle,
                            onClick = { onSelectCardTheme(CardThemeStyle.DARK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark_option")
                        )
                    }
                }

                // 3. Vignette Overlay Intensity
                item {
                    DrawerSectionLabel(strings.vignetteLabel)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VignetteLevel.entries.forEach { level ->
                            val lbl = when (level) {
                                VignetteLevel.SUBTLE -> strings.vignetteSubtle
                                VignetteLevel.BALANCED -> strings.vignetteBalanced
                                VignetteLevel.DEEP -> strings.vignetteDeep
                            }
                            DrawerChoiceChip(
                                label = lbl,
                                selected = preferences.vignetteLevel == level,
                                cardThemeStyle = preferences.cardThemeStyle,
                                onClick = { onSelectVignette(level) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 4. Language Switcher (Arabic RTL, English, French)
                item {
                    DrawerSectionLabel(strings.languageSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            DrawerChoiceChip(
                                label = lang.nativeName,
                                selected = preferences.language == lang,
                                cardThemeStyle = preferences.cardThemeStyle,
                                onClick = { onSelectLanguage(lang) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lang_option_${lang.code}")
                            )
                        }
                    }
                }

                // 5. Clock Format
                item {
                    DrawerSectionLabel(strings.clockFormatSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DrawerChoiceChip(
                            label = strings.clock24h,
                            selected = preferences.use24HourClock,
                            cardThemeStyle = preferences.cardThemeStyle,
                            onClick = { onSelectClock24h(true) },
                            modifier = Modifier.weight(1f)
                        )
                        DrawerChoiceChip(
                            label = strings.clock12h,
                            selected = !preferences.use24HourClock,
                            cardThemeStyle = preferences.cardThemeStyle,
                            onClick = { onSelectClock24h(false) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 6. Salat Support Mode (Support Salat vs No Salat)
                item {
                    DrawerSectionLabel(strings.salatModeSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DrawerChoiceChip(
                            label = strings.salatModeSupported,
                            selected = preferences.salatModeEnabled,
                            cardThemeStyle = preferences.cardThemeStyle,
                            onClick = { onSelectSalatMode(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("salat_mode_supported_option")
                        )
                        DrawerChoiceChip(
                            label = strings.salatModeNotSupported,
                            selected = !preferences.salatModeEnabled,
                            cardThemeStyle = preferences.cardThemeStyle,
                            onClick = { onSelectSalatMode(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("salat_mode_not_supported_option")
                        )
                    }
                }

                // 7. City Selector for Prayer Times (only when Salat mode is active)
                if (preferences.salatModeEnabled) {
                    item {
                        DrawerSectionLabel(strings.citySection)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(CitiesCatalog.all, key = { it.id }) { city ->
                                DrawerChoiceChip(
                                    label = strings.cityNames[city.id] ?: city.id,
                                    selected = preferences.selectedCityId == city.id,
                                    cardThemeStyle = preferences.cardThemeStyle,
                                    onClick = { onSelectCity(city.id) }
                                )
                            }
                        }
                    }
                }

                // 8. Customize & Reorder Rows
                item {
                    DrawerSectionLabel(strings.customizeRowsSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    val editableRows = if (preferences.salatModeEnabled) {
                        preferences.rowOrder
                    } else {
                        preferences.rowOrder.filter { it != LauncherRowType.PRAYER_AZKAR }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        editableRows.forEachIndexed { index, rowType ->
                            val isVisible = rowType !in preferences.hiddenRows
                            val rowTitle = strings.rowTitles[rowType] ?: rowType.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = rowTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = if (isVisible) PureWhite else MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TvGlassCard(
                                        onClick = { onMoveRow(rowType, true) },
                                        cardThemeStyle = preferences.cardThemeStyle,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowUpward,
                                                contentDescription = strings.moveUp,
                                                tint = if (index > 0) PureWhite else MutedText.copy(alpha = 0.4f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    TvGlassCard(
                                        onClick = { onMoveRow(rowType, false) },
                                        cardThemeStyle = preferences.cardThemeStyle,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDownward,
                                                contentDescription = strings.moveDown,
                                                tint = if (index < editableRows.lastIndex) PureWhite else MutedText.copy(alpha = 0.4f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    TvGlassCard(
                                        onClick = { onToggleRowVisibility(rowType) },
                                        cardThemeStyle = preferences.cardThemeStyle,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("toggle_row_${rowType.id}")
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                contentDescription = rowTitle,
                                                tint = if (isVisible) LuminousCyan else MutedText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = WarmAmber
    )
}

@Composable
private fun DrawerChoiceChip(
    label: String,
    selected: Boolean,
    cardThemeStyle: CardThemeStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TvGlassCard(
        onClick = onClick,
        cardThemeStyle = cardThemeStyle,
        accentGlowColor = if (selected) LuminousCyan else PureWhite,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(LuminousCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) PureWhite else SoftWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
