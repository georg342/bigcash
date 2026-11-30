package com.bigcash.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bigcash.app.data.CheckpointRepository
import com.bigcash.app.data.NotificationIngestRepository
import com.bigcash.app.data.SettingsRepository
import com.bigcash.core.model.Transaction
import com.bigcash.core.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** One closed or open stretch of the ledger, bounded by two marks. */
data class Span(
    val start: Long?,
    val end: Long?,
    val movements: Int,
    val netMinor: Long,
) {
    val isOpen: Boolean get() = end == null
}

data class HistoryUiState(
    val spans: List<Span> = emptyList(),
    val currency: String = "BRL",
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    ingestRepository: NotificationIngestRepository,
    checkpointRepository: CheckpointRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<HistoryUiState> = combine(
        ingestRepository.observeTransactions(),
        checkpointRepository.marks,
        settingsRepository.settings,
    ) { transactions, marks, settings ->
        HistoryUiState(
            spans = buildSpans(transactions, marks),
            currency = settings.parsing.defaultCurrency,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    private fun buildSpans(transactions: List<Transaction>, marks: List<Long>): List<Span> {
        if (marks.isEmpty()) {
            return listOf(spanOf(transactions, null, null)).filter { it.movements > 0 }
        }
        val bounds = marks.sorted()
        val spans = mutableListOf<Span>()
        spans += spanOf(transactions, bounds.last(), null)
        for (index in 1 until bounds.size) {
            spans += spanOf(transactions, bounds[index - 1], bounds[index])
        }
        spans += spanOf(transactions, null, bounds.first())
        return spans.filter { it.movements > 0 }
    }

    private fun spanOf(transactions: List<Transaction>, start: Long?, end: Long?): Span {
        val inside = transactions.filter { transaction ->
            (start == null || transaction.occurredAt > start) &&
                (end == null || transaction.occurredAt <= end)
        }
        val income = inside.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor ?: 0L }
        val expense = inside.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor ?: 0L }
        return Span(start = start, end = end, movements = inside.size, netMinor = income - expense)
    }
}
