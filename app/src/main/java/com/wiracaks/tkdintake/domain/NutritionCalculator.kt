package com.wiracaks.tkdintake.domain

import com.wiracaks.tkdintake.model.AthleteSettings
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.NutritionSummary
import kotlin.math.roundToInt

object NutritionCalculator {

    fun calculate(
        entry: DailyIntakeEntry,
        settings: AthleteSettings,
        previousMorningWeightKg: Double?
    ): NutritionSummary {
        val riceKcal = entry.riceG * settings.riceKcalPerG
        val proteinKcal = entry.proteinG * settings.proteinKcalPerG
        val fatKcal = entry.fatG * settings.fatKcalPerG
        val veggiesKcal = entry.veggiesG * settings.veggiesKcalPerG
        val quickCarbKcal = entry.quickCarbsG * settings.quickCarbKcalPerG
        val kopiKcal = entry.kopiGulaArenCups * settings.kopiGulaArenKcalPerCup
        val esTehKcal = entry.esTehCups * settings.esTehKcalPerCup

        val totalKcal = (riceKcal + proteinKcal + fatKcal + veggiesKcal + quickCarbKcal + kopiKcal + esTehKcal)
            .roundToInt()
            .coerceAtLeast(0)

        val liquidSugar = (entry.kopiGulaArenCups * settings.kopiGulaArenSugarGPerCup) +
            (entry.esTehCups * settings.esTehSugarGPerCup)

        val intradayDelta = if (entry.morningWeightKg != null && entry.eveningWeightKg != null) {
            round2(entry.eveningWeightKg - entry.morningWeightKg)
        } else {
            null
        }

        val overnightDelta = if (entry.morningWeightKg != null && previousMorningWeightKg != null) {
            round2(entry.morningWeightKg - previousMorningWeightKg)
        } else {
            null
        }

        return NutritionSummary(
            estimatedKcal = totalKcal,
            liquidSugarG = liquidSugar,
            riceProgress = safeRatio(entry.riceG, settings.riceTargetG),
            proteinProgress = safeRatio(entry.proteinG, settings.proteinTargetG),
            fatProgress = safeRatio(entry.fatG, settings.fatTargetG),
            veggiesProgress = safeRatio(entry.veggiesG, settings.veggiesTargetG),
            waterProgress = safeRatio(entry.waterMl, settings.waterTargetMl),
            intradayDeltaKg = intradayDelta,
            overnightDeltaKg = overnightDelta
        )
    }

    private fun safeRatio(value: Int, target: Int): Float {
        if (target <= 0) return 0f
        return (value.toFloat() / target.toFloat()).coerceIn(0f, 1.5f)
    }

    fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0

    fun formatKg(value: Double): String = String.format(java.util.Locale.US, "%.2f", value)

    fun formatSignedKg(value: Double): String {
        val prefix = if (value > 0) "+" else ""
        return "$prefix${formatKg(value)} kg"
    }

    fun parseWeightInput(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull()
    }
}
