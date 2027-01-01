package com.wiracaks.tkdintake.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiracaks.tkdintake.domain.IntakeValidator
import com.wiracaks.tkdintake.domain.NutritionCalculator
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.FlagSeverity
import com.wiracaks.tkdintake.model.SyncStatus
import com.wiracaks.tkdintake.ui.IntakeUiState
import com.wiracaks.tkdintake.ui.IntakeViewModel
import com.wiracaks.tkdintake.ui.components.SportCard
import com.wiracaks.tkdintake.ui.components.StatusBadge
import com.wiracaks.tkdintake.ui.components.sectionTitle
import com.wiracaks.tkdintake.ui.theme.SportAmber
import com.wiracaks.tkdintake.ui.theme.SportBlue
import com.wiracaks.tkdintake.ui.theme.SportBorder
import com.wiracaks.tkdintake.ui.theme.SportCyan
import com.wiracaks.tkdintake.ui.theme.SportEmerald
import com.wiracaks.tkdintake.ui.theme.SportRed
import com.wiracaks.tkdintake.ui.theme.SportSurface
import com.wiracaks.tkdintake.ui.theme.TextMuted
import com.wiracaks.tkdintake.ui.theme.TextPrimary
import com.wiracaks.tkdintake.ui.theme.TextSecondary

@Composable
fun HistoryScreen(
    state: IntakeUiState,
    vm: IntakeViewModel
) {
    var pendingDeleteDate by remember { mutableStateOf<String?>(null) }
    val recent7 = state.history.take(7).reversed()

    pendingDeleteDate?.let { d ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDate = null },
            containerColor = SportSurface,
            title = { Text("Hapus Log $d?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Data tanggal ini akan dihapus permanen dari SQLite lokal.", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteEntry(d)
                        pendingDeleteDate = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = SportRed)
                ) { Text("Hapus", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDate = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SportCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sectionTitle("Ringkasan 7 Log Terakhir")
                    OutlinedButton(
                        onClick = { vm.exportAllHistoryBackup() },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = SportCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Backup JSON", color = SportCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (recent7.isEmpty()) {
                    Text(
                        "Belum ada log tersimpan. Isi log harian lalu tekan Simpan.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    val weights = recent7.mapNotNull { it.morningWeightKg }
                    val avgW = if (weights.isNotEmpty()) weights.average() else null
                    val avgRice = recent7.map { it.riceG }.average().toInt()
                    val avgProt = recent7.map { it.proteinG }.average().toInt()
                    val avgWater = recent7.map { it.waterMl }.average().toInt()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatMini("Rata BB Pagi", avgW?.let { "${NutritionCalculator.formatKg(it)} kg" } ?: "-", SportCyan)
                        StatMini("Nasi", "$avgRice g", SportEmerald)
                        StatMini("Protein", "$avgProt g", SportAmber)
                        StatMini("Air", "$avgWater ml", SportBlue)
                    }

                    if (weights.size >= 2) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Tren BB Pagi (${weights.size} titik)", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        WeightSparkline(
                            weights = weights,
                            targetLimit = state.settings.weightClassLimitKg
                        )
                    }
                }
            }
        }

        if (state.history.isEmpty()) {
            item {
                SportCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Riwayat Kosong", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            "Mode bersih siap dipakai untuk pencatatan harianmu.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(state.history, key = { it.date }) { item ->
                HistoryEntryCard(
                    entry = item,
                    state = state,
                    onOpen = { vm.openDateFromHistory(item.date) },
                    onDelete = { pendingDeleteDate = item.date }
                )
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WeightSparkline(weights: List<Double>, targetLimit: Double) {
    val allVals = weights + targetLimit
    val minV = (allVals.minOrNull() ?: 60.0) - 0.5
    val maxV = (allVals.maxOrNull() ?: 65.0) + 0.5
    val span = (maxV - minV).coerceAtLeast(1.0)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .padding(vertical = 4.dp)
    ) {
        val w = size.width
        val h = size.height

        // Target class limit line
        val targetY = h - ((targetLimit - minV) / span).toFloat() * h
        drawLine(
            color = SportAmber.copy(alpha = 0.5f),
            start = Offset(0f, targetY),
            end = Offset(w, targetY),
            strokeWidth = 2f
        )

        val stepX = if (weights.size > 1) w / (weights.size - 1) else 0f
        val path = Path()
        weights.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = h - ((v - minV) / span).toFloat() * h
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = SportCyan,
            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        weights.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = h - ((v - minV) / span).toFloat() * h
            drawCircle(color = SportSurface, radius = 8f, center = Offset(x, y))
            drawCircle(color = SportEmerald, radius = 5f, center = Offset(x, y))
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Min: ${NutritionCalculator.formatKg(weights.minOrNull() ?: 0.0)} kg", color = TextMuted, fontSize = 10.sp)
        Text("Garis kuning: batas ${NutritionCalculator.formatKg(targetLimit)} kg", color = SportAmber, fontSize = 10.sp)
        Text("Max: ${NutritionCalculator.formatKg(weights.maxOrNull() ?: 0.0)} kg", color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun HistoryEntryCard(
    entry: DailyIntakeEntry,
    state: IntakeUiState,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val sum = NutritionCalculator.calculate(entry, state.settings, null)
    val warnCount = IntakeValidator.validate(entry, state.settings, null)
        .count { it.severity == FlagSeverity.WARNING && it.code != "MISSING_MORNING_WEIGHT" }

    SportCard(
        modifier = Modifier.clickable { onOpen() },
        borderColor = if (warnCount > 0) SportAmber.copy(alpha = 0.55f) else SportBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    entry.date,
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${entry.dayStatus.label} • ${entry.weighBasis.label}",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val syncColor = when (entry.syncStatus) {
                    SyncStatus.SENT -> SportEmerald
                    SyncStatus.SHARED -> SportBlue
                    SyncStatus.DRAFT -> TextSecondary
                }
                StatusBadge(entry.syncStatus.label, syncColor)
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = SportRed.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val mp = entry.morningWeightKg?.let { NutritionCalculator.formatKg(it) } ?: "-"
            val ep = entry.eveningWeightKg?.let { NutritionCalculator.formatKg(it) } ?: "-"
            Text("BB: $mp / $ep kg", color = SportCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("~${sum.estimatedKcal} kcal", color = SportEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Nasi ${entry.riceG}g • Protein ${entry.proteinG}g • Lemak ${entry.fatG}g • Sayur ${entry.veggiesG}g • Air ${entry.waterMl}ml",
            color = TextSecondary,
            fontSize = 11.sp
        )
        if (entry.kopiGulaArenCups > 0 || entry.esTehCups > 0 || entry.quickCarbsG > 0) {
            Text(
                "Kopi ${entry.kopiGulaArenCups} cup • Es teh ${entry.esTehCups} cup • Karbo cepat ${entry.quickCarbsG}g",
                color = SportAmber.copy(alpha = 0.9f),
                fontSize = 11.sp
            )
        }
        if (warnCount > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("⚠ $warnCount peringatan nutrisi/hidrasi", color = SportAmber, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}
