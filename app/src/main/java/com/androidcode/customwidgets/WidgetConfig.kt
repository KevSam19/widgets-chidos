package com.androidcode.customwidgets

import android.content.Context
import android.graphics.Color
import org.json.JSONObject

data class WidgetConfig(
    val title: String = "Mi Widget",
    val subtitle: String = "Toca para personalizar",
    val badge: String = "✦",
    val bgColor: Int = Color.parseColor("#1B1E36"),
    val textColor: Int = Color.WHITE,
    val accentColor: Int = Color.parseColor("#7C5CFF"),
    val cornerRadiusDp: Float = 24f,
    val fontSizeSp: Float = 22f,
    val alignment: Int = 0, // 0 = left, 1 = center, 2 = right
    val imageDim: Float = 0.35f,
    val imageBlur: Float = 0f,
    val gradientOverlay: Boolean = true,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val borderWidthDp: Float = 0f,
    val borderColor: Int = Color.parseColor("#7C5CFF"),
    val imageFile: String? = null,
    val clickPackage: String? = null,
    val clickUrl: String? = null,
    val presetName: String = "Neón"
) {
    fun toJson(): String = JSONObject().apply {
        put("title", title)
        put("subtitle", subtitle)
        put("badge", badge)
        put("bgColor", bgColor)
        put("textColor", textColor)
        put("accentColor", accentColor)
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("fontSizeSp", fontSizeSp.toDouble())
        put("alignment", alignment)
        put("imageDim", imageDim.toDouble())
        put("gradientOverlay", gradientOverlay)
        put("showClock", showClock)
        put("showDate", showDate)
        put("borderWidthDp", borderWidthDp.toDouble())
        put("borderColor", borderColor)
        put("imageFile", imageFile ?: JSONObject.NULL)
        put("clickPackage", clickPackage ?: JSONObject.NULL)
        put("clickUrl", clickUrl ?: JSONObject.NULL)
        put("presetName", presetName)
    }.toString()

    companion object {
        fun fromJson(json: String): WidgetConfig = try {
            val o = JSONObject(json)
            WidgetConfig(
                title = o.optString("title", "Mi Widget"),
                subtitle = o.optString("subtitle", ""),
                badge = o.optString("badge", ""),
                bgColor = o.optInt("bgColor", Color.parseColor("#1B1E36")),
                textColor = o.optInt("textColor", Color.WHITE),
                accentColor = o.optInt("accentColor", Color.parseColor("#7C5CFF")),
                cornerRadiusDp = o.optDouble("cornerRadiusDp", 24.0).toFloat(),
                fontSizeSp = o.optDouble("fontSizeSp", 22.0).toFloat(),
                alignment = o.optInt("alignment", 0),
                imageDim = o.optDouble("imageDim", 0.35).toFloat(),
                gradientOverlay = o.optBoolean("gradientOverlay", true),
                showClock = o.optBoolean("showClock", true),
                showDate = o.optBoolean("showDate", true),
                borderWidthDp = o.optDouble("borderWidthDp", 0.0).toFloat(),
                borderColor = o.optInt("borderColor", Color.parseColor("#7C5CFF")),
                imageFile = o.optNullable("imageFile"),
                clickPackage = o.optNullable("clickPackage"),
                clickUrl = o.optNullable("clickUrl"),
                presetName = o.optString("presetName", "Personalizado")
            )
        } catch (_: Exception) {
            WidgetConfig()
        }

        private fun JSONObject.optNullable(key: String): String? {
            val v = opt(key)
            return if (v == null || v === JSONObject.NULL) null else v.toString()
        }
    }
}

object WidgetStore {
    private const val PREFS = "widgets_chidos_prefs"
    private const val IDS_KEY = "widget_ids"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context, id: Int): WidgetConfig? =
        prefs(context).getString("widget_$id", null)?.let { WidgetConfig.fromJson(it) }

    fun save(context: Context, id: Int, config: WidgetConfig) {
        prefs(context).edit()
            .putString("widget_$id", config.toJson())
            .apply()
        val ids = prefs(context).getStringSet(IDS_KEY, emptySet())?.toMutableSet() ?: mutableSetOf()
        ids.add(id.toString())
        prefs(context).edit().putStringSet(IDS_KEY, ids).apply()
    }

    fun delete(context: Context, id: Int) {
        val config = load(context, id)
        if (config?.imageFile != null) {
            imageFile(context, config.imageFile).delete()
        }
        prefs(context).edit().remove("widget_$id").apply()
        val ids = prefs(context).getStringSet(IDS_KEY, emptySet())?.toMutableSet() ?: mutableSetOf()
        ids.remove(id.toString())
        prefs(context).edit().putStringSet(IDS_KEY, ids).apply()
    }

    fun allIds(context: Context): List<Int> =
        prefs(context).getStringSet(IDS_KEY, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.sorted()
            ?: emptyList()

    fun imageDir(context: Context) =
        java.io.File(context.filesDir, "widget_images").apply { mkdirs() }

    fun imageFile(context: Context, name: String) =
        java.io.File(imageDir(context), name)
}
