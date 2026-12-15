package com.example

import android.content.Intent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AppLimiterScreen
import com.example.ui.screens.BlocklistScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmergencyBypassScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.RegisterLoginScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SchedulerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupPinScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SystemStateScreen
import com.example.ui.screens.ZenLockScreenOverlay
import com.example.ui.theme.CalmFocusTheme
import com.example.ui.theme.ColorBorderSubtle
import com.example.ui.theme.ColorPrimary
import com.example.ui.theme.ColorPrimaryLight
import com.example.ui.theme.ColorSurfaceBg
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.viewmodel.CalmViewModel

sealed class NavRoute(val route: String) {
    object Splash : NavRoute("splash")
    object Onboarding : NavRoute("onboarding")
    object Auth : NavRoute("auth")
    object Permissions : NavRoute("permissions")
    object SetupPin : NavRoute("setup_pin")
    object Main : NavRoute("main")
    object AppLimiter : NavRoute("app_limiter")
    object Scheduler : NavRoute("scheduler")
    object EmergencyBypass : NavRoute("emergency_bypass")
    object ZenLock : NavRoute("zen_lock/{targetName}/{lockType}") {
        fun createRoute(targetName: String, lockType: String = "AUTO") =
            "zen_lock/${android.net.Uri.encode(targetName)}/$lockType"
    }
    object SystemState : NavRoute("system_state")
}

