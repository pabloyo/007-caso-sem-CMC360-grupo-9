package com.example.rackify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rackify.navigation.NavigationEvent
import com.example.rackify.navigation.Screen
import com.example.rackify.ui.components.RackifyBottomBar
import com.example.rackify.ui.components.RackifyDestination
import com.example.rackify.ui.components.RackifyTopBar
import com.example.rackify.ui.logo.RackifyAnimatedLogo
import com.example.rackify.ui.configuration.ConfigurationScreen
import com.example.rackify.ui.dashboard.DashboardScreen
import com.example.rackify.ui.loading.LoadingScreen
import com.example.rackify.ui.login.LoginScreen
import com.example.rackify.ui.profile.ProfileScreen
import com.example.rackify.ui.registro.RegistroScreen
import com.example.rackify.ui.resumen.ResumenScreen
import com.example.rackify.ui.scanner.ScannerScreen
import com.example.rackify.ui.theme.JetBrainsMono
import com.example.rackify.ui.theme.RackifyBlack
import com.example.rackify.ui.theme.RackifyDarkGray
import com.example.rackify.ui.theme.RackifyLightGray
import com.example.rackify.ui.theme.RackifyOrange
import com.example.rackify.ui.theme.RackifyTheme
import com.example.rackify.ui.theme.RackifyWhite
import com.example.rackify.viewmodel.MainViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(RackifyBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(RackifyBlack.toArgb())
        )
        setContent {
            RackifyTheme {
                RackifyApp()
            }
        }
    }
}

private fun getTabIndex(route: String?): Int? {
    return when (route) {
        Screen.Configuration.route -> 0
        Screen.Scanner.route -> 1
        Screen.Dashboard.route -> 2
        else -> null
    }
}

