package io.github.masaene.dividend.data

import java.math.BigDecimal
import java.math.RoundingMode

fun BigDecimal.toYen(): String = stripTrailingZeros().let {
    if (it.scale() <= 0) "${it.toPlainString()}円" else "${setScale(2, RoundingMode.HALF_UP).toPlainString()}円"
}

/** 前期比の増減判定と要約文を、抽出済みの数値だけから組み立てる。 */
class DividendSummary(private val report: DividendReport) {
    private val previousTotal = report.previous.total
    private val currentTotal = report.current.total

    val difference: BigDecimal = currentTotal - previousTotal

    val verdict: String = when (difference.signum()) {
        1 -> "増配"
        -1 -> "減配"
        else -> "据え置き"
    }

    val lines: List<String> = buildList {
        val change = if (difference.signum() == 0) {
            "前期と同額"
        } else {
            "前期の${previousTotal.toYen()}から${difference.abs().toYen()}の$verdict${rate()}"
        }
        add("${report.current.fiscalPeriod}の年間配当予想は${currentTotal.toYen()}。$change。")
        breakdown("中間", report.previous.interim, report.current.interim)?.let(::add)
        breakdown("期末", report.previous.yearEnd, report.current.yearEnd)?.let(::add)
        addAll(report.changeNotes)
    }

    private fun rate(): String {
        if (previousTotal.signum() == 0) return ""
        val percent = (difference * BigDecimal(100)).divide(previousTotal, 1, RoundingMode.HALF_UP)
        return "（${if (percent.signum() > 0) "+" else ""}$percent%）"
    }

    private fun breakdown(label: String, before: BigDecimal?, after: BigDecimal?): String? {
        if (after == null) return null
        if (before == null) return "$label：${after.toYen()}。"
        return "$label：${before.toYen()} → ${after.toYen()}。"
    }
}
