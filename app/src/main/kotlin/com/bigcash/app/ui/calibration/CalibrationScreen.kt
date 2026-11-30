package com.bigcash.app.ui.calibration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bigcash.app.ui.components.GlassAction
import com.bigcash.app.ui.components.GlassTag
import com.bigcash.app.ui.components.LiquidBackground
import com.bigcash.app.ui.theme.GlassColors

private enum class CalibrationTab(val label: String) {
    RAW("Bruto"),
    RULES("Regras"),
    PLAYGROUND("Playground"),
    FAILURES("Falhas"),
}

/** Calibration panel: raw history, rule CRUD, playground and parse failures. */
@Composable
fun CalibrationScreen(
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: CalibrationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val playground by viewModel.playground.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(CalibrationTab.RAW) }

    LiquidBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 40.dp,
                bottom = contentPadding.calculateBottomPadding() + 100.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Calibração", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${state.rules.size} regras \u2022 ${state.rawNotifications.size} notificações brutas " +
                            "\u2022 ${state.failureCount} falhas",
                        style = com.bigcash.app.ui.theme.AsfaltoType.stamp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalibrationTab.entries.forEach { entry ->
                            GlassTag(
                                text = entry.label,
                                selected = tab == entry,
                                onClick = { tab = entry },
                            )
                        }
                    }
                    GlassAction(
                        text = if (state.isReprocessing) "Reprocessando…" else "Reprocessar histórico",
                        enabled = !state.isReprocessing,
                        onClick = viewModel::reprocess,
                    )
                    state.lastReport?.let { report ->
                        Text(
                            text = "${report.processed} processadas \u2022 ${report.succeeded} ok \u2022 " +
                                "${report.partial} parciais \u2022 ${report.failed} falhas",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassColors.Mint,
                        )
                    }
                }
            }

            when (tab) {
                CalibrationTab.RAW -> rawTab(state, viewModel)
                CalibrationTab.RULES -> rulesTab(state, viewModel)
                CalibrationTab.PLAYGROUND -> playgroundTab(state, playground, viewModel)
                CalibrationTab.FAILURES -> failuresTab(state, viewModel)
            }
        }
    }
}
