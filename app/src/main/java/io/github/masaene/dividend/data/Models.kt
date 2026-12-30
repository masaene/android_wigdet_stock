package io.github.masaene.dividend.data

import java.math.BigDecimal

/** 銘柄定義。対象を増やすときは [Companies] に追加する。 */
data class Company(val code: String, val name: String)

object Companies {
    val NISSHIN_SEIFUN = Company(code = "2002", name = "日清製粉グループ本社")
    val all = listOf(NISSHIN_SEIFUN)
}

/** 1株当たり配当金（円）。中間・期末は未定なら null。 */
data class AnnualDividend(
    val fiscalPeriod: String,
    val interim: BigDecimal?,
    val yearEnd: BigDecimal?,
    val total: BigDecimal,
)

/** 決算短信1通分の配当情報。 */
data class DividendReport(
    val documentTitle: String,
    /** 前期実績。 */
    val previous: AnnualDividend,
    /** 当期予想。 */
    val current: AnnualDividend,
    /** 増配（減配）の内容・理由。 */
    val changeNotes: List<String>,
    /** 今後の見通し。 */
    val outlook: List<String>,
    /** 実際の開示ではなく例示データなら true。画面とウィジェットに明示する。 */
    val isSample: Boolean,
)

data class StoredReport(val report: DividendReport, val fetchedAtMillis: Long)
