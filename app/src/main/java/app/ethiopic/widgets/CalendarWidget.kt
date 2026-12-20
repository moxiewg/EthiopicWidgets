package app.ethiopic.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.widget.RemoteViews
import java.time.LocalDate

/**
 * Month grid of the Ethiopian calendar (13 months). Buttons move between months,
 * tapping the title jumps back to the current month.
 */
class CalendarWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        val e = prefs(context).edit()
        ids.forEach { e.remove(key(it)) }
        e.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_PREV, ACTION_NEXT, ACTION_TODAY -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return
                val p = prefs(context)
                val cur = p.getInt(key(id), 0)
                val next = when (intent.action) {
                    ACTION_PREV -> cur - 1
                    ACTION_NEXT -> cur + 1
                    else -> 0
                }
                p.edit().putInt(key(id), next).apply()
                update(context, AppWidgetManager.getInstance(context), id)
            }
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, CalendarWidget::class.java))
                ids.forEach { update(context, mgr, it) }
            }
            else -> super.onReceive(context, intent)
        }
    }

    private fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val today = Ethiopic.fromGregorian(LocalDate.now())
        val offset = prefs(context).getInt(key(id), 0)
        val (year, month) = Ethiopic.shiftMonth(today.year, today.month, offset)

        val views = RemoteViews(context.packageName, R.layout.widget_calendar)
        views.setTextViewText(R.id.cal_title, "${Ethiopic.MONTHS[month - 1]} ${Ethiopic.geez(year)}")
        views.setOnClickPendingIntent(R.id.cal_prev, action(context, id, ACTION_PREV, 0))
        views.setOnClickPendingIntent(R.id.cal_next, action(context, id, ACTION_NEXT, 1))
        views.setOnClickPendingIntent(R.id.cal_title, action(context, id, ACTION_TODAY, 2))
        views.setImageViewBitmap(R.id.cal_grid, renderGrid(year, month, today))
        manager.updateAppWidget(id, views)
    }

    private fun action(context: Context, id: Int, action: String, slot: Int): PendingIntent {
        val intent = Intent(context, CalendarWidget::class.java)
            .setAction(action)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        return PendingIntent.getBroadcast(
            context, id * 4 + slot, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun renderGrid(year: Int, month: Int, today: Ethiopic.EthDate): Bitmap {
        val colW = 120
        val rowH = 100
        val bmp = Bitmap.createBitmap(colW * 7, rowH * 7, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 46f
        }
        val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREEN }

        fun baseline(row: Int) = row * rowH + rowH / 2f - (text.ascent() + text.descent()) / 2f

        // Weekday header
        text.textSize = 34f
        for (col in 0 until 7) {
            text.color = if (col == 0) RED_SOFT else DIM
            c.drawText(Ethiopic.WEEKDAYS_SHORT[col], col * colW + colW / 2f, baseline(0), text)
        }

        // Days
        text.textSize = 46f
        val first = Ethiopic.weekday(year, month, 1)
        val isTodayMonth = today.year == year && today.month == month
        for (day in 1..Ethiopic.daysInMonth(year, month)) {
            val slot = first + day - 1
            val col = slot % 7
            val row = 1 + slot / 7
            val cx = col * colW + colW / 2f
            if (isTodayMonth && day == today.day) {
                c.drawCircle(cx, row * rowH + rowH / 2f, rowH * 0.42f, circle)
                text.color = Color.WHITE
            } else {
                text.color = if (col == 0) RED_SOFT else Color.WHITE
            }
            c.drawText(Ethiopic.geez(day), cx, baseline(row), text)
        }
        return bmp
    }

    private fun prefs(context: Context) = context.getSharedPreferences("calendar_widget", Context.MODE_PRIVATE)
    private fun key(id: Int) = "offset_$id"

    companion object {
        const val ACTION_PREV = "app.ethiopic.widgets.CAL_PREV"
        const val ACTION_NEXT = "app.ethiopic.widgets.CAL_NEXT"
        const val ACTION_TODAY = "app.ethiopic.widgets.CAL_TODAY"
        private val GREEN = Color.parseColor("#078930")
        private val RED_SOFT = Color.parseColor("#FF8A80")
        private val DIM = Color.parseColor("#B0B0B0")
    }
}
