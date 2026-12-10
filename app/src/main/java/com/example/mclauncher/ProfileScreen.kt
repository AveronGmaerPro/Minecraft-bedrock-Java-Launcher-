package com.mcpemcje.launcher

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun loadUsername(context: Context): String =
    context.getSharedPreferences("profile", Context.MODE_PRIVATE).getString("username", "") ?: ""

fun saveUsername(context: Context, name: String) {
    context.getSharedPreferences("profile", Context.MODE_PRIVATE)
        .edit().putString("username", name).apply()
}

// Minecraft username rule: 3-16 characters, letters, numbers, underscore
fun isValidUsername(name: String): Boolean =
    name.length in 3..16 && name.all { it.isLetterOrDigit() || it == '_' }

@Composable
fun MsLogo() {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.size(10.dp).background(Color(0xFFF25022)))
            Box(Modifier.size(10.dp).background(Color(0xFF7FBA00)))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.size(10.dp).background(Color(0xFF00A4EF)))
            Box(Modifier.size(10.dp).background(Color(0xFFFFB900)))
        }
    }
}

@Composable
fun SectionDivider(label: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(McCard2))
        Text(
            label,
            color = McMuted,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(Modifier.weight(1f).height(1.dp).background(McCard2))
    }
}

@Composable
fun ProfileScreen(
    firstTime: Boolean,
    currentName: String,
    onSaved: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(currentName) }
    var msg by remember { mutableStateOf("") }
    val valid = isValidUsername(name)
    val cardColor = Color(0xFFF7F1E6)
    val btnShape = RoundedCornerShape(14.dp)

    if (!firstTime) BackHandler { onBack() }

    Column(
        Modifier
            .fillMaxSize()
            .background(McBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // TOP: title, avatar, offline badge
        Row(verticalAlignment = Alignment.Top) {
            if (!firstTime) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = McText)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "Minecraft",
                    color = McText,
                    fontSize = 36.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Java Edition",
                    color = Color(0xFF5A4636),
                    fontSize = 36.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                PixelAvatar(Modifier.size(48.dp).clip(RoundedCornerShape(6.dp)))
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.background(McMuted, McPill).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WifiOff, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Offline", color = Color.White, fontSize = 13.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // BANNER + OVERLAPPING LOGIN CARD
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(McCardShape)
            ) {
                LandscapeArt(Modifier.matchParentSize())
                Text(
                    if (firstTime) "Welcome to the Launcher" else "Your Profile",
                    color = McText,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                )
            }

            Column(
                Modifier
                    .padding(top = 140.dp, start = 14.dp, end = 14.dp)
                    .fillMaxWidth()
                    .shadow(12.dp, McCardShape)
                    .background(cardColor, McCardShape)
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SectionDivider("MEMBER LOGIN")
                Spacer(Modifier.height(14.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(4.dp, btnShape)
                        .clip(btnShape)
                        .background(Brush.horizontalGradient(listOf(McTerraDark, McTerra)), btnShape)
                        .clickable { msg = "Microsoft login abhi demo hai, asli login baad me judega" },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    MsLogo()
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "LOG IN WITH MICROSOFT",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(22.dp))
                SectionDivider("QUICK PLAY")
                Spacer(Modifier.height(14.dp))

                Text("Username / Nickname", color = McMuted, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 16) name = it.trim() },
                    singleLine = true,
                    shape = McPill,
                    placeholder = { Text("StevePro_99") },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = McText) },
                    trailingIcon = { Icon(Icons.Default.Edit, null, tint = McText) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = McCard2,
                        unfocusedContainerColor = McCard2,
                        focusedBorderColor = McTerra,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = McText,
                        unfocusedTextColor = McText,
                        cursorColor = McTerra,
                        focusedPlaceholderColor = McMuted,
                        unfocusedPlaceholderColor = McMuted
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (name.isEmpty() || valid) "3 se 16 akshar: letters, numbers, _"
                    else "Naam 3 se 16 akshar ka ho (sirf letters, numbers, _)",
                    color = if (name.isEmpty() || valid) McMuted else McTerra,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(if (valid) 4.dp else 0.dp, McPill)
                        .clip(McPill)
                        .background(
                            if (valid) Brush.horizontalGradient(listOf(McTerraDark, McTerra))
                            else Brush.horizontalGradient(listOf(McCard2, McCard2)),
                            McPill
                        )
                        .clickable(enabled = valid) {
                            saveUsername(context, name)
                            onSaved(name)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (firstTime) "CONTINUE" else "SAVE",
                        color = if (valid) Color.White else McMuted,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (msg.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(msg, color = McTerra, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Need help? Contact Support",
            color = McMuted,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
