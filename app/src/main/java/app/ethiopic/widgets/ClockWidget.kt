package app.ethiopic.widgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalDateTime

/** Ethiopian 12-hour clock in Geez numerals (day starts at 6:00 local time). */
class ClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        render(context, manager, ids)
        scheduleNextTick(context)
    }

    override fun onEnabled(context: Context) {
        scheduleNextTick(context)
    }

    override fun onDisabled(context: Context) {
        alarmManager(context).cancel(tickIntent(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TICK, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_DATE_CHANGED -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, ClockWidget::class.java))
                if (ids.isEmpty()) return
                render(context, mgr, ids)
                scheduleNextTick(context)
            }
            else -> super.onReceive(context, intent)
        }
    }

    private fun render(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val now = LocalDateTime.now()
        val t = Ethiopic.time(now.toLocalTime())
        // The date shown follows the phone's calendar day (it changes at midnight).
        val d = Ethiopic.fromGregorian(LocalDate.now())
        val weekday = Ethiopic.WEEKDAYS_LONG[Ethiopic.weekday(d.year, d.month, d.day)]

        val views = RemoteViews(context.packageName, R.layout.widget_clock)
        views.setTextViewText(R.id.clock_time, Ethiopic.formatTime(t))
        views.setTextViewText(
            R.id.clock_sub,
            "${t.period} · $weekday ${Ethiopic.MONTHS[d.month - 1]} ${Ethiopic.geez(d.day)}",
        )
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    private fun scheduleNextTick(context: Context) {
        val am = alarmManager(context)
        val now = System.currentTimeMillis()
        val next = now - now % 60_000L + 60_000L
        val pi = tickIntent(context)
        val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (canExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC, next, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC, next, pi)
        }
    }

    private fun alarmManager(context: Context) = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun tickIntent(context: Context): PendingIntent {
        val intent = Intent(context, ClockWidget::class.java).setAction(ACTION_TICK)
        return PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val ACTION_TICK = "app.ethiopic.widgets.CLOCK_TICK"
    }
}
