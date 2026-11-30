package com.bigcash.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.bigcash.app.notification.NotificationAccess
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto

/** First run: the mechanism in three lines, the permission, and the checkpoint ritual. */
@Composable
fun OnboardingScreen(onFinish: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LocalAsfalto.current
    var granted by remember { mutableStateOf(NotificationAccess.isGranted(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = NotificationAccess.isGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier.fillMaxSize().background(palette.ground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AsfaltoDims.screenPadding, vertical = 40.dp),
        ) {
            Text(text = "BigCash", style = MaterialTheme.typography.displaySmall, color = palette.ink)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Seus bancos notificam. O BigCash transforma cada notificação em uma linha do extrato — no aparelho, sem conexão e sem Open Finance.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.sub,
            )

            Spacer(Modifier.height(28.dp))
            Step("01", "Você libera a leitura das notificações. O app nunca pede senha nem acessa a conta no banco.")
            Step("02", "Cada notificação é guardada como chegou e só depois vira valor, direção, método e cartão.")
            Step("03", "Marque um checkpoint. Na volta, a primeira tela mostra apenas o que chegou desde ele.")

            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .background(
                            if (granted) palette.income else palette.expense,
                            RoundedCornerShape(300.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (granted) "LEITURA LIBERADA" else "LEITURA PENDENTE",
                        style = AsfaltoType.label,
                        color = palette.ground,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { context.startActivity(NotificationAccess.settingsIntent()) },
                shape = RoundedCornerShape(AsfaltoDims.chipRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.ink,
                    contentColor = palette.ground,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Abrir acesso às notificações", style = AsfaltoType.stamp)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (granted) "Começar" else "Continuar sem liberar",
                    style = AsfaltoType.stamp,
                    color = palette.sub,
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Sem internet, sem analytics, sem nuvem. Você volta a esta explicação quando quiser, em Ajustes.",
                style = AsfaltoType.stamp,
                color = palette.failed,
            )
        }
    }
}

@Composable
private fun Step(index: String, text: String) {
    val palette = LocalAsfalto.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = index, style = AsfaltoType.stamp, color = palette.ink)
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = palette.sub)
    }
}
