package com.bigcash.app.ui.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto
import com.bigcash.app.ui.util.Formatters
import com.bigcash.core.model.ParseStatus
import com.bigcash.core.model.PaymentMethod
import com.bigcash.core.model.Transaction
import com.bigcash.core.model.TransactionType

/** Everything known about one movement, including the notification it came from, verbatim. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementSheet(
    transaction: Transaction,
    rawText: String?,
    currency: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalAsfalto.current
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.panel,
        contentColor = palette.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Text(
                text = Formatters.signedMoney(transaction.amountMinor, transaction.type, currency),
                style = AsfaltoType.money,
                color = when (transaction.type) {
                    TransactionType.INCOME -> palette.income
                    TransactionType.EXPENSE -> palette.expense
                    TransactionType.UNKNOWN -> palette.sub
                },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${stateLabel(transaction.parseStatus)} · ${Formatters.dateTime(transaction.occurredAt)}",
                style = AsfaltoType.stamp,
                color = stateColor(transaction.parseStatus),
            )
            Spacer(Modifier.height(20.dp))

            Detail("Banco", transaction.bankKey.replaceFirstChar { it.titlecase() })
            Detail("Método", methodLabel(transaction.method))
            transaction.cardLastDigits?.let { Detail("Cartão", "•••• $it") }
            transaction.counterparty?.takeIf { it.isNotBlank() }?.let { Detail("Contraparte", it) }
            transaction.description?.takeIf { it.isNotBlank() }?.let { Detail("Descrição", it) }
            if (transaction.tags.isNotEmpty()) Detail("Tags", transaction.tags.joinToString(", "))
            if (transaction.isManuallyEdited) Detail("Origem", "Editada à mão")

            Spacer(Modifier.height(16.dp))
            Text(text = "NOTIFICAÇÃO ORIGINAL", style = AsfaltoType.label, color = palette.sub)
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.band, RoundedCornerShape(AsfaltoDims.chipRadius))
                    .padding(12.dp),
            ) {
                Text(
                    text = rawText ?: "Notificação não encontrada no histórico bruto.",
                    style = AsfaltoType.stamp,
                    color = if (rawText == null) palette.failed else palette.ink,
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Excluir", style = AsfaltoType.stamp, color = palette.expense)
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(AsfaltoDims.chipRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.ground,
                    ),
                ) {
                    Text("Editar", style = AsfaltoType.stamp)
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = palette.panel,
            title = { Text("Excluir movimentação?") },
            text = {
                Text(
                    text = "A notificação bruta continua no histórico e pode ser reprocessada depois.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.sub,
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Excluir", color = palette.expense)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Manter", color = palette.ink)
                }
            },
        )
    }
}

@Composable
private fun Detail(label: String, value: String) {
    val palette = LocalAsfalto.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = label,
                style = AsfaltoType.stamp,
                color = palette.sub,
                modifier = Modifier.width(96.dp),
            )
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = palette.ink)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.hairline))
    }
}

@Composable
private fun stateColor(status: ParseStatus): Color = when (status) {
    ParseStatus.SUCCESS -> LocalAsfalto.current.income
    ParseStatus.PARTIAL -> LocalAsfalto.current.partial
    ParseStatus.FAILED -> LocalAsfalto.current.failed
}

private fun stateLabel(status: ParseStatus): String = when (status) {
    ParseStatus.SUCCESS -> "Parseado"
    ParseStatus.PARTIAL -> "Parse parcial"
    ParseStatus.FAILED -> "Sem regra que casou"
}

private fun methodLabel(method: PaymentMethod): String = when (method) {
    PaymentMethod.PIX -> "Pix"
    PaymentMethod.CREDIT_CARD -> "Cartão de crédito"
    PaymentMethod.DEBIT_CARD -> "Cartão de débito"
    PaymentMethod.BOLETO -> "Boleto"
    PaymentMethod.TRANSFER -> "Transferência"
    PaymentMethod.CASH -> "Dinheiro"
    PaymentMethod.OTHER -> "Outro"
    PaymentMethod.UNKNOWN -> "Desconhecido"
}
