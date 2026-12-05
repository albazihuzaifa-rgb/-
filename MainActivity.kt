package com.albazi.prayerclock

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
        permissionLauncher.launch(permissions.toTypedArray())
        setContent { PrayerClockApp(this) }
    }
}

@Composable
fun PrayerClockApp(context: Context) {
    var theme by remember { mutableStateOf(0) }
    var now by remember { mutableStateOf(java.time.LocalDateTime.now()) }
    var city by remember { mutableStateOf("Batkhela, Pakistan") }
    var alarms by remember { mutableStateOf(setOf("Fajr","Dhuhr","Asr","Maghrib","Isha")) }
    LaunchedEffect(Unit) { while (true) { now = java.time.LocalDateTime.now(); delay(1000) } }
    val palettes = listOf(
        listOf(Color(0xFF101820), Color(0xFF263746), Color(0xFFC9D2D9)),
        listOf(Color(0xFF17191D), Color(0xFF34302B), Color(0xFFD8B978)),
        listOf(Color(0xFF082B43), Color(0xFF124D70), Color(0xFFC4D9E8))
    )
    val p = palettes[theme]
    val times = PrayerCalculator.calculate(LocalDate.now(), 34.62, 71.97)
    val prayerMap = times.asMap()
    val upcoming = prayerMap.entries.firstOrNull {
        val t = LocalTime.of((it.value.toInt()+24)%24, ((it.value*60).toInt()%60+60)%60)
        t.isAfter(now.toLocalTime())
    } ?: prayerMap.entries.first()
    MaterialTheme(colorScheme = darkColorScheme(
        background = p[0], surface = p[1], primary = p[2], onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(p))) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text("PRAYER CLOCK", color = p[2], fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("🇵🇰  $city", color = Color.White.copy(alpha=.8f), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")), color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light)
                    Text(now.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")), color = Color.White.copy(alpha=.7f))
                    Spacer(Modifier.height(22.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha=.10f)),
                        shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp)) {
                            Text("NEXT PRAYER", color = p[2], fontSize = 11.sp, letterSpacing = 2.sp)
                            Text(upcoming.key, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                            Text("At ${PrayerCalculator.format(upcoming.value)}", color = Color.White.copy(alpha=.8f))
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("TODAY'S PRAYERS", color = p[2], fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                }
                items(prayerMap.entries.toList().size) { index ->
                    val e = prayerMap.entries.toList()[index]
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical=4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (e.key == upcoming.key) p[2].copy(alpha=.22f) else Color.White.copy(alpha=.08f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(e.key, color = Color.White, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            Text(PrayerCalculator.format(e.value), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(18.dp))
                    Text("DESIGN THEME", color = p[2], fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical=8.dp)) {
                        listOf("Platinum","Gold","Ocean").forEachIndexed { i, name ->
                            FilterChip(selected = theme == i, onClick = { theme = i }, label = { Text(name) })
                        }
                    }
                    Text("ADHAN ALARMS", color = p[2], fontWeight = FontWeight.Bold)
                    Text("Enable alarms individually. Grant notification and exact-alarm access in Android settings.", color = Color.White.copy(alpha=.75f), fontSize=12.sp)
                    prayerMap.keys.forEach { name ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(name, color = Color.White, modifier = Modifier.weight(1f))
                            Switch(checked = name in alarms, onCheckedChange = {
                                alarms = if (it) alarms + name else alarms - name
                            })
                        }
                    }
                    Button(onClick = {
                        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                        } else {
                            PrayerAlarmScheduler.scheduleToday(context, 34.62, 71.97, alarms)
                        }
                    }) { Text("Schedule today's prayer alarms") }
                    Text("Location and calculation settings are a starter configuration. Set your actual city before relying on the times.", color = Color.White.copy(alpha=.65f), fontSize=11.sp)
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
