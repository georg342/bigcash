package com.bigcash.app.ui.ledger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bigcash.app.data.CheckpointRepository
import com.bigcash.app.data.NotificationIngestRepository
import com.bigcash.app.data.SettingsRepository
import com.bigcash.core.model.ParseStatus
import com.bigcash.core.model.PaymentMethod
import com.bigcash.core.model.Transaction
import com.bigcash.core.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the user narrowed the open span to. Empty sets and both directions off mean "everything". */
data class LedgerFilters(
    val banks: Set<String> = emptySet(),
    val income: Boolean = false,
    val expense: Boolean = false,
    val methods: Set<PaymentMethod> = emptySet(),
    val onlyUnparsed: Boolean = false,
) {
    val isActive: Boolean
        get() = banks.isNotEmpty() || income || expense || methods.isNotEmpty() || onlyUnparsed

    fun matches(transaction: Transaction): Boolean {
        if (banks.isNotEmpty() && transaction.bankKey !in banks) return false
        if (income || expense) {
            val directional = (income && transaction.type == TransactionType.INCOME) ||
                (expense && transaction.type == TransactionType.EXPENSE)
            if (!directional) return false
        }
        if (methods.isNotEmpty() && transaction.method !in methods) return false
        if (onlyUnparsed && transaction.parseStatus == ParseStatus.SUCCESS) return false
        return true
    }
}

data class LedgerUiState(
    val rows: List<Transaction> = emptyList(),
    val spanStart: Long? = null,
    val netMinor: Long = 0L,
    val pending: Int = 0,
    val currency: String = "BRL",
    val banks: List<String> = emptyList(),
    val filters: LedgerFilters = LedgerFilters(),
    val rawByTransaction: Map<Long, String> = emptyMap(),
)

@HiltViewModel
class LedgerViewModel @Inject constructor(
    private val ingestRepository: NotificationIngestRepository,
    private val checkpoints: CheckpointRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val filters = MutableStateFlow(LedgerFilters())

    val state: StateFlow<LedgerUiState> = combine(
        ingestRepository.observeTransactions(),
        checkpoints.marks,
        filters,
        settingsRepository.settings,
        ingestRepository.observeRawNotifications(),
    ) { transactions, marks, currentFilters, settings, raws ->
        val start = marks.lastOrNull()
        val span = transactions
            .filter { start == null || it.occurredAt > start }
            .filter(currentFilters::matches)
        val income = span.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor ?: 0L }
        val expense = span.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor ?: 0L }

        LedgerUiState(
            rows = span.sortedByDescending { it.occurredAt },
            spanStart = start,
            netMinor = income - expense,
            pending = span.count { it.parseStatus != ParseStatus.SUCCESS },
            currency = settings.parsing.defaultCurrency,
            banks = transactions.map { it.bankKey }.distinct().sorted(),
            filters = currentFilters,
            rawByTransaction = span.mapNotNull { transaction ->
                val rawId = transaction.rawNotificationId ?: return@mapNotNull null
                raws.firstOrNull { it.id == rawId }?.let { transaction.id to it.fullText }
            }.toMap(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LedgerUiState())

    fun toggleBank(bank: String) = filters.update { current ->
        current.copy(banks = current.banks.toggle(bank))
    }

    fun toggleMethod(method: PaymentMethod) = filters.update { current ->
        current.copy(methods = current.methods.toggle(method))
    }

    fun toggleIncome() = filters.update { it.copy(income = !it.income) }

    fun toggleExpense() = filters.update { it.copy(expense = !it.expense) }

    fun toggleUnparsed() = filters.update { it.copy(onlyUnparsed = !it.onlyUnparsed) }

    fun clearFilters() = filters.update { LedgerFilters() }

    fun markCheckpoint() {
        viewModelScope.launch { checkpoints.mark() }
    }

    fun saveTransaction(transaction: Transaction) {
        viewModelScope.launch { ingestRepository.updateTransaction(transaction) }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch { ingestRepository.deleteTransaction(id) }
    }

    private fun <T> Set<T>.toggle(value: T): Set<T> =
        if (contains(value)) this - value else this + value
}