data class ZenLockPayload(
    val targetName: String,
    val lockType: String
)

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {

    private val zenLockTrigger = androidx.compose.runtime.mutableStateOf<ZenLockPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleZenLockIntent(intent)

        setContent {
            CalmFocusTheme {
                val viewModel: CalmViewModel = viewModel()
                val navController = rememberNavController()
                LaunchedEffect(viewModel) {
                    lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        viewModel.refreshPermissions()
                        while (true) {
                            viewModel.refreshStats()
                            delay(60000)
                        }
                    }
                }

                androidx.compose.runtime.LaunchedEffect(zenLockTrigger.value) {
                    val payload = zenLockTrigger.value
                    if (payload != null) {
                        navController.navigate(NavRoute.ZenLock.createRoute(payload.targetName, payload.lockType)) {
                            launchSingleTop = true
                        }
                        zenLockTrigger.value = null
                    }
                }

                CalmFocusAppNavigation(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleZenLockIntent(intent)
    }

    private fun handleZenLockIntent(intent: Intent?) {
        if (intent?.getBooleanExtra("SHOW_ZEN_LOCK", false) == true) {
            val target = intent.getStringExtra("TARGET_NAME") ?: "Situs / Aplikasi"
            val type = intent.getStringExtra("LOCK_TYPE") ?: "AUTO"
            intent.removeExtra("SHOW_ZEN_LOCK")
            if (type in setOf("APP_LIMIT", "APP_BLOCK", "WEBSITE_BLOCK") && target.isNotBlank()) {
                zenLockTrigger.value = ZenLockPayload(target, type)
            }
        }
    }
}

@Composable
fun CalmFocusAppNavigation(
    navController: NavHostController,
    viewModel: CalmViewModel
) {
    val scope = rememberCoroutineScope()
    fun finishSetup() {
        viewModel.finishSetup {
            navController.navigate(NavRoute.Main.route) { popUpTo(0) { inclusive = true } }
        }
    }
    NavHost(
        navController = navController,
        startDestination = NavRoute.Splash.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(NavRoute.Splash.route) {
            SplashScreen(
                onTimeout = {
                    scope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
                        val route = if (viewModel.resumeSession()) NavRoute.Main else NavRoute.Onboarding
                        navController.navigate(route.route) {
                            popUpTo(NavRoute.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(NavRoute.Onboarding.route) {
            OnboardingScreen(
                onRegisterClick = {
                    navController.navigate("auth?login=false")
                },
                onLoginClick = {
                    navController.navigate("auth?login=true")
                },
                onGuestModeClick = {
                    viewModel.setGuestMode(true) { navController.navigate(NavRoute.Permissions.route) }
                }
            )
        }

        composable("auth?login={login}") { entry ->
            RegisterLoginScreen(
                viewModel = viewModel,
                initialTabIsLogin = entry.arguments?.getString("login") == "true",
                onAuthSuccess = {
                    navController.navigate(NavRoute.Permissions.route) {
                        popUpTo("auth?login={login}") { inclusive = true }
                    }
                },
                onGuestSuccess = {
                    viewModel.setGuestMode(true) {
                        navController.navigate(NavRoute.Permissions.route) {
                            popUpTo("auth?login={login}") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(NavRoute.Permissions.route) {
            PermissionsScreen(
                viewModel = viewModel,
                onProceed = {
                    if (viewModel.settings.value.hasSetupPin) finishSetup()
                    else navController.navigate(NavRoute.SetupPin.route)
                }
            )
        }

        composable(NavRoute.SetupPin.route) {
            SetupPinScreen(
                viewModel = viewModel,
                onPinSetupComplete = {
                    if (navController.previousBackStackEntry?.destination?.route == NavRoute.Permissions.route) finishSetup()
                    else navController.popBackStack()
                }
            )
        }

        composable(NavRoute.Main.route) {
            MainContainerScreen(
                viewModel = viewModel,
                onNavigateToLimiter = { navController.navigate(NavRoute.AppLimiter.route) },
                onNavigateToScheduler = { navController.navigate(NavRoute.Scheduler.route) },
                onNavigateToSystemState = { navController.navigate(NavRoute.SystemState.route) },
                onNavigateToSetupPin = { navController.navigate(NavRoute.SetupPin.route) },
                onPreviewLockScreen = { navController.navigate(NavRoute.ZenLock.createRoute("YouTube", "APP_BLOCK")) },
                onResetCompleted = {
                    navController.navigate(NavRoute.Onboarding.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onLogout = {
                    navController.navigate("auth?login=true") {
                        if (!viewModel.isGuestMode.value) popUpTo(NavRoute.Main.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoute.AppLimiter.route) {
            AppLimiterScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onPreviewLockScreen = { navController.navigate(NavRoute.ZenLock.createRoute("Instagram", "APP_LIMIT")) }
            )
        }

        composable(NavRoute.Scheduler.route) {
            SchedulerScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoute.EmergencyBypass.route) {
            EmergencyBypassScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onBypassApproved = { minutes ->
                    val target = navController.previousBackStackEntry?.arguments?.getString("targetName")
                    if (target != null) viewModel.allowTemporaryAccess(target, minutes)
                    navController.navigate(NavRoute.Main.route) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable(NavRoute.ZenLock.route) { backStackEntry ->
            val rawTarget = backStackEntry.arguments?.getString("targetName") ?: "Situs / Aplikasi"
            val rawLockType = backStackEntry.arguments?.getString("lockType") ?: "AUTO"
            val decodedTarget = rawTarget

            ZenLockScreenOverlay(
                viewModel = viewModel,
                targetName = decodedTarget,
                initialLockType = rawLockType,
                onClose = { navController.popBackStack() },
                onNavigateToEmergencyBypass = {
                    navController.navigate(NavRoute.EmergencyBypass.route)
                }
            )
        }

        composable(NavRoute.SystemState.route) {
            SystemStateScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun MainContainerScreen(
    viewModel: CalmViewModel,
    onNavigateToLimiter: () -> Unit,
    onNavigateToScheduler: () -> Unit,
    onNavigateToSystemState: () -> Unit,
    onNavigateToSetupPin: () -> Unit,
    onPreviewLockScreen: () -> Unit,
    onResetCompleted: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedBottomTab by rememberSaveable { mutableIntStateOf(0) }

    val navItems = listOf(
        BottomNavItem("Beranda", Icons.Default.Spa, "bottom_tab_home"),
        BottomNavItem("Blokir", Icons.Default.Shield, "bottom_tab_blocklist"),
        BottomNavItem("Laporan", Icons.Default.AutoGraph, "bottom_tab_reports"),
        BottomNavItem("Pengaturan", Icons.Default.Settings, "bottom_tab_settings")
    )

    Scaffold(
        containerColor = ColorSurfaceBg,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ColorBorderSubtle)
            ) {
                navItems.forEachIndexed { index, item ->
                    val isSelected = selectedBottomTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedBottomTab = index },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ColorPrimary,
                            selectedTextColor = ColorPrimary,
                            unselectedIconColor = ColorTextTertiary,
                            unselectedTextColor = ColorTextTertiary,
                            indicatorColor = ColorPrimaryLight
                        ),
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedBottomTab) {
                0 -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToBlocklist = { selectedBottomTab = 1 },
                    onNavigateToLimiter = onNavigateToLimiter,
                    onNavigateToScheduler = onNavigateToScheduler,
                    onNavigateToSystemState = onNavigateToSystemState,
                    onPreviewLockScreen = onPreviewLockScreen
                )
                1 -> BlocklistScreen(viewModel = viewModel)
                2 -> ReportsScreen(
                    viewModel = viewModel,
                    onNavigateToAuth = onLogout
                )
                3 -> SettingsScreen(
                    viewModel = viewModel,
                    onNavigateToSystemState = onNavigateToSystemState,
                    onNavigateToSetupPin = onNavigateToSetupPin,
                    onResetCompleted = onResetCompleted,
                    onLogout = onLogout
                )
            }
        }
    }
}
