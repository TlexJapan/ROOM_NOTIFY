package jp.tlex.roomnotify

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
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
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class Notice(val app: String, val title: String, val body: String, val time: Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Color(0xFF090D16), surface = Color(0xFF151D2B),
                primary = Color(0xFF83B7FF), onBackground = Color(0xFFF2F5FA),
                onSurface = Color(0xFFF2F5FA)
            )) {
                RoomScreen(
                    readNotices = { loadNotices() },
                    onEnable = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
                )
            }
        }
    }

    private fun loadNotices(): List<Notice> {
        val raw = getSharedPreferences("room_notify", MODE_PRIVATE).getString("history", "[]")
        val array = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            Notice(o.optString("app"), o.optString("title"), o.optString("body"), o.optLong("time"))
        }
    }
}

@Composable
private fun RoomScreen(readNotices: () -> List<Notice>, onEnable: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var notices by remember { mutableStateOf(emptyList<Notice>()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            notices = readNotices()
            delay(1000)
        }
    }
    val active = notices.firstOrNull { now - it.time < 10_000L }
    val history = notices.filter { now - it.time >= 10_000L }

    Box(Modifier.fillMaxSize().background(Color(0xFF090D16)).padding(24.dp)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ROOM NOTIFY", color = Color(0xFF83B7FF), fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("SMART DISPLAY", color = Color(0xFF7D899D), fontSize = 11.sp, letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(28.dp))
            Text(SimpleDateFormat("yyyy年 M月 d日（E）", Locale.JAPAN).format(Date(now)), color = Color(0xFF9AA8BC), fontSize = 16.sp)
            Text(SimpleDateFormat("HH:mm", Locale.JAPAN).format(Date(now)), color = Color.White, fontSize = 76.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp)
            Spacer(Modifier.height(18.dp))
            Surface(Modifier.fillMaxWidth(), color = Color(0xFF17263A), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("☁", fontSize = 28.sp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("WEATHER", color = Color(0xFF83B7FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("天気表示は準備中", color = Color.White, fontSize = 16.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (active != null) {
                Surface(Modifier.fillMaxWidth(), color = Color(0xFF23344B), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("NEW NOTIFICATION  •  10秒間表示", color = Color(0xFF83B7FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text(active.title.ifBlank { active.app }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        if (active.body.isNotBlank()) Text(active.body, color = Color(0xFFD0D9E6), fontSize = 15.sp)
                        Text(SimpleDateFormat("HH:mm:ss", Locale.JAPAN).format(Date(active.time)), color = Color(0xFF8798AF), fontSize = 11.sp)
                    }
                }
            } else {
                Surface(Modifier.fillMaxWidth(), color = Color(0xFF111A28), shape = RoundedCornerShape(18.dp)) {
                    Box(Modifier.padding(22.dp), contentAlignment = Alignment.Center) {
                        Text("新しい通知を待っています", color = Color(0xFF8391A6), fontSize = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("TIMELINE", color = Color(0xFF83B7FF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.width(8.dp))
                Text("過去の通知", color = Color(0xFF7D899D), fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onEnable) { Text("通知アクセス設定", fontSize = 12.sp) }
            }
            LazyColumn(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history) { n ->
                    Surface(Modifier.fillMaxWidth(), color = Color(0xFF111A28), shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(n.title.ifBlank { n.app }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                if (n.body.isNotBlank()) Text(n.body, color = Color(0xFF9AA8BC), fontSize = 12.sp, maxLines = 2)
                            }
                            Text(SimpleDateFormat("HH:mm", Locale.JAPAN).format(Date(n.time)), color = Color(0xFF74839A), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
