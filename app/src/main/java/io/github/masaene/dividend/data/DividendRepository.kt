package io.github.masaene.dividend.data

import android.content.Context
import io.github.masaene.dividend.widget.DividendWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 取得元から配当情報を得て保存し、ウィジェットに反映する。 */
class DividendRepository(
    context: Context,
    // 実際の取得処理ができたら、ここで差し替える。
    private val source: DividendSource = StubDividendSource(),
) {
    private val appContext = context.applicationContext
    private val store = ReportStore(appContext)

    fun cached(company: Company): StoredReport? = store.load(company.code)

    suspend fun refresh(company: Company): StoredReport = withContext(Dispatchers.IO) {
        val result = StoredReport(source.fetchLatest(company), System.currentTimeMillis())
        store.save(company.code, result)
        DividendWidgetProvider.updateAll(appContext)
        result
    }
}
