package com.clearly.cleaner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clearly.cleaner.UiState
import com.clearly.cleaner.formatSize
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: UiState,
    onScan: () -> Unit,
    onGrantFiles: () -> Unit,
    onOpenApps: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(CircleShape).background(HeroGradient), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Clearly", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Reklamsız derin temizlik",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        SoftCard {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                StorageGauge(state.storage.usedFraction, diameter = 220.dp) {
                    Text(
                        "%${(state.storage.usedFraction * 100).roundToInt()}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("dolu", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat("Kullanılan", formatSize(state.storage.usedBytes))
                    Stat("Boş", formatSize(state.storage.freeBytes))
                    Stat("Toplam", formatSize(state.storage.totalBytes))
                }
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("RAM", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${formatSize(state.ram.usedBytes)} / ${formatSize(state.ram.totalBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.ram.usedFraction },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = cs.secondary,
                    trackColor = cs.surfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Android RAM'i kendisi yönetir; \"RAM hızlandırıcı\" uygulamaları genellikle işe yaramaz ve pil harcar.",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        if (state.hasFilesAccess) {
            GradientButton("Derin taramayı başlat", Icons.Rounded.CleaningServices, onScan)
        } else {
            SoftCard {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Lock, cs.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Dosya erişimi gerekli", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "Derin tarama için \"tüm dosyalara erişim\" izni gerekir. Dosyalarınız cihazdan çıkmaz: uygulamada internet izni yoktur.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                    Button(
                        onClick = onGrantFiles,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text("İzin ver") }
                }
            }
        }

        SoftCard(onClick = onOpenApps) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Apps, cs.secondary)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Uygulama önbelleği", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Hangi uygulama ne kadar önbellek tutuyor?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }

        SoftCard {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
                IconBadge(Icons.Rounded.Shield, cs.primary)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("İnternet izni yok", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Bu uygulamanın ağ erişimi yoktur: reklam gösteremez, veri toplayamaz, hiçbir şeyi dışarı gönderemez. Silmeden önce her zaman onayınız istenir.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
