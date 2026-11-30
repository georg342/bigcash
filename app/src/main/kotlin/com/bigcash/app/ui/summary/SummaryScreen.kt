package com.bigcash.app.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bigcash.app.ui.dashboard.DashboardViewModel
import com.bigcash.app.ui.theme.AsfaltoDims
import com.bigcash.app.ui.theme.AsfaltoType
import com.bigcash.app.ui.theme.LocalAsfalto
import com.bigcash.app.ui.util.Formatters
import com.bigcash.core.model.Transaction
import com.bigcash.core.model.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Month in numbers: totals, one proportion bar, then ranked lists. No charts. */
@Composable
fun SummaryScreen(contentPadding: PaddingValues = PaddingValues()) {
    val viewModel: DashboardViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var monthValue by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    val month = YearMonth.parse(monthValue)
    val locale = Locale("pt", "BR")

    val monthly = state.transactions.filter { transaction ->
        val date = Instant.ofEpochMilli(transaction.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate()
        YearMonth.from(date) == month
    }
    val income = monthly.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor ?: 0L }
    val expense = monthly.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor ?: 0L }
    val palette = LocalAsfalto.current

    LazyColumn(
        contentPadding = PaddingValues(
            start = AsfaltoDims.screenPadding,
            end = AsfaltoDims.screenPadding,
            top = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp,
        ),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    modifier = Modifier.weight(1f),
                )
                MonthStep("<") { monthValue = month.minusMonths(1).toString() }
                Spacer(Modifier.width(8.dp))
                MonthStep(">") { monthValue = month.plusMonths(1).toString() }
            }
        }
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = Formatters.money(income - expense, state.currency),
                    style = AsfaltoType.money,
                    color = if (income - expense >= 0) palette.income else palette.expense,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${monthly.size} movimentos · ${Formatters.money(income, state.currency)} entrou · ${Formatters.money(expense, state.currency)} saiu",
                    style = AsfaltoType.stamp,
                    color = palette.sub,
                )
            }
        }
        item { ProportionBar(income = income, expense = expense) }
        item {
            RankedSection(
                title = "Por banco",
                rows = ranked(monthly) { it.bankKey.replaceFirstChar(Char::titlecase) },
            )
        }
        item {
            RankedSection(
                title = "Por método",
                rows = ranked(monthly) { Formatters.methodLabel(it.method) },
            )
        }
        item {
            val byTag = monthly.flatMap { transaction -> transaction.tags.map { it to transaction } }
            RankedSection(
                title = "Por tag",
                rows = byTag.groupBy({ it.first }, { it.second })
                    .map { (tag, entries) -> RankedRow(tag, entries.size, entries.sumOf { it.amountMinor ?: 0L }) }
                    .sortedByDescending { it.totalMinor },
            )
        }
    }
}

@Composable
private fun MonthStep(label: String, onClick: () -> Unit) {
    val palette = LocalAsfalto.current
    Box(
        modifier = Modifier
            .background(palette.panel, RoundedCornerShape(AsfaltoDims.chipRadius))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, style = AsfaltoType.stamp, color = palette.ink)
    }
}

@Composable
private fun ProportionBar(income: Long, expense: Long) {
    val palette = LocalAsfalto.current
    val total = (income + expense).coerceAtLeast(1L)
    val incomeFraction = (income.toFloat() / total).coerceIn(0.001f, 0.999f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .height(10.dp)
            .background(palette.raised, RoundedCornerShape(5.dp)),
    ) {
        Box(Modifier.weight(incomeFraction).fillMaxHeight().background(palette.income))
        Box(Modifier.weight(1f - incomeFraction).fillMaxHeight().background(palette.expense))
    }
}

data class RankedRow(val name: String, val count: Int, val totalMinor: Long)

private fun ranked(items: List<Transaction>, label: (Transaction) -> String): List<RankedRow> = items
    .groupBy(label)
    .map { (name, entries) ->
        RankedRow(name, entries.size, entries.sumOf { it.amountMinor ?: 0L })
    }
    .sortedByDescending { it.totalMinor }

@Composable
private fun RankedSection(title: String, rows: List<RankedRow>) {
    val palette = LocalAsfalto.current
    Column(modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
        Text(title, style = AsfaltoType.label, color = palette.sub)
        Spacer(Modifier.height(8.dp))
        if (rows.isEmpty()) {
            Text("Nada neste mês.", style = AsfaltoType.stamp, color = palette.sub)
        } else {
            rows.take(6).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${row.count}×",
                        style = AsfaltoType.stamp,
                        color = palette.sub,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = Formatters.money(row.totalMinor, "BRL"),
                        style = AsfaltoType.moneyRow,
                        color = palette.ink,
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.hairline))
            }
        }
    }
}