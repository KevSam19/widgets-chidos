package com.androidcode.customwidgets

import android.app.Activity
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.RemoteViews
import kotlin.math.roundToInt

class PinReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            android.content.ComponentName(context, CustomWidgetProvider::class.java)
        )
        val newest = ids.maxOrNull() ?: return
        val config = Intent(context, WidgetConfigActivity::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newest)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(config)
    }
}

class CustomWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { WidgetStore.delete(context, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, CustomWidgetProvider::class.java)
            )
            ids.forEach { updateWidget(context, manager, it) }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.androidcode.customwidgets.REFRESH"

        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val config = WidgetStore.load(context, id) ?: WidgetConfig()
            val options = manager.getAppWidgetOptions(id)
            val density = context.resources.displayMetrics.density
            val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
            val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW)
            val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH)
            val widthDp = (minW + maxW) / 2f
            val heightDp = (minH + maxH) / 2f
            val wPx = (widthDp * density).roundToInt().coerceIn(80, 1100)
            val hPx = (heightDp * density).roundToInt().coerceIn(80, 1100)

            val bitmap = WidgetRenderer.render(context, config, wPx, hPx)
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setImageViewBitmap(R.id.widget_canvas, bitmap)
            views.setOnClickPendingIntent(R.id.widget_root, clickIntent(context, config, id))
            manager.updateAppWidget(id, views)
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, CustomWidgetProvider::class.java)
            )
            ids.forEach { updateWidget(context, manager, it) }
        }

        private fun clickIntent(context: Context, config: WidgetConfig, id: Int): PendingIntent {
            val base = Intent(context, CustomWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val refresh = PendingIntent.getBroadcast(
                context, id, base,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val launch: PendingIntent? = when {
                !config.clickPackage.isNullOrBlank() -> {
                    context.packageManager.getLaunchIntentForPackage(config.clickPackage)
                }
                !config.clickUrl.isNullOrBlank() -> {
                    var url = config.clickUrl.trim()
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://$url"
                    }
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                }
                else -> Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
            }

            return if (launch != null) {
                val pi = PendingIntent.getActivity(
                    context, id + 10000, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                pi
            } else {
                refresh
            }
        }

        fun pinWidget(activity: Activity) {
            val manager = AppWidgetManager.getInstance(activity)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
                val component = android.content.ComponentName(
                    activity, CustomWidgetProvider::class.java
                )
                val callback = PendingIntent.getBroadcast(
                    activity, 77,
                    Intent(activity, PinReceiver::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val success = manager.requestPinAppWidget(component, null, callback)
                if (!success) {
                    activity.startActivity(
                        Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
                    )
                }
            } else {
                activity.startActivity(
                    Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
                )
            }
        }
    }
}
