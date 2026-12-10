package com.example.ui

import android.view.KeyEvent as NativeKeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.LauncherRowType
import com.example.model.LauncherAction
import com.example.model.WallpapersCatalog
import com.example.ui.components.AllAppsModalOverlay
import com.example.ui.components.AmbientClockOverlay
import com.example.ui.components.AppsCarouselRow
import com.example.ui.components.AzkarModalOverlay
import com.example.ui.components.PrayerAndAzkarCarouselRow
import com.example.ui.components.SettingsSideDrawer
import com.example.ui.components.TopStatusBar
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QamarTvTheme
import com.example.ui.theme.WarmAmber
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel

@Composable
fun QamarTvLauncherRoot(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val prefs = uiState.preferences
    val layoutDirection = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    QamarTvTheme(useArabicFont = prefs.language.isRtl) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            LauncherScreenContent(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun LauncherScreenContent(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val prefs = uiState.preferences
    val strings = uiState.strings
    val wallpaper = remember(prefs.wallpaperId) { WallpapersCatalog.byId(prefs.wallpaperId) }

    val settingsButtonFocus = remember { FocusRequester() }
    val firstRowFocus = remember { FocusRequester() }
    val drawerCloseFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { firstRowFocus.requestFocus() }
    }

    LaunchedEffect(uiState.isSettingsDrawerOpen) {
        if (uiState.isSettingsDrawerOpen) {
            runCatching { drawerCloseFocus.requestFocus() }
        } else {
            runCatching { settingsButtonFocus.requestFocus() }
        }
    }

    BackHandler(enabled = uiState.isAmbientClockOpen) {
        viewModel.closeAmbientClock()
    }
    BackHandler(enabled = uiState.activeAzkarDeck != null && !uiState.isAmbientClockOpen) {
        viewModel.closeAzkarModal()
    }
    BackHandler(enabled = uiState.isAllAppsOpen && uiState.activeAzkarDeck == null && !uiState.isAmbientClockOpen) {
        viewModel.closeAllApps()
    }
    BackHandler(
        enabled = uiState.isSettingsDrawerOpen &&
            !uiState.isAllAppsOpen &&
            uiState.activeAzkarDeck == null &&
            !uiState.isAmbientClockOpen
    ) {
        viewModel.closeSettingsDrawer()
    }

    val visibleRows = remember(prefs.rowOrder, prefs.hiddenRows, prefs.salatModeEnabled) {
        val filtered = prefs.rowOrder
            .filterNot { it in prefs.hiddenRows }
            .filter { prefs.salatModeEnabled || it != LauncherRowType.PRAYER_AZKAR }
        filtered.ifEmpty { listOf(LauncherRowType.FAVORITE_APPS) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    when (event.key.nativeKeyCode) {
                        NativeKeyEvent.KEYCODE_MENU,
                        NativeKeyEvent.KEYCODE_SETTINGS -> {
                            if (uiState.isSettingsDrawerOpen) {
                                viewModel.closeSettingsDrawer()
                            } else {
                                viewModel.openSettingsDrawer()
                            }
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        // 1. Dynamic Full-Screen Wallpaper Layer
        DynamicWallpaperBackdrop(
            wallpaperId = wallpaper.id,
            vignetteAlphaTop = prefs.vignetteLevel.alphaTop,
            vignetteAlphaBottom = prefs.vignetteLevel.alphaBottom
        )

        // 2. Main TV Home Content (Top Bar + Horizontal Carousels)
        if (!uiState.isAmbientClockOpen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                TopStatusBar(
                    strings = strings,
                    dateTime = uiState.dateTime,
                    networkTransport = uiState.networkTransport,
                    prayerSchedule = uiState.prayerSchedule,
                    showNextPrayer = prefs.salatModeEnabled,
                    cardThemeStyle = prefs.cardThemeStyle,
                    settingsFocusRequester = settingsButtonFocus,
                    onWifiClick = { viewModel.handleAction(LauncherAction.OpenWifiSettings) },
                    onSettingsClick = { viewModel.openSettingsDrawer() },
                    onNextPrayerClick = { viewModel.openSettingsDrawer() }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    itemsIndexed(visibleRows, key = { _, rowType -> rowType.id }) { index, rowType ->
                        val rowFocusRequester = if (index == 0) firstRowFocus else null
                        when (rowType) {
                            LauncherRowType.FAVORITE_APPS -> {
                                AppsCarouselRow(
                                    title = strings.rowTitles[rowType].orEmpty(),
                                    accentColor = LuminousCyan,
                                    cards = uiState.favoriteCards,
                                    cardThemeStyle = prefs.cardThemeStyle,
                                    firstItemFocusRequester = rowFocusRequester,
                                    onCardClick = { viewModel.handleAction(it.action) }
                                )
                            }

                            LauncherRowType.MEDIA_ENTERTAINMENT -> {
                                AppsCarouselRow(
                                    title = strings.rowTitles[rowType].orEmpty(),
                                    accentColor = Color(0xFF7DD3FC),
                                    cards = uiState.mediaCards,
                                    cardThemeStyle = prefs.cardThemeStyle,
                                    firstItemFocusRequester = rowFocusRequester,
                                    onCardClick = { viewModel.handleAction(it.action) }
                                )
                            }

                            LauncherRowType.PRAYER_AZKAR -> {
                                PrayerAndAzkarCarouselRow(
                                    title = strings.rowTitles[rowType].orEmpty(),
                                    strings = strings,
                                    prayerSchedule = uiState.prayerSchedule,
                                    cardThemeStyle = prefs.cardThemeStyle,
                                    firstItemFocusRequester = rowFocusRequester,
                                    onPrayerWidgetClick = { viewModel.openSettingsDrawer() },
                                    onOpenAzkar = { deck ->
                                        viewModel.handleAction(LauncherAction.OpenAzkar(deck))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Side Drawer Settings Scrim & Animated Panel
        AnimatedVisibility(
            visible = uiState.isSettingsDrawerOpen,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { viewModel.closeSettingsDrawer() }
                    )
            )
        }

        AnimatedVisibility(
            visible = uiState.isSettingsDrawerOpen,
            enter = slideInHorizontally(
                initialOffsetX = { fullWidth -> if (prefs.language.isRtl) fullWidth else -fullWidth },
                animationSpec = tween(240)
            ) + fadeIn(tween(200)),
            exit = slideOutHorizontally(
                targetOffsetX = { fullWidth -> if (prefs.language.isRtl) fullWidth else -fullWidth },
                animationSpec = tween(200)
            ) + fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            SettingsSideDrawer(
                preferences = prefs,
                strings = strings,
                closeFocusRequester = drawerCloseFocus,
                onClose = { viewModel.closeSettingsDrawer() },
                onSelectWallpaper = { viewModel.setWallpaper(it) },
                onSelectCardTheme = { viewModel.setCardThemeStyle(it) },
                onSelectVignette = { viewModel.setVignetteLevel(it) },
                onSelectLanguage = { viewModel.setLanguage(it) },
                onSelectClock24h = { viewModel.setUse24HourClock(it) },
                onSelectSalatMode = { viewModel.setSalatModeEnabled(it) },
                onSelectCity = { viewModel.setCity(it) },
                onToggleRowVisibility = { viewModel.toggleRowVisibility(it) },
                onMoveRow = { row, up -> viewModel.moveRow(row, up) },
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            )
        }

        // 4. All Apps Grid Modal
        AnimatedVisibility(
            visible = uiState.isAllAppsOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            AllAppsModalOverlay(
                apps = uiState.installedApps,
                pinnedPackages = prefs.pinnedPackages,
                strings = strings,
                cardThemeStyle = prefs.cardThemeStyle,
                onLaunchApp = { pkg ->
                    viewModel.closeAllApps()
                    viewModel.handleAction(LauncherAction.LaunchPackage(pkg))
                },
                onTogglePin = { pkg -> viewModel.togglePinnedPackage(pkg) },
                onClose = { viewModel.closeAllApps() }
            )
        }

        // 5. Azkar & Digital Tasbih Interactive Overlay
        val activeDeck = uiState.activeAzkarDeck
        AnimatedVisibility(
            visible = activeDeck != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            if (activeDeck != null) {
                AzkarModalOverlay(
                    deckType = activeDeck,
                    itemIndex = uiState.azkarIndex,
                    currentCount = uiState.azkarCount,
                    language = prefs.language,
                    strings = strings,
                    cardThemeStyle = prefs.cardThemeStyle,
                    onIncrement = { viewModel.incrementAzkarCount() },
                    onReset = { viewModel.resetAzkarCount() },
                    onStep = { delta -> viewModel.stepAzkarItem(delta) },
                    onClose = { viewModel.closeAzkarModal() }
                )
            }
        }

        // 6. Ambient Clock Screensaver Overlay
        AnimatedVisibility(
            visible = uiState.isAmbientClockOpen,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(200))
        ) {
            AmbientClockOverlay(
                dateTime = uiState.dateTime,
                prayerSchedule = uiState.prayerSchedule,
                showNextPrayer = prefs.salatModeEnabled,
                strings = strings,
                cardThemeStyle = prefs.cardThemeStyle,
                onDismiss = { viewModel.closeAmbientClock() }
            )
        }

        // 7. Transient Status Toast
        AnimatedVisibility(
            visible = uiState.statusMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        ) {
            uiState.statusMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ObsidianContainer.copy(alpha = 0.92f))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun DynamicWallpaperBackdrop(
    wallpaperId: String,
    vignetteAlphaTop: Float,
    vignetteAlphaBottom: Float,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambientGlow")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowDrift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = wallpaperId,
            animationSpec = tween(durationMillis = 600),
            label = "wallpaperCrossfade"
        ) { id ->
            val wp = WallpapersCatalog.byId(id)
            if (wp.drawableRes != null) {
                Image(
                    painter = painterResource(id = wp.drawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(wp.gradientColors))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        wp.accentColor.copy(alpha = 0.22f + 0.08f * drift),
                                        Color.Transparent
                                    ),
                                    center = Offset(300f + 420f * drift, 260f + 120f * drift),
                                    radius = 900f
                                )
                            )
                    )
                }
            }
        }

        // Subtle dark vignette overlay for legibility on 16:9 TV screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = vignetteAlphaTop),
                            Color.Black.copy(alpha = (vignetteAlphaTop * 0.55f)),
                            Color.Black.copy(alpha = vignetteAlphaBottom)
                        )
                    )
                )
        )
    }
}