@Composable
private fun RackifyApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val startDestination = mainViewModel.startDestination

    if (startDestination == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RackifyBlack),
            contentAlignment = Alignment.Center
        ) {
            RackifyAnimatedLogo(modifier = Modifier.height(300.dp))
        }
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: startDestination

    val activeUsername = mainViewModel.currentUser?.username ?: "Usuario"
    var mostrarLogoutDialog by remember { mutableStateOf(false) }

    val currentDestination = when (currentRoute) {
        Screen.Configuration.route -> RackifyDestination.CONFIGURACION
        Screen.Scanner.route, Screen.Resumen.route -> RackifyDestination.ESCANER
        Screen.Dashboard.route -> RackifyDestination.DASHBOARD
        else -> null
    }

    val showBottomBar = currentRoute in listOf(
        Screen.Configuration.route,
        Screen.Scanner.route,
        Screen.Resumen.route,
        Screen.Dashboard.route,
        Screen.Profile.route
    )

    val showTopBar = currentRoute in listOf(
        Screen.Configuration.route,
        Screen.Scanner.route,
        Screen.Resumen.route,
        Screen.Dashboard.route,
        Screen.Profile.route,
        Screen.Loading.route
    )

    LaunchedEffect(Unit) {
        mainViewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    navController.navigate(event.route.route) {
                        event.popupToRoute?.let { target ->
                            popUpTo(target.route) {
                                inclusive = event.inclusive
                            }
                        }
                        launchSingleTop = event.singleTop
                    }
                }
                is NavigationEvent.PopBackStack -> navController.popBackStack()
                is NavigationEvent.NavigateUp -> navController.navigateUp()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = RackifyBlack,
        topBar = {
            if (showTopBar) {
                Box(modifier = Modifier.statusBarsPadding()) {
                    RackifyTopBar(
                        username = activeUsername,
                        onLogout = { mostrarLogoutDialog = true },
                        onProfile = {
                            if (currentRoute != Screen.Profile.route) {
                                mainViewModel.navigateTo(Screen.Profile)
                            }
                        }
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                RackifyBottomBar(
                    current = currentDestination,
                    onConfiguration = {
                        if (currentRoute != Screen.Configuration.route) {
                            mainViewModel.navigateTo(Screen.Configuration)
                        }
                    },
                    onScanner = {
                        if (currentRoute != Screen.Scanner.route) {
                            mainViewModel.navigateTo(
                                screen = Screen.Scanner,
                                popUpTo = Screen.Scanner,
                                singleTop = true
                            )
                        }
                    },
                    onDashboard = {
                        if (currentRoute != Screen.Dashboard.route) {
                            mainViewModel.navigateTo(Screen.Dashboard)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                val initialIndex = getTabIndex(initialState.destination.route)
                val targetIndex = getTabIndex(targetState.destination.route)
                if (initialIndex != null && targetIndex != null) {
                    if (targetIndex > initialIndex) {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300))
                    } else {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300))
                    }
                } else if (targetState.destination.route == Screen.Profile.route) {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Down, animationSpec = tween(300))
                } else if (initialState.destination.route == Screen.Registro.route && targetState.destination.route == Screen.Login.route) {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Down, animationSpec = tween(300))
                } else {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, animationSpec = tween(300))
                }
            },
            exitTransition = {
                val initialIndex = getTabIndex(initialState.destination.route)
                val targetIndex = getTabIndex(targetState.destination.route)
                if (initialIndex != null && targetIndex != null) {
                    if (targetIndex > initialIndex) {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300))
                    } else {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300))
                    }
                } else if (targetState.destination.route == Screen.Profile.route) {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, animationSpec = tween(300))
                } else if (initialState.destination.route == Screen.Registro.route && targetState.destination.route == Screen.Login.route) {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, animationSpec = tween(300))
                } else {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Up, animationSpec = tween(300))
                }
            }
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { username ->
                        mainViewModel.loadCurrentUser()
                        mainViewModel.navigateTo(
                            screen = Screen.Scanner,
                            popUpTo = Screen.Login,
                            inclusive = true
                        )
                    },
                    onNavigateToRegistro = {
                        mainViewModel.navigateTo(Screen.Registro)
                    }
                )
            }
            composable(Screen.Registro.route) {
                RegistroScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    username = activeUsername,
                    onBack = { mainViewModel.navigateBack() },
                    onScanner = {
                        mainViewModel.navigateTo(
                            screen = Screen.Scanner,
                            popUpTo = Screen.Scanner,
                            singleTop = true
                        )
                    },
                    onRackSelected = { rackId ->
                        com.example.rackify.repository.RackRepository.selectedRackId = rackId
                        mainViewModel.navigateTo(Screen.Resumen)
                    },
                    onLogout = { mostrarLogoutDialog = true },
                    onProfile = { mainViewModel.navigateTo(Screen.Profile) },
                    onConfiguration = { mainViewModel.navigateTo(Screen.Configuration) }
                )
            }
            composable(Screen.Scanner.route) {
                ScannerScreen(
                    username = activeUsername,
                    onScan = {
                        mainViewModel.escanearRack()
                    },
                    onBack = { mainViewModel.navigateBack() },
                    onDashboard = { mainViewModel.navigateTo(Screen.Dashboard) },
                    onProfile = { mainViewModel.navigateTo(Screen.Profile) },
                    onLogout = { mostrarLogoutDialog = true },
                    onConfiguration = { mainViewModel.navigateTo(Screen.Configuration) },
                    onLoading = { mainViewModel.navigateTo(Screen.Loading) }
                )
            }
            composable(Screen.Resumen.route) {
                ResumenScreen(
                    username = activeUsername,
                    onBack = { mainViewModel.navigateBack() },
                    onScanner = {
                        mainViewModel.navigateTo(
                            screen = Screen.Scanner,
                            popUpTo = Screen.Scanner,
                            singleTop = true
                        )
                    },
                    onDashboard = { mainViewModel.navigateTo(Screen.Dashboard) },
                    onLogout = { mostrarLogoutDialog = true },
                    onProfile = { mainViewModel.navigateTo(Screen.Profile) },
                    onConfiguration = { mainViewModel.navigateTo(Screen.Configuration) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    username = activeUsername,
                    onScan = { mainViewModel.navigateTo(Screen.Scanner) },
                    onBack = { mainViewModel.navigateBack() },
                    onDashboard = { mainViewModel.navigateTo(Screen.Dashboard) },
                    onLogout = { mostrarLogoutDialog = true },
                    onConfiguration = { mainViewModel.navigateTo(Screen.Configuration) }
                )
            }

            composable(Screen.Configuration.route) {
                ConfigurationScreen(
                    username = activeUsername,
                    onScan = { mainViewModel.navigateTo(Screen.Scanner) },
                    onBack = { mainViewModel.navigateBack() },
                    onDashboard = { mainViewModel.navigateTo(Screen.Dashboard) },
                    onProfile = { mainViewModel.navigateTo(Screen.Profile) },
                    onLogout = { mostrarLogoutDialog = true }
                )
            }

            composable(Screen.Loading.route) {
                LoadingScreen(
                    username = activeUsername,
                    onScan = { mainViewModel.navigateTo(Screen.Scanner) },
                    onBack = { mainViewModel.navigateBack() },
                    onDashboard = { mainViewModel.navigateTo(Screen.Dashboard) },
                    onProfile = { mainViewModel.navigateTo(Screen.Profile) },
                    onLogout = { mostrarLogoutDialog = true },
                    onConfiguration = { mainViewModel.navigateTo(Screen.Configuration) },
                    textos = listOf()
                )
            }
        }
    }

    if (mostrarLogoutDialog) {
        AlertDialog(
            onDismissRequest = { mostrarLogoutDialog = false },
            title = {
                Text(
                    text = "CERRAR SESIÓN",
                    color = RackifyOrange,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas cerrar sesión?",
                    color = RackifyWhite
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarLogoutDialog = false
                        mainViewModel.logout()
                    }
                ) {
                    Text(
                        text = "CONFIRMAR",
                        color = RackifyOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarLogoutDialog = false }
                ) {
                    Text(
                        text = "CANCELAR",
                        color = RackifyLightGray
                    )
                }
            },
            containerColor = RackifyDarkGray
        )
    }
}
