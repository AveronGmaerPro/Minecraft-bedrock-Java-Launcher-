package com.mcpemcje.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = McTerra,
                    background = McBg,
                    surface = McCard,
                    onSurface = McText,
                    onBackground = McText
                )
            ) {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val ctx = LocalContext.current
    var username by remember { mutableStateOf(loadUsername(ctx)) }
    var tab by remember { mutableStateOf("home") }
    var editProfile by remember { mutableStateOf(false) }
    var isJava by remember { mutableStateOf(true) }
    var version by remember { mutableStateOf("1.12.2") }
    var loader by remember { mutableStateOf("Vanilla") }

    if (username.isEmpty()) {
        ProfileScreen(
            firstTime = true,
            currentName = "",
            onSaved = { username = it },
            onBack = {}
        )
    } else if (editProfile) {
        ProfileScreen(
            firstTime = false,
            currentName = username,
            onSaved = { username = it; editProfile = false },
            onBack = { editProfile = false }
        )
    } else {
        val items: List<Triple<String, String, ImageVector>> = listOf(
            Triple("home", "Home", Icons.Default.Home),
            Triple("modpacks", "Modpacks", Icons.Default.Inventory2),
            Triple("settings", "Settings", Icons.Default.Settings)
        )
        Scaffold(
            containerColor = McBg,
            bottomBar = {
                NavigationBar(containerColor = McCard) {
                    items.forEach { (key, label, icon) ->
                        NavigationBarItem(
                            selected = tab == key,
                            onClick = { tab = key },
                            icon = { Icon(icon, label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = McTerra,
                                selectedTextColor = McTerra,
                                indicatorColor = McCard2,
                                unselectedIconColor = McMuted,
                                unselectedTextColor = McMuted
                            )
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                when (tab) {
                    "home" -> HomeScreen(
                        username = username,
                        isJava = isJava,
                        onMode = { java ->
                            isJava = java
                            loader = if (java) "Vanilla" else "Release"
                        },
                        version = version,
                        onVersion = { version = it },
                        loader = loader,
                        onLoader = { loader = it },
                        onProfile = { editProfile = true }
                    )
                    "modpacks" -> ModpacksScreen()
                    else -> SettingsScreen(
                        username = username,
                        onEditProfile = { editProfile = true },
                        onFactoryReset = {
                            username = ""
                            tab = "home"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun InfoChip(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier.background(McCard, McPill).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = McTerra, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Column {
            Text(label, color = McMuted, fontSize = 10.sp)
            Text(value, color = McText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HomeScreen(
    username: String,
    isJava: Boolean,
    onMode: (Boolean) -> Unit,
    version: String,
    onVersion: (String) -> Unit,
    loader: String,
    onLoader: (String) -> Unit,
    onProfile: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf(0f) }
    var running by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var all by remember { mutableStateOf<List<McVersion>>(emptyList()) }

    val ramMb = remember { savedRamMb(ctx) }
    val javaVer = remember { settingsPrefs(ctx).getString("java_ver", "17") ?: "17" }
    val showSnaps = remember { settingsPrefs(ctx).getBoolean("show_snapshots", false) }
    val loaders = if (isJava) listOf("Vanilla", "Fabric", "Forge") else listOf("Release", "Preview")

    LaunchedEffect(Unit) {
        try {
            all = fetchVersions()
        } catch (e: Exception) {
            msg = "Internet se version list nahi mili"
        }
    }

    val fallback = listOf("1.21.4", "1.20.1", "1.19.4", "1.16.5", "1.12.2")
    val shown = all.filter { it.type == "release" || (showSnaps && it.type == "snapshot") }
    val versionNames = if (shown.isEmpty()) fallback else shown.map { it.id }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Rhythm Launcher",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(10.dp))
            Text(
                if (isJava) "Minecraft Java" else "Minecraft Bedrock",
                color = McText,
                fontSize = 24.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            PixelAvatar(
                Modifier
                    .size(44.dp)
                    .clip(McPill)
                    .border(2.dp, McCard2, McPill)
                    .clickable { onProfile() }
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillChip("Java", isJava) { onMode(true) }
            PillChip("Bedrock", !isJava) { onMode(false) }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(McCardShape)
        ) {
            LandscapeArt(Modifier.matchParentSize())
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Text(
                    "$loader $version",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (isJava) "Java Edition  •  $username" else "Bedrock Edition  •  $username",
                    color = Color(0xFFE9E3D8),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip(Icons.Default.Memory, "RAM", "%.1f GB".format(ramMb / 1024f), Modifier.weight(1f))
            InfoChip(Icons.Default.Coffee, "Java", javaVer, Modifier.weight(1f))
            InfoChip(Icons.Default.Speed, "Renderer", "Vulkan", Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            loaders.forEach { l -> PillChip(l, l == loader) { onLoader(l) } }
        }

        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .weight(1.4f)
                    .height(56.dp)
                    .clip(McPill)
                    .background(
                        if (running) Brush.horizontalGradient(listOf(McCard2, McCard2))
                        else Brush.horizontalGradient(listOf(McTerraDark, McTerraLight)),
                        McPill
                    )
                    .clickable {
                        if (!running) {
                            scope.launch {
                                running = true
                                progress = 0f
                                try {
                                    if (!isJava) {
                                        msg = "Bedrock Mojang se download nahi hota. Apna Minecraft chahiye."
                                    } else {
                                        val v = all.firstOrNull { it.id == version }
                                        if (v == null) {
                                            msg = "Version list nahi mili. Internet check kijiye."
                                        } else if (isDownloaded(ctx, v.id)) {
                                            msg = "${v.id} pehle se download hai"
                                        } else {
                                            downloadVersion(ctx, v) { progress = it }
                                            msg = "${v.id} download ho gaya"
                                        }
                                    }
                                } catch (e: Exception) {
                                    msg = "Download fail: ${e.message ?: "error"}"
                                }
                                running = false
                                progress = 0f
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                if (running) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(Brush.horizontalGradient(listOf(McTerraDark, McTerraLight)))
                    )
                }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (running) "${(progress * 100).toInt()}%" else "PLAY",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                }
            }
            Box(Modifier.weight(1f)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(McPill)
                        .background(McCard2, McPill)
                        .clickable { menuOpen = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(version, color = McText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Icon(Icons.Default.ArrowDropDown, null, tint = McTerra)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    versionNames.forEach { v ->
                        DropdownMenuItem(
                            text = { Text(v, color = McText) },
                            onClick = { onVersion(v); menuOpen = false }
                        )
                    }
                }
            }
        }

        if (msg.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(msg, color = McTerra, fontSize = 12.sp)
        }
    }
}

data class Pack(val name: String, val desc: String, val color: Color)

@Composable
fun ModpacksScreen() {
    val packs = remember {
        listOf(
            Pack("Reclamation", "Survival modpack, naye adventures", Color(0xFF4F7A55)),
            Pack("Create Performance", "Create mod + FPS boost", Color(0xFF1F2A33)),
            Pack("Fabulously Optimized", "Kam RAM, zyada FPS", Color(0xFF8A5A2B)),
            Pack("Better MC", "Vanilla+ experience", Color(0xFF5B4B8A)),
            Pack("Simply Optimized", "Low-end phones ke liye", Color(0xFF2F6F73))
        )
    }
    val installed = remember { mutableStateMapOf<String, Boolean>() }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val small = RoundedCornerShape(14.dp)

    val shown = packs.filter { p ->
        p.name.contains(query, ignoreCase = true) && when (filter) {
            "Installed" -> installed[p.name] == true
            "Explore" -> installed[p.name] != true
            else -> true
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(
            "Modpacks",
            color = McText,
            fontSize = 28.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = McPill,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = McCard,
                unfocusedContainerColor = McCard,
                focusedBorderColor = McTerra,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = McText,
                unfocusedTextColor = McText,
                cursorColor = McTerra,
                focusedPlaceholderColor = McMuted,
                unfocusedPlaceholderColor = McMuted,
                focusedLeadingIconColor = McMuted,
                unfocusedLeadingIconColor = McMuted
            )
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Installed", "Explore").forEach { f ->
                PillChip(f, f == filter) { filter = f }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(shown) { p ->
                val isInstalled = installed[p.name] == true
                Column(
                    Modifier.fillMaxWidth().background(McCard, McCardShape).padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(60.dp).clip(small).background(p.color, small),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                p.name.take(1),
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(p.name, color = McText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(p.desc, color = McMuted, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(McPill)
                            .background(if (isInstalled) McCard2 else McTerra, McPill)
                            .clickable { installed[p.name] = !isInstalled },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isInstalled) "Installed ✓" else "Install",
                            color = if (isInstalled) McText else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
