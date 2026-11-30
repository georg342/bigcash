package com.bigcash.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto
import com.bigcash.app.ui.util.Formatters
import com.bigcash.core.model.TransactionType

/** Every stretch of the ledger, newest first: the open one, then each closed checkpoint interval. */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAsfalto.current
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = AsfaltoDims.screenPadding,
            end = AsfaltoDims.screenPadding,
            top = 16.dp,
            bottom = 132.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Text(
                text = "Trechos",
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        if (state.spans.isEmpty()) {
            item {
                Text(
                    text = "Nenhum trecho ainda. Marque um checkpoint para abrir o primeiro.",
                    style = AsfaltoType.stamp,
                    color = palette.sub,
                )
            }
        } else {
            items(state.spans) { span -> SpanRow(span, state.currency) }
        }
    }
}

@Composable
private fun SpanRow(span: Span, currency: String) {
    val palette = LocalAsfalto.current
    val type = if (span.netMinor >= 0) TransactionType.INCOME else TransactionType.EXPENSE
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = AsfaltoDims.rowMinHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (span.isOpen) "Em aberto" else spanLabel(span),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${span.movements} movimentos",
                    style = AsfaltoType.stamp,
                    color = palette.sub,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = Formatters.signedMoney(kotlin.math.abs(span.netMinor), type, currency),
                style = AsfaltoType.moneyRow,
                color = if (span.netMinor >= 0) palette.income else palette.expense,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.hairline))
    }
}

private fun spanLabel(span: Span): String {
    val start = span.start?.let(Formatters::dateTime) ?: "início"
    val end = span.end?.let(Formatters::dateTime) ?: "agora"
    return "$start → $end"
}
