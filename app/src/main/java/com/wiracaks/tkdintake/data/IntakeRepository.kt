package com.wiracaks.tkdintake.data

import android.content.Context
import com.wiracaks.tkdintake.model.AthleteSettings
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.SyncStatus
import com.wiracaks.tkdintake.model.WeighBasis

class IntakeRepository(context: Context) {

    private val db = IntakeDatabaseHelper(context.applicationContext)
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "tkd_intake_settings"
    }

    fun loadSettings(): AthleteSettings {
        val d = AthleteSettings()
        return AthleteSettings(
            athleteId = prefs.getString("athlete_id", d.athleteId) ?: d.athleteId,
            athleteName = prefs.getString("athlete_name", d.athleteName) ?: d.athleteName,
            divisionLabel = prefs.getString("division_label", d.divisionLabel) ?: d.divisionLabel,
            weightClassLimitKg = prefs.getFloat("weight_class_limit_kg", d.weightClassLimitKg.toFloat()).toDouble(),
            overClassWarningOffsetKg = prefs.getFloat("over_class_offset_kg", d.overClassWarningOffsetKg.toFloat()).toDouble(),
            weighBasis = WeighBasis.fromCode(prefs.getString("weigh_basis", d.weighBasis.code) ?: d.weighBasis.code),
            defaultPeriodizationHint = prefs.getString("default_periodization_hint", d.defaultPeriodizationHint) ?: d.defaultPeriodizationHint,
            riceTargetG = prefs.getInt("rice_target_g", d.riceTargetG),
            proteinTargetG = prefs.getInt("protein_target_g", d.proteinTargetG),
            fatTargetG = prefs.getInt("fat_target_g", d.fatTargetG),
            veggiesTargetG = prefs.getInt("veggies_target_g", d.veggiesTargetG),
            waterTargetMl = prefs.getInt("water_target_ml", d.waterTargetMl),
            minWeightHardKg = prefs.getFloat("min_weight_hard_kg", d.minWeightHardKg.toFloat()).toDouble(),
            maxWeightHardKg = prefs.getFloat("max_weight_hard_kg", d.maxWeightHardKg.toFloat()).toDouble(),
            maxDailyJumpKg = prefs.getFloat("max_daily_jump_kg", d.maxDailyJumpKg.toFloat()).toDouble(),
            maxIntradaySwingKg = prefs.getFloat("max_intraday_swing_kg", d.maxIntradaySwingKg.toFloat()).toDouble(),
            riceKcalPerG = prefs.getFloat("rice_kcal_per_g", d.riceKcalPerG.toFloat()).toDouble(),
            proteinKcalPerG = prefs.getFloat("protein_kcal_per_g", d.proteinKcalPerG.toFloat()).toDouble(),
            fatKcalPerG = prefs.getFloat("fat_kcal_per_g", d.fatKcalPerG.toFloat()).toDouble(),
            veggiesKcalPerG = prefs.getFloat("veggies_kcal_per_g", d.veggiesKcalPerG.toFloat()).toDouble(),
            quickCarbKcalPerG = prefs.getFloat("quick_carb_kcal_per_g", d.quickCarbKcalPerG.toFloat()).toDouble(),
            kopiGulaArenKcalPerCup = prefs.getInt("kopi_kcal_per_cup", d.kopiGulaArenKcalPerCup),
            kopiGulaArenSugarGPerCup = prefs.getInt("kopi_sugar_per_cup", d.kopiGulaArenSugarGPerCup),
            esTehKcalPerCup = prefs.getInt("esteh_kcal_per_cup", d.esTehKcalPerCup),
            esTehSugarGPerCup = prefs.getInt("esteh_sugar_per_cup", d.esTehSugarGPerCup)
        )
    }

    fun saveSettings(s: AthleteSettings) {
        prefs.edit()
            .putString("athlete_id", s.athleteId.trim().ifBlank { "wira_u63" })
            .putString("athlete_name", s.athleteName.trim().ifBlank { "Wira" })
            .putString("division_label", s.divisionLabel.trim())
            .putFloat("weight_class_limit_kg", s.weightClassLimitKg.toFloat())
            .putFloat("over_class_offset_kg", s.overClassWarningOffsetKg.toFloat())
            .putString("weigh_basis", s.weighBasis.code)
            .putString("default_periodization_hint", s.defaultPeriodizationHint.trim())
            .putInt("rice_target_g", s.riceTargetG)
            .putInt("protein_target_g", s.proteinTargetG)
            .putInt("fat_target_g", s.fatTargetG)
            .putInt("veggies_target_g", s.veggiesTargetG)
            .putInt("water_target_ml", s.waterTargetMl)
            .putFloat("min_weight_hard_kg", s.minWeightHardKg.toFloat())
            .putFloat("max_weight_hard_kg", s.maxWeightHardKg.toFloat())
            .putFloat("max_daily_jump_kg", s.maxDailyJumpKg.toFloat())
            .putFloat("max_intraday_swing_kg", s.maxIntradaySwingKg.toFloat())
            .putFloat("rice_kcal_per_g", s.riceKcalPerG.toFloat())
            .putFloat("protein_kcal_per_g", s.proteinKcalPerG.toFloat())
            .putFloat("fat_kcal_per_g", s.fatKcalPerG.toFloat())
            .putFloat("veggies_kcal_per_g", s.veggiesKcalPerG.toFloat())
            .putFloat("quick_carb_kcal_per_g", s.quickCarbKcalPerG.toFloat())
            .putInt("kopi_kcal_per_cup", s.kopiGulaArenKcalPerCup)
            .putInt("kopi_sugar_per_cup", s.kopiGulaArenSugarGPerCup)
            .putInt("esteh_kcal_per_cup", s.esTehKcalPerCup)
            .putInt("esteh_sugar_per_cup", s.esTehSugarGPerCup)
            .apply()
    }

    fun getEntry(date: String): DailyIntakeEntry? = db.getEntryByDate(date)
    fun saveEntry(entry: DailyIntakeEntry) = db.upsertEntry(entry)
    fun getAllEntries(): List<DailyIntakeEntry> = db.getAllEntriesDesc()
    fun getPrevMorningWeight(date: String): Double? = db.getLatestMorningWeightBefore(date)
    fun getPrevEntry(date: String): DailyIntakeEntry? = db.getLatestEntryBefore(date)
    fun markSyncStatus(date: String, status: SyncStatus) = db.updateSyncStatus(date, status)
    fun deleteEntry(date: String) = db.deleteByDate(date)
    fun clearAllEntries() = db.clearAll()
}
