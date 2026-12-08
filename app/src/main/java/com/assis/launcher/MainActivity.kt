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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
private data class AppFolder(val name: String, val emoji: String, val apps: List<LaunchApp>)
private enum class LauncherPage { HOME, SEARCH, LIBRARY, WIDGETS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val apps = remember {
                    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    packageManager.queryIntentActivities(query, 0).mapNotNull { info ->
                        val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                        val pkg = info.activityInfo?.packageName.orEmpty()
                        if (label.isBlank() || pkg == packageName) null
                        else LaunchApp(label, pkg, info.loadIcon(packageManager).toAppBitmap())
                    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase(Locale.getDefault()) }
                }
                val folders = remember(apps) { buildFolders(apps) }
                var page by remember { mutableStateOf(LauncherPage.HOME) }
                var search by remember { mutableStateOf("") }
                var selectedFolder by remember { mutableStateOf<AppFolder?>(null) }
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

                val dock = remember(apps) {
                    val hints = listOf("telefone", "phone", "chrome", "mensagem", "message", "câmera", "camera", "galeria", "photos")
                    hints.mapNotNull { hint -> apps.firstOrNull { it.label.contains(hint, true) } }
                        .distinctBy { it.packageName }.take(4).let { chosen ->
                            (chosen + apps.filterNot { app -> chosen.any { it.packageName == app.packageName } })
                                .distinctBy { it.packageName }.take(4)
                        }
                }
                val filtered = apps.filter { it.label.contains(search, true) }

                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xFF15233E), Color(0xFF496A91), Color(0xFFB18AAE), Color(0xFF25334F)))
                ).padding(horizontal = 18.dp)) {
                    Column(Modifier.fillMaxSize().padding(top = 14.dp, bottom = 8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("ASSIS", color = Color.White, fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp, fontSize = 14.sp)
                            Text("ASSIS LAUNCHER", color = Color.White.copy(.65f), fontSize = 10.sp)
                        }

                        when (page) {
                            LauncherPage.HOME -> {
                                Spacer(Modifier.height(20.dp))
                                Text(clock, Modifier.fillMaxWidth(), color = Color.White, fontSize = 66.sp,
                                    fontWeight = FontWeight.ExtraLight, letterSpacing = (-3).sp, textAlign = TextAlign.Center)
                                Text(date, Modifier.fillMaxWidth(), color = Color.White.copy(.9f),
                                    fontSize = 14.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(18.dp))
                                Surface(Modifier.fillMaxWidth(), color = Color.White.copy(.18f),
                                    shape = RoundedCornerShape(25.dp)) {
                                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Bom dia ☀️", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                            Text("Seu espaço, do seu jeito.", color = Color.White.copy(.8f), fontSize = 12.sp)
                                        }
                                        Text("☁️", fontSize = 27.sp)
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Surface(Modifier.fillMaxWidth().clickable { page = LauncherPage.SEARCH },
                                    color = Color.White.copy(.17f), shape = RoundedCornerShape(20.dp)) {
                                    Text("⌕  Buscar aplicativos", Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                                        color = Color.White.copy(.9f), fontSize = 14.sp)
                                }
                                Spacer(Modifier.height(14.dp))
                                LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                    items(folders, key = { it.name }) { folder ->
                                        FolderTile(folder) { selectedFolder = folder }
                                    }
                                    items(apps.filter { app -> folders.none { folder -> folder.apps.any { it.packageName == app.packageName } } }
                                        .take(8), key = { "solo-" + it.packageName }) { app ->
                                        AppTile(app) { openApp(app.packageName) }
                                    }
                                }
                            }
                            LauncherPage.SEARCH -> {
                                PageHeader("Quick Search", "Encontre aplicativos rapidamente") { page = LauncherPage.HOME }
                                SearchBox(search, { search = it })
                                LazyColumn(Modifier.weight(1f)) {
                                    items(filtered, key = { it.packageName }) { app ->
                                        AppRow(app) { openApp(app.packageName) }
                                    }
                                }
                            }
                            LauncherPage.LIBRARY -> {
                                PageHeader("Biblioteca de apps", "Todos os aplicativos em ordem alfabética") { page = LauncherPage.HOME }
                                SearchBox(search, { search = it })
                                LazyColumn(Modifier.weight(1f)) {
                                    val grouped = filtered.groupBy { it.label.firstOrNull()?.uppercaseChar() ?: '#' }.toSortedMap()
                                    grouped.forEach { (letter, group) ->
                                        item { Text(letter.toString(), color = Color.White, fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) }
                                        items(group, key = { it.packageName }) { app -> AppRow(app) { openApp(app.packageName) } }
                                    }
                                }
                            }
                            LauncherPage.WIDGETS -> {
                                PageHeader("Widgets", "Informações rápidas na tela inicial") { page = LauncherPage.HOME }
                                Surface(Modifier.fillMaxWidth(), color = Color.White.copy(.2f),
                                    shape = RoundedCornerShape(26.dp)) {
                                    Column(Modifier.padding(20.dp)) {
                                        Text("HOJE", color = Color.White.copy(.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(SimpleDateFormat("d", Locale("pt", "BR")).format(Date()),
                                            color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Light)
                                        Text(date, color = Color.White, fontSize = 14.sp)
                                        Text("Sua agenda começa aqui", color = Color.White.copy(.8f), fontSize = 12.sp)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Surface(Modifier.fillMaxWidth(), color = Color.White.copy(.16f),
                                    shape = RoundedCornerShape(24.dp)) {
                                    Column(Modifier.padding(18.dp)) {
                                        Text("Acesso rápido", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                                        Spacer(Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                            dock.forEach { app ->
                                                Column(Modifier.clickable { openApp(app.packageName) }.padding(4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Image(app.icon.asImageBitmap(), app.label, Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                                                    Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                Text("Widgets reais de outros aplicativos dependem do suporte do Android e serão adicionados em uma etapa própria.",
                                    color = Color.White.copy(.7f), fontSize = 11.sp, textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp))
                            }
                        }

                        if (page == LauncherPage.HOME) {
                            Surface(Modifier.fillMaxWidth(), color = Color.White.copy(.2f),
                                shape = RoundedCornerShape(28.dp)) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                    dock.forEach { app ->
                                        Image(app.icon.asImageBitmap(), app.label, Modifier.size(50.dp)
                                            .clip(RoundedCornerShape(15.dp)).clickable { openApp(app.packageName) })
                                    }
                                }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                NavItem("⌂", "Início") { page = LauncherPage.HOME }
                                NavItem("⌕", "Busca") { page = LauncherPage.SEARCH }
                                NavItem("▦", "Biblioteca") { page = LauncherPage.LIBRARY }
                                NavItem("◫", "Widgets") { page = LauncherPage.WIDGETS }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("ASSIS LAUNCHER", Modifier.fillMaxWidth(), color = Color.White.copy(.65f),
                            fontSize = 10.sp, letterSpacing = 1.5.sp, textAlign = TextAlign.Center)
                    }
                }

                selectedFolder?.let { folder ->
                    AlertDialog(
                        onDismissRequest = { selectedFolder = null },
                        title = { Text("${folder.emoji}  ${folder.name}") },
                        text = {
                            Column {
                                folder.apps.forEach { app ->
                                    Row(Modifier.fillMaxWidth().clickable {
                                        selectedFolder = null
                                        openApp(app.packageName)
                                    }.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Image(app.icon.asImageBitmap(), app.label, Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
                                        Text(app.label, Modifier.padding(start = 12.dp), fontSize = 14.sp)
                                    }
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { selectedFolder = null }) { Text("Fechar") } }
                    )
                }
            }
        }
    }

    private fun openApp(pkg: String) {
        packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
    }
}

@Composable
private fun PageHeader(title: String, subtitle: String, back: () -> Unit) {
    Spacer(Modifier.height(22.dp))
    Text("‹  Voltar", Modifier.clickable { back() }, color = Color.White.copy(.85f), fontSize = 14.sp)
    Spacer(Modifier.height(18.dp))
    Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Light)
    Text(subtitle, color = Color.White.copy(.75f), fontSize = 12.sp)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), singleLine = true,
        placeholder = { Text("Buscar", color = Color.White.copy(.7f)) },
        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White.copy(.14f), unfocusedContainerColor = Color.White.copy(.1f),
            focusedIndicatorColor = Color.White.copy(.5f), unfocusedIndicatorColor = Color.White.copy(.25f),
            cursorColor = Color.White
        ))
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun FolderTile(folder: AppFolder, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onClick() }.padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(color = Color.White.copy(.22f), shape = RoundedCornerShape(18.dp), modifier = Modifier.size(62.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(folder.emoji, fontSize = 25.sp)
                    Text(folder.apps.take(4).joinToString(" ") { it.label.take(1) },
                        color = Color.White, fontSize = 7.sp, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(folder.name, color = Color.White, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun AppTile(app: LaunchApp, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(app.icon.asImageBitmap(), app.label, Modifier.size(58.dp).clip(RoundedCornerShape(15.dp)))
        Spacer(Modifier.height(5.dp))
        Text(app.label, color = Color.White, fontSize = 10.sp, textAlign = TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppRow(app: LaunchApp, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onClick() }.padding(vertical = 8.dp, horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Image(app.icon.asImageBitmap(), app.label, Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)))
        Text(app.label, Modifier.weight(1f).padding(start = 13.dp), color = Color.White, fontSize = 14.sp)
        Text("›", color = Color.White.copy(.65f), fontSize = 22.sp)
    }
}

@Composable
private fun NavItem(symbol: String, label: String, onClick: () -> Unit) {
    Column(Modifier.clip(CircleShape).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(symbol, color = Color.White, fontSize = 22.sp)
        Text(label, color = Color.White.copy(.8f), fontSize = 9.sp)
    }
}

private fun buildFolders(apps: List<LaunchApp>): List<AppFolder> {
    val definitions = listOf(
        Triple("Redes sociais", "💬", listOf("instagram", "facebook", "lite", "kwai", "tiktok", "telegram", "whatsapp", "messenger", "snapchat", "x ")),
        Triple("Jogos", "🎮", listOf("call of duty", "high bullets", "subway", "angry birds", "game", "free fire", "roblox", "minecraft")),
        Triple("Bancos", "💳", listOf("inter", "nubank", "banco", "bradesco", "itaú", "itau", "caixa", "paypal", "mercado pago")),
        Triple("Ferramentas", "🧰", listOf("config", "github", "assistência", "bloqueio", "booster", "guia do usuário", "arquivos", "files", "calculadora"))
    )
    val used = mutableSetOf<String>()
    val result = definitions.mapNotNull { (name, emoji, hints) ->
        val matches = apps.filter { app -> hints.any { hint -> app.label.lowercase(Locale.getDefault()).contains(hint) } }
            .filter { used.add(it.packageName) }
        if (matches.isEmpty()) null else AppFolder(name, emoji, matches)
    }
    val others = apps.filterNot { it.packageName in used }
    return result + if (others.size >= 3) listOf(AppFolder("Outros", "📁", others)) else emptyList()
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
