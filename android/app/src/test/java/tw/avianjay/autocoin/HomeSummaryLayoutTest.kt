package tw.avianjay.autocoin

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeSummaryLayoutTest {
    @Test
    fun summarySectionsPairBalanceStatsWithRoomStats() {
        val sections = parseHomeSummary(
            "2026-12-17｜直播間蝦幣 1 次 +0.30｜轉盤 2 次 +0.02｜觀看任務 10 分鐘 +0.10" +
                "｜提領 1/3 次 -5.00｜今日起始 2.00｜今日增加 +0.42｜待提領 2.42",
        )

        assertEquals("2026-12-17", sections.date)
        assertEquals("直播間蝦幣 1 次 +0.30", sections.liveCoins)
        assertEquals("轉盤 2 次 +0.02", sections.wheel)
        assertEquals("觀看任務 10 分鐘 +0.10", sections.watch)
        assertEquals("提領 1/3 次 -5.00", sections.withdrawals)
        assertEquals("今日起始 2.00", sections.todayStart)
        assertEquals("今日增加 +0.42", sections.todayGain)
        assertEquals("待提領 2.42", sections.pending)
    }
}
