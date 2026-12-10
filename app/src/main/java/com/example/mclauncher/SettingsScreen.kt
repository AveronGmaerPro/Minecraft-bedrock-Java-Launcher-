package com.mcpemcje.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun settingsPrefs(context: Context): SharedPreferences =
    context.getSharedPreferences("settings", Context.MODE_PRIVATE)

fun getTotalRamMb(context: Context): Int {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val info = ActivityManager.MemoryInfo()
    am.getMemoryInfo(info)
    return (info.totalMem / (1024L * 1024L)).toInt()
}

fun maxRamMb(totalMb: Int): Int {
    val reserve = if (totalMb >= 7000) 3072 else totalMb / 2
    return (((totalMb - reserve) / 256) * 256).coerceAtLeast(512)
}

fun savedRamMb(context: Context): Int {
    val max = maxRamMb(getTotalRamMb(context))
    return settingsPrefs(context).getInt("ram_mb", max).coerceIn(512, max)
}

@Composable
fun SettingsScreen(username: String, onEditProfile: () -> Unit, onFactoryReset: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { settingsPrefs(ctx) }
    val tabs = listOf("General", "Account", "Performance", "Java", "About")

    var tab by remember { mutableStateOf("General") }
    var showReset by remember { mutableStateOf(false) }
    var closeL by remember { mutableStateOf(prefs.getBoolean("close_launcher", true)) }
    var snaps by remember { mutableStateOf(prefs.getBoolean("show_snapshots", false)) }
    var dev by remember { mutableStateOf(prefs.getBoolean("dev_mode", false)) }
    var jvm by remember { mutableStateOf(prefs.getString("jvm_args", "-XX:+UseG1GC") ?: "") }
    var javaVer by remember { mutableStateOf(prefs.getString("java_ver", "17") ?: "17") }

    val totalMb = remember { getTotalRamMb(ctx) }
    val maxMb = remember { maxRamMb(totalMb) }
    var ramMb by remember { mutableStateOf(prefs.getInt("ram_mb", maxMb).coerceIn(512, maxMb)) }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 20.dp)) {
        Text(
            "Settings",
            color = McText,
            fontSize = 28.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tabs.forEach { t -> PillChip(t, t == tab) { tab = t } }
        }
        Spacer(Modifier.height(16.dp))

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (tab) {
                "General" -> {
                    SectionCard {
                        Text("Global Preferences", color = McText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        SwitchRow("Close Launcher on Game Launch", closeL) {
                            closeL = it; prefs.edit().putBoolean("close_launcher", it).apply()
                        }
                        SwitchRow("Show Snapshots in Versions", snaps) {
                            snaps = it; prefs.edit().putBoolean("show_snapshots", it).apply()
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Theme", color = McText, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Box(Modifier.background(McCard2, McPill).padding(horizontal = 14.dp, vertical = 8.dp)) {
                                Text("Light Warm", color = McText, fontSize = 14.sp)
                            }
                        }
                    }
                    AccountCard(username, onEditProfile, onFactoryReset)
                    SectionCard {
                        Text("Advanced", color = McText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        SwitchRow("Enable Developer Mode", dev) {
                            dev = it; prefs.edit().putBoolean("dev_mode", it).apply()
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("JVM Arguments", color = McText, fontSize = 15.sp)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = jvm,
                            onValueChange = { jvm = it; prefs.edit().putString("jvm_args", it).apply() },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = McTerra,
                                unfocusedBorderColor = McMuted,
                                focusedTextColor = McText,
                                unfocusedTextColor = McText,
                                cursorColor = McTerra
                            )
                        )
                        Spacer(Modifier.height(14.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(McPill)
                                .background(McTerra, McPill)
                                .clickable { showReset = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Factory Reset", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "Account" -> AccountCard(username, onEditProfile, onFactoryReset)
                "Performance" -> SectionCard {
                    Text("Java RAM", color = McText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Phone ki RAM: ${"%.1f".format(totalMb / 1024f)} GB", color = McMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("${"%.2f".format(ramMb / 1024f)} GB", color = McTerra, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    if (maxMb > 512) {
                        Slider(
                            value = ramMb.toFloat(),
                            onValueChange = { ramMb = (Math.round(it / 256f) * 256).coerceIn(512, maxMb) },
                            onValueChangeFinished = { prefs.edit().putInt("ram_mb", ramMb).apply() },
                            valueRange = 512f..maxMb.toFloat(),
                            steps = (((maxMb - 512) / 256) - 1).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = McTerra,
                                activeTrackColor = McTerra,
                                inactiveTrackColor = McCard2
                            )
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("0.50 GB", color = McMuted, fontSize = 12.sp)
                            Text("${"%.2f".format(maxMb / 1024f)} GB", color = McMuted, fontSize = 12.sp)
                        }
                    } else {
                        Text("Is phone me RAM kam hai, 0.5 GB hi chalega.", color = McMuted, fontSize = 13.sp)
                    }
                }
                "Java" -> SectionCard {
                    Text("Java version", color = McText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("8", "17", "21").forEach { v ->
                            PillChip("Java $v", v == javaVer) {
                                javaVer = v; prefs.edit().putString("java_ver", v).apply()
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Purane Minecraft ke liye Java 8, naye ke liye 17 ya 21.",
                        color = McMuted, fontSize = 13.sp
                    )
                }
                else -> SectionCard {
                    Text("Rhythm Launcher", color = McText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Version 1.0", color = McMuted, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Minecraft Java aur Bedrock ke liye launcher.", color = McMuted, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            containerColor = McBg,
            title = { Text("Factory Reset?", color = McText) },
            text = { Text("Sab settings aur account ka naam hat jayega.", color = McMuted) },
            confirmButton = {
                TextButton(onClick = {
                    prefs.edit().clear().apply()
                    ctx.getSharedPreferences("profile", Context.MODE_PRIVATE).edit().clear().apply()
                    showReset = false
                    onFactoryReset()
                }) { Text("Reset", color = McTerra, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text("Cancel", color = McText) }
            }
        )
    }
}

@Composable
fun AccountCard(username: String, onEdit: () -> Unit, onSignOut: () -> Unit) {
    val ctx = LocalContext.current
    SectionCard {
        Text("Account", color = McText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelAvatar(Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(username, color = McText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.padding(top = 4.dp).background(McCard2, McPill).padding(horizontal = 10.dp, vertical = 3.dp)) {
                    Text("Local", color = McMuted, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .weight(1f)
                    .clip(McPill)
                    .background(McCard2, McPill)
                    .clickable { onEdit() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Edit", color = McText, fontWeight = FontWeight.Bold)
            }
            Box(
                Modifier
                    .weight(1f)
                    .clip(McPill)
                    .background(McTerra, McPill)
                    .clickable {
                        saveUsername(ctx, "")
                        onSignOut()
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
