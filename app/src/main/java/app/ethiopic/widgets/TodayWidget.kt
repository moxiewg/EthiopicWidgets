package app.ethiopic.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Today's Ethiopian date. Resizable: the layout changes with the widget size,
 * text auto-fits, and colours follow the system theme (Material You on Android 12+).
 */
class TodayWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle,
    ) {
        update(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, TodayWidget::class.java))
                ids.forEach { update(context, mgr, it) }
            }
            else -> super.onReceive(context, intent)
        }
    }

    private fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val opts = manager.getAppWidgetOptions(id)
        val w = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
        val h = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)

        val now = LocalDate.now()
        val d = Ethiopic.fromGregorian(now)
        val day = Ethiopic.geez(d.day)
        val month = Ethiopic.MONTHS[d.month - 1]
        val monthYear = "$month ${Ethiopic.geez(d.year)}"
        val weekday = Ethiopic.WEEKDAYS_LONG[Ethiopic.weekday(d.year, d.month, d.day)]

        val views = when {
            w >= 150 && h < 110 -> RemoteViews(context.packageName, R.layout.widget_today_wide).apply {
                setTextViewText(R.id.today_day, day)
                setTextViewText(R.id.today_weekday, weekday)
                setTextViewText(R.id.today_month, monthYear)
            }
            w >= 130 && h >= 110 -> RemoteViews(context.packageName, R.layout.widget_today_large).apply {
                setTextViewText(R.id.today_weekday, weekday)
                setTextViewText(R.id.today_day, day)
                setTextViewText(R.id.today_month, monthYear)
                setTextViewText(R.id.today_greg, now.format(DateTimeFormatter.ofPattern("d MMM yyyy")))
            }
            else -> RemoteViews(context.packageName, R.layout.widget_today_compact).apply {
                setTextViewText(R.id.today_day, day)
                setTextViewText(R.id.today_month, month)
            }
        }
        manager.updateAppWidget(id, views)
    }
}
