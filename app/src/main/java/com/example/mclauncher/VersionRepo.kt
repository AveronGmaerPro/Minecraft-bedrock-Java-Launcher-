package com.mcpemcje.launcher

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

data class McVersion(val id: String, val type: String, val url: String)

private data class DlItem(val url: String, val file: File, val size: Long)

private const val MANIFEST_URL =
    "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json"
private const val ASSET_BASE = "https://resources.download.minecraft.net"

private fun httpGetText(u: String): String {
    val c = URL(u).openConnection() as HttpURLConnection
    c.connectTimeout = 15000
    c.readTimeout = 20000
    try {
        return c.inputStream.bufferedReader().use { it.readText() }
    } finally {
        c.disconnect()
    }
}

suspend fun fetchVersions(): List<McVersion> = withContext(Dispatchers.IO) {
    val root = JSONObject(httpGetText(MANIFEST_URL))
    val arr = root.getJSONArray("versions")
    val out = ArrayList<McVersion>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        out.add(McVersion(o.getString("id"), o.getString("type"), o.getString("url")))
    }
    out
}

fun gameRoot(context: Context): File {
    val base = context.getExternalFilesDir(null) ?: context.filesDir
    return File(base, "game")
}

fun versionDir(context: Context, id: String): File =
    File(gameRoot(context), "versions/$id")

fun isDownloaded(context: Context, id: String): Boolean =
    File(versionDir(context, id), ".complete").exists()

// Library rule check. Android ko hum "linux" ki tarah treat karte hain.
private fun libAllowed(lib: JSONObject): Boolean {
    val rules = lib.optJSONArray("rules") ?: return true
    var allowed = false
    for (i in 0 until rules.length()) {
        val r = rules.getJSONObject(i)
        val os = r.optJSONObject("os")
        val applies = os == null || os.optString("name") == "linux"
        if (applies) allowed = r.getString("action") == "allow"
    }
    return allowed
}

// Ek file download karta hai (3 baar koshish). onBytes me aaye hue bytes batata hai.
private fun downloadFile(url: String, target: File, onBytes: (Long) -> Unit) {
    target.parentFile?.mkdirs()
    var attempt = 0
    while (true) {
        var counted = 0L
        val tmp = File(target.path + ".part")
        try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 15000
            c.readTimeout = 30000
            try {
                c.inputStream.use { input ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            counted += n
                            onBytes(n.toLong())
                        }
                    }
                }
            } finally {
                c.disconnect()
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) throw IOException("file save nahi hui")
            return
        } catch (e: Exception) {
            onBytes(-counted)
            tmp.delete()
            attempt++
            if (attempt >= 3) throw e
        }
    }
}

suspend fun downloadVersion(
    context: Context,
    v: McVersion,
    onProgress: (Float) -> Unit
): File = withContext(Dispatchers.IO) {
    val root = gameRoot(context)
    val vdir = versionDir(context, v.id)
    vdir.mkdirs()

    val metaText = httpGetText(v.url)
    val meta = JSONObject(metaText)
    File(vdir, "${v.id}.json").writeText(metaText)

    val items = LinkedHashMap<String, DlItem>()
    fun add(item: DlItem) {
        items[item.file.path] = item
    }

    // 1. Client jar
    val client = meta.getJSONObject("downloads").getJSONObject("client")
    val jar = File(vdir, "${v.id}.jar")
    add(DlItem(client.getString("url"), jar, client.optLong("size", 0L)))

    // 2. Libraries
    val libs = meta.optJSONArray("libraries")
    if (libs != null) {
        for (i in 0 until libs.length()) {
            val lib = libs.getJSONObject(i)
            if (!libAllowed(lib)) continue
            if (lib.optString("name").contains(":natives-")) continue
            val art = lib.optJSONObject("downloads")?.optJSONObject("artifact") ?: continue
            val path = art.optString("path")
            val url = art.optString("url")
            if (path.isEmpty() || url.isEmpty()) continue
            add(DlItem(url, File(root, "libraries/$path"), art.optLong("size", 0L)))
        }
    }

    // 3. Assets
    val ai = meta.getJSONObject("assetIndex")
    val aiFile = File(root, "assets/indexes/${ai.getString("id")}.json")
    downloadFile(ai.getString("url"), aiFile) { }
    val objects = JSONObject(aiFile.readText()).getJSONObject("objects")
    val keys = objects.keys()
    while (keys.hasNext()) {
        val o = objects.getJSONObject(keys.next())
        val hash = o.getString("hash")
        val head = hash.substring(0, 2)
        add(
            DlItem(
                "$ASSET_BASE/$head/$hash",
                File(root, "assets/objects/$head/$hash"),
                o.optLong("size", 0L)
            )
        )
    }

    // Kitna pehle se maujood hai
    val all = items.values.toList()
    val total = all.sumOf { it.size }
    val done = AtomicLong(0L)
    val lastPct = AtomicInteger(-1)

    fun report() {
        if (total <= 0L) return
        val p = (done.get() * 100 / total).toInt().coerceIn(0, 100)
        if (lastPct.getAndSet(p) != p) onProgress(p / 100f)
    }

    val pending = ArrayList<DlItem>()
    for (it in all) {
        if (it.file.exists() && (it.size <= 0L || it.file.length() == it.size)) {
            done.addAndGet(it.size)
        } else {
            pending.add(it)
        }
    }
    report()

    // Ek saath 8 files
    val gate = Semaphore(8)
    coroutineScope {
        pending.map { item ->
            async {
                gate.withPermit {
                    downloadFile(item.url, item.file) { n ->
                        done.addAndGet(n)
                        report()
                    }
                }
            }
        }.awaitAll()
    }

    File(vdir, ".complete").writeText("ok")
    onProgress(1f)
    jar
}
