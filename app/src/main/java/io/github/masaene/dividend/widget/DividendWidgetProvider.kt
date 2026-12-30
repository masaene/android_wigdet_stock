package io.github.masaene.dividend.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import io.github.masaene.dividend.R
import io.github.masaene.dividend.data.Companies
import io.github.masaene.dividend.data.RefreshWorker
import io.github.masaene.dividend.data.ReportStore
import io.github.masaene.dividend.data.toYen
import io.github.masaene.dividend.ui.MainActivity

/** 配当金のみを表示するウィジェット。サマリは載せない。 */
class DividendWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, render(context)) }
        if (ReportStore(context).load(Companies.NISSHIN_SEIFUN.code) == null) RefreshWorker.runOnce(context)
    }

    companion object {
        fun updateAll(context: Context) {
            AppWidgetManager.getInstance(context)
                .updateAppWidget(ComponentName(context, DividendWidgetProvider::class.java), render(context))
        }

        fun render(context: Context): RemoteViews {
            val company = Companies.NISSHIN_SEIFUN
            val report = ReportStore(context).load(company.code)?.report
            val openApp = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            return RemoteViews(context.packageName, R.layout.widget_dividend).apply {
                val label = if (report?.isSample == true) R.string.widget_label_sample else R.string.widget_label_forecast
                setTextViewText(R.id.widget_company, context.getString(label, company.name))
                setTextViewText(R.id.widget_amount, report?.current?.total?.toYen() ?: context.getString(R.string.widget_empty))
                setOnClickPendingIntent(R.id.widget_root, openApp)
            }
        }
    }
}
