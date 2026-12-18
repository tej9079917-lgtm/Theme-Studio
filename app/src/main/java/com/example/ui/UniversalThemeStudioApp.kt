package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ThemeMode
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.AndroidStudioScreen
import com.example.ui.screens.AppCustomizationScreen
import com.example.ui.screens.CreationsComposerScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IconStudioScreen
import com.example.ui.screens.LockScreenAodScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SoundHapticsScreen
import com.example.ui.screens.ThemeRemixLabScreen
import com.example.ui.screens.ThemesDiscoverScreen
import com.example.ui.screens.WallpaperMakerScreen
import com.example.ui.screens.WallpaperStudioScreen
import com.example.ui.screens.WidgetStudioScreen
import com.example.ui.screens.WindowsStudioScreen
import com.example.ui.theme.LocalLiquidGlass
import com.example.viewmodel.AiStudioViewModel
import com.example.viewmodel.StudioViewModel
import kotlinx.coroutines.launch

object StudioRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val THEMES = "themes"
    const val WALLPAPERS = "wallpapers"
    const val WALLPAPER_MAKER = "wallpaper_maker"
    const val LOCK_AOD = "lock_aod"
    const val REMIX_LAB = "remix_lab"
    const val SOUND_HAPTICS = "sound_haptics"
    const val ICONS = "icons"
    const val WIDGETS = "widgets"
    const val APP_CUSTOMIZATION = "app_customization"
    const val WINDOWS_STUDIO = "windows_studio"
    const val ANDROID_STUDIO = "android_studio"
    const val AI_STUDIO = "ai_studio"
    const val DOWNLOADS = "downloads"
    const val CREATIONS = "creations"
    const val SETTINGS = "settings"
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val PrimaryBarItems = listOf(
    NavItem(StudioRoutes.HOME, "Home", Icons.Rounded.Home),
    NavItem(StudioRoutes.THEMES, "Themes", Icons.Rounded.Palette),
    NavItem(StudioRoutes.WALLPAPERS, "Wallpapers", Icons.Rounded.Wallpaper),
    NavItem(StudioRoutes.AI_STUDIO, "AI Studio", Icons.Rounded.AutoAwesome),
    NavItem(StudioRoutes.WINDOWS_STUDIO, "PC & OS", Icons.Rounded.Devices)
)

