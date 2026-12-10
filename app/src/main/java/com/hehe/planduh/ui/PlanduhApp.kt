package com.hehe.planduh.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hehe.planduh.PlanduhApplication
import com.hehe.planduh.ui.components.organisms.PlanduhBottomBar
import com.hehe.planduh.ui.navigation.LocalNavController
import com.hehe.planduh.ui.navigation.PlanduhNavHost
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.navigation.PlanduhTab
import com.hehe.planduh.ui.navigation.navTo
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme

/**
 * App root: theme + scaffold (bottom bar) + NavHost.
 *
 * The signed-in account decides what is shown: nobody -> account selector, an account -> the main screens.
 * Signing in or out replaces the whole navigation (a new NavController), so no screen, saved tab state or
 * ViewModel of the previous account can leak into the next one.
 */
@Composable
fun PlanduhApp() {
    val app = LocalContext.current.applicationContext as PlanduhApplication
    val userId by app.sessionRepository.currentUserId.collectAsState()

    PlanduhTheme {
        key(userId) {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val route = backStackEntry?.destination?.route
            val currentTab = PlanduhTab.fromRoute(route)
            // Sub-screens (e.g. Tambah Jadwal) and the account selector hide the bottom bar.
            val showBottomBar = route == null || currentTab != null

            CompositionLocalProvider(LocalNavController provides navController) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = PlanduhColors.Background,
                    bottomBar = {
                        if (showBottomBar && userId != null) {
                            PlanduhBottomBar(
                                selected = currentTab ?: PlanduhTab.Home,
                                onSelect = { navController.navTo(it) },
                            )
                        }
                    },
                ) { innerPadding ->
                    PlanduhNavHost(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding),
                        startDestination = if (userId == null) PlanduhRoutes.Auth else PlanduhTab.Home.route,
                    )
                }
            }
        }
    }
}
