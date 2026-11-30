package com.bigcash.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bigcash.app.data.model.RailSide
import com.bigcash.app.notification.NotificationAccess
import com.bigcash.app.ui.components.GlassAction
import com.bigcash.app.ui.components.GlassSurface
import com.bigcash.app.ui.components.GlassTag
import com.bigcash.app.ui.components.GlassTextField
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto
import com.bigcash.core.model.ThemeMode

@Composable
fun SettingsScreen(
    contentPadding: PaddingValues = PaddingValues(),
    onReplayOnboarding: () -> Unit,
    onOpenCalibration: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val palette = LocalAsfalto.current
    val settings = state.settings
    val granted = NotificationAccess.isGranted(context)
    var successTemplate by remember(settings.successTemplate) { mutableStateOf(settings.successTemplate) }
    var failureTemplate by remember(settings.failureTemplate) { mutableStateOf(settings.failureTemplate) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (content != null) viewModel.importJson(content)
        }
    }

    LaunchedEffect(state.share) {
        state.share?.let { intent ->
            context.startActivity(intent)
            viewModel.consumeShare()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = AsfaltoDims.screenPadding,
                end = AsfaltoDims.screenPadding,
                top = 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 96.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.titleLarge, color = palette.ink)
        Text(
            text = if (granted) "Leitura de notificações liberada" else "Leitura de notificações pendente",
            style = AsfaltoType.stamp,
            color = if (granted) palette.income else palette.expense,
        )
        GlassAction(
            text = if (granted) "Revisar permissão" else "Abrir acesso às notificações",
            onClick = { context.startActivity(NotificationAccess.settingsIntent()) },
        )

        GlassSurface {
            Text("Aparência", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    GlassTag(
                        text = when (mode) {
                            ThemeMode.SYSTEM -> "Sistema"
                            ThemeMode.DARK -> "Escuro"
                            ThemeMode.LIGHT -> "Claro"
                        },
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.setTheme(mode) },
                    )
                }
            }
        }

        GlassSurface {
            Text("Trilho do checkpoint", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RailSide.entries.forEach { side ->
                    GlassTag(
                        text = if (side == RailSide.LEFT) "Esquerda" else "Direita",
                        selected = settings.railSide == side,
                        onClick = { viewModel.setRailSide(side) },
                    )
                }
            }
            GlassAction(
                text = "Ferramentas de calibração",
                onClick = onOpenCalibration,
            )
        }

        GlassSurface {
            Text("Notificações do app", style = MaterialTheme.typography.titleMedium)
            GlassTag(
                text = if (settings.notificationsEnabled) "Avisos ligados" else "Avisos desligados",
                selected = settings.notificationsEnabled,
                onClick = { viewModel.setNotificationsEnabled(!settings.notificationsEnabled) },
                modifier = Modifier.padding(top = 8.dp),
            )
            GlassTextField(
                value = successTemplate,
                onValueChange = { successTemplate = it },
                label = "Template de sucesso",
                modifier = Modifier.padding(top = 10.dp),
            )
            GlassAction(
                text = "Salvar template de sucesso",
                onClick = { viewModel.setSuccessTemplate(successTemplate) },
            )
            GlassTextField(
                value = failureTemplate,
                onValueChange = { failureTemplate = it },
                label = "Template de falha",
                modifier = Modifier.padding(top = 10.dp),
            )
            GlassAction(
                text = "Salvar template de falha",
                onClick = { viewModel.setFailureTemplate(failureTemplate) },
            )
        }

        PackageSection(
            packages = state.packages,
            onSave = viewModel::savePackage,
            onDelete = viewModel::deletePackage,
        )
        ParsingSection(config = settings.parsing, onUpdate = viewModel::updateParsing)
        DataSection(
            onExportCsv = viewModel::exportCsv,
            onExportJson = viewModel::exportJson,
            onImport = { importLauncher.launch(arrayOf("application/json")) },
            onClearData = viewModel::clearAllData,
            onReplayOnboarding = onReplayOnboarding,
        )

        state.message?.let { message ->
            Text(text = message, style = AsfaltoType.stamp, color = palette.income)
        }
    }
}
