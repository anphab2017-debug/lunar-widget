package com.example.lunar

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews

class TetWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        Midnight.schedule(ctx); ids.forEach { draw(ctx, mgr, it) }
    }

    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, opts: Bundle) {
        draw(ctx, mgr, id)
    }

    private fun draw(ctx: Context, mgr: AppWidgetManager, id: Int) {
        val o = mgr.getAppWidgetOptions(id)
        val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 70)
        val large = w >= 200 && h >= 60
        val k = minOf(w / 250f, h / 80f).coerceIn(0.75f, 1.5f)

        val t = tetInfo()
        val tetDay = t.days == 0
        val v = RemoteViews(ctx.packageName, R.layout.widget_tet)

        v.setViewVisibility(R.id.large, if (large) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.small, if (large) View.GONE else View.VISIBLE)
        v.setViewVisibility(R.id.maiExtra1, if (large && h >= 90) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.maiExtra2, if (large && h >= 90) View.VISIBLE else View.GONE)

        fun sz(viewId: Int, sp: Float) =
            v.setTextViewTextSize(viewId, TypedValue.COMPLEX_UNIT_SP, sp)

        if (large) {
            v.setTextViewText(R.id.tvDays, if (tetDay) "Tết" else t.days.toString())
            v.setTextViewText(R.id.tvUnit, if (tetDay) "MÙNG 1" else "NGÀY")
            v.setTextViewText(R.id.tvTitle, if (tetDay) "✦ CHÚC MỪNG NĂM MỚI" else "✦ ĐẾM NGƯỢC TẾT")
            v.setTextViewText(R.id.tvYear, "Tết ${t.year}")
            v.setTextViewText(R.id.tvSolar, "Mùng 1 Tết: ${t.solar}")
            sz(R.id.tvDays, 28f * k); sz(R.id.tvUnit, 9f * k)
            sz(R.id.tvTitle, 11f * k); sz(R.id.tvYear, 18f * k); sz(R.id.tvSolar, 12f * k)
        } else {
            val num = (minOf(w, h) * 0.42f).coerceIn(20f, 52f)
            v.setTextViewText(R.id.tvSmallLabel, if (tetDay) "Chúc mừng" else "Còn")
            v.setTextViewText(R.id.tvSmallNum, if (tetDay) "Tết" else t.days.toString())
            sz(R.id.tvSmallLabel, (num * 0.4f).coerceAtLeast(10f))
            sz(R.id.tvSmallNum, num)
        }
        mgr.updateAppWidget(id, v)
    }
}
