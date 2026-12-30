package io.github.masaene.dividend

import android.app.Application
import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import io.github.masaene.dividend.data.Companies
import io.github.masaene.dividend.data.Company
import io.github.masaene.dividend.data.DividendReport
import io.github.masaene.dividend.data.DividendRepository
import io.github.masaene.dividend.data.DividendSource
import io.github.masaene.dividend.ui.DividendScreen
import io.github.masaene.dividend.ui.UiState
import io.github.masaene.dividend.widget.DividendWidgetProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppFlowTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val company = Companies.NISSHIN_SEIFUN

    private fun widgetTexts(): List<String> {
        val view = DividendWidgetProvider.render(context).apply(context, FrameLayout(context))
        return listOf(R.id.widget_company, R.id.widget_amount)
            .map { view.findViewById<View>(it) as TextView }
            .map { it.text.toString() }
    }

    @Test
    fun refreshIsSavedAndShownOnWidgetAsAmountOnly() {
        assertEquals(listOf("日清製粉グループ本社", "未取得"), widgetTexts())

        val repository = DividendRepository(context)
        val fetched = runBlocking { repository.refresh(company) }

        assertEquals(fetched, repository.cached(company))
        assertEquals(listOf("【サンプル】日清製粉グループ本社", "45円"), widgetTexts())
    }

    @Test
    fun failedFetchKeepsPreviousReport() {
        val saved = runBlocking { DividendRepository(context).refresh(company) }
        val failing = DividendRepository(context, object : DividendSource {
            override suspend fun fetchLatest(company: Company): DividendReport = throw IOException("x")
        })

        assertThrows(IOException::class.java) { runBlocking { failing.refresh(company) } }
        assertEquals(saved, failing.cached(company))
        assertNull(failing.cached(Company("0000", "未登録")))
    }

    @Test
    fun screenShowsAmountSummaryAndOutlook() {
        val stored = runBlocking { DividendRepository(context).refresh(company) }
        compose.setContent { DividendScreen(company, UiState(stored = stored), onRefresh = {}) }

        listOf(
            "サンプルデータです。実際の配当ではありません。",
            "2027年3月期の年間配当予想は45円。前期の40円から5円の増配（+12.5%）。",
            "今後の見通し",
        ).forEach { compose.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }
}
