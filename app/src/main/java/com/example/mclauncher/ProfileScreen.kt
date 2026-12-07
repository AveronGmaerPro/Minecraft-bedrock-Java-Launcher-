package com.mcpemcje.launcher

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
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

    Column(Modifier.fillMaxSize().background(McBg).systemBarsPadding().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!firstTime) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = McText)
                }
                Spacer(Modifier.width(8.dp))
            }
            Text(
                if (firstTime) "Welcome" else "Profile",
                color = McText,
                fontSize = 28.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(28.dp))

        Column(
            Modifier.fillMaxWidth().background(McCard, McCardShape).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Person, null, tint = McTerra, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(10.dp))
            Text("Local account", color = McText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Offline account, internet login nahi chahiye", color = McMuted, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 16) name = it.trim() },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = McTerra,
                    unfocusedBorderColor = McMuted,
                    focusedLabelColor = McTerra,
                    unfocusedLabelColor = McMuted,
                    cursorColor = McTerra,
                    focusedTextColor = McText,
                    unfocusedTextColor = McText
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (name.isEmpty() || valid) "3 se 16 akshar: letters, numbers, _"
                else "Naam 3 se 16 akshar ka hona chahiye (sirf letters, numbers, _)",
                color = if (name.isEmpty() || valid) McMuted else McTerra,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(24.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(McPill)
                .background(if (valid) McTerra else McCard2, McPill)
                .clickable(enabled = valid) {
                    saveUsername(context, name)
                    onSaved(name)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (firstTime) "Account banao" else "Save",
                color = if (valid) Color.White else McMuted,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
