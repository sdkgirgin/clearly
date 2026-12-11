package com.clearly.cleaner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.nio.file.Files
import java.security.MessageDigest

/** Dahili depolamayı tarar; hiçbir şeyi silmez, yalnızca aday listesi üretir. */
class Scanner(private val root: File) {

    data class Progress(
        val phase: String,
        val scannedFiles: Int,
        val currentPath: String,
        val foundBytes: Long,
    )

    private class Ctx(val onProgress: (Progress) -> Unit) {
        val items = ArrayList<JunkItem>()
        val buckets = HashMap<Long, MutableList<File>>()
        var scanned = 0
        var found = 0L
        private var lastEmit = 0L

        fun emit(phase: String, path: String) {
            val now = System.nanoTime()
            if (now - lastEmit > 80_000_000L) {
                lastEmit = now
                onProgress(Progress(phase, scanned, path, found))
            }
        }
    }

    suspend fun scan(onProgress: (Progress) -> Unit): List<JunkItem> = withContext(Dispatchers.IO) {
        val ctx = Ctx(onProgress)
        walk(root, 0, ctx)
        findDuplicates(ctx)
        ctx.items
    }

    /** true döner: klasör (veya altı) en az bir dosya içeriyor ya da dokunulmamalı. */
    private suspend fun walk(dir: File, depth: Int, ctx: Ctx): Boolean {
        currentCoroutineContext().ensureActive()
        val children = dir.listFiles() ?: return true
        val startIndex = ctx.items.size
        var hasContent = false

        for (child in children) {
            if (child.isDirectory) {
                if (Files.isSymbolicLink(child.toPath())) {
                    hasContent = true
                    continue
                }
                if (depth == 0 && child.name == "Android") {
                    hasContent = true
                    continue
                }
                val junkCategory = junkDirCategory(child.name)
                if (junkCategory != null) {
                    val size = dirSize(child)
                    ctx.items += JunkItem(child.absolutePath, size, junkCategory, isDirectory = true)
                    ctx.found += size
                    hasContent = true
                    continue
                }
                if (walk(child, depth + 1, ctx)) hasContent = true
            } else {
                hasContent = true
                handleFile(child, ctx)
            }
        }

        if (!hasContent && depth > 0) {
            if (depth == 1 && dir.name in PROTECTED) return true
            ctx.items.subList(startIndex, ctx.items.size).clear()
            ctx.items += JunkItem(dir.absolutePath, 0L, Category.EMPTY, isDirectory = true)
            return false
        }
        return hasContent
    }

    private fun handleFile(file: File, ctx: Ctx) {
        ctx.scanned++
        val size = file.length()
        val name = file.name
        val ext = file.extension.lowercase()
        val category = when {
            name.startsWith(".thumbdata") -> Category.THUMBS
            ext in TEMP_EXT -> Category.TEMP
            ext in LOG_EXT -> Category.LOGS
            ext == "apk" -> Category.APKS
            else -> null
        }
        if (category != null) {
            ctx.items += JunkItem(file.absolutePath, size, category)
            ctx.found += size
        } else {
            if (size >= LARGE_BYTES) {
                ctx.items += JunkItem(file.absolutePath, size, Category.LARGE)
            }
            if (size >= MIN_DUP_BYTES) {
                ctx.buckets.getOrPut(size) { mutableListOf() }.add(file)
            }
        }
        ctx.emit("Dosyalar taranıyor", file.parent ?: "")
    }

    private suspend fun findDuplicates(ctx: Ctx) {
        val dupPaths = HashSet<String>()
        for (group in ctx.buckets.values) {
            if (group.size < 2) continue
            currentCoroutineContext().ensureActive()
            ctx.emit("Kopyalar karşılaştırılıyor", group.first().parent ?: "")

            val byHead = group.groupBy { hashFile(it, HEAD_BYTES) }
            for ((headKey, headGroup) in byHead) {
                if (headKey == null || headGroup.size < 2) continue
                val byFull = headGroup.groupBy { hashFile(it, Long.MAX_VALUE) }
                for ((fullKey, same) in byFull) {
                    if (fullKey == null || same.size < 2) continue
                    val sorted = same.sortedBy { it.lastModified() }
                    val original = sorted.first()
                    for (copy in sorted.drop(1)) {
                        val size = copy.length()
                        ctx.items += JunkItem(
                            path = copy.absolutePath,
                            sizeBytes = size,
                            category = Category.DUPLICATES,
                            note = "Aynısı: ${original.name}",
                        )
                        ctx.found += size
                        dupPaths += copy.absolutePath
                    }
                }
            }
        }
        // Aynı dosya hem "kopya" hem "büyük" olarak iki kez listelenmesin.
        ctx.items.removeAll { it.category == Category.LARGE && it.path in dupPaths }
    }

    private fun hashFile(file: File, limit: Long): String? = try {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(256 * 1024)
            var remaining = limit
            while (remaining > 0) {
                val n = input.read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
                if (n < 0) break
                md.update(buffer, 0, n)
                remaining -= n
            }
        }
        md.digest().joinToString("") { "%02x".format(it) }
    } catch (e: Exception) {
        null
    }

    private fun dirSize(dir: File): Long =
        dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    private fun junkDirCategory(name: String): Category? {
        val n = name.lowercase()
        return when {
            n in THUMB_DIRS -> Category.THUMBS
            n in TEMP_DIRS -> Category.TEMP
            else -> null
        }
    }

    companion object {
        const val LARGE_BYTES = 100L * 1024 * 1024
        const val MIN_DUP_BYTES = 4L * 1024
        const val HEAD_BYTES = 64L * 1024

        private val TEMP_EXT = setOf("tmp", "temp", "cache", "crdownload")
        private val LOG_EXT = setOf("log", "dmp", "chk")
        private val THUMB_DIRS = setOf(".thumbnails", ".thumbcache")
        private val TEMP_DIRS = setOf(".cache", "cache", ".tmp", "tmp", ".temp", "temp")
        private val PROTECTED = setOf(
            "DCIM", "Download", "Pictures", "Movies", "Music", "Documents", "Alarms",
            "Notifications", "Ringtones", "Podcasts", "Audiobooks", "Recordings", "Screenshots",
        )
    }
}