private val AllDrawerModules = listOf(
    NavItem(StudioRoutes.HOME, "Home", Icons.Rounded.Home),
    NavItem(StudioRoutes.DISCOVER, "Discover", Icons.Rounded.Explore),
    NavItem(StudioRoutes.THEMES, "Themes", Icons.Rounded.Palette),
    NavItem(StudioRoutes.REMIX_LAB, "Theme Remix Lab", Icons.Rounded.AutoFixHigh),
    NavItem(StudioRoutes.WALLPAPERS, "Wallpapers", Icons.Rounded.Wallpaper),
    NavItem(StudioRoutes.WALLPAPER_MAKER, "Wallpaper Maker", Icons.Rounded.Brush),
    NavItem(StudioRoutes.LOCK_AOD, "Lock Screen & AOD", Icons.Rounded.LockClock),
    NavItem(StudioRoutes.SOUND_HAPTICS, "Sound & Haptics", Icons.Rounded.GraphicEq),
    NavItem(StudioRoutes.ICONS, "Icons Studio", Icons.Rounded.GridView),
    NavItem(StudioRoutes.WIDGETS, "Widgets Studio", Icons.Rounded.Widgets),
    NavItem(StudioRoutes.APP_CUSTOMIZATION, "App Customization", Icons.Rounded.Apps),
    NavItem(StudioRoutes.WINDOWS_STUDIO, "Windows Studio", Icons.Rounded.DesktopWindows),
    NavItem(StudioRoutes.ANDROID_STUDIO, "Android Studio", Icons.Rounded.PhoneAndroid),
    NavItem(StudioRoutes.AI_STUDIO, "AI Studio", Icons.Rounded.AutoAwesome),
    NavItem(StudioRoutes.DOWNLOADS, "My Downloads", Icons.Rounded.DownloadDone),
    NavItem(StudioRoutes.CREATIONS, "My Creations", Icons.Rounded.Tune),
    NavItem(StudioRoutes.SETTINGS, "Settings", Icons.Rounded.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalThemeStudioApp(
    studioViewModel: StudioViewModel,
    aiStudioViewModel: AiStudioViewModel
) {
    val uiState by studioViewModel.uiState.collectAsStateWithLifecycle()
    val aiState by aiStudioViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StudioRoutes.HOME

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val glass = LocalLiquidGlass.current

    LaunchedEffect(studioViewModel) {
        studioViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentTitle = remember(currentRoute) {
        AllDrawerModules.find { it.route == currentRoute }?.label ?: "Universal Theme Studio"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f)
            ) {
                ColumnDrawerContent(
                    currentRoute = currentRoute,
                    activeThemeName = uiState.activeTheme?.name ?: "Liquid Aurora Glass",
                    onSelectRoute = { route ->
                        scope.launch { drawerState.close() }
                        navigateTo(route)
                    }
                )
            }
        }
    ) {
        LiquidGlassBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            ),
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_modules_drawer_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Open all studio modules"
                                    )
                                }
                            },
                            title = {
                                Text(
                                    text = if (currentRoute == StudioRoutes.HOME) "Universal Theme Studio" else currentTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = {
                                        val nextMode = if (glass.isDark) ThemeMode.LIGHT else ThemeMode.DARK
                                        studioViewModel.setThemeMode(nextMode)
                                    },
                                    modifier = Modifier.testTag("quick_dark_light_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (glass.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = if (glass.isDark) "Switch to light mode" else "Switch to dark mode"
                                    )
                                }
                                IconButton(
                                    onClick = { navigateTo(StudioRoutes.SETTINGS) },
                                    modifier = Modifier.testTag("top_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Open Settings"
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f)
                            ) {
                                PrimaryBarItems.forEach { item ->
                                    val selected = isPrimarySelected(currentRoute, item.route)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(item.route) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                PrimaryBarItems.forEach { item ->
                                    val selected = isPrimarySelected(currentRoute, item.route)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(item.route) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label, maxLines = 1) }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = StudioRoutes.HOME,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 840.dp)
                            ) {
                                composable(StudioRoutes.HOME) {
                                    HomeScreen(
                                        uiState = uiState,
                                        supportsDynamicColor = studioViewModel.deviceCapabilities.supportsDynamicColor,
                                        onSetThemeMode = studioViewModel::setThemeMode,
                                        onToggleDynamicColor = studioViewModel::setDynamicColor,
                                        onApplyTheme = studioViewModel::applyTheme,
                                        onRevertTheme = studioViewModel::revertTheme,
                                        onOpenRoute = ::navigateTo
                                    )
                                }
                                composable(StudioRoutes.DISCOVER) {
                                    ThemesDiscoverScreen(
                                        themes = uiState.themes,
                                        activeThemeId = uiState.preferences.activeThemeId,
                                        isDiscoverMode = true,
                                        onApplyTheme = studioViewModel::applyTheme,
                                        onToggleFavorite = studioViewModel::toggleThemeFavorite,
                                        onToggleDownload = studioViewModel::toggleThemeDownload,
                                        onExportJson = studioViewModel::exportThemeJson,
                                        onPreviewSound = studioViewModel::previewThemeSound
                                    )
                                }
                                composable(StudioRoutes.THEMES) {
                                    ThemesDiscoverScreen(
                                        themes = uiState.themes,
                                        activeThemeId = uiState.preferences.activeThemeId,
                                        isDiscoverMode = false,
                                        onApplyTheme = studioViewModel::applyTheme,
                                        onToggleFavorite = studioViewModel::toggleThemeFavorite,
                                        onToggleDownload = studioViewModel::toggleThemeDownload,
                                        onExportJson = studioViewModel::exportThemeJson,
                                        onPreviewSound = studioViewModel::previewThemeSound
                                    )
                                }
                                composable(StudioRoutes.WALLPAPERS) {
                                    WallpaperStudioScreen(
                                        wallpapers = uiState.wallpapers,
                                        rotationMode = uiState.preferences.wallpaperRotation,
                                        isApplying = uiState.isApplyingWallpaper,
                                        onToggleFavorite = studioViewModel::toggleWallpaperFavorite,
                                        onImportPhoto = studioViewModel::importPhotoWallpaper,
                                        onSaveEdits = studioViewModel::saveWallpaperEdits,
                                        onApplyWallpaper = studioViewModel::applyWallpaper,
                                        onSetRotationMode = studioViewModel::setWallpaperRotation,
                                        onOpenMaker = { navigateTo(StudioRoutes.WALLPAPER_MAKER) }
                                    )
                                }
                                composable(StudioRoutes.WALLPAPER_MAKER) {
                                    WallpaperMakerScreen(
                                        isWorking = uiState.isApplyingWallpaper,
                                        onSaveToLibrary = studioViewModel::saveProceduralWallpaper,
                                        onApplyWallpaper = studioViewModel::applyProceduralWallpaper,
                                        onExportPng = studioViewModel::exportProceduralPng
                                    )
                                }
                                composable(StudioRoutes.LOCK_AOD) {
                                    LockScreenAodScreen(
                                        prefs = uiState.preferences,
                                        activeTheme = uiState.activeTheme,
                                        onSaveLockConfig = studioViewModel::saveLockScreenConfig,
                                        onApplyLockWallpaper = studioViewModel::applyActiveThemeLockWallpaper
                                    )
                                }
                                composable(StudioRoutes.REMIX_LAB) {
                                    ThemeRemixLabScreen(
                                        themes = uiState.themes,
                                        onSaveAndApplyRemix = { remix -> studioViewModel.saveCustomTheme(remix, applyImmediately = true) }
                                    )
                                }
                                composable(StudioRoutes.SOUND_HAPTICS) {
                                    SoundHapticsScreen(
                                        prefs = uiState.preferences,
                                        soundPacks = uiState.soundPacks,
                                        onPreviewSound = studioViewModel::previewSoundscape,
                                        onPreviewHaptic = studioViewModel::previewHaptic,
                                        onSaveSoundHaptics = studioViewModel::saveSoundHapticsConfig,
                                        onPreviewSynthSlot = studioViewModel::previewSynthSoundSlot,
                                        onPreviewSoundFile = studioViewModel::previewSoundFile,
                                        onImportSlotAudio = studioViewModel::importSlotAudioFile,
                                        onSaveCustomSoundPack = { name, preset, pitch, decay, notif, ring, click, onDone ->
                                            studioViewModel.saveCustomSoundPack(
                                                packName = name,
                                                preset = preset,
                                                pitchMultiplier = pitch,
                                                decaySpeed = decay,
                                                importedNotif = notif,
                                                importedRingtone = ring,
                                                importedClick = click,
                                                onSaved = { onDone() }
                                            )
                                        },
                                        onExportSoundPackZip = studioViewModel::exportStandaloneSoundPackZip,
                                        onDeleteSoundPack = studioViewModel::deleteSoundPack
                                    )
                                }
                                composable(StudioRoutes.ICONS) {
                                    IconStudioScreen(
                                        iconPacks = uiState.iconPacks,
                                        onSavePack = { pack -> studioViewModel.saveIconPack(pack, activate = true) },
                                        onActivatePack = studioViewModel::activateIconPack
                                    )
                                }
                                composable(StudioRoutes.WIDGETS) {
                                    WidgetStudioScreen(
                                        widgets = uiState.widgets,
                                        onSaveWidget = studioViewModel::saveWidgetPreset,
                                        onDeleteWidget = studioViewModel::deleteWidgetPreset
                                    )
                                }
                                composable(StudioRoutes.APP_CUSTOMIZATION) {
                                    AppCustomizationScreen(
                                        profiles = uiState.appProfiles,
                                        supportsPinnedShortcuts = studioViewModel.deviceCapabilities.supportsPinnedShortcuts,
                                        onSaveProfile = studioViewModel::saveAppProfile,
                                        onPinShortcut = studioViewModel::pinShortcutForProfile
                                    )
                                }
                                composable(StudioRoutes.WINDOWS_STUDIO) {
                                    WindowsStudioScreen(
                                        presets = uiState.windowsPresets,
                                        onSavePreset = studioViewModel::saveWindowsPreset,
                                        onExportThemeFile = studioViewModel::exportWindowsThemeFile
                                    )
                                }
                                composable(StudioRoutes.ANDROID_STUDIO) {
                                    AndroidStudioScreen(
                                        prefs = uiState.preferences,
                                        capabilities = studioViewModel.deviceCapabilities,
                                        onSetThemeMode = studioViewModel::setThemeMode,
                                        onToggleDynamicColor = studioViewModel::setDynamicColor,
                                        onSetFontPairing = studioViewModel::setFontPairing,
                                        onSetSchedule = studioViewModel::setScheduledDark,
                                        onOpenSystemSettings = studioViewModel::openAndroidSettings
                                    )
                                }
                                composable(StudioRoutes.AI_STUDIO) {
                                    AiStudioScreen(
                                        aiState = aiState,
                                        themes = uiState.themes,
                                        onGenerate = aiStudioViewModel::generateTheme,
                                        onRemixTheme = aiStudioViewModel::remixExistingTheme,
                                        onGenerateDailyMood = aiStudioViewModel::generateDailyMoodTheme,
                                        onSaveAndApplyTheme = { theme -> studioViewModel.saveCustomTheme(theme, applyImmediately = true) },
                                        onSaveWindowsPreset = studioViewModel::saveWindowsPreset
                                    )
                                }
                                composable(StudioRoutes.DOWNLOADS) {
                                    DownloadsScreen(
                                        themes = uiState.themes,
                                        wallpapers = uiState.wallpapers,
                                        activeThemeId = uiState.preferences.activeThemeId,
                                        onApplyTheme = studioViewModel::applyTheme,
                                        onExportTheme = studioViewModel::exportThemeJson,
                                        onRemoveDownload = studioViewModel::toggleThemeDownload
                                    )
                                }
                                composable(StudioRoutes.CREATIONS) {
                                    CreationsComposerScreen(
                                        themes = uiState.themes,
                                        wallpapers = uiState.wallpapers,
                                        soundPacks = uiState.soundPacks,
                                        isPackingBundle = uiState.isPackingBundle,
                                        onSaveCustomTheme = studioViewModel::saveCustomTheme,
                                        onDeleteCustomTheme = studioViewModel::deleteCustomTheme,
                                        onApplyTheme = studioViewModel::applyTheme,
                                        onExportTheme = studioViewModel::exportThemeJson,
                                        onImportJson = studioViewModel::importThemeJson,
                                        onExportFullBackup = studioViewModel::exportFullBackup,
                                        onExportThemeBundle = studioViewModel::exportThemeBundleZip,
                                        onImportThemeBundleZip = studioViewModel::importThemeBundleZip
                                    )
                                }
                                composable(StudioRoutes.SETTINGS) {
                                    SettingsScreen(
                                        prefs = uiState.preferences,
                                        onSetThemeMode = studioViewModel::setThemeMode,
                                        onToggleDynamicColor = studioViewModel::setDynamicColor,
                                        onSetGlassIntensity = studioViewModel::setGlassIntensity,
                                        onSetFontPairing = studioViewModel::setFontPairing,
                                        onSetReducedMotion = studioViewModel::setReducedMotion,
                                        onExportBackup = studioViewModel::exportFullBackup,
                                        onResetDefaults = studioViewModel::resetStudioDefaults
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

private fun isPrimarySelected(currentRoute: String, barRoute: String): Boolean = when (barRoute) {
    StudioRoutes.THEMES -> currentRoute in setOf(
        StudioRoutes.THEMES,
        StudioRoutes.DISCOVER,
        StudioRoutes.REMIX_LAB,
        StudioRoutes.ICONS,
        StudioRoutes.WIDGETS,
        StudioRoutes.APP_CUSTOMIZATION
    )
    StudioRoutes.WALLPAPERS -> currentRoute in setOf(
        StudioRoutes.WALLPAPERS,
        StudioRoutes.WALLPAPER_MAKER,
        StudioRoutes.LOCK_AOD
    )
    StudioRoutes.WINDOWS_STUDIO -> currentRoute in setOf(
        StudioRoutes.WINDOWS_STUDIO,
        StudioRoutes.ANDROID_STUDIO,
        StudioRoutes.SOUND_HAPTICS
    )
    else -> currentRoute == barRoute
}

@Composable
private fun ColumnDrawerContent(
    currentRoute: String,
    activeThemeName: String,
    onSelectRoute: (String) -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Universal Theme Studio",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        Text(
            text = "Active: $activeThemeName",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
        AllDrawerModules.forEach { item ->
            NavigationDrawerItem(
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = { onSelectRoute(item.route) },
                icon = { Icon(item.icon, contentDescription = null) },
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("drawer_item_${item.route}")
            )
        }
    }
}
