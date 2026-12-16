package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ForfettarioDatabase
import com.example.data.TaxPreferencesDataStore
import com.example.data.TaxRepository
import com.example.ui.MainTab
import com.example.ui.SimulatoreViewModel
import com.example.ui.screens.CalcoloInversoScreen
import com.example.ui.screens.ScadenzeScreen
import com.example.ui.screens.SimulatoreScreen
import com.example.ui.screens.StoricoScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.Forfettario2026Theme
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SurfaceWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = ForfettarioDatabase.getInstance(applicationContext)
        val preferences = TaxPreferencesDataStore(applicationContext)
        val repository = TaxRepository(database.savedRecordDao(), preferences)
        val factory = SimulatoreViewModel.Factory(repository)

        setContent {
            Forfettario2026Theme {
                val viewModel: SimulatoreViewModel = viewModel(factory = factory)
                ForfettarioAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestinationItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun ForfettarioAppRoot(viewModel: SimulatoreViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedRecords by viewModel.savedRecords.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { messageRes ->
            snackbarHostState.showSnackbar(context.getString(messageRes))
        }
    }

    BackHandler(enabled = uiState.activeTab != MainTab.SIMULATORE) {
        viewModel.selectTab(MainTab.SIMULATORE)
    }

    val destinations = remember {
        listOf(
            NavDestinationItem(
                tab = MainTab.SIMULATORE,
                labelRes = R.string.nav_simulatore,
                selectedIcon = Icons.Filled.Calculate,
                unselectedIcon = Icons.Outlined.Calculate,
                testTag = "nav_tab_simulatore"
            ),
            NavDestinationItem(
                tab = MainTab.INVERSO,
                labelRes = R.string.nav_inverso,
                selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
                unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                testTag = "nav_tab_inverso"
            ),
            NavDestinationItem(
                tab = MainTab.SCADENZE,
                labelRes = R.string.nav_scadenze,
                selectedIcon = Icons.Filled.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth,
                testTag = "nav_tab_scadenze"
            ),
            NavDestinationItem(
                tab = MainTab.STORICO,
                labelRes = R.string.nav_storico,
                selectedIcon = Icons.Filled.History,
                unselectedIcon = Icons.Outlined.History,
                testTag = "nav_tab_storico"
            )
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = SlateBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = SurfaceWhite,
                        tonalElevation = 0.dp
                    ) {
                        destinations.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            val label = stringResource(item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepNavy,
                                    selectedTextColor = DeepNavy,
                                    indicatorColor = EmeraldTint,
                                    unselectedIconColor = SlateTextMuted,
                                    unselectedTextColor = SlateTextMuted
                                )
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
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = SurfaceWhite
                    ) {
                        destinations.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            val label = stringResource(item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepNavy,
                                    selectedTextColor = DeepNavy,
                                    indicatorColor = EmeraldTint,
                                    unselectedIconColor = SlateTextMuted,
                                    unselectedTextColor = SlateTextMuted
                                )
                            )
                        }
                    }
                }

                when (uiState.activeTab) {
                    MainTab.SIMULATORE -> SimulatoreScreen(
                        uiState = uiState,
                        onFatturatoSliderChange = viewModel::onFatturatoSliderChanged,
                        onFatturatoTextChange = viewModel::onFatturatoTextChanged,
                        onFatturatoPreset = viewModel::onFatturatoPresetSelected,
                        onAtecoSelected = viewModel::onAtecoSelected,
                        onAliquotaStartupChanged = viewModel::onAliquotaStartupChanged,
                        onCassaSelected = viewModel::onCassaSelected,
                        onRiduzioneChanged = viewModel::onRiduzioneChanged,
                        onSaveSimulation = viewModel::saveCurrentSimulation
                    )
                    MainTab.INVERSO -> CalcoloInversoScreen(
                        uiState = uiState,
                        onNettoChanged = viewModel::onNettoDesideratoChanged,
                        onNettoPreset = viewModel::onNettoPresetSelected,
                        onSaveInvoice = viewModel::saveCurrentReverseInvoice
                    )
                    MainTab.SCADENZE -> ScadenzeScreen(
                        uiState = uiState,
                        onPrimoAnnoChanged = viewModel::onPrimoAnnoChanged
                    )
                    MainTab.STORICO -> StoricoScreen(
                        records = savedRecords,
                        activeFilter = uiState.historyFilter,
                        onFilterChanged = viewModel::onHistoryFilterChanged,
                        onRecordClick = viewModel::loadSavedRecord,
                        onDeleteRecord = viewModel::deleteSavedRecord
                    )
                }
            }
        }
    }
}
