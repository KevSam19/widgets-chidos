package com.androidcode.customwidgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

class WidgetConfigActivity : ComponentActivity() {

    private var widgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(Activity.RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val initial = WidgetStore.load(this, widgetId) ?: Presets.all.first().config

        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                ConfigScreen(
                    activity = this@WidgetConfigActivity,
                    initial = initial,
                    onCancel = { finish() },
                    onSave = { save(it) }
                )
            }
        }
    }

    private fun save(config: WidgetConfig) {
        WidgetStore.save(this, widgetId, config)
        CustomWidgetProvider.updateWidget(this, AppWidgetManager.getInstance(this), widgetId)
        setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        finish()
    }

    internal fun copyImage(uri: android.net.Uri): String? {
        return try {
        val maxSide = 1600
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val sample = maxOf(
            1,
            (maxOf(bounds.outWidth, bounds.outHeight) / maxSide.toFloat()).toInt()
        )
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null
        val name = "img_${widgetId}_${System.currentTimeMillis()}.jpg"
        val out = File(WidgetStore.imageDir(this), name)
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        bitmap.recycle()
            name
        } catch (_: Exception) {
            null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfigScreen(
    activity: WidgetConfigActivity,
    initial: WidgetConfig,
    onCancel: () -> Unit,
    onSave: (WidgetConfig) -> Unit
) {
    val context = LocalContext.current
    var config by remember { mutableStateOf(initial) }
    var shape by rememberSaveable { mutableStateOf(0) } // 0 cuadrado, 1 ancho, 2 alto
    var showAppDialog by remember { mutableStateOf(false) }
    var showHexDialog by remember { mutableStateOf<ColorTarget?>(null) }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val name = activity.copyImage(uri)
            if (name != null) {
                config = config.copy(imageFile = name)
            }
        }
    }

    val density = context.resources.displayMetrics.density
    val (previewW, previewH) = when (shape) {
        1 -> (210 * density).roundToInt() to (105 * density).roundToInt()
        2 -> (105 * density).roundToInt() to (210 * density).roundToInt()
        else -> (155 * density).roundToInt() to (155 * density).roundToInt()
    }
    val previewBitmap = remember(config, previewW, previewH) {
        WidgetRenderer.render(context, config, previewW, previewH)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personalizar widget", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancelar")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        onSave(config.copy(presetName = config.presetName.ifBlank { "Personalizado" }))
                    }) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Guardar", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Vista previa
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Vista previa",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Vista previa del widget",
                        modifier = Modifier
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cuadrado", "Ancho", "Alto").forEachIndexed { index, label ->
                            FilterChip(
                                selected = shape == index,
                                onClick = { shape = index },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            // Estilos listos
            Section("Estilos listos") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Presets.all.forEach { preset ->
                        FilterChip(
                            selected = config.presetName == preset.name,
                            onClick = {
                                config = preset.config.copy(
                                    imageFile = config.imageFile,
                                    clickPackage = config.clickPackage,
                                    clickUrl = config.clickUrl
                                )
                            },
                            label = { Text(preset.name, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Imagen
            Section("Imagen de fondo") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = { pickImage.launch("image/*") }) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (config.imageFile == null) "Elegir foto" else "Cambiar foto")
                    }
                    if (config.imageFile != null) {
                        OutlinedButton(onClick = { config = config.copy(imageFile = null) }) {
                            Text("Quitar")
                        }
                    }
                }
                if (config.imageFile != null) {
                    Spacer(Modifier.height(8.dp))
                    SliderRow(
                        label = "Oscurecer foto",
                        value = config.imageDim,
                        range = 0f..0.85f,
                        format = { "${(it * 100).roundToInt()}%" },
                        onChange = { config = config.copy(imageDim = it) }
                    )
                }
            }

            // Texto
            Section("Texto") {
                OutlinedTextField(
                    value = config.title,
                    onValueChange = { config = config.copy(title = it) },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = config.subtitle,
                    onValueChange = { config = config.copy(subtitle = it) },
                    label = { Text("Subtítulo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = config.badge,
                    onValueChange = { config = config.copy(badge = it) },
                    label = { Text("Insignia / emoji (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text("Alineación", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Izquierda", "Centro", "Derecha").forEachIndexed { index, label ->
                        FilterChip(
                            selected = config.alignment == index,
                            onClick = { config = config.copy(alignment = index) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Colores
            Section("Colores") {
                ColorTarget.entries.forEach { target ->
                    val current = when (target) {
                        ColorTarget.BACKGROUND -> config.bgColor
                        ColorTarget.TEXT -> config.textColor
                        ColorTarget.ACCENT -> config.accentColor
                        ColorTarget.BORDER -> config.borderColor
                    }
                    ColorRow(
                        label = target.label,
                        color = current,
                        onPick = { config = config.copy(
                            bgColor = if (target == ColorTarget.BACKGROUND) it else config.bgColor,
                            textColor = if (target == ColorTarget.TEXT) it else config.textColor,
                            accentColor = if (target == ColorTarget.ACCENT) it else config.accentColor,
                            borderColor = if (target == ColorTarget.BORDER) it else config.borderColor
                        ) },
                        onCustom = { showHexDialog = target }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            // Ajustes
            Section("Ajustes") {
                SliderRow(
                    label = "Tamaño del título",
                    value = config.fontSizeSp,
                    range = 12f..40f,
                    format = { "${it.roundToInt()} sp" },
                    onChange = { config = config.copy(fontSizeSp = it) }
                )
                SliderRow(
                    label = "Esquinas redondeadas",
                    value = config.cornerRadiusDp,
                    range = 0f..40f,
                    format = { "${it.roundToInt()} dp" },
                    onChange = { config = config.copy(cornerRadiusDp = it) }
                )
                SliderRow(
                    label = "Borde",
                    value = config.borderWidthDp,
                    range = 0f..6f,
                    format = { "${it.roundToInt()} dp" },
                    onChange = { config = config.copy(borderWidthDp = it) }
                )
                SwitchRow("Mostrar reloj", config.showClock) { config = config.copy(showClock = it) }
                SwitchRow("Mostrar fecha", config.showDate) { config = config.copy(showDate = it) }
                SwitchRow("Degradado", config.gradientOverlay) { config = config.copy(gradientOverlay = it) }
            }

            // Acción al tocar
            Section("Al tocar el widget") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = config.clickPackage == null && config.clickUrl == null,
                        onClick = { config = config.copy(clickPackage = null, clickUrl = null) },
                        label = { Text("Abrir app", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = !config.clickUrl.isNullOrBlank(),
                        onClick = { config = config.copy(clickPackage = null, clickUrl = config.clickUrl ?: "") },
                        label = { Text("Enlace", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = !config.clickPackage.isNullOrBlank(),
                        onClick = { showAppDialog = true },
                        label = { Text("Elegir app", fontSize = 12.sp) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (!config.clickPackage.isNullOrBlank()) {
                    val label = remember(config.clickPackage) {
                        appLabel(context, config.clickPackage!!)
                    }
                    Text("App elegida: $label", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { config = config.copy(clickPackage = null) }) {
                        Text("Quitar app")
                    }
                } else {
                    OutlinedTextField(
                        value = config.clickUrl ?: "",
                        onValueChange = { config = config.copy(clickUrl = it) },
                        label = { Text("URL (ej. https://... )") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onSave(config) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Aplicar widget", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showAppDialog) {
        AppPickerDialog(
            onSelect = { pkg ->
                config = config.copy(clickPackage = pkg, clickUrl = null)
                showAppDialog = false
            },
            onDismiss = { showAppDialog = false }
        )
    }

    showHexDialog?.let { target ->
        HexColorDialog(
            initial = when (target) {
                ColorTarget.BACKGROUND -> config.bgColor
                ColorTarget.TEXT -> config.textColor
                ColorTarget.ACCENT -> config.accentColor
                ColorTarget.BORDER -> config.borderColor
            },
            onColor = { color ->
                config = config.copy(
                    bgColor = if (target == ColorTarget.BACKGROUND) color else config.bgColor,
                    textColor = if (target == ColorTarget.TEXT) color else config.textColor,
                    accentColor = if (target == ColorTarget.ACCENT) color else config.accentColor,
                    borderColor = if (target == ColorTarget.BORDER) color else config.borderColor
                )
            },
            onDismiss = { showHexDialog = null }
        )
    }
}

enum class ColorTarget(val label: String) {
    BACKGROUND("Fondo"), TEXT("Texto"), ACCENT("Acento"), BORDER("Borde")
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        content()
        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(format(value), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ColorRow(
    label: String,
    color: Int,
    onPick: (Int) -> Unit,
    onCustom: () -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onCustom) { Text("Hex", fontSize = 12.sp) }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Presets.palette.forEach { hex ->
                val c = AndroidColor.parseColor(hex)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .border(
                            if (color == c) 2.dp else 1.dp,
                            if (color == c) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            CircleShape
                        )
                        .clickable { onPick(c) }
                )
            }
        }
    }
}

@Composable
private fun HexColorDialog(initial: Int, onColor: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember {
        mutableStateOf(TextFieldValue(String.format("#%06X", initial and 0xFFFFFF)))
    }
    val parsed = try {
        AndroidColor.parseColor(text.text)
    } catch (_: Exception) {
        null
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Color personalizado") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("#RRGGBB") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (parsed != null) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(parsed))
                )
            }
        },
        confirmButton = {
            TextButton(enabled = parsed != null, onClick = {
                if (parsed != null) {
                    onColor(parsed)
                    onDismiss()
                }
            }) { Text("Aplicar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun AppPickerDialog(onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        val resolve = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        )
        resolve.mapNotNull { info ->
            val pkg = info.activityInfo.packageName
            val label = info.loadLabel(pm)?.toString() ?: pkg
            pkg to label
        }.distinctBy { it.first }.sortedBy { it.second.lowercase() }
    }
    var filter by remember { mutableStateOf("") }
    val shown = apps.filter { it.second.contains(filter, ignoreCase = true) || it.first.contains(filter, ignoreCase = true) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elegir app al tocar") },
        text = {
            Column {
                OutlinedTextField(
                    value = filter,
                    onValueChange = { filter = it },
                    label = { Text("Buscar app") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(shown, key = { it.first }) { (pkg, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(pkg) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f))
                            Text(pkg, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

private fun appLabel(context: android.content.Context, pkg: String): String = try {
    val pm = context.packageManager
    val appInfo = pm.getApplicationInfo(pkg, 0)
    pm.getApplicationLabel(appInfo).toString()
} catch (_: Exception) {
    pkg
}
