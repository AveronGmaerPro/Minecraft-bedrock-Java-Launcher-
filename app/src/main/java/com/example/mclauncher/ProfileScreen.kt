package com.mcpemcje.launcher

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PBg = Color(0xFF07070A)
private val PCard = Color(0xFF14141A)
private val POrange = Color(0xFFD97757)
private val POrangeLight = Color(0xFFE9A58B)
private val POrangeDark = Color(0xFFC2603F)
private val PLine = Color(0xFF26262E)
private val PMuted = Color(0xFF9A9AA5)
private val PRound = RoundedCornerShape(12.dp)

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
fun ProfileScreen(
    firstTime: Boolean,
    currentName: String,
    onSaved: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(currentName) }
    val valid = isValidUsername(name)

    if (!firstTime) BackHandler { onBack() }

    Column(
        Modifier.fillMaxSize().background(PBg).systemBarsPadding().padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!firstTime) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
            }
            Text(
                if (firstTime) "Welcome" else "Profile",
                color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(32.dp))

        Column(
            Modifier.fillMaxWidth()
                .background(PCard, PRound)
                .border(1.dp, PLine, PRound)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Person, null, tint = POrange, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(12.dp))
            Text("Local account", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Offline account, internet login nahi chahiye", color = PMuted, fontSize = 12.sp)
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 16) name = it.trim() },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = POrange,
                    unfocusedBorderColor = PLine,
                    focusedLabelColor = POrange,
                    cursorColor = POrange,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (name.isEmpty() || valid) "3 se 16 akshar: letters, numbers, _"
                else "Naam 3 se 16 akshar ka hona chahiye (sirf letters, numbers, _)",
                color = if (name.isEmpty() || valid) PMuted else POrange,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(24.dp))

        Box(
            Modifier.fillMaxWidth().height(54.dp)
                .background(
                    if (valid) Brush.horizontalGradient(listOf(POrangeDark, POrangeLight))
                    else Brush.horizontalGradient(listOf(PCard, PCard)),
                    PRound
                )
                .clickable(enabled = valid) {
                    saveUsername(context, name)
                    onSaved(name)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (firstTime) "Account banao" else "Save",
                color = if (valid) Color.Black else PMuted,
                fontSize = 18.sp, fontWeight = FontWeight.Bold
            )
        }
    }
}
