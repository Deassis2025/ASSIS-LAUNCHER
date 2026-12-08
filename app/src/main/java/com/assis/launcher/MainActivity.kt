package com.assis.launcher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LaunchApp(val label: String, val packageName: String, val icon: Bitmap)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val pm = packageManager
                val apps = remember {
                    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    pm.queryIntentActivities(query, 0).mapNotNull { info ->
                        val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                        val pkg = info.activityInfo?.packageName.orEmpty()
                        if (label.isBlank() || pkg == packageName) null
                        else LaunchApp(label, pkg, info.loadIcon(pm).toAppBitmap())
                    }.distinctBy { it.packageName }
                        .sortedBy { it.label.lowercase(Locale.getDefault()) }
                }

                var search by remember { mutableStateOf("") }
                var clock by remember { mutableStateOf("") }
                var date by remember { mutableStateOf("") }

                LaunchedEffect(Unit) {
                    while (true) {
                        val now = Date()
                        clock = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(now)
                        date = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "BR"))
                            .format(now).replaceFirstChar { it.uppercase() }
                        delay(1000)
                    }
                }

                val filtered = apps.filter { it.label.contains(search, ignoreCase = true) }
                val dock = remember(apps) {
                    val terms = listOf("telefone", "phone", "mensagem", "message", "chrome", "câmera", "camera")
                    val chosen = terms.mapNotNull { term ->
                        apps.firstOrNull { it.label.contains(term, ignoreCase = true) }
                    }.distinctBy { it.packageName }.take(4)
                    (chosen + apps.filterNot { app -> chosen.any { it.packageName == app.packageName } })
                        .distinctBy { it.packageName }.take(4)
                }

                Box(
                    Modifier.fillMaxSize()
                        .background(Brush.verticalGradient(listOf(
                            Color(0xFF17233D), Color(0xFF334D78),
                            Color(0xFF52658A), Color(0xFF26233F)
                        )))
                        .padding(horizontal = 20.dp)
                ) {
                    Column(Modifier.fillMaxSize().padding(top = 18.dp, bottom = 10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("ASSIS", color = Color.White, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Seu Android. Seu estilo.", color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
                        }

                        Spacer(Modifier.height(32.dp))
                        Text(clock, Modifier.fillMaxWidth(), color = Color.White, fontSize = 76.sp,
                            fontWeight = FontWeight.ExtraLight, letterSpacing = (-3).sp,
                            textAlign = TextAlign.Center)
                        Text(date, Modifier.fillMaxWidth(), color = Color.White.copy(alpha = .88f),
                            fontSize = 15.sp, textAlign = TextAlign.Center)

                        Spacer(Modifier.height(26.dp))
                        Surface(Modifier.fillMaxWidth(), color = Color.White.copy(alpha = .13f),
                            shape = RoundedCornerShape(26.dp)) {
                            Row(Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Olá! ☀️", color = Color.White, fontSize = 19.sp,
                                        fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Tudo o que você precisa, em um só lugar.",
                                        color = Color.White.copy(alpha = .78f), fontSize = 12.sp)
                                }
                                Text("✦", color = Color.White, fontSize = 30.sp)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = search, onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            placeholder = { Text("⌕  Buscar aplicativos", color = Color.White.copy(alpha = .72f)) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                            shape = RoundedCornerShape(22.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = .13f),
                                unfocusedContainerColor = Color.White.copy(alpha = .10f),
                                focusedIndicatorColor = Color.White.copy(alpha = .48f),
                                unfocusedIndicatorColor = Color.White.copy(alpha = .20f),
                                cursorColor = Color.White
                            )
                        )

                        Spacer(Modifier.height(12.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4), modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(filtered, key = { it.packageName }) { app ->
                                Column(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                                        }.padding(vertical = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(app.icon.asImageBitmap(), contentDescription = app.label,
                                        modifier = Modifier.size(58.dp).clip(RoundedCornerShape(15.dp)))
                                    Spacer(Modifier.height(6.dp))
                                    Text(app.label, color = Color.White, fontSize = 10.sp,
                                        lineHeight = 12.sp, textAlign = TextAlign.Center,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            Text("Nenhum aplicativo encontrado",
                                Modifier.fillMaxWidth().padding(16.dp),
                                color = Color.White, textAlign = TextAlign.Center)
                        }

                        Surface(Modifier.fillMaxWidth(), color = Color.White.copy(alpha = .17f),
                            shape = RoundedCornerShape(30.dp)) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically) {
                                dock.forEach { app ->
                                    Image(app.icon.asImageBitmap(), contentDescription = app.label,
                                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(15.dp))
                                            .clickable {
                                                packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                                            })
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("ASSIS LAUNCHER", Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = .58f), fontSize = 10.sp,
                            letterSpacing = 1.5.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

private fun Drawable.toAppBitmap(): Bitmap {
    val w = (intrinsicWidth.takeIf { it > 0 } ?: 96).coerceAtMost(192)
    val h = (intrinsicHeight.takeIf { it > 0 } ?: 96).coerceAtMost(192)
    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
    }
}
