package com.bigcash.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class KeywordMergeTest {
    @Test
    fun `text becomes chips on comma and semicolon`() {
        assertEquals(listOf("pagou", "compra"), addKeywords(emptyList(), "pagou,compra"))
        assertEquals(listOf("ted", "pix"), addKeywords(emptyList(), "ted;pix"))
    }

    @Test
    fun `spaces stay inside one keyword and entries are trimmed`() {
        assertEquals(listOf("cartão de crédito"), addKeywords(emptyList(), "  cartão de crédito  "))
    }

    @Test
    fun `duplicates and blank entries are dropped`() {
        assertEquals(listOf("pix"), addKeywords(listOf("pix"), "pix, ,"))
    }
}
