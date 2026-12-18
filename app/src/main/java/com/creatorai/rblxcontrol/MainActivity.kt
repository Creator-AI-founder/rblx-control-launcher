package com.creatorai.rblxcontrol

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val ROBLOX_PACKAGE = "com.roblox.client"

private val Ink = Color(0xFF080B14)
private val PanelColor = Color(0xFF141A2A)
private val Purple = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF54E1D2)
private val Muted = Color(0xFF9AA5BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Purple,
                secondary = Cyan,
                background = Ink,
                surface = PanelColor,
                onSurface = Color.White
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

    Surface(Modifier.fillMaxSize(), color = Ink) {
        Box {
            Box(
                Modifier.fillMaxWidth().height(300.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFF25204D), Ink, Color(0xFF102D39))))
            )
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(Purple, Color(0xFF5140A5)))),
                        contentAlignment = Alignment.Center
                    ) { Text("R", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("RBLX CONTROL", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.6.sp, color = Color.White)
                        Text("PERSONAL GAME HUB", fontSize = 9.sp, letterSpacing = 1.8.sp, color = Muted)
                    }
                    Box(
                        Modifier.clip(CircleShape).background(Color(0xFF193B38)).padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("BETA  •  0.1", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(26.dp))
                Text("MAKE IT", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black,
                    letterSpacing = (-0.8).sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR GAME.", color = Purple, fontSize = 31.sp, fontWeight = FontWeight.Black,
                        letterSpacing = (-0.8).sp)
                    Spacer(Modifier.width(8.dp))
                    Text("✦", color = Cyan, fontSize = 24.sp)
                }
                Text("A cleaner launch. A controller that feels like yours.",
                    color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(22.dp))

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF171D2D))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Home", "Controller").forEach { item ->
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .background(if (tab == item) Color(0xFF5543A2) else Color.Transparent)
                                .clickable { tab = item }.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                if (tab == "Home") {
                    SectionLabel("GAME LAUNCHER", "01")
                    Spacer(Modifier.height(10.dp))
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF30245F), Color(0xFF17283B))))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF111522)),
                                contentAlignment = Alignment.Center
                            ) { Text("R", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("ROBLOX", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                                Text(if (isRobloxInstalled) "APP DETECTED" else "APP NOT FOUND",
                                    color = if (isRobloxInstalled) Cyan else Color(0xFFFFC477),
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            }
                            Text("●", color = if (isRobloxInstalled) Cyan else Color(0xFFFFC477), fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            if (isRobloxInstalled) "Ready when you are. Jump back into your favourite experiences."
                            else "Install the official Roblox app, then return here to launch it.",
                            color = Color(0xFFD0D4E4), fontSize = 12.sp, lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onLaunchRoblox,
                            enabled = isRobloxInstalled,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple, disabledContainerColor = Color(0xFF49445D))
                        ) {
                            Text("▶   LAUNCH ROBLOX", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    SectionLabel("QUICK CONTROL", "02")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniFeature("✥", "Floating pad", "Movable overlay", Modifier.weight(1f))
                        MiniFeature("◈", "Custom look", "Size & opacity", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    ActionCard(
                        title = "SHOW CONTROLLER",
                        subtitle = "Display the floating controller over your game.",
                        buttonText = "ENABLE OVERLAY",
                        onClick = onEnableOverlay
                    )
                    Spacer(Modifier.height(9.dp))
                    OutlinedButton(
                        onClick = onStopOverlay,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF343B52)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD8DDF0))
                    ) { Text("HIDE FLOATING CONTROLLER", fontSize = 11.sp, fontWeight = FontWeight.Bold) }

                    Spacer(Modifier.height(14.dp))
                    Notice("Prototype note", "The current overlay is visual only. Its buttons do not yet send movement or action input to Roblox.")
                } else {
                    SectionLabel("LAYOUT STUDIO", "01")
                    Spacer(Modifier.height(10.dp))
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                            .background(PanelColor).padding(18.dp)
                    ) {
                        Text("CONTROLLER APPEARANCE", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Tune the look of your floating pad.", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(22.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Button size", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Spacer(Modifier.weight(1f))
                            ValuePill("${(buttonScale * 100).toInt()}%")
                        }
                        Slider(value = buttonScale, onValueChange = { buttonScale = it }, valueRange = 0.7f..1.5f)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Overlay opacity", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Spacer(Modifier.weight(1f))
                            ValuePill("${(opacity * 100).toInt()}%")
                        }
                        Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 0.25f..1f)
                    }
                    Spacer(Modifier.height(14.dp))
                    SectionLabel("LIVE PREVIEW", "02")
                    Spacer(Modifier.height(10.dp))
                    ControllerPreview()
                    Spacer(Modifier.height(14.dp))
                    Notice("Coming next", "Save layouts, move and resize each button, configure joystick zones, and apply settings to the overlay.")
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Color(0xFF252C40))
                Spacer(Modifier.height(12.dp))
                Text("INDEPENDENT PROJECT  •  NOT CONNECTED TO NEXOVARA",
                    color = Color(0xFF707B94), fontSize = 9.sp, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(title: String, number: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text(title, color = Color(0xFFB7C0D7), fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun MiniFeature(symbol: String, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(PanelColor).padding(14.dp)
    ) {
        Text(symbol, color = Cyan, fontSize = 22.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, buttonText: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
        .background(PanelColor).padding(16.dp)) {
        Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(13.dp)) {
            Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Notice(title: String, message: String) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF302719)).padding(14.dp), verticalAlignment = Alignment.Top) {
        Text("ⓘ", color = Color(0xFFFFC477), fontSize = 17.sp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = Color(0xFFFFD79D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(message, color = Color(0xFFD7C6A9), fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ValuePill(value: String) {
    Text(value, Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF292342))
        .padding(horizontal = 9.dp, vertical = 5.dp), color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ControllerPreview() {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF20283B), Color(0xFF151A29))))
        .padding(18.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Box(Modifier.size(104.dp).clip(CircleShape).background(Color(0xFF2D354A)),
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF68718B)))
            Text("＋", Modifier.align(Alignment.BottomEnd).padding(5.dp), color = Color.White, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PreviewButton("Y", Color(0xFF5B8FCE))
                PreviewButton("X", Color(0xFF8D75D8))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PreviewButton("B", Color(0xFFCF7A79))
                PreviewButton("A", Color(0xFF5BAE91))
            }
        }
    }
}

@Composable
private fun PreviewButton(label: String, color: Color) {
    Box(Modifier.size(39.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
    }
}
