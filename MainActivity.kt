package com.example.wawarmup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class ChatLine(val sender: String, val message: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WarmupApp() }
    }
}

@Composable
fun WarmupApp() {
    val names = remember { (1..10).map { "Profil %02d".format(it) } }
    var running by remember { mutableStateOf(false) }
    var speed by remember { mutableIntStateOf(3) }
    var count by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf("Semua profil") }
    val history = remember { mutableStateListOf<ChatLine>() }
    val prompts = listOf(
        "Halo! Ini percakapan simulasi.",
        "Hai, pesan ini hanya berjalan di aplikasi demo.",
        "Sedang menguji fitur chat lokal.",
        "Baik, simulasi berjalan lancar.",
        "Pesan contoh berikutnya ditampilkan di sini."
    )

    LaunchedEffect(running, speed) {
        while (running) {
            delay(speed * 1000L)
            val a = (count % names.size)
            val b = (a + 1) % names.size
            history.add(ChatLine(names[a], prompts[count % prompts.size]))
            count++
            if (history.size > 100) history.removeAt(0)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF55D68A),
        background = Color(0xFF0C1712),
        surface = Color(0xFF17251D)
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0C1712)) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Text("WA Warm-up Manager", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Simulasi chat lokal • Gratis", color = Color(0xFF9DB7A5))
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Profil", "10", Modifier.weight(1f))
                    StatCard("Status", if (running) "Jalan" else "Berhenti", Modifier.weight(1f))
                    StatCard("Pesan", count.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17251D))) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Pengaturan simulasi", color = Color.White, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Interval: ${speed} detik", color = Color(0xFFB9CFC1), modifier = Modifier.weight(1f))
                            Slider(value = speed.toFloat(), onValueChange = { speed = it.toInt() }, valueRange = 1f..10f, steps = 8, modifier = Modifier.weight(1.2f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) {
                                Text(if (running) "STOP" else "MULAI")
                            }
                            OutlinedButton(onClick = { history.clear(); count = 0; running = false }, modifier = Modifier.weight(1f)) {
                                Text("RESET")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Profil simulasi", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    names.take(5).forEach { name ->
                        FilterChip(selected = selected == name, onClick = { selected = name }, label = { Text(name.substringAfter(" ")) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    names.drop(5).forEach { name ->
                        FilterChip(selected = selected == name, onClick = { selected = name }, label = { Text(name.substringAfter(" ")) })
                    }
                    FilterChip(selected = selected == "Semua profil", onClick = { selected = "Semua profil" }, label = { Text("Semua") })
                }
                Spacer(Modifier.height(8.dp))
                Text("Riwayat simulasi", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Tidak ada pesan yang dikirim ke WhatsApp.", color = Color(0xFF9DB7A5), fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val filtered = history.filter { selected == "Semua profil" || it.sender == selected }
                    items(filtered.reversed()) { line ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Column(Modifier.background(Color(0xFF20382A), RoundedCornerShape(12.dp)).padding(10.dp)) {
                                Text(line.sender, color = Color(0xFF55D68A), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(line.message, color = Color.White)
                            }
                        }
                    }
                }
                Text("Demo lokal • bukan pengirim pesan WhatsApp", color = Color(0xFF799282), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF17251D))) {
        Column(Modifier.padding(10.dp)) {
            Text(title, color = Color(0xFF9DB7A5), fontSize = 11.sp)
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
