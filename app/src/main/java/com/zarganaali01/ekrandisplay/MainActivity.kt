package com.zarganaali01.ekrandisplay

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ScreenTimeoutApp() } }
    }
}

data class TimeoutOption(val id: String, val label: String, val millis: Int)

private val timeoutOptions = listOf(
    TimeoutOption("15s", "15 sn", 15_000),
    TimeoutOption("30s", "30 sn", 30_000),
    TimeoutOption("1m", "1 dk", 60_000),
    TimeoutOption("2m", "2 dk", 120_000),
    TimeoutOption("5m", "5 dk", 300_000),
    TimeoutOption("10m", "10 dk", 600_000),
    TimeoutOption("30m", "30 dk", 1_800_000),
    TimeoutOption("never", "Asla", Int.MAX_VALUE),
)

@Composable
private fun ScreenTimeoutApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var hasPermission by remember { mutableStateOf(Settings.System.canWrite(context)) }
    var selectedOptionId by remember { mutableStateOf(loadLastSelection(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) hasPermission = Settings.System.canWrite(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF07101E), Color(0xFF162B53), Color(0xFFFFE29A)))
            ).padding(innerPadding).padding(16.dp)
        ) {
            Column(Modifier.fillMaxSize()) {
                Text("Ekran Display", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Ekranın ne zaman kapanacağını seç.", color = Color(0xFFF3F6FA))
                Spacer(Modifier.height(16.dp))

                if (!hasPermission) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.94f)), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("İlk kullanım izni", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text("Ekran zaman aşımı ayarını değiştirebilmek için Android'de bir kez izin vermen gerekiyor.")
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { openWriteSettingsScreen(context) }) { Text("İzin ver") }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                selectedOptionId?.let { id ->
                    timeoutOptions.firstOrNull { it.id == id }?.let { selected ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1D36).copy(alpha = 0.85f))) {
                            Text("Seçili: ${selected.label}", Modifier.padding(14.dp), color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(timeoutOptions) { option ->
                        TimeoutCard(option, option.id == selectedOptionId) {
                            if (!Settings.System.canWrite(context)) {
                                hasPermission = false
                                scope.launch { snackbarHostState.showSnackbar("Önce sistem iznini ver.") }
                                openWriteSettingsScreen(context)
                            } else {
                                val success = Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, option.millis)
                                if (success) {
                                    selectedOptionId = option.id
                                    saveLastSelection(context, option.id)
                                    Toast.makeText(context, "Ekran süresi: ${option.label}", Toast.LENGTH_SHORT).show()
                                } else {
                                    scope.launch { snackbarHostState.showSnackbar("Ayar uygulanamadı.") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeoutCard(option: TimeoutOption, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(104.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFFFD166) else Color.White.copy(alpha = 0.94f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
            Text(option.label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color(0xFF151515))
        }
    }
}

private fun openWriteSettingsScreen(context: Context) {
    context.startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}")).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
}

private fun saveLastSelection(context: Context, selectionId: String) {
    context.getSharedPreferences("ekran_display_prefs", Context.MODE_PRIVATE).edit().putString("last_selection", selectionId).apply()
}

private fun loadLastSelection(context: Context): String? =
    context.getSharedPreferences("ekran_display_prefs", Context.MODE_PRIVATE).getString("last_selection", null)
