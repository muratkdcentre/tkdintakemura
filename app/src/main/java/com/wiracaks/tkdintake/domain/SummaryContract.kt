package com.wiracaks.tkdintake.domain

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.wiracaks.tkdintake.model.AthleteSettings
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.NutritionSummary
import com.wiracaks.tkdintake.model.ValidationFlag
import org.json.JSONArray
import org.json.JSONObject
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

object SummaryContract {

    const val SCHEMA_VERSION = 1
    const val SOURCE_MODULE = "tkd_intake"
    const val ACTION_IMPORT_PAYLOAD = "com.wiracaks.summarytrain.ACTION_IMPORT_PAYLOAD"
    const val EXTRA_PAYLOAD_JSON = "payload_json"
    const val EXTRA_SCHEMA_VERSION = "schema_version"
    const val EXTRA_SOURCE_MODULE = "source_module"
    const val EXTRA_ENTRY_DATE = "entry_date"

    fun buildPayloadJson(
        entry: DailyIntakeEntry,
        settings: AthleteSettings,
        previousMorningWeightKg: Double?,
        summary: NutritionSummary,
        flags: List<ValidationFlag>,
        prettyPrint: Boolean = true
    ): String {
        val root = JSONObject()
        root.put("schema_version", SCHEMA_VERSION)
        root.put("source_module", SOURCE_MODULE)
        root.put("athlete_id", settings.athleteId)
        root.put("exported_at", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        root.put("date", entry.date)
        root.put("day_type", entry.dayStatus.code)
        root.put("periodization_hint", entry.periodizationHint.ifBlank { settings.defaultPeriodizationHint })
        root.put("weigh_basis", entry.weighBasis.code)

        val weightsObj = JSONObject()
        weightsObj.put("morning_kg", entry.morningWeightKg ?: JSONObject.NULL)
        weightsObj.put("evening_kg", entry.eveningWeightKg ?: JSONObject.NULL)
        weightsObj.put("delta_kg", summary.intradayDeltaKg ?: JSONObject.NULL)
        weightsObj.put("prev_morning_kg", previousMorningWeightKg ?: JSONObject.NULL)
        weightsObj.put("overnight_delta_kg", summary.overnightDeltaKg ?: JSONObject.NULL)
        root.put("weights", weightsObj)

        val nutritionObj = JSONObject()
        nutritionObj.put("rice_g", entry.riceG)
        nutritionObj.put("protein_g", entry.proteinG)
        nutritionObj.put("fat_g", entry.fatG)
        nutritionObj.put("veggies_g", entry.veggiesG)
        nutritionObj.put("quick_carbs_g", entry.quickCarbsG)
        nutritionObj.put("quick_carbs_note", entry.quickCarbsNote)
        nutritionObj.put("kopi_gula_aren_cups", entry.kopiGulaArenCups)
        nutritionObj.put("kopi_gula_aren_sugar_g", entry.kopiGulaArenCups * settings.kopiGulaArenSugarGPerCup)
        nutritionObj.put("es_teh_cups", entry.esTehCups)
        nutritionObj.put("es_teh_sugar_g", entry.esTehCups * settings.esTehSugarGPerCup)
        nutritionObj.put("liquid_sugar_total_g", summary.liquidSugarG)
        nutritionObj.put("estimated_kcal", summary.estimatedKcal)
        root.put("nutrition", nutritionObj)

        val targetsObj = JSONObject()
        targetsObj.put("rice_target_g", settings.riceTargetG)
        targetsObj.put("protein_target_g", settings.proteinTargetG)
        targetsObj.put("fat_target_g", settings.fatTargetG)
        targetsObj.put("veggies_target_g", settings.veggiesTargetG)
        targetsObj.put("water_target_ml", settings.waterTargetMl)
        targetsObj.put("weight_target_kg", settings.weightClassLimitKg)
        root.put("targets", targetsObj)

        val hydrationObj = JSONObject()
        hydrationObj.put("water_ml", entry.waterMl)
        hydrationObj.put("es_teh_cups", entry.esTehCups)
        hydrationObj.put("electrolyte_servings", entry.electrolyteServings)
        root.put("hydration", hydrationObj)

        root.put("notes", entry.notes)

        val flagsArray = JSONArray()
        flags.forEach { flag ->
            val fObj = JSONObject()
            fObj.put("code", flag.code)
            fObj.put("severity", flag.severity.name)
            fObj.put("message", flag.message)
            flagsArray.put(fObj)
        }
        root.put("validation_flags", flagsArray)

        return if (prettyPrint) root.toString(2) else root.toString()
    }

    fun buildBackupJson(entries: List<DailyIntakeEntry>, settings: AthleteSettings): String {
        val root = JSONObject()
        root.put("schema_version", SCHEMA_VERSION)
        root.put("source_module", SOURCE_MODULE)
        root.put("backup_type", "full_history")
        root.put("exported_at", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        root.put("athlete_id", settings.athleteId)
        root.put("athlete_name", settings.athleteName)
        root.put("weigh_basis", settings.weighBasis.code)

        val arr = JSONArray()
        val sorted = entries.sortedBy { it.date }
        var prevMorning: Double? = null
        sorted.forEach { entry ->
            val summary = NutritionCalculator.calculate(entry, settings, prevMorning)
            val flags = IntakeValidator.validate(entry, settings, prevMorning)
            val itemJson = JSONObject(buildPayloadJson(entry, settings, prevMorning, summary, flags, false))
            arr.put(itemJson)
            if (entry.morningWeightKg != null) prevMorning = entry.morningWeightKg
        }
        root.put("count", arr.length())
        root.put("entries", arr)
        return root.toString(2)
    }

    fun buildGeminiDailyBrief(
        entry: DailyIntakeEntry,
        settings: AthleteSettings,
        summary: NutritionSummary,
        flags: List<ValidationFlag>
    ): String {
        val sb = StringBuilder()
        val phase = entry.periodizationHint.ifBlank { settings.defaultPeriodizationHint }
        val morningText = entry.morningWeightKg?.let { "${NutritionCalculator.formatKg(it)} kg" } ?: "-"
        val eveningText = entry.eveningWeightKg?.let { "${NutritionCalculator.formatKg(it)} kg" } ?: "-"
        val deltaText = summary.intradayDeltaKg?.let { NutritionCalculator.formatSignedKg(it) } ?: "-"
        val overnightText = summary.overnightDeltaKg?.let { NutritionCalculator.formatSignedKg(it) } ?: "-"

        sb.appendLine("### Tkd Intake Daily Brief — ${entry.date}")
        sb.appendLine("- **Atlet:** ${settings.athleteName} (${settings.divisionLabel})")
        sb.appendLine("- **Fase / Periode:** $phase")
        sb.appendLine("- **Status Hari:** ${entry.dayStatus.label}")
        sb.appendLine("- **Basis Timbangan:** ${entry.weighBasis.label}")
        sb.appendLine("- **Berat Badan:** Pagi $morningText (Δ kemarin: $overnightText) | Sore $eveningText (Δ harian: $deltaText)")
        sb.appendLine("- **Asupan:**")
        sb.appendLine("  - Nasi: ${entry.riceG} / ${settings.riceTargetG} g (${(summary.riceProgress * 100).toInt()}%)")
        sb.appendLine("  - Protein: ${entry.proteinG} / ${settings.proteinTargetG} g (${(summary.proteinProgress * 100).toInt()}%)")
        sb.appendLine("  - Lemak: ${entry.fatG} / ${settings.fatTargetG} g (${(summary.fatProgress * 100).toInt()}%)")
        sb.appendLine("  - Sayur: ${entry.veggiesG} / ${settings.veggiesTargetG} g (${(summary.veggiesProgress * 100).toInt()}%)")
        sb.appendLine("  - Karbo cepat: ${entry.quickCarbsG} g ${if (entry.quickCarbsNote.isNotBlank()) "(${entry.quickCarbsNote})" else ""}")
        sb.appendLine("  - Kopi gula aren: ${entry.kopiGulaArenCups} cup | Es teh: ${entry.esTehCups} cup (gula cair ~${summary.liquidSugarG} g)")
        sb.appendLine("  - Estimasi energi: ~${summary.estimatedKcal} kcal")
        sb.appendLine("- **Hidrasi:** Air ${entry.waterMl} / ${settings.waterTargetMl} ml (${(summary.waterProgress * 100).toInt()}%) | Elektrolit: ${entry.electrolyteServings} serving")

        if (entry.notes.isNotBlank()) {
            sb.appendLine("- **Catatan:** ${entry.notes}")
        }
        if (flags.isNotEmpty()) {
            sb.appendLine("- **Peringatan Sistem:**")
            flags.forEach { sb.appendLine("  - [${it.severity.name}] ${it.message}") }
        } else {
            sb.appendLine("- **Peringatan Sistem:** Tidak ada (aman)")
        }
        sb.appendLine()
        sb.append("Mohon evaluasi kecukupan karbo, protein, hidrasi, dan apakah perlu penyesuaian volume/intensitas besok.")
        return sb.toString()
    }

    /**
     * Sends JSON v1 payload directly to SummaryTrain APK via Android Intent.
     * Returns true if SummaryTrain activity received the intent, false if not installed.
     */
    fun sendToSummaryTrain(context: Context, entryDate: String, payloadJson: String): Boolean {
        val intent = Intent(ACTION_IMPORT_PAYLOAD).apply {
            type = "application/json"
            putExtra(EXTRA_PAYLOAD_JSON, payloadJson)
            putExtra(EXTRA_SCHEMA_VERSION, SCHEMA_VERSION)
            putExtra(EXTRA_SOURCE_MODULE, SOURCE_MODULE)
            putExtra(EXTRA_ENTRY_DATE, entryDate)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun sharePlainText(context: Context, title: String, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
