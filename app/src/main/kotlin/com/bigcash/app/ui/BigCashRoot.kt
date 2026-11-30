package com.bigcash.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.bigcash.app.ui.calibration.CalibrationScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bigcash.app.data.model.AppSettings
import com.bigcash.app.ui.history.HistoryScreen
import com.bigcash.app.ui.history.HistoryViewModel
import com.bigcash.app.ui.dashboard.TransactionEditorDialog
import com.bigcash.app.ui.ledger.MovementSheet
import com.bigcash.app.ui.ledger.LedgerScreen
import com.bigcash.app.ui.ledger.LedgerViewModel
import com.bigcash.app.ui.onboarding.OnboardingScreen
import com.bigcash.app.ui.settings.SettingsScreen
import com.bigcash.app.ui.summary.SummaryScreen
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto

private enum class AppTab(val label: String, val icon: ImageVector) {
    NOW("Agora", Icons.Filled.Home),
    SUMMARY("Resumo", Icons.Filled.Star),
    HISTORY("Trechos", Icons.Filled.List),
    SETTINGS("Ajustes", Icons.Filled.Settings),
}

@Composable
fun BigCashRoot(
    settings: AppSettings,
    onOnboardingFinished: () -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    if (!settings.onboardingCompleted) {
        OnboardingScreen(onFinish = onOnboardingFinished)
        return
    }

    var tab by rememberSaveable { mutableStateOf(AppTab.NOW) }
    var showCalibration by rememberSaveable { mutableStateOf(false) }
    var selected by remember { mutableStateOf<com.bigcash.core.model.Transaction?>(null) }
    var editing by remember { mutableStateOf<com.bigcash.core.model.Transaction?>(null) }
    val palette = LocalAsfalto.current
    val haptics = LocalHapticFeedback.current
    val ledgerViewModel: LedgerViewModel = hiltViewModel()
    val historyViewModel: HistoryViewModel = hiltViewModel()
    val ledgerState by ledgerViewModel.state.collectAsStateWithLifecycle()
    val historyState by historyViewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = palette.ground,
        bottomBar = {
            NavigationBar(containerColor = palette.panel, tonalElevation = 0.dp) {
                AppTab.entries.forEach { entry ->
                    NavigationBarItem(
                        selected = entry == tab,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            tab = entry
                        },
                        icon = { Icon(entry.icon, contentDescription = null) },
                        label = { Text(entry.label, style = AsfaltoType.stamp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.ink,
                            selectedTextColor = palette.ink,
                            indicatorColor = palette.raised,
                            unselectedIconColor = palette.sub,
                            unselectedTextColor = palette.sub,
                        ),
                    )
                }
            }
        },
        floatingActionButton = {
            if (tab == AppTab.NOW) {
                ExtendedFloatingActionButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        ledgerViewModel.markCheckpoint()
                    },
                    containerColor = palette.ink,
                    contentColor = palette.ground,
                    shape = RoundedCornerShape(AsfaltoDims.chipRadius),
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Marcar checkpoint", style = AsfaltoType.stamp) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (showCalibration) {
                CalibrationOverlay(onClose = { showCalibration = false })
            } else when (tab) {
                AppTab.NOW -> LedgerScreen(
                    state = ledgerState,
                    railSide = settings.railSide,
                    onToggleIncome = ledgerViewModel::toggleIncome,
                    onToggleExpense = ledgerViewModel::toggleExpense,
                    onToggleUnparsed = ledgerViewModel::toggleUnparsed,
                    onToggleBank = ledgerViewModel::toggleBank,
                    onToggleMethod = ledgerViewModel::toggleMethod,
                    onClearFilters = ledgerViewModel::clearFilters,
                    onOpen = { selected = it },
                )

                AppTab.HISTORY -> HistoryScreen(state = historyState)

                AppTab.SUMMARY -> SummaryScreen(contentPadding = PaddingValues(bottom = 96.dp))

                AppTab.SETTINGS -> SettingsScreen(
                    contentPadding = PaddingValues(bottom = 96.dp),
                    onReplayOnboarding = onReplayOnboarding,
                    onOpenCalibration = { showCalibration = true },
                )
            }
        }
    }

    selected?.let { transaction ->
        MovementSheet(
            transaction = transaction,
            rawText = ledgerState.rawByTransaction[transaction.id],
            currency = ledgerState.currency,
            onDismiss = { selected = null },
            onEdit = {
                editing = transaction
                selected = null
            },
            onDelete = {
                ledgerViewModel.deleteTransaction(transaction.id)
                selected = null
            },
        )
    }

    editing?.let { transaction ->
        TransactionEditorDialog(
            transaction = transaction,
            onDismiss = { editing = null },
            onSave = {
                ledgerViewModel.saveTransaction(it)
                editing = null
            },
            onDelete = {
                ledgerViewModel.deleteTransaction(it)
                editing = null
            },
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalibrationOverlay(onClose: () -> Unit) {
    val palette = LocalAsfalto.current
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Calibração", style = AsfaltoType.stamp) },
            navigationIcon = {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = palette.ink,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.ground),
        )
        CalibrationScreen(contentPadding = PaddingValues(bottom = 96.dp))
    }
}

