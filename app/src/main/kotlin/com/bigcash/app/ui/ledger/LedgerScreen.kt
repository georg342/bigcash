package com.bigcash.app.ui.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bigcash.app.data.model.RailSide
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto
import com.bigcash.app.ui.util.Formatters
import com.bigcash.core.model.ParseStatus
import com.bigcash.core.model.PaymentMethod
import com.bigcash.core.model.Transaction
import com.bigcash.core.model.TransactionType

/** The open span: one total, its provenance, then the movements that produce it. */
@Composable
fun LedgerScreen(
    state: LedgerUiState,
    railSide: RailSide,
    modifier: Modifier = Modifier,
    onToggleIncome: () -> Unit = {},
    onToggleExpense: () -> Unit = {},
    onToggleUnparsed: () -> Unit = {},
    onToggleBank: (String) -> Unit = {},
    onToggleMethod: (PaymentMethod) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onOpen: (Transaction) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = AsfaltoDims.screenPadding,
            end = AsfaltoDims.screenPadding,
            top = 8.dp,
            bottom = 132.dp,
        ),
    ) {
        item { SpanHeader(state) }
        item {
            FilterStrip(
                state = state,
                onToggleIncome = onToggleIncome,
                onToggleExpense = onToggleExpense,
                onToggleUnparsed = onToggleUnparsed,
                onToggleBank = onToggleBank,
                onToggleMethod = onToggleMethod,
                onClearFilters = onClearFilters,
            )
        }
        item { CheckpointMark(state.spanStart) }
        if (state.rows.isEmpty()) {
            item { EmptySpan(state) }
        } else {
            items(state.rows, key = { it.id }) { transaction ->
                MovementRow(transaction, railSide, state.currency, onOpen = { onOpen(transaction) })
            }
        }
    }
}

@Composable
private fun SpanHeader(state: LedgerUiState) {
    val palette = LocalAsfalto.current
    val color = if (state.netMinor >= 0) palette.income else palette.expense
    val type = if (state.netMinor >= 0) TransactionType.INCOME else TransactionType.EXPENSE

    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp)) {
        Text(
            text = Formatters.signedMoney(kotlin.math.abs(state.netMinor), type, state.currency),
            style = AsfaltoType.money,
            color = color,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = spanProvenance(state),
            style = AsfaltoType.stamp,
            color = palette.sub,
        )
        if (state.pending > 0) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${state.pending} sem parse completo",
                style = AsfaltoType.stamp,
                color = palette.partial,
            )
        }
    }
}

private fun spanProvenance(state: LedgerUiState): String {
    val count = if (state.rows.size == 1) "1 movimento" else "${state.rows.size} movimentos"
    val start = state.spanStart ?: return "$count · nenhum checkpoint marcado"
    return "desde ${Formatters.dateTime(start)} · $count"
}

@Composable
private fun CheckpointMark(spanStart: Long?) {
    val palette = LocalAsfalto.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.band)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(palette.income))
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (spanStart == null) "SEM CHECKPOINT · inicia em tudo" else "CHECKPOINT · ${Formatters.dateTime(spanStart)}",
            style = AsfaltoType.label,
            color = palette.sub,
        )
    }
}

@Composable
private fun FilterStrip(
    state: LedgerUiState,
    onToggleIncome: () -> Unit,
    onToggleExpense: () -> Unit,
    onToggleUnparsed: () -> Unit,
    onToggleBank: (String) -> Unit,
    onToggleMethod: (PaymentMethod) -> Unit,
    onClearFilters: () -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item { LedgerChip("Tudo", !state.filters.isActive, onClearFilters) }
        item { LedgerChip("Entradas", state.filters.income, onToggleIncome) }
        item { LedgerChip("Saídas", state.filters.expense, onToggleExpense) }
        item { LedgerChip("Sem parse", state.filters.onlyUnparsed, onToggleUnparsed) }
        items(PaymentMethod.entries.filter { it != PaymentMethod.UNKNOWN && it != PaymentMethod.OTHER }) {
            LedgerChip(methodLabel(it), it in state.filters.methods) { onToggleMethod(it) }
        }
        items(state.banks) { bank ->
            LedgerChip(bankLabel(bank), bank in state.filters.banks) { onToggleBank(bank) }
        }
    }
}

