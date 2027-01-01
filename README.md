# Tkd Intake v1.0 (Offline Android Kotlin APK)

Aplikasi pencatatan nutrisi harian & berat badan atlet Taekwondo Kyorugi (arsitektur modular **4+1**, terhubung offline ke **SummaryTrain** melalui Android Intent JSON v1).

## Spesifikasi Teknis
- **Bahasa:** Kotlin 1.9.24
- **UI:** Jetpack Compose + Material 3 (Dark Mode Sport, Compose BOM `2024.06.00`)
- **Penyimpanan:** SQLite lokal murni (`SQLiteOpenHelper`, 100% offline, tanpa Firebase/server, tanpa KSP/KAPT agar build GitHub Actions cepat & bebas error versi)
- **Target Device:** Android 8.0+ (`minSdk 26`, `compileSdk 34`, optimal di Pixel 7a)
- **Package:** `com.wiracaks.tkdintake`
- **Build System:** AGP 8.5.2 + Gradle 8.7 + JDK 17 (dijalankan langsung di GitHub Actions tanpa perlu binary `gradle-wrapper.jar`)

## Fitur Utama v1.0
1. **Log Harian (`Log Harian`):**
   - Navigasi tanggal (`< Kemarin | Hari Ini | Besok >`) + badge status sync (`Draft` / `Terkirim` / `Diekspor`).
   - Status harian (`Ringan`, `Berat`, `Double`, `Rest`, `Cut`, `Tanding`) + input periode opsional (`Week 1 - Build - Base Phase`).
   - **Kunci basis timbangan** (`TERKUNCI: MATANG` / `MENTAH`) agar tidak tercampur.
   - Input berat badan pagi & sore (menerima koma `,` maupun titik `.`) dengan auto-hitung Δ kemarin & Δ pagi→sore.
   - Input cepat + tombol shortcut: Nasi, Protein, Lemak, Sayur, Air Putih, Kopi Gula Aren, Es Teh Manis, Elektrolit, dan Karbo Cepat (`+Madu 17g`, `+Pisang 27g`).
   - **Salin Kemarin** & **Isi Sesuai Target** untuk input cepat.
   - **Validasi Anti-Typo:** Blokir merah otomatis jika BB di luar 45–95 kg (dapat diubah) atau gramasi tidak wajar; peringatan kuning untuk lonjakan BB ekstrem, karbo rendah di hari berat, protein kurang, dan hidrasi rendah.
   - **Upload To Summary (JSON v1)** + fallback **Share/Salin JSON** jika `SummaryTrain` belum terpasang.
   - **Salin/Share Brief Harian** siap tempel ke Gemini.
2. **Riwayat (`Riwayat`):**
   - Ringkasan 7 log terakhir + grafik tren BB pagi (garis batas kelas).
   - Klik entri untuk edit ulang, hapus per tanggal, atau **Backup JSON** seluruh riwayat.
3. **Target (`Target`):**
   - Kunci basis timbangan dengan dialog konfirmasi.
   - Edit profil atlet (`Wira`, `wira_u63`, `U-63 kg Putra`), target gramasi/air, ambang validasi, dan kalibrasi kalori/gula cair.

## Cara Push ke GitHub & Build APK
1. Buat repository baru di GitHub (mis. `tkd-intake-apk`).
2. Ekstrak file `TkdIntake_v1.0_GitHub.zip` — pastikan `settings.gradle.kts`, `build.gradle.kts`, folder `app/`, dan folder `.github/` berada di **root repository** (jangan dibungkus satu subfolder lagi).
3. Push lewat Git (paling aman karena folder tersembunyi `.github` ikut terbawa):
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Tkd Intake v1.0"
   git branch -M main
   git remote add origin https://github.com/<username>/tkd-intake-apk.git
   git push -u origin main
   ```
   *Jika upload lewat browser GitHub Web UI:* pastikan file workflow `.github/workflows/build-apk.yml` benar-benar ada (jika drag-drop mengabaikan folder titik `.github`, klik **Add file → Create new file**, ketik `.github/workflows/build-apk.yml`, lalu tempel isi file workflow).
4. Buka tab **Actions** → pilih workflow **Build Tkd Intake APK** → tunggu selesai (~1–3 menit) → unduh artifact **`TkdIntake-v1.0-debug`** (di dalamnya berisi `TkdIntake-v1.0-debug.apk`).

## Kontrak Data untuk SummaryTrain
Lihat file `SCHEMA_CONTRACT_V1.md`.
