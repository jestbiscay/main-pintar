package com.mainpintar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mainpintar.ui.theme.EarnedTheme
import com.mainpintar.ui.theme.darkColorScheme
import com.mainpintar.ui.theme.lightColorScheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by hiltViewModel()
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EarnedTheme {
                Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(viewModel)
                }
            }
        }
    }

    private fun enableEdgeToEdge() {
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
    }
}

@Composable
fun AppNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val isParent by viewModel.isParent.collectAsStateWithLifecycle()
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()

    NavHost(navController, startDestination = if (isSignedIn) {
        if (isParent) "parent_dashboard" else "child_dashboard"
    } else {
        "auth"
    }) {
        composable("auth") {
            AuthScreen(onSignedIn = { role ->
                scope.launch { viewModel.onSignIn(role) }
            })
        }
        composable("parent_dashboard") {
            ParentDashboardScreen(
                onSignOut = { scope.launch { viewModel.signOut() } },
                onNavigateToChildMode = { navController.navigate("parent_child_mode") },
                onNavigateToRules = { navController.navigate("parent_rules") },
                onNavigateToReports = { navController.navigate("parent_reports") },
                onNavigateToShop = { navController.navigate("parent_shop") },
                onNavigateToSettings = { navController.navigate("parent_settings") }
            )
        }
        composable("child_dashboard") {
            ChildDashboardScreen(onSignOut = { scope.launch { viewModel.signOut() } })
        }
        composable("parent_rules") {
            ParentRulesScreen(onBack = { navController.popBackStack() })
        }
        composable("parent_shop") {
            ParentShopScreen(onBack = { navController.popBackStack() })
        }
        composable("parent_reports") {
            ParentReportsScreen(onBack = { navController.popBackStack() })
        }
        composable("parent_settings") {
            ParentSettingsScreen(onBack = { navController.popBackStack() })
        }
        composable("parent_child_mode") {
            ChildModeScreen(
                onBack = { navController.popBackStack() },
                childModeManager = com.earnedclone.core.engine.ChildModeManager(
                    childModeSessionRepository = com.earnedclone.core.data.repository.ChildModeSessionRepository(
                        childModeSessionDao = com.earnedclone.core.data.dao.ChildModeSessionDao()
                    ),
                    scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
                ),
                children = emptyList() // Would come from ViewModel
            )
        }
        composable("parent_pairing") {
            PairingScreen(onBack = { navController.popBackStack() })
        }
        composable("child_shop") {
            ChildShopScreen(onBack = { navController.popBackStack() })
        }
        composable("child_profile") {
            ChildProfileScreen(onBack = { navController.popBackStack() })
        }
        composable("shared_tablet_picker") {
            SharedTabletPickerScreen(onBack = { navController.popBackStack() })
        }
    }
}

