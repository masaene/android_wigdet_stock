package io.github.masaene.dividend

import io.github.masaene.dividend.data.AnnualDividend
import io.github.masaene.dividend.data.DividendReport
import io.github.masaene.dividend.data.DividendSummary
import io.github.masaene.dividend.data.toYen
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class DividendSummaryTest {
    private fun report(before: String, after: String) = DividendReport(
        documentTitle = "t",
        previous = AnnualDividend("2026年3月期", null, null, BigDecimal(before)),
        current = AnnualDividend("2027年3月期", null, null, BigDecimal(after)),
        changeNotes = listOf("理由。"),
        outlook = emptyList(),
        isSample = false,
    )

    @Test
    fun increase() {
        val summary = DividendSummary(report("40", "45"))
        assertEquals("増配", summary.verdict)
        assertEquals(
            listOf("2027年3月期の年間配当予想は45円。前期の40円から5円の増配（+12.5%）。", "理由。"),
            summary.lines,
        )
    }

    @Test
    fun decrease() {
        val summary = DividendSummary(report("40", "30"))
        assertEquals("減配", summary.verdict)
        assertEquals("2027年3月期の年間配当予想は30円。前期の40円から10円の減配（-25.0%）。", summary.lines.first())
    }

    @Test
    fun unchangedIgnoresScale() {
        val summary = DividendSummary(report("40.00", "40"))
        assertEquals("据え置き", summary.verdict)
        assertEquals("2027年3月期の年間配当予想は40円。前期と同額。", summary.lines.first())
    }

    @Test
    fun fromZeroHasNoRate() {
        assertEquals(
            "2027年3月期の年間配当予想は10円。前期の0円から10円の増配。",
            DividendSummary(report("0", "10")).lines.first(),
        )
    }

    @Test
    fun yenFormat() {
        assertEquals("32円", BigDecimal("32.00").toYen())
        assertEquals("32.50円", BigDecimal("32.5").toYen())
        assertEquals("100円", BigDecimal("100").toYen())
    }
}
