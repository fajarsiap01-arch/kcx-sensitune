package com.kcx.sensitune

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.kcx.sensitune.ui.*
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    private var shizukuInstalled by mutableStateOf(false)
    private var shizukuRunning by mutableStateOf(false)
    private var shizukuGranted by mutableStateOf(false)
    private var overlayGranted by mutableStateOf(false)
    private val permListener = Shizuku.OnRequestPermissionResultListener { _, r ->
        shizukuGranted = r == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    private val binderReceived = Shizuku.OnBinderReceivedListener {
        shizukuRunning = true
        shizukuGranted = ShizukuBridge.hasPermission()
    }
    private val binderDead = Shizuku.OnBinderDeadListener { shizukuRunning = false }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shizukuInstalled = ShizukuBridge.isInstalled(this)
        if (shizukuInstalled) {
            try {
                Shizuku.addRequestPermissionResultListener(permListener)
                Shizuku.addBinderReceivedListener(binderReceived)
                Shizuku.addBinderDeadListener(binderDead)
            } catch (_: Throwable) {}
        }
        setContent { SensiTheme { SensiRoot() } }
    }
    override fun onResume() {
        super.onResume()
        shizukuInstalled = ShizukuBridge.isInstalled(this)
        shizukuRunning = ShizukuBridge.isRunning()
        shizukuGranted = ShizukuBridge.hasPermission()
        overlayGranted = Settings.canDrawOverlays(this)
    }
    override fun onDestroy() {
        try {
            Shizuku.removeRequestPermissionResultListener(permListener)
            Shizuku.removeBinderReceivedListener(binderReceived)
            Shizuku.removeBinderDeadListener(binderDead)
        } catch (_: Throwable) {}
        super.onDestroy()
    }
    @Composable
    private fun SensiRoot() {
        val ctx = LocalContext.current
        var scaleX by remember { mutableFloatStateOf(SensiPrefs.getScaleX(ctx)) }
        var scaleY by remember { mutableFloatStateOf(SensiPrefs.getScaleY(ctx)) }
        Column(modifier = Modifier.fillMaxSize().background(Black).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Orange), contentAlignment = Alignment.Center) {
                    Text("ST", color = Black, fontWeight = FontWeight.Black, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("SensiTune", color = Txt, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("Touch sensitivity booster · v1.0.0", color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
            Section("STATUS")
            StatusRow(title = "Shizuku terpasang", value = if (shizukuInstalled) "ADA" else "TIDAK ADA", ok = shizukuInstalled)
            StatusRow(title = "Shizuku berjalan", value = if (shizukuRunning) "ONLINE" else "OFFLINE", ok = shizukuRunning)
            StatusRow(title = "Izin Shizuku", value = if (shizukuGranted) "GRANTED" else "DENIED", ok = shizukuGranted,
                onClick = { ShizukuBridge.requestPermission() })
            StatusRow(title = "Izin Overlay", value = if (overlayGranted) "GRANTED" else "DENIED", ok = overlayGranted,
                onClick = { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) })
            if (!shizukuInstalled) {
                Spacer(Modifier.height(8.dp))
                Button(onClick = { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/"))) },
                    modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = OrangeDim)) {
                    Text("Buka halaman Shizuku", color = Txt)
                }
            }
            Spacer(Modifier.height(20.dp))
            Section("SENSITIVITY X")
            ValueDisplay("X", scaleX)
            Slider(value = scaleX, onValueChange = { scaleX = it; SensiPrefs.setScaleX(ctx, it) },
                valueRange = 1.0f..20.0f, steps = 189,
                colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange, inactiveTrackColor = PanelHi))
            Spacer(Modifier.height(12.dp))
            Section("SENSITIVITY Y")
            ValueDisplay("Y", scaleY)
            Slider(value = scaleY, onValueChange = { scaleY = it; SensiPrefs.setScaleY(ctx, it) },
                valueRange = 1.0f..20.0f, steps = 189,
                colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange, inactiveTrackColor = PanelHi))
            Spacer(Modifier.height(8.dp))
            Text("Nilai 20x sangat agresif. Mulai dari 2–3x lalu naik bertahap.", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (!shizukuGranted) { Toast.makeText(ctx, "Grant Shizuku dulu", Toast.LENGTH_SHORT).show(); return@Button }
                    if (!overlayGranted) { Toast.makeText(ctx, "Grant overlay dulu", Toast.LENGTH_SHORT).show(); return@Button }
                    val i = Intent(ctx, OverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ContextCompat.startForegroundService(ctx, i) else ctx.startService(i)
                    Toast.makeText(ctx, "Pad aktif", Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.weight(1f).height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                    Text("AKTIFKAN PAD", color = Black, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = {
                    ctx.stopService(Intent(ctx, OverlayService::class.java))
                    Toast.makeText(ctx, "Pad berhenti", Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.weight(1f).height(52.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Orange)) {
                    Text("STOP", color = Orange, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Cara pakai: aktifkan pad → drag handle ≡ ke area aim game → atur X/Y → buka game → sentuh area pad.", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(40.dp))
        }
    }
    @Composable
    private fun Section(title: String) {
        Text(title, color = Orange, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
    }
    @Composable
    private fun ValueDisplay(label: String, value: Float) {
        Text("$label: ${"%.1f".format(value)}x", color = Txt, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
    }
    @Composable
    private fun StatusRow(title: String, value: String, ok: Boolean, onClick: (() -> Unit)? = null) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(8.dp)).background(Panel)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(if (ok) Green else Orange))
            Spacer(Modifier.width(12.dp))
            Text(title, color = Txt, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(value, color = if (ok) Green else Orange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
