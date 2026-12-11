package com.clearly.cleaner.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.clearly.cleaner.Category
import com.clearly.cleaner.JunkItem
import com.clearly.cleaner.Scanner
import com.clearly.cleaner.UiState
import com.clearly.cleaner.formatSize

@Composable
fun ScanningScreen(progress: Scanner.Progress?, onCancel: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "scan")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "angle",
    )
    val track = cs.surfaceVariant
    val accent = cs.primary
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2, stroke / 2)
                drawArc(
                    color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = topLeft, size = arcSize, style = Stroke(width = stroke),
                )
                drawArc(
                    color = accent, startAngle = angle, sweepAngle = 110f, useCenter = false,
                    topLeft = topLeft, size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = accent, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text(
            progress?.phase ?: "Hazırlanıyor…",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "${progress?.scannedFiles ?: 0} dosya incelendi",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant,
        )
        Text(
            "Şu ana kadar bulunan: ${formatSize(progress?.foundBytes ?: 0L)}",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            progress?.currentPath?.removePrefix("/storage/emulated/0") ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(32.dp))
        OutlinedButton(onClick = onCancel) { Text("İptal") }
    }
}

@Composable
fun ResultsScreen(
    state: UiState,
    onBack: () -> Unit,
    onToggleCategory: (Category, Boolean) -> Unit,
    onOpenCategory: (Category) -> Unit,
    onClean: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val groups = remember(state.items) { state.items.groupBy { it.category } }
    val chosen = remember(state.items, state.selected) { state.items.filter { it.path in state.selected } }
    val chosenBytes = chosen.sumOf { it.sizeBytes }
    val totalBytes = remember(state.items) { state.items.sumOf { it.sizeBytes } }
    var confirm by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Tarama sonucu", onBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(HeroGradient).padding(24.dp),
                ) {
                    Text("Taramada bulunan", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        formatSize(totalBytes),
                        color = Color.White,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "${state.items.size} öğe · seçili ${formatSize(chosenBytes)}",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (state.items.isEmpty()) {
                item {
                    Text(
                        "Telefonunuz temiz görünüyor. Temizlenecek bir şey bulunamadı.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                }
            }
            items(Category.entries.filter { groups.containsKey(it) }, key = { it.name }) { cat ->
                CategoryCard(
                    category = cat,
                    list = groups.getValue(cat),
                    selected = state.selected,
                    onToggle = { onToggleCategory(cat, it) },
                    onOpen = { onOpenCategory(cat) },
                )
            }
        }
        Surface(color = cs.surface, shadowElevation = 8.dp) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                GradientButton(
                    text = if (chosen.isEmpty()) "Silinecek öğe seçin" else "Temizle · ${formatSize(chosenBytes)}",
                    icon = Icons.Rounded.DeleteSweep,
                    onClick = { confirm = true },
                    enabled = chosen.isNotEmpty(),
                )
            }
        }
    }

    if (confirm) {
        val risky = chosen.any {
            it.category == Category.DUPLICATES || it.category == Category.LARGE || it.category == Category.APKS
        }
        val extra = if (risky) "\n\nKopya, büyük dosya veya APK seçtiniz; silmeden önce listeyi kontrol ettiğinizden emin olun." else ""
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Kalıcı olarak silinsin mi?") },
            text = { Text("${chosen.size} öğe (${formatSize(chosenBytes)}) silinecek. Bu işlem geri alınamaz.$extra") },
            confirmButton = {
                TextButton(onClick = { confirm = false; onClean() }) { Text("Sil", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Vazgeç") } },
        )
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    list: List<JunkItem>,
    selected: Set<String>,
    onToggle: (Boolean) -> Unit,
    onOpen: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val selCount = list.count { it.path in selected }
    val checkState = when {
        selCount == 0 -> ToggleableState.Off
        selCount == list.size -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }
    SoftCard(onClick = onOpen) {
        Row(
            Modifier.padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(category.icon, cs.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(category.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${list.size} öğe · ${formatSize(list.sumOf { it.sizeBytes })}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.primary,
                )
                Text(category.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                if (!category.selectedByDefault) {
                    Text("Silmeden önce gözden geçirin", style = MaterialTheme.typography.labelSmall, color = WarnColor)
                }
            }
            TriStateCheckbox(state = checkState, onClick = { onToggle(checkState != ToggleableState.On) })
        }
    }
}

@Composable
fun CategoryDetailScreen(
    category: Category,
    list: List<JunkItem>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val allSelected = list.isNotEmpty() && list.all { it.path in selected }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(category.title, onBack)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${list.size} öğe · ${formatSize(list.sumOf { it.sizeBytes })}",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { onSelectAll(!allSelected) }) {
                Text(if (allSelected) "Seçimi kaldır" else "Tümünü seç")
            }
        }
        HorizontalDivider()
        LazyColumn(Modifier.fillMaxSize()) {
            items(list, key = { it.path }) { item ->
                Row(
                    Modifier.fillMaxWidth().clickable { onToggle(item.path) }.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = item.path in selected, onCheckedChange = { onToggle(item.path) })
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text(item.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            item.parentPath.ifEmpty { "Dahili depolama" },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        item.note?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = cs.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Text(
                        if (item.category == Category.EMPTY) "Boş" else formatSize(item.sizeBytes),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun CleaningScreen(done: Int, total: Int) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(72.dp), strokeWidth = 6.dp)
        Spacer(Modifier.height(28.dp))
        Text("Temizleniyor…", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else done.toFloat() / total },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        )
        Spacer(Modifier.height(8.dp))
        Text("$done / $total", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
    }
}

@Composable
fun DoneScreen(state: UiState, onDone: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val outcome = state.outcome
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pop",
    )
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = cs.primary,
            modifier = Modifier.size(104.dp).scale(scale),
        )
        Spacer(Modifier.height(20.dp))
        Text(
            formatSize(outcome?.freedBytes ?: 0L),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
        )
        Text("alan açıldı", style = MaterialTheme.typography.titleMedium, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        val failed = outcome?.failedCount ?: 0
        Text(
            "${outcome?.deletedCount ?: 0} öğe silindi" + if (failed > 0) " · $failed öğe silinemedi" else "",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant,
        )
        Text(
            "Boş alan şimdi: ${formatSize(state.storage.freeBytes)}",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(36.dp))
        GradientButton("Tamam", Icons.Rounded.CheckCircle, onDone)
    }
}
