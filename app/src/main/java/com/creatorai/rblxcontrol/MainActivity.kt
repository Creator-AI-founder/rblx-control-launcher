package com.creatorai.rblxcontrol

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val ROBLOX_PACKAGE = "com.roblox.client"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF9B7BFF),
                secondary = Color(0xFF45D6D0),
                background = Color(0xFF090B13),
                surface = Color(0xFF151827)
            )) {
                RblxControlApp(
                    isRobloxInstalled = packageManager.getLaunchIntentForPackage(ROBLOX_PACKAGE) != null,
                    onLaunchRoblox = {
                        packageManager.getLaunchIntentForPackage(ROBLOX_PACKAGE)?.let(::startActivity)
                    },
                    onEnableOverlay = {
                        if (!Settings.canDrawOverlays(this)) {
                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")))
                        } else startService(Intent(this, ControllerOverlayService::class.java))
                    },
                    onStopOverlay = { stopService(Intent(this, ControllerOverlayService::class.java)) }
                )
            }
        }
    }
}

@Composable
private fun RblxControlApp(
    isRobloxInstalled: Boolean,
    onLaunchRoblox: () -> Unit,
    onEnableOverlay: () -> Unit,
    onStopOverlay: () -> Unit
) {
    var tab by remember { mutableStateOf("Home") }
    var buttonScale by remember { mutableFloatStateOf(1f) }
    var opacity by remember { mutableFloatStateOf(0.75f) }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF090B13)) {
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Text("RBLX CONTROL", color = Color(0xFFBBA6FF), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("Your game. Your controls.", color = Color.White, fontSize = 27.sp)
            Text("Independent Roblox launcher • v0.1.0", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Home", "Editor").forEach { item ->
                    Button(onClick = { tab = item }, colors = ButtonDefaults.buttonColors(
                        containerColor = if (tab == item) Color(0xFF6546C7) else Color(0xFF202438)
                    )) { Text(item) }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (tab == "Home") {
                Panel {
                    Text("ROBLOX", color = Color.White, fontSize = 20.sp)
                    Text(if (isRobloxInstalled) "Roblox detected on this device"
                        else "Roblox was not detected. Install the official app first.",
                        color = Color.LightGray)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onLaunchRoblox, enabled = isRobloxInstalled,
                        modifier = Modifier.fillMaxWidth()) { Text("LAUNCH ROBLOX") }
                }
                Spacer(Modifier.height(14.dp))
                Panel {
                    Text("FLOATING CONTROLLER", color = Color.White, fontSize = 18.sp)
                    Text("Show a movable on-screen controller prototype.", color = Color.LightGray)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = onEnableOverlay, modifier = Modifier.fillMaxWidth()) {
                        Text("ENABLE CONTROLLER")
                    }
                    Button(onClick = onStopOverlay, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34394D))) {
                        Text("HIDE CONTROLLER")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("The current overlay is visual only; it does not send game input.",
                    color = Color(0xFFFFC978), fontSize = 12.sp)
            } else {
                Panel {
                    Text("CONTROLLER EDITOR", color = Color.White, fontSize = 20.sp)
                    Text("Adjust prototype controller appearance.", color = Color.LightGray)
                    Spacer(Modifier.height(18.dp))
                    Text("Button size • ${(buttonScale * 100).toInt()}%", color = Color.White)
                    Slider(value = buttonScale, onValueChange = { buttonScale = it },
                        valueRange = 0.7f..1.5f)
                    Text("Overlay opacity • ${(opacity * 100).toInt()}%", color = Color.White)
                    Slider(value = opacity, onValueChange = { opacity = it },
                        valueRange = 0.25f..1f)
                    Text("Per-button placement, saved profiles and live preview are planned next.",
                        color = Color.LightGray, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Text("Standalone project • No NEXOVARA integration",
                color = Color(0xFF777D91), fontSize = 11.sp)
        }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF171B2B), RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        content = content
    )
}
