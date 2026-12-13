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
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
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

private val LBg = Color(0xFFEEE9DC)
private val LCard = Color(0xFFF6F2E9)
private val LField = Color(0xFFCFC5AE)
private val LText = Color(0xFF2B2118)
private val LMuted = Color(0xFF6A5F52)
private val LBtnDark = Color(0xFFA93F0A)
private val LBtn = Color(0xFFC4500F)
private val LShape = RoundedCornerShape(24.dp)
private val LBtnShape = RoundedCornerShape(14.dp)
private val LPill = RoundedCornerShape(50)

private fun DrawScope.loginMountain(
    cx: Float, peakY: Float, halfW: Float, baseY: Float, body: Color, snow: Boolean
) {
    drawPath(
        Path().apply {
            moveTo(cx - halfW, baseY)
            lineTo(cx, peakY)
            lineTo(cx + halfW, baseY)
            close()
        },
        body
    )
    if (snow) {
        val capH = (baseY - peakY) * 0.22f
        val capW = halfW * 0.22f
        drawPath(
            Path().apply {
                moveTo(cx - capW, peakY + capH)
                lineTo(cx, peakY)
                lineTo(cx + capW, peakY + capH)
                close()
            },
            Color(0xFFF4EDEA)
        )
    }
}

private fun DrawScope.loginTree(x: Float, ground: Float, s: Float) {
    drawRect(Color(0xFF5A3A1A), Offset(x, ground - s * 3f), Size(s, s * 3f))
    drawRect(Color(0xFF2F6B2A), Offset(x - s * 1.5f, ground - s * 5f), Size(s * 4f, s * 2f))
    drawRect(Color(0xFF3F8A35), Offset(x - s, ground - s * 6.2f), Size(s * 3f, s * 1.4f))
    drawRect(Color(0xFF55A845), Offset(x - s * 0.5f, ground - s * 7f), Size(s * 2f, s * 1f))
}

@Composable
private fun LoginBanner(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFFF2B5A0), Color(0xFFF7CFA8), Color(0xFFFCE6BC)),
                endY = h * 0.62f
            )
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(0xFFFFF3C9).copy(alpha = 0.95f), Color.Transparent),
                center = Offset(w * 0.38f, h * 0.52f),
                radius = w * 0.45f
            )
        )

        val cloud = Color.White.copy(alpha = 0.55f)
        fun cloud(x: Float, y: Float, s: Float) {
            drawRect(cloud, Offset(x, y), Size(s * 3.2f, s * 0.7f))
            drawRect(cloud, Offset(x + s * 0.8f, y - s * 0.5f), Size(s * 1.6f, s * 0.5f))
        }
        cloud(w * 0.06f, h * 0.30f, w * 0.05f)
        cloud(w * 0.70f, h * 0.22f, w * 0.05f)

        val horizon = h * 0.62f
        loginMountain(w * 0.18f, h * 0.42f, w * 0.30f, horizon, Color(0xFFC9A0A8), false)
        loginMountain(w * 0.88f, h * 0.44f, w * 0.30f, horizon, Color(0xFFC4A0A8), false)
        loginMountain(w * 0.62f, h * 0.34f, w * 0.34f, horizon, Color(0xFF9A8AA6), true)
        loginMountain(w * 0.40f, h * 0.46f, w * 0.26f, horizon, Color(0xFFB59BA6), false)

        val cols = 16
        val cell = w / cols
        val grassTop = horizon + h * 0.02f
        for (c in 0 until cols) {
            if (c in 6..9) {
                drawRect(Color(0xFF4E87B8), Offset(c * cell, grassTop + cell * 0.6f), Size(cell + 1f, h))
                drawRect(Color(0xFF7FB3DA), Offset(c * cell, grassTop + cell * 0.6f), Size(cell + 1f, cell * 0.35f))
            } else {
                val lift = ((c * 5 + 2) % 3) * cell * 0.45f
                val top = grassTop - lift
                drawRect(Color(0xFF5D9B3A), Offset(c * cell, top), Size(cell + 1f, cell * 0.6f))
                drawRect(Color(0xFF8A5A2B), Offset(c * cell, top + cell * 0.6f), Size(cell + 1f, h))
            }
        }

        loginTree(w * 0.07f, h * 0.84f, w * 0.05f)
        loginTree(w * 0.22f, h * 0.76f, w * 0.034f)
        loginTree(w * 0.85f, h * 0.78f, w * 0.036f)
        loginTree(w * 0.95f, h * 0.86f, w * 0.05f)
    }
}

@Composable
private fun LoginMsLogo() {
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
private fun LoginDivider(label: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(LField))
        Text(
            label,
            color = LMuted,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(Modifier.weight(1f).height(1.dp).background(LField))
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

    if (!firstTime) BackHandler { onBack() }

    Column(
        Modifier
            .fillMaxSize()
            .background(LBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            if (!firstTime) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = LText)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "Minecraft",
                    color = LText,
                    fontSize = 38.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Java Edition",
                    color = Color(0xFF5A4636),
                    fontSize = 38.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                PixelAvatar(Modifier.size(50.dp).clip(RoundedCornerShape(6.dp)))
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.background(Color(0xFF6B6157), LPill).padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.VisibilityOff, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Offline", color = Color.White, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(LShape)
            ) {
                LoginBanner(Modifier.matchParentSize())
                Text(
                    if (firstTime) "Welcome to the Launcher" else "Your Profile",
                    color = LText,
                    fontSize = 23.sp,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                )
            }

            Column(
                Modifier
                    .padding(top = 150.dp, start = 14.dp, end = 14.dp)
                    .fillMaxWidth()
                    .shadow(14.dp, LShape)
                    .background(LCard, LShape)
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoginDivider("MEMBER LOGIN")
                Spacer(Modifier.height(16.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(5.dp, LBtnShape)
                        .clip(LBtnShape)
                        .background(Brush.verticalGradient(listOf(LBtn, LBtnDark)), LBtnShape)
                        .clickable { msg = "Microsoft login abhi demo hai, asli login baad me judega" },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    LoginMsLogo()
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "LOG IN WITH MICROSOFT",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(24.dp))
                LoginDivider("QUICK PLAY")
                Spacer(Modifier.height(16.dp))

                Text("Username / Nickname", color = LMuted, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 16) name = it.trim() },
                    singleLine = true,
                    shape = LPill,
                    placeholder = { Text("StevePro_99") },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = LText) },
                    trailingIcon = { Icon(Icons.Default.Edit, null, tint = LText) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = LField,
                        unfocusedContainerColor = LField,
                        focusedBorderColor = LBtn,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = LText,
                        unfocusedTextColor = LText,
                        cursorColor = LBtn,
                        focusedPlaceholderColor = LMuted,
                        unfocusedPlaceholderColor = LMuted
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (name.isEmpty() || valid) "3 se 16 akshar: letters, numbers, _"
                    else "Naam 3 se 16 akshar ka ho (sirf letters, numbers, _)",
                    color = if (name.isEmpty() || valid) LMuted else LBtn,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(22.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(if (valid) 5.dp else 0.dp, LPill)
                        .clip(LPill)
                        .background(
                            if (valid) Brush.verticalGradient(listOf(LBtn, LBtnDark))
                            else Brush.verticalGradient(listOf(LField, LField)),
                            LPill
                        )
                        .clickable(enabled = valid) {
                            saveUsername(context, name)
                            onSaved(name)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (firstTime) "CONTINUE" else "SAVE",
                        color = if (valid) Color.White else LMuted,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (msg.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(msg, color = LBtn, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            "Need help? Contact Support",
            color = LMuted,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
