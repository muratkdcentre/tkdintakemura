package com.wiracaks.tkdintake.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiracaks.tkdintake.domain.NutritionCalculator
import com.wiracaks.tkdintake.model.WeighBasis
import com.wiracaks.tkdintake.ui.IntakeUiState
import com.wiracaks.tkdintake.ui.IntakeViewModel
import com.wiracaks.tkdintake.ui.components.SportCard
import com.wiracaks.tkdintake.ui.components.sectionTitle
import com.wiracaks.tkdintake.ui.theme.SportAmber
import com.wiracaks.tkdintake.ui.theme.SportBorder
import com.wiracaks.tkdintake.ui.theme.SportCyan
import com.wiracaks.tkdintake.ui.theme.SportEmerald
import com.wiracaks.tkdintake.ui.theme.SportRed
import com.wiracaks.tkdintake.ui.theme.SportSurface
import com.wiracaks.tkdintake.ui.theme.SportSurfaceVariant
import com.wiracaks.tkdintake.ui.theme.TextPrimary
import com.wiracaks.tkdintake.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    state: IntakeUiState,
    vm: IntakeViewModel
) {
    val s = state.settings
    var athleteName by remember(s) { mutableStateOf(s.athleteName) }
    var athleteId by remember(s) { mutableStateOf(s.athleteId) }
    var divisionLabel by remember(s) { mutableStateOf(s.divisionLabel) }
    var classLimit by remember(s) { mutableStateOf(NutritionCalculator.formatKg(s.weightClassLimitKg)) }
    var defaultPhase by remember(s) { mutableStateOf(s.defaultPeriodizationHint) }

    var riceTarget by remember(s) { mutableStateOf(s.riceTargetG.toString()) }
    var proteinTarget by remember(s) { mutableStateOf(s.proteinTargetG.toString()) }
    var fatTarget by remember(s) { mutableStateOf(s.fatTargetG.toString()) }
    var veggiesTarget by remember(s) { mutableStateOf(s.veggiesTargetG.toString()) }
    var waterTarget by remember(s) { mutableStateOf(s.waterTargetMl.toString()) }

    var minHardW by remember(s) { mutableStateOf(NutritionCalculator.formatKg(s.minWeightHardKg)) }
    var maxHardW by remember(s) { mutableStateOf(NutritionCalculator.formatKg(s.maxWeightHardKg)) }
    var maxJump by remember(s) { mutableStateOf(NutritionCalculator.formatKg(s.maxDailyJumpKg)) }

    var riceKcal by remember(s) { mutableStateOf(s.riceKcalPerG.toString()) }
    var proteinKcal by remember(s) { mutableStateOf(s.proteinKcalPerG.toString()) }
    var kopiKcal by remember(s) { mutableStateOf(s.kopiGulaArenKcalPerCup.toString()) }
    var kopiSugar by remember(s) { mutableStateOf(s.kopiGulaArenSugarGPerCup.toString()) }
    var esTehKcal by remember(s) { mutableStateOf(s.esTehKcalPerCup.toString()) }
    var esTehSugar by remember(s) { mutableStateOf(s.esTehSugarGPerCup.toString()) }

    var pendingBasis by remember { mutableStateOf<WeighBasis?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    pendingBasis?.let { targetBasis ->
        AlertDialog(
            onDismissRequest = { pendingBasis = null },
            containerColor = SportSurface,
            title = { Text("Ubah Basis Timbangan?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Mengubah kunci basis timbangan ke ${targetBasis.label}. Pastikan angka target gramasi & kalibrasi kalori/g sesuai basis tersebut agar tidak tercampur mentah vs matang.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.toggleWeighBasisLock(targetBasis)
                        pendingBasis = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SportAmber, contentColor = Color(0xFF1F1600))
                ) { Text("Kunci ke ${targetBasis.label}", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingBasis = null }) { Text("Batal", color = TextSecondary) }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = SportSurface,
            title = { Text("Hapus Semua Riwayat?", color = SportRed, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Seluruh ${state.history.size} log lokal di SQLite akan dihapus permanen. Sebaiknya Backup JSON dulu di tab Riwayat.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.clearAllData()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = SportRed)
                ) { Text("Ya, Hapus Semua", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Batal", color = TextSecondary) }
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
        // Basis Timbangan Lock
        item {
            SportCard(borderColor = SportAmber.copy(alpha = 0.6f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = SportAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    sectionTitle("Kunci Basis Timbangan", SportAmber)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Dipakai untuk mencegah pencampuran gramasi nasi/ayam matang dan mentah.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WeighBasis.entries.forEach { basis ->
                        val selected = s.weighBasis == basis
                        FilterChip(
                            selected = selected,
                            onClick = { if (!selected) pendingBasis = basis },
                            label = { Text(basis.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SportAmber.copy(alpha = 0.2f),
                                selectedLabelColor = SportAmber,
                                containerColor = SportSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        // Profil Atlet
        item {
            SportCard {
                sectionTitle("Profil Atlet")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Nama", athleteName, { athleteName = it }, Modifier.weight(1f))
                    SettingsField("Athlete ID", athleteId, { athleteId = it }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Kelas / Divisi", divisionLabel, { divisionLabel = it }, Modifier.weight(1f))
                    SettingsField("Batas Kelas (kg)", classLimit, { classLimit = it }, Modifier.weight(1f), KeyboardType.Decimal)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SettingsField("Default Periode", defaultPhase, { defaultPhase = it }, Modifier.fillMaxWidth())
            }
        }

        // Target Harian
        item {
            SportCard {
                sectionTitle("Target Harian (Default Editable)", SportEmerald)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Nasi (g)", riceTarget, { riceTarget = it }, Modifier.weight(1f), KeyboardType.Number)
                    SettingsField("Protein (g)", proteinTarget, { proteinTarget = it }, Modifier.weight(1f), KeyboardType.Number)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Lemak (g)", fatTarget, { fatTarget = it }, Modifier.weight(1f), KeyboardType.Number)
                    SettingsField("Sayur (g)", veggiesTarget, { veggiesTarget = it }, Modifier.weight(1f), KeyboardType.Number)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SettingsField("Air Putih (ml)", waterTarget, { waterTarget = it }, Modifier.fillMaxWidth(), KeyboardType.Number)
            }
        }

        // Validasi Anti-Typo
        item {
            SportCard {
                sectionTitle("Batas Validasi Anti-Typo", SportCyan)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Min Hard (kg)", minHardW, { minHardW = it }, Modifier.weight(1f), KeyboardType.Decimal)
                    SettingsField("Max Hard (kg)", maxHardW, { maxHardW = it }, Modifier.weight(1f), KeyboardType.Decimal)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SettingsField("Warning Lonjakan Harian (kg)", maxJump, { maxJump = it }, Modifier.fillMaxWidth(), KeyboardType.Decimal)
            }
        }

        // Kalibrasi Energi & Gula Cair
        item {
            SportCard {
                sectionTitle("Kalibrasi Energi & Gula Cair", SportAmber)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Nasi kcal/g", riceKcal, { riceKcal = it }, Modifier.weight(1f), KeyboardType.Decimal)
                    SettingsField("Protein kcal/g", proteinKcal, { proteinKcal = it }, Modifier.weight(1f), KeyboardType.Decimal)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Kopi Aren kcal", kopiKcal, { kopiKcal = it }, Modifier.weight(1f), KeyboardType.Number)
                    SettingsField("Kopi Gula (g)", kopiSugar, { kopiSugar = it }, Modifier.weight(1f), KeyboardType.Number)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsField("Es Teh kcal", esTehKcal, { esTehKcal = it }, Modifier.weight(1f), KeyboardType.Number)
                    SettingsField("Es Teh Gula (g)", esTehSugar, { esTehSugar = it }, Modifier.weight(1f), KeyboardType.Number)
                }
            }
        }

        // Save Settings & Danger Zone
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        vm.saveSettings(
                            s.copy(
                                athleteName = athleteName,
                                athleteId = athleteId,
                                divisionLabel = divisionLabel,
                                weightClassLimitKg = NutritionCalculator.parseWeightInput(classLimit) ?: s.weightClassLimitKg,
                                defaultPeriodizationHint = defaultPhase,
                                riceTargetG = riceTarget.toIntOrNull() ?: s.riceTargetG,
                                proteinTargetG = proteinTarget.toIntOrNull() ?: s.proteinTargetG,
                                fatTargetG = fatTarget.toIntOrNull() ?: s.fatTargetG,
                                veggiesTargetG = veggiesTarget.toIntOrNull() ?: s.veggiesTargetG,
                                waterTargetMl = waterTarget.toIntOrNull() ?: s.waterTargetMl,
                                minWeightHardKg = NutritionCalculator.parseWeightInput(minHardW) ?: s.minWeightHardKg,
                                maxWeightHardKg = NutritionCalculator.parseWeightInput(maxHardW) ?: s.maxWeightHardKg,
                                maxDailyJumpKg = NutritionCalculator.parseWeightInput(maxJump) ?: s.maxDailyJumpKg,
                                riceKcalPerG = NutritionCalculator.parseWeightInput(riceKcal) ?: s.riceKcalPerG,
                                proteinKcalPerG = NutritionCalculator.parseWeightInput(proteinKcal) ?: s.proteinKcalPerG,
                                kopiGulaArenKcalPerCup = kopiKcal.toIntOrNull() ?: s.kopiGulaArenKcalPerCup,
                                kopiGulaArenSugarGPerCup = kopiSugar.toIntOrNull() ?: s.kopiGulaArenSugarGPerCup,
                                esTehKcalPerCup = esTehKcal.toIntOrNull() ?: s.esTehKcalPerCup,
                                esTehSugarGPerCup = esTehSugar.toIntOrNull() ?: s.esTehSugarGPerCup
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SportCyan, contentColor = Color(0xFF061317)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Target & Pengaturan", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showClearDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SportRed.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = SportRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Seluruh Riwayat Lokal (${state.history.size})", color = SportRed, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SportCyan,
            unfocusedBorderColor = SportBorder,
            focusedLabelColor = SportCyan,
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        ),
        modifier = modifier
    )
}