@Composable
private fun LedgerChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalAsfalto.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = AsfaltoType.stamp) },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(AsfaltoDims.chipRadius),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = palette.panel,
            labelColor = palette.sub,
            selectedContainerColor = palette.ink,
            selectedLabelColor = palette.ground,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = palette.hairline,
            selectedBorderColor = palette.ink,
        ),
    )
}

private fun methodLabel(method: PaymentMethod): String = when (method) {
    PaymentMethod.PIX -> "Pix"
    PaymentMethod.CREDIT_CARD -> "Crédito"
    PaymentMethod.DEBIT_CARD -> "Débito"
    PaymentMethod.BOLETO -> "Boleto"
    PaymentMethod.TRANSFER -> "Transf."
    PaymentMethod.CASH -> "Dinheiro"
    PaymentMethod.OTHER, PaymentMethod.UNKNOWN -> "Outro"
}

private fun bankLabel(bankKey: String): String = bankKey.replaceFirstChar { it.titlecase() }

@Composable
private fun MovementRow(
    transaction: Transaction,
    railSide: RailSide,
    currency: String,
    onOpen: () -> Unit,
) {
    val palette = LocalAsfalto.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val amountColor = when (transaction.type) {
        TransactionType.INCOME -> palette.income
        TransactionType.EXPENSE -> palette.expense
        TransactionType.UNKNOWN -> palette.sub
    }
    val stateColor = when (transaction.parseStatus) {
        ParseStatus.SUCCESS -> palette.income
        ParseStatus.PARTIAL -> palette.partial
        ParseStatus.FAILED -> palette.failed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AsfaltoDims.rowMinHeight)
            .clickable {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                onOpen()
            }
            .drawBehind {
                val railPx = AsfaltoDims.railWidth.toPx()
                val x = if (railSide == RailSide.LEFT) railPx / 2f else size.width - railPx / 2f
                drawLine(palette.hairline, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                drawCircle(stateColor, radius = 3.5.dp.toPx(), center = Offset(x, 26.dp.toPx()))
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (railSide == RailSide.LEFT) Spacer(Modifier.width(AsfaltoDims.railWidth))
        Column(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(
                text = transaction.counterparty?.takeIf { it.isNotBlank() }
                    ?: transaction.description?.takeIf { it.isNotBlank() }
                    ?: bankLabel(transaction.bankKey),
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${Formatters.dateTime(transaction.occurredAt)} · ${bankLabel(transaction.bankKey)} · ${methodLabel(transaction.method)}",
                style = AsfaltoType.stamp,
                color = palette.sub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = Formatters.signedMoney(transaction.amountMinor, transaction.type, currency),
            style = AsfaltoType.moneyRow,
            color = amountColor,
        )
        if (railSide == RailSide.RIGHT) Spacer(Modifier.width(AsfaltoDims.railWidth))
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(palette.hairline))
}

@Composable
private fun EmptySpan(state: LedgerUiState) {
    val palette = LocalAsfalto.current
    Column(modifier = Modifier.fillMaxWidth().padding(top = 48.dp)) {
        Text(
            text = if (state.spanStart == null) "Nada capturado ainda" else "Nada desde o último checkpoint",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = palette.ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (state.spanStart == null) {
                "Assim que os bancos notificarem, a movimentação aparece aqui — sem digitar nada."
            } else {
                "Marque outro checkpoint quando quiser fechar este trecho."
            },
            style = AsfaltoType.stamp,
            color = palette.sub,
        )
    }
}
