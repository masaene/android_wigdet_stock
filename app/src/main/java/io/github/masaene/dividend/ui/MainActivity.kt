package io.github.masaene.dividend.ui

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.masaene.dividend.data.AnnualDividend
import io.github.masaene.dividend.data.Company
import io.github.masaene.dividend.data.DividendSummary
import io.github.masaene.dividend.data.StoredReport
import io.github.masaene.dividend.data.toYen
import java.math.BigDecimal
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            DividendTheme {
                val viewModel: MainViewModel = viewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                DividendScreen(viewModel.company, state, viewModel::refresh)
            }
        }
    }
}

@Composable
private fun DividendTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
fun DividendScreen(company: Company, state: UiState, onRefresh: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("${company.name}（${company.code}）", style = MaterialTheme.typography.titleLarge)
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let {
                val suffix = if (state.stored != null) "\n前回取得した内容を表示しています。" else ""
                Text("更新できませんでした：$it$suffix", color = MaterialTheme.colorScheme.error)
            }
            state.stored?.let { ReportContent(it) }
            Button(onClick = onRefresh, enabled = !state.loading) { Text("更新") }
        }
    }
}

@Composable
private fun ReportContent(stored: StoredReport) {
    val report = stored.report
    val summary = DividendSummary(report)

    if (report.isSample) {
        Text("サンプルデータです。実際の配当ではありません。", color = MaterialTheme.colorScheme.error)
    }

    Column {
        Text("${report.current.fiscalPeriod} 年間配当（予想）", style = MaterialTheme.typography.labelLarge)
        Text(
            report.current.total.orDash(),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
        )
        Text("1株当たり・前期比${summary.verdict}", style = MaterialTheme.typography.bodyMedium)
    }

    DividendTable(report.previous, report.current)

    Section("サマリ") {
        summary.lines.forEach { Text(it) }
    }
    if (report.outlook.isNotEmpty()) {
        Section("今後の見通し") {
            report.outlook.forEach { Text(it) }
        }
    }
    Section("出典") {
        Text(report.documentTitle, style = MaterialTheme.typography.bodyMedium)
        Text(
            "取得日時：${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(stored.fetchedAtMillis))}",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun DividendTable(previous: AnnualDividend, current: AnnualDividend) {
    Column {
        TableRow("", previous.fiscalPeriod, current.fiscalPeriod + "予想", header = true)
        HorizontalDivider()
        TableRow("中間", previous.interim.orDash(), current.interim.orDash())
        TableRow("期末", previous.yearEnd.orDash(), current.yearEnd.orDash())
        HorizontalDivider()
        TableRow("年間", previous.total.orDash(), current.total.orDash(), bold = true)
    }
}

@Composable
private fun TableRow(label: String, before: String, after: String, header: Boolean = false, bold: Boolean = false) {
    val style = if (header) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyLarge
    val weight = if (bold) FontWeight.Bold else null
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, Modifier.weight(0.6f), style = style, fontWeight = weight)
        Text(before, Modifier.weight(1f), style = style, fontWeight = weight, textAlign = TextAlign.End)
        Text(after, Modifier.weight(1.2f), style = style, fontWeight = weight, textAlign = TextAlign.End)
    }
}

private fun BigDecimal?.orDash(): String = this?.toYen() ?: "－"
