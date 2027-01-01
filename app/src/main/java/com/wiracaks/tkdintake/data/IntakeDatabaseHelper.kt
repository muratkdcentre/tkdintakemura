package com.wiracaks.tkdintake.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.wiracaks.tkdintake.model.DailyIntakeEntry
import com.wiracaks.tkdintake.model.DayStatus
import com.wiracaks.tkdintake.model.SyncStatus
import com.wiracaks.tkdintake.model.WeighBasis
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class IntakeDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "tkd_intake.db"
        private const val DB_VERSION = 1

        private const val TABLE_LOGS = "daily_intake_logs"

        private const val COL_DATE = "entry_date"
        private const val COL_DAY_STATUS = "day_status"
        private const val COL_PERIODIZATION = "periodization_hint"
        private const val COL_WEIGH_BASIS = "weigh_basis"
        private const val COL_MORNING_WEIGHT = "morning_weight_kg"
        private const val COL_EVENING_WEIGHT = "evening_weight_kg"
        private const val COL_RICE_G = "rice_g"
        private const val COL_PROTEIN_G = "protein_g"
        private const val COL_FAT_G = "fat_g"
        private const val COL_VEGGIES_G = "veggies_g"
        private const val COL_WATER_ML = "water_ml"
        private const val COL_KOPI_CUPS = "kopi_gula_aren_cups"
        private const val COL_ESTEH_CUPS = "es_teh_cups"
        private const val COL_QUICK_CARBS_G = "quick_carbs_g"
        private const val COL_QUICK_CARBS_NOTE = "quick_carbs_note"
        private const val COL_ELECTROLYTES = "electrolyte_servings"
        private const val COL_NOTES = "notes"
        private const val COL_SYNC_STATUS = "sync_status"
        private const val COL_UPDATED_AT = "updated_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_LOGS (
                $COL_DATE TEXT PRIMARY KEY,
                $COL_DAY_STATUS TEXT NOT NULL,
                $COL_PERIODIZATION TEXT NOT NULL DEFAULT '',
                $COL_WEIGH_BASIS TEXT NOT NULL,
                $COL_MORNING_WEIGHT REAL,
                $COL_EVENING_WEIGHT REAL,
                $COL_RICE_G INTEGER NOT NULL DEFAULT 0,
                $COL_PROTEIN_G INTEGER NOT NULL DEFAULT 0,
                $COL_FAT_G INTEGER NOT NULL DEFAULT 0,
                $COL_VEGGIES_G INTEGER NOT NULL DEFAULT 0,
                $COL_WATER_ML INTEGER NOT NULL DEFAULT 0,
                $COL_KOPI_CUPS INTEGER NOT NULL DEFAULT 0,
                $COL_ESTEH_CUPS INTEGER NOT NULL DEFAULT 0,
                $COL_QUICK_CARBS_G INTEGER NOT NULL DEFAULT 0,
                $COL_QUICK_CARBS_NOTE TEXT NOT NULL DEFAULT '',
                $COL_ELECTROLYTES INTEGER NOT NULL DEFAULT 0,
                $COL_NOTES TEXT NOT NULL DEFAULT '',
                $COL_SYNC_STATUS TEXT NOT NULL DEFAULT 'DRAFT',
                $COL_UPDATED_AT TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Reserved for future non-destructive migrations
    }

    fun upsertEntry(entry: DailyIntakeEntry) {
        val timestamp = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val cv = ContentValues().apply {
            put(COL_DATE, entry.date)
            put(COL_DAY_STATUS, entry.dayStatus.code)
            put(COL_PERIODIZATION, entry.periodizationHint)
            put(COL_WEIGH_BASIS, entry.weighBasis.code)
            if (entry.morningWeightKg != null) put(COL_MORNING_WEIGHT, entry.morningWeightKg)
            else putNull(COL_MORNING_WEIGHT)
            if (entry.eveningWeightKg != null) put(COL_EVENING_WEIGHT, entry.eveningWeightKg)
            else putNull(COL_EVENING_WEIGHT)
            put(COL_RICE_G, entry.riceG)
            put(COL_PROTEIN_G, entry.proteinG)
            put(COL_FAT_G, entry.fatG)
            put(COL_VEGGIES_G, entry.veggiesG)
            put(COL_WATER_ML, entry.waterMl)
            put(COL_KOPI_CUPS, entry.kopiGulaArenCups)
            put(COL_ESTEH_CUPS, entry.esTehCups)
            put(COL_QUICK_CARBS_G, entry.quickCarbsG)
            put(COL_QUICK_CARBS_NOTE, entry.quickCarbsNote)
            put(COL_ELECTROLYTES, entry.electrolyteServings)
            put(COL_NOTES, entry.notes)
            put(COL_SYNC_STATUS, entry.syncStatus.code)
            put(COL_UPDATED_AT, timestamp)
        }
        writableDatabase.insertWithOnConflict(
            TABLE_LOGS,
            null,
            cv,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getEntryByDate(date: String): DailyIntakeEntry? {
        readableDatabase.query(
            TABLE_LOGS,
            null,
            "$COL_DATE = ?",
            arrayOf(date),
            null,
            null,
            null,
            "1"
        ).use { c ->
            return if (c.moveToFirst()) cursorToEntry(c) else null
        }
    }

    fun getLatestMorningWeightBefore(date: String): Double? {
        readableDatabase.query(
            TABLE_LOGS,
            arrayOf(COL_MORNING_WEIGHT),
            "$COL_DATE < ? AND $COL_MORNING_WEIGHT IS NOT NULL",
            arrayOf(date),
            null,
            null,
            "$COL_DATE DESC",
            "1"
        ).use { c ->
            return if (c.moveToFirst() && !c.isNull(0)) c.getDouble(0) else null
        }
    }

    fun getLatestEntryBefore(date: String): DailyIntakeEntry? {
        readableDatabase.query(
            TABLE_LOGS,
            null,
            "$COL_DATE < ?",
            arrayOf(date),
            null,
            null,
            "$COL_DATE DESC",
            "1"
        ).use { c ->
            return if (c.moveToFirst()) cursorToEntry(c) else null
        }
    }

    fun getAllEntriesDesc(): List<DailyIntakeEntry> {
        val list = mutableListOf<DailyIntakeEntry>()
        readableDatabase.query(
            TABLE_LOGS,
            null,
            null,
            null,
            null,
            null,
            "$COL_DATE DESC"
        ).use { c ->
            while (c.moveToNext()) {
                list.add(cursorToEntry(c))
            }
        }
        return list
    }

    fun updateSyncStatus(date: String, status: SyncStatus) {
        val cv = ContentValues().apply {
            put(COL_SYNC_STATUS, status.code)
            put(COL_UPDATED_AT, OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        }
        writableDatabase.update(TABLE_LOGS, cv, "$COL_DATE = ?", arrayOf(date))
    }

    fun deleteByDate(date: String) {
        writableDatabase.delete(TABLE_LOGS, "$COL_DATE = ?", arrayOf(date))
    }

    fun clearAll() {
        writableDatabase.delete(TABLE_LOGS, null, null)
    }

    private fun cursorToEntry(c: Cursor): DailyIntakeEntry {
        fun nullableDouble(col: String): Double? {
            val idx = c.getColumnIndexOrThrow(col)
            return if (c.isNull(idx)) null else c.getDouble(idx)
        }
        return DailyIntakeEntry(
            date = c.getString(c.getColumnIndexOrThrow(COL_DATE)),
            dayStatus = DayStatus.fromCode(c.getString(c.getColumnIndexOrThrow(COL_DAY_STATUS))),
            periodizationHint = c.getString(c.getColumnIndexOrThrow(COL_PERIODIZATION)),
            weighBasis = WeighBasis.fromCode(c.getString(c.getColumnIndexOrThrow(COL_WEIGH_BASIS))),
            morningWeightKg = nullableDouble(COL_MORNING_WEIGHT),
            eveningWeightKg = nullableDouble(COL_EVENING_WEIGHT),
            riceG = c.getInt(c.getColumnIndexOrThrow(COL_RICE_G)),
            proteinG = c.getInt(c.getColumnIndexOrThrow(COL_PROTEIN_G)),
            fatG = c.getInt(c.getColumnIndexOrThrow(COL_FAT_G)),
            veggiesG = c.getInt(c.getColumnIndexOrThrow(COL_VEGGIES_G)),
            waterMl = c.getInt(c.getColumnIndexOrThrow(COL_WATER_ML)),
            kopiGulaArenCups = c.getInt(c.getColumnIndexOrThrow(COL_KOPI_CUPS)),
            esTehCups = c.getInt(c.getColumnIndexOrThrow(COL_ESTEH_CUPS)),
            quickCarbsG = c.getInt(c.getColumnIndexOrThrow(COL_QUICK_CARBS_G)),
            quickCarbsNote = c.getString(c.getColumnIndexOrThrow(COL_QUICK_CARBS_NOTE)),
            electrolyteServings = c.getInt(c.getColumnIndexOrThrow(COL_ELECTROLYTES)),
            notes = c.getString(c.getColumnIndexOrThrow(COL_NOTES)),
            syncStatus = SyncStatus.fromCode(c.getString(c.getColumnIndexOrThrow(COL_SYNC_STATUS))),
            updatedAt = c.getString(c.getColumnIndexOrThrow(COL_UPDATED_AT))
        )
    }
}
