package com.wiracaks.tkdintake.model

import java.time.LocalDate

enum class DayStatus(
    val code: String,
    val label: String,
    val shortLabel: String,
    val isHeavyDay: Boolean
) {
    TRAINING_LIGHT("TRAINING_LIGHT", "Latihan Ringan", "Ringan", false),
    TRAINING_HEAVY("TRAINING_HEAVY", "Latihan Berat", "Berat", true),
    DOUBLE_SESSION("DOUBLE_SESSION", "Double Session", "Double", true),
    REST("REST", "Istirahat / Recovery", "Rest", false),
    WEIGHT_CUT("WEIGHT_CUT", "Weight Cut / Taper", "Cut", false),
    COMPETITION("COMPETITION", "Hari Tanding", "Tanding", true);

    companion object {
        fun fromCode(code: String): DayStatus =
            entries.firstOrNull { it.code == code } ?: TRAINING_LIGHT
    }
}

enum class WeighBasis(val code: String, val label: String, val badgeText: String) {
    COOKED("COOKED", "Matang (Cooked)", "TERKUNCI: MATANG"),
    RAW("RAW", "Mentah (Raw)", "TERKUNCI: MENTAH");

    companion object {
        fun fromCode(code: String): WeighBasis =
            entries.firstOrNull { it.code == code } ?: COOKED
    }
}

enum class SyncStatus(val code: String, val label: String) {
    DRAFT("DRAFT", "Draft"),
    SENT("SENT", "Terkirim"),
    SHARED("SHARED", "Diekspor");

    companion object {
        fun fromCode(code: String): SyncStatus =
            entries.firstOrNull { it.code == code } ?: DRAFT
    }
}

enum class FlagSeverity {
    BLOCK,
    WARNING
}

data class ValidationFlag(
    val code: String,
    val message: String,
    val severity: FlagSeverity
)

data class AthleteSettings(
    val athleteId: String = "wira_u63",
    val athleteName: String = "Wira",
    val divisionLabel: String = "U-63 kg Putra",
    val weightClassLimitKg: Double = 63.0,
    val overClassWarningOffsetKg: Double = 3.0,
    val weighBasis: WeighBasis = WeighBasis.COOKED,
    val defaultPeriodizationHint: String = "Week 1 - Build - Base Phase",
    // Daily targets (gram/ml - based on locked weighBasis)
    val riceTargetG: Int = 450,
    val proteinTargetG: Int = 300,
    val fatTargetG: Int = 35,
    val veggiesTargetG: Int = 200,
    val waterTargetMl: Int = 3500,
    // Threshold warnings
    val minWeightHardKg: Double = 45.0,
    val maxWeightHardKg: Double = 95.0,
    val maxDailyJumpKg: Double = 1.5,
    val maxIntradaySwingKg: Double = 2.5,
    // Energy & sugar calibration (editable)
    val riceKcalPerG: Double = 1.30,       // ~130 kcal / 100g nasi putih matang
    val proteinKcalPerG: Double = 1.50,    // estimasi rata-rata dada ayam matang / putih telur
    val fatKcalPerG: Double = 9.00,        // minyak / lemak murni
    val veggiesKcalPerG: Double = 0.30,    // sayur campur
    val quickCarbKcalPerG: Double = 4.00,  // karbo cepat (madu, pisang, isotonik)
    val kopiGulaArenKcalPerCup: Int = 95,
    val kopiGulaArenSugarGPerCup: Int = 18,
    val esTehKcalPerCup: Int = 60,
    val esTehSugarGPerCup: Int = 15
)

data class DailyIntakeEntry(
    val date: String = LocalDate.now().toString(), // YYYY-MM-DD
    val dayStatus: DayStatus = DayStatus.TRAINING_LIGHT,
    val periodizationHint: String = "",
    val weighBasis: WeighBasis = WeighBasis.COOKED,
    val morningWeightKg: Double? = null,
    val eveningWeightKg: Double? = null,
    val riceG: Int = 0,
    val proteinG: Int = 0,
    val fatG: Int = 0,
    val veggiesG: Int = 0,
    val waterMl: Int = 0,
    val kopiGulaArenCups: Int = 0,
    val esTehCups: Int = 0,
    val quickCarbsG: Int = 0,
    val quickCarbsNote: String = "",
    val electrolyteServings: Int = 0,
    val notes: String = "",
    val syncStatus: SyncStatus = SyncStatus.DRAFT,
    val updatedAt: String = ""
)

data class NutritionSummary(
    val estimatedKcal: Int,
    val liquidSugarG: Int,
    val riceProgress: Float,
    val proteinProgress: Float,
    val fatProgress: Float,
    val veggiesProgress: Float,
    val waterProgress: Float,
    val intradayDeltaKg: Double?,
    val overnightDeltaKg: Double?
)

enum class AppTab(val label: String) {
    LOG("Log Harian"),
    HISTORY("Riwayat"),
    SETTINGS("Target")
}
