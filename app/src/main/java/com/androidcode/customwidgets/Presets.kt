package com.androidcode.customwidgets

import android.graphics.Color

data class Preset(val name: String, val config: WidgetConfig)

object Presets {
    val all = listOf(
        Preset(
            "Neón",
            WidgetConfig(
                title = "Mi Widget",
                subtitle = "Toca para personalizar",
                badge = "✦",
                bgColor = Color.parseColor("#1B1E36"),
                accentColor = Color.parseColor("#7C5CFF"),
                presetName = "Neón"
            )
        ),
        Preset(
            "Cyber",
            WidgetConfig(
                title = "CYBER MODE",
                subtitle = "Sistema activo",
                badge = "⚡",
                bgColor = Color.parseColor("#120622"),
                textColor = Color.parseColor("#00F0FF"),
                accentColor = Color.parseColor("#FF2E97"),
                borderColor = Color.parseColor("#00F0FF"),
                borderWidthDp = 2f,
                cornerRadiusDp = 14f,
                presetName = "Cyber"
            )
        ),
        Preset(
            "Minimal",
            WidgetConfig(
                title = "Hola",
                subtitle = "Menos es más",
                badge = "",
                bgColor = Color.parseColor("#F4F1EA"),
                textColor = Color.parseColor("#1A1A1A"),
                accentColor = Color.parseColor("#1A1A1A"),
                gradientOverlay = false,
                cornerRadiusDp = 28f,
                imageDim = 0f,
                presetName = "Minimal"
            )
        ),
        Preset(
            "Atardecer",
            WidgetConfig(
                title = "Buenas vibras",
                subtitle = "Disfruta el día",
                badge = "☀",
                bgColor = Color.parseColor("#FF7A59"),
                accentColor = Color.parseColor("#FFD166"),
                textColor = Color.WHITE,
                cornerRadiusDp = 26f,
                presetName = "Atardecer"
            )
        ),
        Preset(
            "Foto",
            WidgetConfig(
                title = "Recuerdos",
                subtitle = "Tu imagen favorita",
                badge = "📷",
                bgColor = Color.parseColor("#222222"),
                accentColor = Color.parseColor("#FF6BD6"),
                imageDim = 0.22f,
                gradientOverlay = true,
                cornerRadiusDp = 22f,
                presetName = "Foto"
            )
        ),
        Preset(
            "Retro",
            WidgetConfig(
                title = "Vintage Club",
                subtitle = "Edición limitada",
                badge = "★",
                bgColor = Color.parseColor("#2B1D14"),
                textColor = Color.parseColor("#FFE8C2"),
                accentColor = Color.parseColor("#FFB000"),
                borderColor = Color.parseColor("#FFB000"),
                borderWidthDp = 2f,
                cornerRadiusDp = 10f,
                presetName = "Retro"
            )
        ),
        Preset(
            "Bosque",
            WidgetConfig(
                title = "Naturaleza",
                subtitle = "Respira hondo",
                badge = "🌿",
                bgColor = Color.parseColor("#10352B"),
                textColor = Color.parseColor("#E8FFF7"),
                accentColor = Color.parseColor("#35E0C8"),
                cornerRadiusDp = 24f,
                presetName = "Bosque"
            )
        )
    )

    val palette = listOf(
        "#1B1E36", "#120622", "#F4F1EA", "#FFFFFF", "#000000",
        "#7C5CFF", "#FF2E97", "#00F0FF", "#35E0C8", "#FFD166",
        "#FF7A59", "#FFB000", "#10352B", "#2B1D14", "#E8FFF7"
    )
}
