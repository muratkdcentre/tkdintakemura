package com.wiracaks.tkdintake.domain

import com.wiracaks.tkdintake.model.AthleteSettings
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.FlagSeverity
import com.wiracaks.tkdintake.model.ValidationFlag
import kotlin.math.abs

object IntakeValidator {

    const val MAX_RICE_G = 2500
    const val MAX_PROTEIN_G = 1500
    const val MAX_FAT_G = 300
    const val MAX_VEGGIES_G = 2000
    const val MAX_WATER_ML = 12000
    const val MAX_QUICK_CARBS_G = 500
    const val MAX_CUPS = 20
    const val MAX_ELECTROLYTES = 15

    fun validate(
        entry: DailyIntakeEntry,
        settings: AthleteSettings,
        previousMorningWeightKg: Double?,
        morningRaw: String? = null,
        eveningRaw: String? = null
    ): List<ValidationFlag> {
        val flags = mutableListOf<ValidationFlag>()

        // 0. Raw parse check (prevents silent wipe on bad decimal text like "63.4.2")
        if (!morningRaw.isNullOrBlank() && NutritionCalculator.parseWeightInput(morningRaw) == null) {
            flags.add(
                ValidationFlag(
                    code = "INVALID_MORNING_WEIGHT_FORMAT",
                    message = "Format BB pagi tidak valid (contoh benar: 63.4 atau 63,4).",
                    severity = FlagSeverity.BLOCK
                )
            )
        }
        if (!eveningRaw.isNullOrBlank() && NutritionCalculator.parseWeightInput(eveningRaw) == null) {
            flags.add(
                ValidationFlag(
                    code = "INVALID_EVENING_WEIGHT_FORMAT",
                    message = "Format BB sore tidak valid (contoh benar: 63.9 atau 63,9).",
                    severity = FlagSeverity.BLOCK
                )
            )
        }

        // 1. Hard block: realistic weight bounds (default 45-95 kg)
        entry.morningWeightKg?.let { w ->
            if (w < settings.minWeightHardKg || w > settings.maxWeightHardKg) {
                flags.add(
                    ValidationFlag(
                        code = "MORNING_WEIGHT_OUT_OF_RANGE",
                        message = "BB pagi (${NutritionCalculator.formatKg(w)} kg) di luar batas aman " +
                            "${NutritionCalculator.formatKg(settings.minWeightHardKg)}–" +
                            "${NutritionCalculator.formatKg(settings.maxWeightHardKg)} kg. Cek salah ketik!",
                        severity = FlagSeverity.BLOCK
                    )
                )
            }
        }
        entry.eveningWeightKg?.let { w ->
            if (w < settings.minWeightHardKg || w > settings.maxWeightHardKg) {
                flags.add(
                    ValidationFlag(
                        code = "EVENING_WEIGHT_OUT_OF_RANGE",
                        message = "BB sore (${NutritionCalculator.formatKg(w)} kg) di luar batas aman " +
                            "${NutritionCalculator.formatKg(settings.minWeightHardKg)}–" +
                            "${NutritionCalculator.formatKg(settings.maxWeightHardKg)} kg. Cek salah ketik!",
                        severity = FlagSeverity.BLOCK
                    )
                )
            }
        }

        // 2. Hard block: typo protection on grams & fluids
        if (entry.riceG < 0 || entry.riceG > MAX_RICE_G) {
            flags.add(ValidationFlag("RICE_RANGE_ERROR", "Nasi (${entry.riceG} g) melebihi batas wajar 0–$MAX_RICE_G g.", FlagSeverity.BLOCK))
        }
        if (entry.proteinG < 0 || entry.proteinG > MAX_PROTEIN_G) {
            flags.add(ValidationFlag("PROTEIN_RANGE_ERROR", "Protein (${entry.proteinG} g) melebihi batas wajar 0–$MAX_PROTEIN_G g.", FlagSeverity.BLOCK))
        }
        if (entry.fatG < 0 || entry.fatG > MAX_FAT_G) {
            flags.add(ValidationFlag("FAT_RANGE_ERROR", "Lemak (${entry.fatG} g) melebihi batas wajar 0–$MAX_FAT_G g.", FlagSeverity.BLOCK))
        }
        if (entry.veggiesG < 0 || entry.veggiesG > MAX_VEGGIES_G) {
            flags.add(ValidationFlag("VEGGIES_RANGE_ERROR", "Sayur (${entry.veggiesG} g) melebihi batas wajar 0–$MAX_VEGGIES_G g.", FlagSeverity.BLOCK))
        }
        if (entry.waterMl < 0 || entry.waterMl > MAX_WATER_ML) {
            flags.add(ValidationFlag("WATER_RANGE_ERROR", "Air (${entry.waterMl} ml) melebihi batas wajar 0–$MAX_WATER_ML ml.", FlagSeverity.BLOCK))
        }
        if (entry.quickCarbsG < 0 || entry.quickCarbsG > MAX_QUICK_CARBS_G) {
            flags.add(ValidationFlag("QUICK_CARB_RANGE_ERROR", "Karbo cepat (${entry.quickCarbsG} g) melebihi batas wajar 0–$MAX_QUICK_CARBS_G g.", FlagSeverity.BLOCK))
        }
        if (entry.kopiGulaArenCups < 0 || entry.kopiGulaArenCups > MAX_CUPS) {
            flags.add(ValidationFlag("KOPI_RANGE_ERROR", "Kopi gula aren (${entry.kopiGulaArenCups} cup) tidak wajar (0–$MAX_CUPS).", FlagSeverity.BLOCK))
        }
        if (entry.esTehCups < 0 || entry.esTehCups > MAX_CUPS) {
            flags.add(ValidationFlag("ESTEH_RANGE_ERROR", "Es teh (${entry.esTehCups} cup) tidak wajar (0–$MAX_CUPS).", FlagSeverity.BLOCK))
        }
        if (entry.electrolyteServings < 0 || entry.electrolyteServings > MAX_ELECTROLYTES) {
            flags.add(ValidationFlag("ELECTROLYTE_RANGE_ERROR", "Elektrolit (${entry.electrolyteServings}) tidak wajar (0–$MAX_ELECTROLYTES).", FlagSeverity.BLOCK))
        }

        // 3. Soft warnings: drastic fluctuations & readiness/nutrition risks
        if (entry.morningWeightKg != null && previousMorningWeightKg != null) {
            val overnightDiff = entry.morningWeightKg - previousMorningWeightKg
            if (abs(overnightDiff) >= settings.maxDailyJumpKg &&
                entry.morningWeightKg in settings.minWeightHardKg..settings.maxWeightHardKg
            ) {
                flags.add(
                    ValidationFlag(
                        code = "WEIGHT_JUMP_WARNING",
                        message = "Perubahan BB pagi ekstrem vs kemarin (${NutritionCalculator.formatSignedKg(overnightDiff)}). Pastikan timbangan konsisten.",
                        severity = FlagSeverity.WARNING
                    )
                )
            }
        }

        if (entry.morningWeightKg != null && entry.eveningWeightKg != null &&
            entry.morningWeightKg in settings.minWeightHardKg..settings.maxWeightHardKg &&
            entry.eveningWeightKg in settings.minWeightHardKg..settings.maxWeightHardKg
        ) {
            val intraday = entry.eveningWeightKg - entry.morningWeightKg
            if (intraday >= settings.maxIntradaySwingKg || intraday <= -1.5) {
                flags.add(
                    ValidationFlag(
                        code = "INTRADAY_SWING_WARNING",
                        message = "Selisih BB sore vs pagi besar (${NutritionCalculator.formatSignedKg(intraday)}). Pantau cairan/glikogen.",
                        severity = FlagSeverity.WARNING
                    )
                )
            }
        }

        entry.morningWeightKg?.let { w ->
            val maxSafe = settings.weightClassLimitKg + settings.overClassWarningOffsetKg
            if (w > maxSafe && w <= settings.maxWeightHardKg) {
                flags.add(
                    ValidationFlag(
                        code = "OVER_CLASS_LIMIT",
                        message = "BB pagi (${NutritionCalculator.formatKg(w)} kg) di atas ambang +${NutritionCalculator.formatKg(settings.overClassWarningOffsetKg)} kg dari batas kelas ${NutritionCalculator.formatKg(settings.weightClassLimitKg)} kg.",
                        severity = FlagSeverity.WARNING
                    )
                )
            }
        }

        val hasNutritionLogged = entry.riceG > 0 || entry.proteinG > 0 || entry.waterMl > 0
        if (hasNutritionLogged) {
            if (entry.dayStatus.isHeavyDay && settings.riceTargetG > 0 &&
                entry.riceG < (settings.riceTargetG * 0.60)
            ) {
                flags.add(
                    ValidationFlag(
                        code = "LOW_CARB_HEAVY_DAY",
                        message = "Karbo (nasi ${entry.riceG} g) di bawah 60% target (${settings.riceTargetG} g) pada ${entry.dayStatus.label}. Risiko glikogen drop.",
                        severity = FlagSeverity.WARNING
                    )
                )
            }

            if (settings.proteinTargetG > 0 && entry.proteinG < (settings.proteinTargetG * 0.70)) {
                flags.add(
                    ValidationFlag(
                        code = "LOW_PROTEIN",
                        message = "Protein (${entry.proteinG} g) di bawah 70% target (${settings.proteinTargetG} g). Evaluasi pemulihan otot.",
                        severity = FlagSeverity.WARNING
                    )
                )
            }

            if (settings.waterTargetMl > 0 && entry.waterMl < (settings.waterTargetMl * 0.65)) {
                flags.add(
                    ValidationFlag(
                        code = "LOW_HYDRATION",
                        message = "Cairan (${entry.waterMl} ml) di bawah 65% target (${settings.waterTargetMl} ml). Waspada dehidrasi ringan.",
                        severity = FlagSeverity.WARNING
                    )
                )
            }
        }

        if (entry.morningWeightKg == null) {
            flags.add(
                ValidationFlag(
                    code = "MISSING_MORNING_WEIGHT",
                    message = "BB pagi belum diisi.",
                    severity = FlagSeverity.WARNING
                )
            )
        }

        return flags
    }

    fun hasBlockingError(flags: List<ValidationFlag>): Boolean =
        flags.any { it.severity == FlagSeverity.BLOCK }
}
