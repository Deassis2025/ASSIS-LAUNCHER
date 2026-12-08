package com.assis.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LaunchApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val pm = packageManager
                val apps = remember {
                    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    pm.queryIntentActivities(intent, 0)
                        .mapNotNull { info ->
                            val name = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                            val pkg = info.activityInfo?.packageName.orEmpty()
                            if (name.isNotBlank() && pkg != packageName) LaunchApp(name, pkg) else null
                        }
                        .distinctBy { it.packageName }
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF182747), Color(0xFF526F9E), Color(0xFF754E80), Color(0xFF17223D))
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ASSIS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("●●●  Wi-Fi  ▰", color = Color.White, fontSize = 12.sp)
                        }

                        Spacer(Modifier.height(34.dp))
                        Text(
                            clock,
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            fontSize = 66.sp,
                            fontWeight = FontWeight.Light,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            date,
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(26.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.17f),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(17.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Bom dia ☀️", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Seu Android, do seu jeito.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                }
                                Text("🌤️", fontSize = 28.sp)
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("⌕  Buscar aplicativos", color = Color.White.copy(alpha = 0.75f)) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                            shape = RoundedCornerShape(18.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.15f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                                focusedIndicatorColor = Color.White.copy(alpha = 0.55f),
                                unfocusedIndicatorColor = Color.White.copy(alpha = 0.25f),
                                cursorColor = Color.White
                            )
                        )

                        Spacer(Modifier.height(14.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(filtered, key = { it.packageName }) { app ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val launch = pm.getLaunchIntentForPackage(app.packageName)
                                            if (launch != null) startActivity(launch)
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(57.dp)
                                            .background(
                                                Brush.linearGradient(listOf(Color(0xFFF8FAFF), Color(0xFFCBD8EE))),
                                                RoundedCornerShape(17.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            app.label.take(1).uppercase(),
                                            color = Color(0xFF263A5D),
                                            fontSize = 25.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        app.label,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            Text(
                                "Nenhum aplicativo encontrado",
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 13.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                apps.take(4).forEach { app ->
                                    Text(
                                        app.label.take(1).uppercase(),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(15.dp))
                                            .clickable {
                                                pm.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                                            }
                                            .padding(top = 10.dp),
                                        color = Color(0xFF263A5D),
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "ASSIS LAUNCHER",
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
