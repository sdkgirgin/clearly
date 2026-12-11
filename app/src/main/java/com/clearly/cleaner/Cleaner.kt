package com.clearly.cleaner

import android.content.Context
import android.media.MediaScannerConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

object Cleaner {

    data class Outcome(val freedBytes: Long, val deletedCount: Int, val failedCount: Int)

    suspend fun delete(
        context: Context,
        items: List<JunkItem>,
        onProgress: (done: Int, total: Int) -> Unit,
    ): Outcome = withContext(Dispatchers.IO) {
        var freed = 0L
        var ok = 0
        var failed = 0
        val touched = ArrayList<String>()

        items.forEachIndexed { index, item ->
            ensureActive()
            val file = File(item.path)
            val success = when {
                !file.exists() -> true
                item.category == Category.EMPTY -> deleteEmptyTree(file)
                item.isDirectory -> file.deleteRecursively()
                else -> file.delete()
            }
            if (success) {
                freed += item.sizeBytes
                ok++
                touched += item.path
            } else {
                failed++
            }
            if (index % 20 == 0 || index == items.lastIndex) onProgress(index + 1, items.size)
        }

        // Clearly'ın kendi önbelleğini de boşalt.
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }

        // Galeri / MediaStore kayıtlarını güncelle.
        if (touched.isNotEmpty()) {
            MediaScannerConnection.scanFile(context, touched.toTypedArray(), null, null)
        }
        Outcome(freed, ok, failed)
    }

    /** Yalnızca gerçekten boş klasör ağaçlarını siler; içinde dosya varsa dokunmaz. */
    private fun deleteEmptyTree(dir: File): Boolean {
        var ok = true
        dir.listFiles()?.forEach { child ->
            ok = if (child.isDirectory) deleteEmptyTree(child) && ok else false
        }
        return ok && dir.delete()
    }
}
