package com.wiracaks.tkdintake.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.wiracaks.tkdintake.data.IntakeRepository
import com.wiracaks.tkdintake.domain.IntakeValidator
import com.wiracaks.tkdintake.domain.NutritionCalculator
import com.wiracaks.tkdintake.domain.SummaryContract
import com.wiracaks.tkdintake.model.AppTab
import com.wiracaks.tkdintake.model.AthleteSettings
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.DayStatus
import com.wiracaks.tkdintake.model.NutritionSummary
import com.wiracaks.tkdintake.model.SyncStatus
import com.wiracaks.tkdintake.model.ValidationFlag
import com.wiracaks.tkdintake.model.WeighBasis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class IntakeUiState(
    val activeTab: AppTab = AppTab.LOG,
    val selectedDate: LocalDate = LocalDate.now(),
    val entry: DailyIntakeEntry = DailyIntakeEntry(),
    val morningWeightText: String = "",
    val eveningWeightText: String = "",
    val prevMorningWeightKg: Double? = null,
    val settings: AthleteSettings = AthleteSettings(),
    val summary: NutritionSummary = NutritionSummary(0, 0, 0f, 0f, 0f, 0f, 0f, null, null),
    val validationFlags: List<ValidationFlag> = emptyList(),
    val history: List<DailyIntakeEntry> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val lastSavedExists: Boolean = false,
    val showExportFallbackDialog: Boolean = false,
    val pendingPayloadJson: String = "",
    val toastMessage: String? = null
)

class IntakeViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = IntakeRepository(application)
    private val _uiState = MutableStateFlow(IntakeUiState())
    val uiState: StateFlow<IntakeUiState> = _uiState.asStateFlow()

    init {
        val settings = repo.loadSettings()
        val history = repo.getAllEntries()
        _uiState.update { it.copy(settings = settings, history = history) }
        loadDate(LocalDate.now())
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == AppTab.HISTORY) refreshHistory()
    }

    fun shiftDate(days: Long) {
        loadDate(_uiState.value.selectedDate.plusDays(days))
    }

    fun openDateFromHistory(dateStr: String) {
        runCatching { LocalDate.parse(dateStr) }.getOrNull()?.let { parsed ->
            loadDate(parsed)
            _uiState.update { it.copy(activeTab = AppTab.LOG) }
        }
    }

    fun loadDate(date: LocalDate) {
        val dateStr = date.toString()
        val settings = _uiState.value.settings
        val saved = repo.getEntry(dateStr)
        val prevMorning = repo.getPrevMorningWeight(dateStr)
        val entry = saved ?: DailyIntakeEntry(
            date = dateStr,
            dayStatus = DayStatus.TRAINING_LIGHT,
            periodizationHint = settings.defaultPeriodizationHint,
            weighBasis = settings.weighBasis
        )
        val morningText = entry.morningWeightKg?.let { NutritionCalculator.formatKg(it) } ?: ""
        val eveningText = entry.eveningWeightKg?.let { NutritionCalculator.formatKg(it) } ?: ""
        applyComputedState(
            selectedDate = date,
            entry = entry,
            morningText = morningText,
            eveningText = eveningText,
            prevMorning = prevMorning,
            settings = settings,
            unsaved = false,
            existsInDb = saved != null
        )
    }

    private fun applyComputedState(
        selectedDate: LocalDate = _uiState.value.selectedDate,
        entry: DailyIntakeEntry,
        morningText: String = _uiState.value.morningWeightText,
        eveningText: String = _uiState.value.eveningWeightText,
        prevMorning: Double? = _uiState.value.prevMorningWeightKg,
        settings: AthleteSettings = _uiState.value.settings,
        unsaved: Boolean = true,
        existsInDb: Boolean = _uiState.value.lastSavedExists
    ) {
        val summary = NutritionCalculator.calculate(entry, settings, prevMorning)
        val flags = IntakeValidator.validate(entry, settings, prevMorning, morningText, eveningText)
        _uiState.update {
            it.copy(
                selectedDate = selectedDate,
                entry = entry,
                morningWeightText = morningText,
                eveningWeightText = eveningText,
                prevMorningWeightKg = prevMorning,
                settings = settings,
                summary = summary,
                validationFlags = flags,
                hasUnsavedChanges = unsaved,
                lastSavedExists = existsInDb
            )
        }
    }

    fun updateDayStatus(status: DayStatus) {
        applyComputedState(entry = _uiState.value.entry.copy(dayStatus = status))
    }

    fun updatePeriodization(text: String) {
        applyComputedState(entry = _uiState.value.entry.copy(periodizationHint = text))
    }

    fun updateMorningWeight(raw: String) {
        val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }
        val parsed = NutritionCalculator.parseWeightInput(filtered)
        applyComputedState(
            entry = _uiState.value.entry.copy(morningWeightKg = parsed),
            morningText = filtered
        )
    }

    fun updateEveningWeight(raw: String) {
        val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }
        val parsed = NutritionCalculator.parseWeightInput(filtered)
        applyComputedState(
            entry = _uiState.value.entry.copy(eveningWeightKg = parsed),
            eveningText = filtered
        )
    }

    fun updateRice(raw: String) {
        val v = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
        applyComputedState(entry = _uiState.value.entry.copy(riceG = v.coerceAtMost(99999)))
    }

    fun addRice(delta: Int) {
        val next = (_uiState.value.entry.riceG + delta).coerceAtLeast(0)
        applyComputedState(entry = _uiState.value.entry.copy(riceG = next))
    }

    fun updateProtein(raw: String) {
        val v = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
        applyComputedState(entry = _uiState.value.entry.copy(proteinG = v.coerceAtMost(99999)))
    }

    fun addProtein(delta: Int) {
        val next = (_uiState.value.entry.proteinG + delta).coerceAtLeast(0)
        applyComputedState(entry = _uiState.value.entry.copy(proteinG = next))
    }

    fun updateFat(raw: String) {
        val v = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
        applyComputedState(entry = _uiState.value.entry.copy(fatG = v.coerceAtMost(9999)))
    }

    fun addFat(delta: Int) {
        val next = (_uiState.value.entry.fatG + delta).coerceAtLeast(0)
        applyComputedState(entry = _uiState.value.entry.copy(fatG = next))
    }

    fun updateVeggies(raw: String) {
        val v = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
        applyComputedState(entry = _uiState.value.entry.copy(veggiesG = v.coerceAtMost(99999)))
    }

    fun addVeggies(delta: Int) {
        val next = (_uiState.value.entry.veggiesG + delta).coerceAtLeast(0)
        applyComputedState(entry = _uiState.value.entry.copy(veggiesG = next))
    }

    fun updateWater(raw: String) {
        val v = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
        applyComputedState(entry = _uiState.value.entry.copy(waterMl = v.coerceAtMost(99999)))
    }

    fun addWater(delta: Int) {
        val next = (_uiState.value.entry.waterMl + delta).coerceAtLeast(0)
        applyComputedState(entry = _uiState.value.entry.copy(waterMl = next))
    }

    fun addKopiCups(delta: Int) {
        val next = (_uiState.value.entry.kopiGulaArenCups + delta).coerceIn(0, 20)
        applyComputedState(entry = _uiState.value.entry.copy(kopiGulaArenCups = next))
    }

    fun addEsTehCups(delta: Int) {
        val next = (_uiState.value.entry.esTehCups + delta).coerceIn(0, 20)
        applyComputedState(entry = _uiState.value.entry.copy(esTehCups = next))
    }

    fun addElectrolytes(delta: Int) {
        val next = (_uiState.value.entry.electrolyteServings + delta).coerceIn(0, 15)
        applyComputedState(entry = _uiState.value.entry.copy(electrolyteServings = next))
    }

    fun updateQuickCarbs(raw: String) {
        val v = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
        applyComputedState(entry = _uiState.value.entry.copy(quickCarbsG = v.coerceAtMost(9999)))
    }

    fun addQuickCarbs(delta: Int, tag: String? = null) {
        val curr = _uiState.value.entry
        val nextG = (curr.quickCarbsG + delta).coerceAtLeast(0)
        val nextNote = if (tag != null && !curr.quickCarbsNote.contains(tag, ignoreCase = true)) {
            if (curr.quickCarbsNote.isBlank()) tag else "${curr.quickCarbsNote}, $tag"
        } else curr.quickCarbsNote
        applyComputedState(entry = curr.copy(quickCarbsG = nextG, quickCarbsNote = nextNote))
    }

    fun updateQuickCarbsNote(note: String) {
        applyComputedState(entry = _uiState.value.entry.copy(quickCarbsNote = note))
    }

    fun updateNotes(note: String) {
        applyComputedState(entry = _uiState.value.entry.copy(notes = note))
    }

    fun fillTargetsShortcut() {
        val s = _uiState.value.settings
        val curr = _uiState.value.entry
        applyComputedState(
            entry = curr.copy(
                riceG = s.riceTargetG,
                proteinG = s.proteinTargetG,
                fatG = s.fatTargetG,
                veggiesG = s.veggiesTargetG,
                waterMl = s.waterTargetMl
            )
        )
        postToast("Target harian diisikan ke form.")
    }

    fun copyFromPreviousDay() {
        val prev = repo.getPrevEntry(_uiState.value.entry.date)
        if (prev == null) {
            postToast("Belum ada log sebelumnya untuk disalin.")
            return
        }
        val curr = _uiState.value.entry
        applyComputedState(
            entry = curr.copy(
                dayStatus = prev.dayStatus,
                riceG = prev.riceG,
                proteinG = prev.proteinG,
                fatG = prev.fatG,
                veggiesG = prev.veggiesG,
                waterMl = prev.waterMl,
                kopiGulaArenCups = prev.kopiGulaArenCups,
                esTehCups = prev.esTehCups,
                quickCarbsG = prev.quickCarbsG,
                quickCarbsNote = prev.quickCarbsNote,
                electrolyteServings = prev.electrolyteServings
            )
        )
        postToast("Asupan disalin dari ${prev.date} (berat badan tidak disalin).")
    }

    fun saveCurrentEntry(): Boolean {
        val state = _uiState.value
        if (IntakeValidator.hasBlockingError(state.validationFlags)) {
            postToast("Gagal simpan: perbaiki error merah terlebih dahulu.")
            return false
        }
        repo.saveEntry(state.entry)
        val refreshedHistory = repo.getAllEntries()
        _uiState.update {
            it.copy(
                hasUnsavedChanges = false,
                lastSavedExists = true,
                history = refreshedHistory,
                toastMessage = "Log ${state.entry.date} tersimpan lokal."
            )
        }
        return true
    }

    fun prepareAndSendToSummary() {
        if (!saveCurrentEntry()) return
        val state = _uiState.value
        val payload = SummaryContract.buildPayloadJson(
            entry = state.entry,
            settings = state.settings,
            previousMorningWeightKg = state.prevMorningWeightKg,
            summary = state.summary,
            flags = state.validationFlags
        )
        val sent = SummaryContract.sendToSummaryTrain(
            context = getApplication(),
            entryDate = state.entry.date,
            payloadJson = payload
        )
        if (sent) {
            repo.markSyncStatus(state.entry.date, SyncStatus.SENT)
            val updated = state.entry.copy(syncStatus = SyncStatus.SENT)
            _uiState.update {
                it.copy(
                    entry = updated,
                    history = repo.getAllEntries(),
                    toastMessage = "Payload JSON v1 dikirim ke SummaryTrain."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    showExportFallbackDialog = true,
                    pendingPayloadJson = payload
                )
            }
        }
    }

    fun markSharedExternally() {
        val date = _uiState.value.entry.date
        repo.markSyncStatus(date, SyncStatus.SHARED)
        _uiState.update {
            it.copy(
                entry = it.entry.copy(syncStatus = SyncStatus.SHARED),
                history = repo.getAllEntries(),
                showExportFallbackDialog = false,
                toastMessage = "Status diubah ke Diekspor."
            )
        }
    }

    fun dismissExportDialog() {
        _uiState.update { it.copy(showExportFallbackDialog = false) }
    }

    fun copyBriefToClipboard() {
        val state = _uiState.value
        val brief = SummaryContract.buildGeminiDailyBrief(
            state.entry, state.settings, state.summary, state.validationFlags
        )
        SummaryContract.copyToClipboard(getApplication(), "Tkd Intake Brief", brief)
        postToast("Brief harian disalin. Siap tempel ke Gemini!")
    }

    fun shareBrief() {
        val state = _uiState.value
        val brief = SummaryContract.buildGeminiDailyBrief(
            state.entry, state.settings, state.summary, state.validationFlags
        )
        SummaryContract.sharePlainText(
            getApplication(),
            "Tkd Intake Brief ${state.entry.date}",
            brief
        )
    }

    fun copyPendingJson() {
        SummaryContract.copyToClipboard(getApplication(), "Tkd Intake JSON v1", _uiState.value.pendingPayloadJson)
        markSharedExternally()
    }

    fun sharePendingJson() {
        val date = _uiState.value.entry.date
        SummaryContract.sharePlainText(getApplication(), "tkd_intake_$date.json", _uiState.value.pendingPayloadJson)
        markSharedExternally()
    }

    fun saveSettings(newSettings: AthleteSettings) {
        repo.saveSettings(newSettings)
        val updatedEntry = if (!_uiState.value.lastSavedExists) {
            _uiState.value.entry.copy(
                weighBasis = newSettings.weighBasis,
                periodizationHint = _uiState.value.entry.periodizationHint.ifBlank { newSettings.defaultPeriodizationHint }
            )
        } else {
            _uiState.value.entry
        }
        applyComputedState(
            entry = updatedEntry,
            settings = newSettings,
            unsaved = _uiState.value.hasUnsavedChanges
        )
        postToast("Target & pengaturan tersimpan.")
    }

    fun toggleWeighBasisLock(newBasis: WeighBasis) {
        val s = _uiState.value.settings.copy(weighBasis = newBasis)
        repo.saveSettings(s)
        val updatedEntry = _uiState.value.entry.copy(weighBasis = newBasis)
        applyComputedState(entry = updatedEntry, settings = s)
        postToast("Basis timbangan dikunci ke: ${newBasis.label}")
    }

    fun exportAllHistoryBackup() {
        val all = repo.getAllEntries()
        if (all.isEmpty()) {
            postToast("Riwayat masih kosong.")
            return
        }
        val json = SummaryContract.buildBackupJson(all, _uiState.value.settings)
        SummaryContract.sharePlainText(getApplication(), "TkdIntake_Backup_JSON_v1", json)
    }

    fun deleteEntry(date: String) {
        repo.deleteEntry(date)
        refreshHistory()
        if (_uiState.value.selectedDate.toString() == date) {
            loadDate(_uiState.value.selectedDate)
        }
        postToast("Log $date dihapus.")
    }

    fun clearAllData() {
        repo.clearAllEntries()
        refreshHistory()
        loadDate(_uiState.value.selectedDate)
        postToast("Seluruh riwayat lokal berhasil dihapus.")
    }

    fun refreshHistory() {
        _uiState.update { it.copy(history = repo.getAllEntries()) }
    }

    fun postToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
