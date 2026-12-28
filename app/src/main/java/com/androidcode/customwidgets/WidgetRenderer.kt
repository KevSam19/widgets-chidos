package com.androidcode.customwidgets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

object WidgetRenderer {

    fun render(context: Context, cfg: WidgetConfig, widthPx: Int, heightPx: Int): Bitmap {
        val density = context.resources.displayMetrics.density
        val w = widthPx.coerceIn(1, 1400)
        val h = heightPx.coerceIn(1, 1400)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = min(cfg.cornerRadiusDp * density, min(w, h) / 2f)
        val clip = Path().apply {
            addRoundRect(0f, 0f, w.toFloat(), h.toFloat(), radius, radius, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(clip)

        // Fondo: foto o color
        val photo = loadPhoto(context, cfg.imageFile, w, h)
        if (photo != null) {
            drawCover(canvas, photo, w, h)
            val dim = (cfg.imageDim * 255).toInt().coerceIn(0, 255)
            if (dim > 0) {
                canvas.drawColor(Color.argb(dim, 0, 0, 0))
            }
        } else {
            canvas.drawColor(cfg.bgColor)
            if (cfg.gradientOverlay) {
                val dark = darken(cfg.bgColor, 0.55f)
                canvas.drawRect(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, 0f, w.toFloat(), h.toFloat(),
                            cfg.bgColor, dark, Shader.TileMode.CLAMP
                        )
                    }
                )
            }
        }

        if (cfg.gradientOverlay && photo != null) {
            canvas.drawRect(
                0f, 0f, w.toFloat(), h.toFloat(),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, h * 0.25f, 0f, h.toFloat(),
                        Color.TRANSPARENT, Color.argb(205, 0, 0, 0), Shader.TileMode.CLAMP
                    )
                }
            )
        }

        // Contenido
        val shortSide = min(w, h)
        val scale = (shortSide / (180f * density)).coerceIn(0.52f, 1.3f)
        val pad = (14f * density * scale).coerceIn(8f, shortSide * 0.1f)
        val textWidth = (w - 2 * pad).toInt().coerceAtLeast(10)
        val tiny = shortSide < 130f * density

        val align = when (cfg.alignment) {
            1 -> Layout.Alignment.ALIGN_CENTER
            2 -> Layout.Alignment.ALIGN_OPPOSITE
            else -> Layout.Alignment.ALIGN_NORMAL
        }

        val clockPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cfg.textColor
            typeface = Typeface.DEFAULT_BOLD
            textSize = 19f * density * scale
            setShadowLayer(4f * density, 0f, 1f * density, Color.argb(120, 0, 0, 0))
        }
        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cfg.textColor
            alpha = 210
            textSize = 10.5f * density * scale
            setShadowLayer(3f * density, 0f, 1f * density, Color.argb(120, 0, 0, 0))
        }
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.DEFAULT_BOLD
            textSize = 11f * density * scale
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cfg.textColor
            typeface = Typeface.DEFAULT_BOLD
            textSize = (cfg.fontSizeSp * density * scale).coerceIn(11f * density, h * 0.42f)
            setShadowLayer(6f * density, 0f, 2f * density, Color.argb(150, 0, 0, 0))
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cfg.textColor
            alpha = 225
            textSize = 12.5f * density * scale
            setShadowLayer(4f * density, 0f, 1f * density, Color.argb(130, 0, 0, 0))
        }

        val now = Date()
        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val dateText = SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(now)
            .replaceFirstChar { it.uppercaseChar() }

        var topY = pad
        if (!tiny) {
            // Insignia
            val badge = cfg.badge.trim()
            if (badge.isNotEmpty()) {
                val bw = badgePaint.measureText(badge) + 16f * density * scale
                val bh = 20f * density * scale
                val bx = when (cfg.alignment) {
                    1 -> (w - bw) / 2f
                    2 -> w - pad - bw
                    else -> pad
                }
                canvas.drawRoundRect(
                    RectF(bx, topY, bx + bw, topY + bh), bh / 2f, bh / 2f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cfg.accentColor }
                )
                canvas.drawText(
                    badge,
                    bx + bw / 2f - badgePaint.measureText(badge) / 2f,
                    topY + bh / 2f + badgePaint.textSize * 0.35f,
                    badgePaint
                )
            }

            // Reloj
            if (cfg.showClock) {
                val clockX = if (cfg.alignment == 2 && badge.isNotEmpty()) pad else w - pad
                val clockAlign = if (cfg.alignment == 2 && badge.isNotEmpty())
                    Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_OPPOSITE
                val clockLayout = staticLayout(timeText, clockPaint, textWidth, clockAlign)
                val clockW = clockLayout.width.toFloat()
                val cx = when (clockAlign) {
                    Layout.Alignment.ALIGN_OPPOSITE -> clockX - clockW
                    Layout.Alignment.ALIGN_CENTER -> (w - clockW) / 2f
                    else -> clockX
                }
                canvas.save()
                canvas.translate(cx, topY - 2f * density * scale)
                clockLayout.draw(canvas)
                canvas.restore()

                if (cfg.showDate) {
                    val dateLayout = staticLayout(dateText, datePaint, textWidth, clockAlign)
                    val dx = when (clockAlign) {
                        Layout.Alignment.ALIGN_OPPOSITE -> clockX - dateLayout.width
                        Layout.Alignment.ALIGN_CENTER -> (w - dateLayout.width) / 2f
                        else -> clockX
                    }
                    canvas.save()
                    canvas.translate(dx, topY + clockLayout.height - 2f * density * scale)
                    dateLayout.draw(canvas)
                    canvas.restore()
                }
            }
            topY += 46f * density * scale
        } else if (cfg.showClock) {
            val clockLayout = staticLayout(timeText, clockPaint, textWidth, align)
            canvas.save()
            canvas.translate(pad, topY)
            clockLayout.draw(canvas)
            canvas.restore()
            topY += clockLayout.height + 4f * density
        }

        // Título y subtítulo abajo
        val availableBottom = (h - topY - pad).coerceAtLeast(12f)
        val titleMaxLines = if (tiny) 2 else 3
        val titleLayout = staticLayout(
            cfg.title.ifBlank { "Mi Widget" }, titlePaint, textWidth, align, titleMaxLines
        )
        val titleY = h - pad - titleLayout.height - (
            if (!tiny && cfg.subtitle.isNotBlank()) 20f * density * scale else 0f
        ).coerceAtMost(availableBottom * 0.35f)

        canvas.save()
        canvas.translate(pad, maxOf(topY, titleY))
        titleLayout.draw(canvas)
        canvas.restore()

        if (!tiny && cfg.subtitle.isNotBlank()) {
            val subLayout = staticLayout(
                cfg.subtitle, subtitlePaint, textWidth, align, 2
            )
            val subY = (maxOf(topY, titleY) + titleLayout.height + 4f * density * scale)
                .coerceAtMost(h - pad - subLayout.height)
            canvas.save()
            canvas.translate(pad, subY)
            subLayout.draw(canvas)
            canvas.restore()
        }

        canvas.restore()

        // Borde
        if (cfg.borderWidthDp > 0f) {
            val stroke = (cfg.borderWidthDp * density).coerceAtMost(radius.coerceAtLeast(1f))
            canvas.drawRoundRect(
                RectF(stroke / 2f, stroke / 2f, w - stroke / 2f, h - stroke / 2f),
                (radius - stroke / 2f).coerceAtLeast(0f),
                (radius - stroke / 2f).coerceAtLeast(0f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cfg.borderColor
                    style = Paint.Style.STROKE
                    strokeWidth = stroke
                }
            )
        }

        return bitmap
    }

    private fun staticLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        maxLines: Int = 2
    ): StaticLayout {
        val w = width.coerceAtLeast(10)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, w)
                .setAlignment(alignment)
                .setLineSpacing(0f, 1.05f)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setEllipsize(android.text.TextUtils.TruncateAt.END)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(
                text, paint, w, alignment, 1.05f, 0f, false,
                android.text.TextUtils.TruncateAt.END, w, maxLines
            )
        }
    }

    private fun loadPhoto(context: Context, fileName: String?, w: Int, h: Int): Bitmap? {
        if (fileName == null) return null
        val file = WidgetStore.imageFile(context, fileName)
        if (!file.exists()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val ratio = maxOf(
                bounds.outWidth / w.toFloat().coerceAtLeast(1f),
                bounds.outHeight / h.toFloat().coerceAtLeast(1f)
            )
            val sample = maxOf(1, (ratio / 2f).toInt())
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: Exception) {
            null
        }
    }

    private fun drawCover(canvas: Canvas, src: Bitmap, w: Int, h: Int) {
        val scale = maxOf(w / src.width.toFloat(), h / src.height.toFloat())
        val dw = src.width * scale
        val dh = src.height * scale
        val dx = (w - dw) / 2f
        val dy = (h - dh) / 2f
        val srcRect = Rect(0, 0, src.width, src.height)
        val dstRect = RectF(dx, dy, dx + dw, dy + dh)
        canvas.drawBitmap(src, srcRect, dstRect, null)
    }

    private fun darken(color: Int, factor: Float): Int {
        val r = (Color.red(color) * (1 - factor)).toInt()
        val g = (Color.green(color) * (1 - factor)).toInt()
        val b = (Color.blue(color) * (1 - factor)).toInt()
        return Color.rgb(r, g, b)
    }
}
