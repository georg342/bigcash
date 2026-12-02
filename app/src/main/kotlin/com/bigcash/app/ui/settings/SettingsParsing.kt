package com.bigcash.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.bigcash.app.ui.components.GlassKeywordField
import com.bigcash.app.ui.components.GlassSurface
import com.bigcash.app.ui.components.GlassTag
import com.bigcash.app.ui.components.GlassTextField
import com.bigcash.core.model.ParsingConfig
import com.bigcash.core.model.PaymentMethod

/**
 * Every parameter the parsing engine reads, editable here.
 * Changing a value and saving immediately affects new notifications and reprocessing.
 */
@Composable
fun ParsingSection(
    config: ParsingConfig,
    onUpdate: ((ParsingConfig) -> ParsingConfig) -> Unit,
) {
    var currencySymbols by remember(config.currencySymbols) {
        mutableStateOf(config.currencySymbols.joinToString(", "))
    }
    var decimal by remember(config.decimalSeparator) { mutableStateOf(config.decimalSeparator.toString()) }
    var thousands by remember(config.thousandsSeparator) { mutableStateOf(config.thousandsSeparator.toString()) }
    var defaultCurrency by remember(config.defaultCurrency) { mutableStateOf(config.defaultCurrency) }
    var fallbackPattern by remember(config.fallbackAmountPattern) { mutableStateOf(config.fallbackAmountPattern) }
    var dedupeWindow by remember(config.dedupeWindowMillis) { mutableStateOf(config.dedupeWindowMillis.toString()) }
    var minAmount by remember(config.minAmountMinor) { mutableStateOf((config.minAmountMinor / 100).toString()) }
    var maxAmount by remember(config.maxAmountMinor) { mutableStateOf((config.maxAmountMinor / 100).toString()) }
    var incomeKeywords by remember(config.incomeKeywords) { mutableStateOf(config.incomeKeywords) }
    var expenseKeywords by remember(config.expenseKeywords) { mutableStateOf(config.expenseKeywords) }
    var excludeKeywords by remember(config.excludeKeywords) { mutableStateOf(config.excludeKeywords) }
    var methodKeywords by remember(config.methodKeywords) { mutableStateOf(config.methodKeywords) }

    GlassSurface(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Parsing engine", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "The engine only uses these values and the rule table. Run Reprocess history after changes.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GlassTextField(currencySymbols, { currencySymbols = it }, "Currency symbols (comma separated)")
        GlassTextField(decimal, { decimal = it.take(1) }, "Decimal separator")
        GlassTextField(thousands, { thousands = it.take(1) }, "Thousands separator")
        GlassTextField(defaultCurrency, { defaultCurrency = it }, "Default currency")
        GlassTextField(fallbackPattern, { fallbackPattern = it }, "Fallback amount pattern", minLines = 2, singleLine = false)
        GlassTextField(dedupeWindow, { dedupeWindow = it.filter(Char::isDigit) }, "Dedupe window (ms)")
        GlassTextField(minAmount, { minAmount = it.filter(Char::isDigit) }, "Minimum amount")
        GlassTextField(maxAmount, { maxAmount = it.filter(Char::isDigit) }, "Maximum amount")
        GlassKeywordField(
            label = "Income keywords",
            keywords = incomeKeywords,
            onKeywordsChange = { incomeKeywords = it },
        )
        GlassKeywordField(
            label = "Expense keywords",
            keywords = expenseKeywords,
            onKeywordsChange = { expenseKeywords = it },
        )
        GlassKeywordField(
            label = "Palavras ignoradas (global)",
            keywords = excludeKeywords,
            onKeywordsChange = { excludeKeywords = it },
        )
        Text(
            text = "Method keywords",
            style = MaterialTheme.typography.titleSmall,
        )
        PaymentMethod.entries.filter { it != PaymentMethod.UNKNOWN }.forEach { method ->
            GlassKeywordField(
                label = method.name.lowercase().replace('_', ' '),
                keywords = methodKeywords[method.name].orEmpty(),
                onKeywordsChange = { keywords ->
                    methodKeywords = if (keywords.isEmpty()) {
                        methodKeywords - method.name
                    } else {
                        methodKeywords + (method.name to keywords)
                    }
                },
            )
        }
        GlassTag(
            text = "Save parsing settings",
            onClick = {
                onUpdate { current ->
                    current.copy(
                        currencySymbols = currencySymbols.split(',').map { it.trim() }.filter { it.isNotEmpty() },
                        decimalSeparator = decimal.firstOrNull() ?: current.decimalSeparator,
                        thousandsSeparator = thousands.firstOrNull() ?: current.thousandsSeparator,
                        defaultCurrency = defaultCurrency.ifBlank { current.defaultCurrency },
                        fallbackAmountPattern = fallbackPattern,
                        dedupeWindowMillis = dedupeWindow.toLongOrNull() ?: current.dedupeWindowMillis,
                        minAmountMinor = (minAmount.toLongOrNull() ?: 0L) * 100,
                        maxAmountMinor = (maxAmount.toLongOrNull() ?: 0L) * 100,
                        incomeKeywords = incomeKeywords,
                        expenseKeywords = expenseKeywords,
                        excludeKeywords = excludeKeywords,
                        methodKeywords = methodKeywords,
                    )
                }
            },
        )
    }
}
