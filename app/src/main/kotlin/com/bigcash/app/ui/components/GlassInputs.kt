package com.bigcash.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.bigcash.app.ui.theme.GlassColors
import com.bigcash.app.ui.theme.LocalGlassTokens

/** Glass styled text field. */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    supportingText: String? = null,
) {
    val tokens = LocalGlassTokens.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        modifier = modifier.fillMaxWidth(),
        supportingText = supportingText?.let { hint -> { Text(hint) } },
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = tokens.surfaceTint.copy(alpha = if (tokens.isDark) 0.10f else 0.7f),
            unfocusedContainerColor = tokens.surfaceTint.copy(alpha = if (tokens.isDark) 0.06f else 0.5f),
            focusedIndicatorColor = GlassColors.Mint,
            unfocusedIndicatorColor = tokens.borderColor,
        ),
    )
}

/** Adds comma or semicolon separated keywords, trimmed and unique. */
internal fun addKeywords(existing: List<String>, text: String): List<String> =
    (existing + text.split(',', ';').map { it.trim() }.filter { it.isNotEmpty() }).distinct()

/**
 * Keyword editor: each keyword is a chip that deletes on tap, typed text becomes a chip on
 * comma, semicolon or focus loss. Spaces stay inside the keyword ("cartão de crédito").
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassKeywordField(
    label: String,
    keywords: List<String>,
    onKeywordsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf("") }
    val commit: (String) -> Unit = { text ->
        onKeywordsChange(addKeywords(keywords, text))
        draft = ""
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (keywords.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                keywords.forEach { keyword ->
                    GlassTag(
                        text = "$keyword \u2715",
                        onClick = { onKeywordsChange(keywords - keyword) },
                    )
                }
            }
        }
        GlassTextField(
            value = draft,
            onValueChange = { raw -> if (raw.any { it == ',' || it == ';' }) commit(raw) else draft = raw },
            label = "Add keyword",
            modifier = Modifier.onFocusChanged { focus ->
                if (!focus.isFocused && draft.isNotBlank()) commit(draft)
            },
        )
    }
}

/** Filled glass action button. */
@Composable
fun GlassAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val palette = com.bigcash.app.ui.theme.LocalAsfalto.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = if (enabled) palette.ink else palette.raised,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(enabled = enabled, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = com.bigcash.app.ui.theme.AsfaltoType.stamp,
            color = if (enabled) palette.ground else palette.sub,
        )
    }
}

/** Row of glass tags. */
@Composable
fun GlassTagRow(
    items: List<String>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { label ->
            GlassTag(text = label, modifier = Modifier.weight(1f, fill = false))
        }
    }
}
