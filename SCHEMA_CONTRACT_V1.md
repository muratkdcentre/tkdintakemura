# Tkd Intake ↔ SummaryTrain Contract (`schema_version: 1`)

Dokumen ini menjadi kontrak data resmi antara **Tkd Intake APK** (`com.wiracaks.tkdintake`) dan **SummaryTrain APK** (`com.wiracaks.summarytrain`, dibuat terpisah berikutnya).

## Android Intent Contract
- **Action:** `com.wiracaks.summarytrain.ACTION_IMPORT_PAYLOAD`
- **MIME type:** `application/json`
- **Extras:**
  - `payload_json` (`String`): objek JSON v1 lengkap
  - `schema_version` (`Int`): `1`
  - `source_module` (`String`): `"tkd_intake"`
  - `entry_date` (`String`): `"YYYY-MM-DD"`

> `<queries>` sudah dideklarasikan di `AndroidManifest.xml` agar kompatibel dengan pembatasan visibilitas paket Android 11–16 (Pixel 7a). Jika `SummaryTrain` belum terpasang, `Tkd Intake` otomatis menawarkan fallback **Bagikan JSON** atau **Salin JSON**.

## Contoh Payload JSON v1
```json
{
  "schema_version": 1,
  "source_module": "tkd_intake",
  "athlete_id": "wira_u63",
  "exported_at": "2027-01-01T20:45:00+07:00",
  "date": "2027-01-01",
  "day_type": "TRAINING_HEAVY",
  "periodization_hint": "Week 1 - Build - Base Phase",
  "weigh_basis": "COOKED",
  "weights": {
    "morning_kg": 63.4,
    "evening_kg": 64.1,
    "delta_kg": 0.7,
    "prev_morning_kg": 63.6,
    "overnight_delta_kg": -0.2
  },
  "nutrition": {
    "rice_g": 450,
    "protein_g": 300,
    "fat_g": 35,
    "veggies_g": 200,
    "quick_carbs_g": 44,
    "quick_carbs_note": "Madu, Pisang",
    "kopi_gula_aren_cups": 1,
    "kopi_gula_aren_sugar_g": 18,
    "es_teh_cups": 1,
    "es_teh_sugar_g": 15,
    "liquid_sugar_total_g": 33,
    "estimated_kcal": 1730
  },
  "targets": {
    "rice_target_g": 450,
    "protein_target_g": 300,
    "fat_target_g": 35,
    "veggies_target_g": 200,
    "water_target_ml": 3500,
    "weight_target_kg": 63.0
  },
  "hydration": {
    "water_ml": 3250,
    "es_teh_cups": 1,
    "electrolyte_servings": 1
  },
  "notes": "Latihan sore lancar.",
  "validation_flags": []
}
```

## Nilai Enum Valid
- `day_type`: `TRAINING_LIGHT`, `TRAINING_HEAVY`, `DOUBLE_SESSION`, `REST`, `WEIGHT_CUT`, `COMPETITION`
- `weigh_basis`: `COOKED`, `RAW`
- `validation_flags[].severity`: `BLOCK` (tidak akan dikirim), `WARNING`
