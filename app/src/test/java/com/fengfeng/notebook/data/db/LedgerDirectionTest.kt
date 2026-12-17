package com.fengfeng.notebook.data.db

import org.junit.Assert.assertEquals
import org.junit.Test

class LedgerDirectionTest {

    @Test
    fun localDirectionIsWrittenAsCloudSelectOption() {
        assertEquals("入账", ledgerDirectionToCloud("收入"))
        assertEquals("不计入收支", ledgerDirectionToCloud("不计入"))
        assertEquals("支出", ledgerDirectionToCloud("支出"))
        assertEquals("支出", ledgerDirectionToCloud(""))
    }

    @Test
    fun cloudDirectionIsReadBackAsLocalValue() {
        assertEquals("收入", ledgerDirectionFromCloud("入账"))
        assertEquals("不计入", ledgerDirectionFromCloud("不计入收支"))
        assertEquals("不计入", ledgerDirectionFromCloud("不计入"))
        assertEquals("不计入", ledgerDirectionFromCloud("通用"))
        assertEquals("收入", ledgerDirectionFromCloud("收入"))
        assertEquals("不计入收支", ledgerDirectionToCloud("不计入收支"))
        assertEquals("支出", ledgerDirectionFromCloud("支出"))
        assertEquals("支出", ledgerDirectionFromCloud(""))
    }
}
