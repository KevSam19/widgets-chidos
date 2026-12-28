package com.androidcode.customwidgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                HomeScreen(
                    onAdd = { CustomWidgetProvider.pinWidget(this) },
                    onRefresh = { CustomWidgetProvider.refreshAll(this) }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(onAdd: () -> Unit, onRefresh: () -> Unit) {
    val context = LocalContext.current
    val manager = AppWidgetManager.getInstance(context)
    val activeIds = manager.getAppWidgetIds(
        android.content.ComponentName(context, CustomWidgetProvider::class.java)
    ).toList()

    var revision by remember { mutableStateOf(0) }
    @Suppress("UNUSED_VARIABLE") val rev = revision

    val density = context.resources.displayMetrics.density
    val items = activeIds.map { id ->
        val options = manager.getAppWidgetOptions(id)
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 140)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 140)
        val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW)
        val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH)
        val cfg = WidgetStore.load(context, id) ?: WidgetConfig()
        val w = ((minW + maxW) / 2f * density).roundToInt().coerceIn(120, 700)
        val h = ((minH + maxH) / 2f * density).roundToInt().coerceIn(120, 700)
        val preview = WidgetRenderer.render(context, cfg, w, h)
        Triple(id, cfg, preview)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(20.dp))
            Text(
                "Widgets Chidos",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE9E6FF)
            )
            Text(
                "Crea widgets con tus fotos, colores, texto y reloj",
                fontSize = 14.sp,
                color = Color(0xFFA6A2C4)
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onAdd,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Añadir widget", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onRefresh(); revision++ },
                    modifier = Modifier.height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B2B))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Cómo usar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "• Toca «Añadir widget» para colocar uno en tu pantalla de inicio.\n" +
                        "• O mantén pulsado en el inicio → Widgets → Widgets Chidos.\n" +
                        "• Elige foto, estilo, colores y tamaño; guarda y listo.\n" +
                        "• Puedes redimensionar el widget y editarlo tocando «Editar».",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFC4C1DA)
                    )
                }
            }
        }

        item {
            Text(
                "Tus widgets (${items.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Color(0xFFE9E6FF)
            )
        }

        if (items.isEmpty()) {
            item {
                Text(
                    "Aún no tienes widgets. ¡Añade el primero y hazlo tuyo!",
                    fontSize = 13.sp,
                    color = Color(0xFFA6A2C4)
                )
            }
        }

        items(items, key = { it.first }) { (id, cfg, preview) ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B2B))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = preview.asImageBitmap(),
                        contentDescription = cfg.title,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(cfg.title.ifBlank { "Mi Widget" }, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Estilo: ${cfg.presetName} · #$id",
                            fontSize = 12.sp,
                            color = Color(0xFFA6A2C4)
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent(context, WidgetConfigActivity::class.java).apply {
                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                                    }
                                )
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Editar", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(28.dp)) }
    }
}
