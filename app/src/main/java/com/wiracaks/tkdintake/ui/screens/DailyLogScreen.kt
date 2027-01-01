package com.wiracaks.tkdintake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiracaks.tkdintake.domain.IntakeValidator
import com.wiracaks.tkdintake.domain.NutritionCalculator
import com.wiracaks.tkdintake.model.DayStatus
import com.wiracaks.tkdintake.model.SyncStatus
import com.wiracaks.tkdintake.ui.IntakeUiState
import com.wiracaks.tkdintake.ui.IntakeViewModel
import com.wiracaks.tkdintake.ui.components.CounterRow
import com.wiracaks.tkdintake.ui.components.MacroProgressRow
import com.wiracaks.tkdintake.ui.components.QuickMacroInput
import com.wiracaks.tkdintake.ui.components.SportCard
import com.wiracaks.tkdintake.ui.components.StatusBadge
import com.wiracaks.tkdintake.ui.components.ValidationPanel
import com.wiracaks.tkdintake.ui.components.sectionTitle
import com.wiracaks.tkdintake.ui.theme.SportAmber
import com.wiracaks.tkdintake.ui.theme.SportBlue
import com.wiracaks.tkdintake.ui.theme.SportBorder
import com.wiracaks.tkdintake.ui.theme.SportCyan
import com.wiracaks.tkdintake.ui.theme.SportEmerald
import com.wiracaks.tkdintake.ui.theme.SportPurple
import com.wiracaks.tkdintake.ui.theme.SportRed
import com.wiracaks.tkdintake.ui.theme.SportSurface
import com.wiracaks.tkdintake.ui.theme.SportSurfaceVariant
import com.wiracaks.tkdintake.ui.theme.TextMuted
import com.wiracaks.tkdintake.ui.theme.TextPrimary
import com.wiracaks.tkdintake.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLogScreen(
    state: IntakeUiState,
    vm: IntakeViewModel
) {
    val dateFmt = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale("id", "ID"))
    val isToday = state.selectedDate == LocalDate.now()
    val hasBlock = IntakeValidator.hasBlockingError(state.validationFlags)
    val entry = state.entry
    val s = state.settings
    val sum = state.summary

    if (state.showExportFallbackDialog) {
        AlertDialog(
            onDismissRequest = { vm.dismissExportDialog() },
            containerColor = SportSurface,
            title = {
                Text("SummaryTrain Belum Terpasang", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        "Log sudah aman tersimpan di SQLite lokal. Kamu bisa langsung salin atau bagikan payload JSON v1 untuk diimpor nanti:",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.pendingPayloadJson.take(260) + "...",
                        color = SportCyan,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.sharePendingJson() },
                    colors = ButtonDefaults.buttonColors(containerColor = SportCyan, contentColor = Color(0xFF061317))
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bagikan JSON")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { vm.copyPendingJson() }) {
                        Text("Salin JSON", color = SportEmerald)
                    }
                    TextButton(onClick = { vm.dismissExportDialog() }) {
                        Text("Tutup", color = TextSecondary)
                    }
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
        // 1. Date Header & Status
        item {
            SportCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { vm.shiftDate(-1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Kemarin", tint = SportCyan)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.selectedDate.format(dateFmt),
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isToday) {
                                StatusBadge("HARI INI", SportCyan)
                            }
                            val syncColor = when (entry.syncStatus) {
                                SyncStatus.SENT -> SportEmerald
                                SyncStatus.SHARED -> SportBlue
                                SyncStatus.DRAFT -> if (state.hasUnsavedChanges) SportAmber else TextSecondary
                            }
                            val syncText = if (state.hasUnsavedChanges) "Belum Disimpan" else entry.syncStatus.label
                            StatusBadge(syncText, syncColor)
                        }
                    }
                    IconButton(onClick = { vm.shiftDate(1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Besok", tint = SportCyan)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = entry.weighBasis.badgeText,
                        accent = SportAmber
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = SportAmber, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ubah di tab Target",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // 2. Live Validation Panel (if any block or warning)
        if (state.validationFlags.isNotEmpty()) {
            item { ValidationPanel(state.validationFlags) }
        }

        // 3. Status Harian & Periodisasi
        item {
            SportCard {
                sectionTitle("Status Harian & Fase")
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayStatus.entries.forEach { st ->
                        val selected = entry.dayStatus == st
                        FilterChip(
                            selected = selected,
                            onClick = { vm.updateDayStatus(st) },
                            label = {
                                Text(
                                    st.shortLabel,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (st.isHeavyDay) SportCyan.copy(alpha = 0.22f) else SportEmerald.copy(alpha = 0.2f),
                                selectedLabelColor = if (st.isHeavyDay) SportCyan else SportEmerald,
                                containerColor = SportSurfaceVariant,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SportBorder,
                                selectedBorderColor = if (st.isHeavyDay) SportCyan else SportEmerald
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = entry.periodizationHint,
                    onValueChange = { vm.updatePeriodization(it) },
                    label = { Text("Periode (opsional)", fontSize = 12.sp) },
                    placeholder = { Text("Week 1 - Build - Base Phase", color = TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SportCyan,
                        unfocusedBorderColor = SportBorder,
                        focusedLabelColor = SportCyan,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. Berat Badan Pagi & Sore
        item {
            SportCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonitorWeight, contentDescription = null, tint = SportCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        sectionTitle("Berat Badan (${s.divisionLabel})")
                    }
                    Text(
                        text = "Batas: ${NutritionCalculator.formatKg(s.weightClassLimitKg)} kg",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.morningWeightText,
                        onValueChange = { vm.updateMorningWeight(it) },
                        label = { Text("BB Pagi (kg)", fontSize = 12.sp) },
                        placeholder = { Text("63.4", color = TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SportCyan,
                            unfocusedBorderColor = SportBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.eveningWeightText,
                        onValueChange = { vm.updateEveningWeight(it) },
                        label = { Text("BB Sore (kg)", fontSize = 12.sp) },
                        placeholder = { Text("64.1", color = TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SportEmerald,
                            unfocusedBorderColor = SportBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val overText = sum.overnightDeltaKg?.let { NutritionCalculator.formatSignedKg(it) } ?: "-"
                    val prevText = state.prevMorningWeightKg?.let { "${NutritionCalculator.formatKg(it)} kg" } ?: "-"
                    Text("Δ Kemarin ($prevText): $overText", color = TextSecondary, fontSize = 11.sp)
                    val intraText = sum.intradayDeltaKg?.let { NutritionCalculator.formatSignedKg(it) } ?: "-"
                    Text("Δ Pagi→Sore: $intraText", color = SportCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 5. Ringkasan Progress Harian & Estimasi Energi
        item {
            SportCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sectionTitle("Ringkasan Target", SportEmerald)
                    Text(
                        text = "~${sum.estimatedKcal} kcal",
                        color = SportEmerald,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                MacroProgressRow("Nasi", entry.riceG, s.riceTargetG, "g", SportCyan)
                Spacer(modifier = Modifier.height(8.dp))
                MacroProgressRow("Protein", entry.proteinG, s.proteinTargetG, "g", SportEmerald)
                Spacer(modifier = Modifier.height(8.dp))
                MacroProgressRow("Lemak", entry.fatG, s.fatTargetG, "g", SportAmber)
                Spacer(modifier = Modifier.height(8.dp))
                MacroProgressRow("Sayur", entry.veggiesG, s.veggiesTargetG, "g", SportPurple)
                Spacer(modifier = Modifier.height(8.dp))
                MacroProgressRow("Air Putih", entry.waterMl, s.waterTargetMl, "ml", SportBlue)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { vm.copyFromPreviousDay() },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SportBorder),
                        modifier = Modifier.weight(1f).height(36.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Salin Kemarin", color = TextSecondary, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { vm.fillTargetsShortcut() },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SportCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).height(36.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Isi Sesuai Target", color = SportCyan, fontSize = 11.sp)
                    }
                }
            }
        }

        // 6. Input Gramasi Utama (dengan shortcut cepat)
        item {
            SportCard {
                sectionTitle("Gramasi Utama (${entry.weighBasis.label})")
                Spacer(modifier = Modifier.height(12.dp))
                QuickMacroInput(
                    label = "Nasi Putih",
                    value = entry.riceG,
                    unit = "g",
                    target = s.riceTargetG,
                    accent = SportCyan,
                    chips = listOf(50, 100, 150, 200, -50),
                    onValueChange = { vm.updateRice(it) },
                    onDelta = { vm.addRice(it) }
                )
                HorizontalDivider(color = SportBorder, modifier = Modifier.padding(vertical = 12.dp))
                QuickMacroInput(
                    label = "Protein (Ayam / Putih Telur)",
                    value = entry.proteinG,
                    unit = "g",
                    target = s.proteinTargetG,
                    accent = SportEmerald,
                    chips = listOf(50, 100, 150, -50),
                    onValueChange = { vm.updateProtein(it) },
                    onDelta = { vm.addProtein(it) }
                )
                HorizontalDivider(color = SportBorder, modifier = Modifier.padding(vertical = 12.dp))
                QuickMacroInput(
                    label = "Lemak / Minyak",
                    value = entry.fatG,
                    unit = "g",
                    target = s.fatTargetG,
                    accent = SportAmber,
                    chips = listOf(5, 10, 15, -5),
                    onValueChange = { vm.updateFat(it) },
                    onDelta = { vm.addFat(it) }
                )
                HorizontalDivider(color = SportBorder, modifier = Modifier.padding(vertical = 12.dp))
                QuickMacroInput(
                    label = "Sayur",
                    value = entry.veggiesG,
                    unit = "g",
                    target = s.veggiesTargetG,
                    accent = SportPurple,
                    chips = listOf(50, 100, -50),
                    onValueChange = { vm.updateVeggies(it) },
                    onDelta = { vm.addVeggies(it) }
                )
            }
        }

        // 7. Cairan, Kopi Gula Aren, Karbo Cepat & Elektrolit
        item {
            SportCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = SportAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    sectionTitle("Hidrasi & Karbo Cepat", SportBlue)
                }
                Spacer(modifier = Modifier.height(10.dp))
                QuickMacroInput(
                    label = "Air Putih",
                    value = entry.waterMl,
                    unit = "ml",
                    target = s.waterTargetMl,
                    accent = SportBlue,
                    chips = listOf(250, 500, 600, 1000, -250),
                    onValueChange = { vm.updateWater(it) },
                    onDelta = { vm.addWater(it) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                CounterRow(
                    title = "Kopi Gula Aren",
                    subtitle = "~${s.kopiGulaArenSugarGPerCup} g gula / ${s.kopiGulaArenKcalPerCup} kcal per cup",
                    count = entry.kopiGulaArenCups,
                    unitLabel = "cup",
                    accent = SportAmber,
                    onDecrement = { vm.addKopiCups(-1) },
                    onIncrement = { vm.addKopiCups(1) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CounterRow(
                    title = "Es Teh Manis",
                    subtitle = "~${s.esTehSugarGPerCup} g gula / ${s.esTehKcalPerCup} kcal per cup",
                    count = entry.esTehCups,
                    unitLabel = "cup",
                    accent = SportAmber,
                    onDecrement = { vm.addEsTehCups(-1) },
                    onIncrement = { vm.addEsTehCups(1) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CounterRow(
                    title = "Elektrolit / Isotonik",
                    subtitle = "Sachet atau botol elektrolit",
                    count = entry.electrolyteServings,
                    unitLabel = "srv",
                    accent = SportCyan,
                    onDecrement = { vm.addElectrolytes(-1) },
                    onIncrement = { vm.addElectrolytes(1) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Karbo Cepat (Pre/Intra/Post Latihan)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = if (entry.quickCarbsG == 0) "" else entry.quickCarbsG.toString(),
                        onValueChange = { vm.updateQuickCarbs(it) },
                        label = { Text("Gram", fontSize = 11.sp) },
                        suffix = { Text("g", color = TextSecondary, fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.38f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SportAmber,
                            unfocusedBorderColor = SportBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = entry.quickCarbsNote,
                        onValueChange = { vm.updateQuickCarbsNote(it) },
                        label = { Text("Sumber (mis. Madu, Pisang)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(0.62f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SportAmber,
                            unfocusedBorderColor = SportBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple("+Madu 17g", 17, "Madu"),
                        Triple("+Pisang 27g", 27, "Pisang"),
                        Triple("+10g", 10, null)
                    ).forEach { (lbl, amt, tag) ->
                        OutlinedButton(
                            onClick = { vm.addQuickCarbs(amt, tag) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SportAmber.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(lbl, color = SportAmber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Total gula cair (kopi + es teh): ~${sum.liquidSugarG} g",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // 8. Catatan Harian
        item {
            SportCard {
                sectionTitle("Catatan Singkat", TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = entry.notes,
                    onValueChange = { vm.updateNotes(it) },
                    placeholder = { Text("Mis. kaki terasa enteng, tidur kurang, lapar malam...", color = TextMuted, fontSize = 12.sp) },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SportCyan,
                        unfocusedBorderColor = SportBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 9. Tombol Aksi Utama
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.saveCurrentEntry() },
                    enabled = !hasBlock,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SportEmerald,
                        contentColor = Color(0xFF041A0F),
                        disabledContainerColor = SportSurfaceVariant,
                        disabledContentColor = SportRed
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(
                        if (hasBlock) Icons.Rounded.Lock else Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (hasBlock) "Perbaiki Error Merah Untuk Simpan" else "Simpan Log Lokal (SQLite)",
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { vm.prepareAndSendToSummary() },
                    enabled = !hasBlock,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SportCyan,
                        contentColor = Color(0xFF061317),
                        disabledContainerColor = SportSurfaceVariant,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload To Summary (JSON v1)", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { vm.copyBriefToClipboard() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = SportSurfaceVariant,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin Brief", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    FilledTonalButton(
                        onClick = { vm.shareBrief() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = SportSurfaceVariant,
                            contentColor = SportCyan
                        ),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Brief", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (state.lastSavedExists && !state.hasUnsavedChanges && !hasBlock) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SportEmerald, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Data ${entry.date} sinkron dengan penyimpanan lokal.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
