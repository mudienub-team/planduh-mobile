package com.hehe.planduh.domain.user.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class UsernameTest {
    @Test
    fun trimsAndCollapsesWhitespace() {
        assertEquals("Rina Anggraeni", cleanUsername("  Rina \t  Anggraeni  "))
    }

    @Test
    fun blankBecomesEmpty() {
        assertEquals("", cleanUsername("   "))
    }
}
