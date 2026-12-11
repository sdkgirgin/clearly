package com.clearly.cleaner

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val selectedByDefault: Boolean,
) {
    TEMP("Geçici dosyalar", "Uygulamaların geride bıraktığı .tmp, önbellek klasörleri ve yarım indirmeler", Icons.Rounded.CleaningServices, true),
    LOGS("Günlük (log) dosyaları", ".log, .dmp ve hata döküm dosyaları", Icons.Rounded.Description, true),
    THUMBS("Küçük resim önbelleği", "Galeri tarafından üretilen .thumbnails klasörleri", Icons.Rounded.Image, true),
    EMPTY("Boş klasörler", "İçinde hiçbir dosya olmayan klasörler", Icons.Rounded.FolderOpen, true),
    APKS("Kurulum dosyaları", ".apk dosyaları — zaten kurduysanız gereksizdir", Icons.Rounded.Android, false),
    DUPLICATES("Kopya dosyalar", "Birebir aynı içeriğe sahip dosyaların fazla kopyaları", Icons.Rounded.ContentCopy, false),
    LARGE("Büyük dosyalar", "100 MB üzeri dosyalar — tek tek gözden geçirin", Icons.Rounded.Storage, false),
}

data class JunkItem(
    val path: String,
    val sizeBytes: Long,
    val category: Category,
    val isDirectory: Boolean = false,
    val note: String? = null,
) {
    val name: String get() = path.substringAfterLast('/')
    private val displayPath: String get() = path.removePrefix("/storage/emulated/0/")
    val parentPath: String get() = displayPath.substringBeforeLast('/', "")
}

data class StorageInfo(val totalBytes: Long, val freeBytes: Long) {
    val usedBytes: Long get() = totalBytes - freeBytes
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
}

data class RamInfo(val totalBytes: Long, val availableBytes: Long) {
    val usedBytes: Long get() = totalBytes - availableBytes
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
}

data class AppCacheInfo(
    val packageName: String,
    val label: String,
    val cacheBytes: Long,
    val totalBytes: Long,
)
