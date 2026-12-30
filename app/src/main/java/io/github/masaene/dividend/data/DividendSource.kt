package io.github.masaene.dividend.data

import java.math.BigDecimal

/**
 * 配当情報の取得元。取得方法（IRページ、PDF解析、API など）はこの実装の中に閉じ込め、
 * 画面・ウィジェット・保存処理からは見えないようにする。
 * 取得や解析に失敗したときは例外を投げる。
 */
interface DividendSource {
    suspend fun fetchLatest(company: Company): DividendReport
}

/** 固定の例を返す仮実装。数値も文章も実際の開示内容ではない。 */
class StubDividendSource : DividendSource {
    override suspend fun fetchLatest(company: Company) = DividendReport(
        documentTitle = "決算短信（サンプル）",
        previous = AnnualDividend(
            fiscalPeriod = "2026年3月期",
            interim = BigDecimal("20"),
            yearEnd = BigDecimal("20"),
            total = BigDecimal("40"),
        ),
        current = AnnualDividend(
            fiscalPeriod = "2027年3月期",
            interim = BigDecimal("22"),
            yearEnd = BigDecimal("23"),
            total = BigDecimal("45"),
        ),
        changeNotes = listOf("（例）利益の増加と株主還元の強化を理由に増配。"),
        outlook = listOf(
            "（例）配当性向の目安を引き上げ、継続的な増配を目指す方針。",
            "（例）原材料価格と為替の変動が業績のリスク要因。",
        ),
        isSample = true,
    )
}
