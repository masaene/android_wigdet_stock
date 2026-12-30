package io.github.masaene.dividend.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal

/** 最後に取得できた配当情報の保存先。画面とウィジェットの両方がここを読む。 */
class ReportStore(context: Context) {
    private val prefs = context.getSharedPreferences("dividend_reports", Context.MODE_PRIVATE)

    fun load(code: String): StoredReport? =
        prefs.getString(code, null)?.let { runCatching { ReportJson.decode(it) }.getOrNull() }

    fun save(code: String, report: StoredReport) {
        prefs.edit().putString(code, ReportJson.encode(report)).commit()
    }
}

object ReportJson {
    fun encode(s: StoredReport): String = JSONObject()
        .put("title", s.report.documentTitle)
        .put("previous", annual(s.report.previous))
        .put("current", annual(s.report.current))
        .put("changeNotes", JSONArray(s.report.changeNotes))
        .put("outlook", JSONArray(s.report.outlook))
        .put("sample", s.report.isSample)
        .put("fetchedAt", s.fetchedAtMillis)
        .toString()

    fun decode(json: String): StoredReport {
        val o = JSONObject(json)
        return StoredReport(
            report = DividendReport(
                documentTitle = o.getString("title"),
                previous = annual(o.getJSONObject("previous")),
                current = annual(o.getJSONObject("current")),
                changeNotes = o.getJSONArray("changeNotes").strings(),
                outlook = o.getJSONArray("outlook").strings(),
                isSample = o.getBoolean("sample"),
            ),
            fetchedAtMillis = o.getLong("fetchedAt"),
        )
    }

    private fun annual(d: AnnualDividend) = JSONObject()
        .put("period", d.fiscalPeriod)
        .put("interim", d.interim?.toPlainString() ?: JSONObject.NULL)
        .put("yearEnd", d.yearEnd?.toPlainString() ?: JSONObject.NULL)
        .put("total", d.total.toPlainString())

    private fun annual(o: JSONObject) = AnnualDividend(
        fiscalPeriod = o.getString("period"),
        interim = o.decimal("interim"),
        yearEnd = o.decimal("yearEnd"),
        total = BigDecimal(o.getString("total")),
    )

    private fun JSONObject.decimal(key: String): BigDecimal? =
        if (isNull(key)) null else BigDecimal(getString(key))

    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }
}
