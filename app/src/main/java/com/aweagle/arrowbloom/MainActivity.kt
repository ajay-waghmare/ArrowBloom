package com.aweagle.arrowbloom

import android.Manifest
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.aweagle.arrowbloom.engagement.WinBackReceiver
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.LocalPressHaptic
import com.aweagle.arrowbloom.ui.LocalReduceMotion
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.design.BloomNavBar
import com.aweagle.arrowbloom.ui.design.BloomNavRail
import com.aweagle.arrowbloom.ui.design.Comfort
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NavItem
import com.aweagle.arrowbloom.ui.design.bloomSpring
import com.aweagle.arrowbloom.ui.design.effectiveReduceMotion
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.hubs.NotifAskSheet
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.OrientationRule
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.layout.WindowClass
import com.aweagle.arrowbloom.ui.nav.AppNavHost
import com.aweagle.arrowbloom.ui.nav.GlobalToastHost
import com.aweagle.arrowbloom.ui.theme.ArrowBloomTheme
import com.aweagle.arrowbloom.ui.theme.Palettes
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        requestedOrientation = OrientationRule.orientationFor(resources.configuration.smallestScreenWidthDp)
        vm.markAppCreated()
        handleReminderIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val readMotionOff: () -> Boolean = {
                    runCatching {
                        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) <= 0f
                    }.getOrDefault(false)
                }
                vm.onSystemMotionChanged(readMotionOff())
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        vm.onSystemMotionChanged(readMotionOff())
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val state by vm.uiState.collectAsState()
            val baseDensity = LocalDensity.current
            val targetDensity = remember(baseDensity, state.largerText) {
                if (state.largerText) Density(baseDensity.density, baseDensity.fontScale * 1.2f)
                else baseDensity
            }
            val reduceMotion = effectiveReduceMotion(
                user = state.reduceMotion,
                systemScale = if (state.systemReduceMotion) 0f else 1f,
            )
            val comfort = remember(state.largerText, reduceMotion) { Comfort(state.largerText, reduceMotion) }
            val gardenPalette = if (state.screen == Screen.HOME) {
                Palettes.forGarden(Gardens.forLevel(state.currentLevel).index)
            } else {
                state.palette
            }
            val gardenTheme = remember(gardenPalette) { gardenPalette.theme() }

            val windowCfg = LocalConfiguration.current
            val windowClass = remember(windowCfg.screenWidthDp, windowCfg.screenHeightDp) {
                WindowClass.of(windowCfg.screenWidthDp, windowCfg.screenHeightDp)
            }
            LaunchedEffect(windowClass.analyticsName) {
                vm.onWindowClassChanged(windowClass.analyticsName)
            }

            ArrowBloomTheme {
                CompositionLocalProvider(
                    LocalDensity provides targetDensity,
                    LocalComfort provides comfort,
                    LocalReduceMotion provides comfort.reduceMotion,
                    LocalGardenTheme provides gardenTheme,
                    LocalWindowClass provides windowClass,
                    LocalPressHaptic provides { vm.feedback.press() },
                ) {
                    Root(vm)
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        requestedOrientation = OrientationRule.orientationFor(newConfig.smallestScreenWidthDp)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleReminderIntent(intent)
    }

    private fun handleReminderIntent(intent: Intent?) {
        val kind = intent?.getStringExtra(WinBackReceiver.EXTRA_FROM_REMINDER) ?: return
        intent.removeExtra(WinBackReceiver.EXTRA_FROM_REMINDER)
        vm.onReminderOpened(kind)
    }

    override fun onResume() {
        super.onResume()
        vm.attachActivity(this)
        vm.onForeground()
    }

    override fun onPause() {
        vm.onBackground()
        vm.detachActivity()
        super.onPause()
    }
}

@Composable
private fun Root(vm: GameViewModel) {
    val state by vm.uiState.collectAsState()
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.onNotifPermissionResult(granted)
    }
    val requestNotifs: () -> Unit = {
        if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else vm.onNotifPermissionResult(true)
    }

    BackHandler(enabled = state.screen == Screen.GAME) { vm.goHome() }
    BackHandler(enabled = state.screen == Screen.SETTINGS) { vm.closeSettings() }
    BackHandler(enabled = state.screen in listOf(Screen.GARDENS, Screen.CALENDAR, Screen.QUESTS, Screen.SHOP)) { vm.selectTab(Screen.HOME) }

    val onHub = state.screen != Screen.GAME && state.screen != Screen.SETTINGS
    val questBadge = state.quests.count { it.claimable } + state.achievements.count { it.claimable }
    val wc = LocalWindowClass.current
    val useRail = wc.width == WidthClass.EXPANDED

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(state.palette.bgTop, state.palette.bgBottom))),
    ) {
        val navItems = listOf(
            NavItem(Screen.HOME, Icons.Filled.Home, stringResource(R.string.nav_home)),
            NavItem(Screen.GARDENS, Icons.Filled.Explore, stringResource(R.string.nav_gardens)),
            NavItem(Screen.CALENDAR, Icons.Filled.CalendarMonth, stringResource(R.string.nav_calendar)),
            NavItem(Screen.QUESTS, Icons.Filled.EmojiEvents, stringResource(R.string.nav_quests), badgeCount = questBadge),
            NavItem(Screen.SHOP, Icons.Filled.Storefront, stringResource(R.string.nav_shop)),
        )
        Row(Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = useRail && onHub && state.reveal.tabs,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
                modifier = Modifier
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start)),
            ) {
                BloomNavRail(
                    items = navItems,
                    selected = state.screen,
                    onSelect = vm::selectTab,
                )
            }
            AppNavHost(
                state = state,
                vm = vm,
                onRequestNotifications = requestNotifs,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
        val reduceMotion = LocalComfort.current.reduceMotion
        val animateFirstReveal = state.reveal.tabs && !state.tabsRevealedSeen && !reduceMotion
        LaunchedEffect(onHub, state.reveal.tabs, state.tabsRevealedSeen) {
            if (onHub && state.reveal.tabs && !state.tabsRevealedSeen) {
                delay(320L)
                vm.markRevealStageSeen("tabs")
            }
        }
        AnimatedVisibility(
            visible = !useRail && onHub && state.reveal.tabs,
            enter = when {
                reduceMotion -> EnterTransition.None
                animateFirstReveal -> slideInVertically(
                    animationSpec = bloomSpring<IntOffset>() as FiniteAnimationSpec<IntOffset>,
                ) { it } + fadeIn(tween(320))
                else -> fadeIn(tween(150))
            },
            exit = fadeOut(tween(120)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BloomNavBar(
                items = navItems,
                selected = state.screen,
                onSelect = vm::selectTab,
            )
        }
        if (state.showNotifAskSheet) {
            NotifAskSheet(
                state = state,
                onRemindMe = { vm.confirmNotifAsk(requestNotifs) },
                onNotNow = { vm.dismissNotifAsk() },
            )
        }
        GlobalToastHost(state, vm)
    }
}
