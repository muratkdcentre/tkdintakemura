package com.wiracaks.tkdintake

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wiracaks.tkdintake.model.AppTab
import com.wiracaks.tkdintake.ui.IntakeViewModel
import com.wiracaks.tkdintake.ui.screens.DailyLogScreen
import com.wiracaks.tkdintake.ui.screens.HistoryScreen
import com.wiracaks.tkdintake.ui.screens.SettingsScreen
import com.wiracaks.tkdintake.ui.theme.SportBg
import com.wiracaks.tkdintake.ui.theme.SportCyan
import com.wiracaks.tkdintake.ui.theme.SportSurface
import com.wiracaks.tkdintake.ui.theme.SportSurfaceVariant
import com.wiracaks.tkdintake.ui.theme.TextMuted
import com.wiracaks.tkdintake.ui.theme.TextPrimary
import com.wiracaks.tkdintake.ui.theme.TextSecondary
import com.wiracaks.tkdintake.ui.theme.TkdIntakeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TkdIntakeTheme {
                TkdIntakeApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TkdIntakeApp(vm: IntakeViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.consumeToast()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = SportBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SportBg,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = "Tkd Intake",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${state.settings.athleteName} • ${state.settings.divisionLabel} • v1.0",
                            fontSize = 11.sp,
                            color = SportCyan
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SportSurface
            ) {
                AppTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        AppTab.LOG -> Icons.Rounded.EditNote
                        AppTab.HISTORY -> Icons.Rounded.History
                        AppTab.SETTINGS -> Icons.Rounded.Tune
                    }
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { vm.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SportCyan,
                            selectedTextColor = SportCyan,
                            indicatorColor = SportSurfaceVariant,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (state.activeTab) {
                AppTab.LOG -> DailyLogScreen(state = state, vm = vm)
                AppTab.HISTORY -> HistoryScreen(state = state, vm = vm)
                AppTab.SETTINGS -> SettingsScreen(state = state, vm = vm)
            }
        }
    }
}
