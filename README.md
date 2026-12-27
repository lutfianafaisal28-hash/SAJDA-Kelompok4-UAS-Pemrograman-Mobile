# SAJDA — Aplikasi Pengingat Waktu Sholat Berbasis Android

**SAJDA** adalah aplikasi pengingat sholat berbasis Android yang dikembangkan
sebagai **Project Tugas Akhir (UAS) Mata Kuliah Pemrograman Mobile**.

- **Dosen Pengampu:** Tantra, S.Kom
- **Program Studi:** Sistem Informasi — STMIK Bandung

## Kelompok 4

| Nama | NIM |
|---|---|
| Selpiya | 3224007 |
| Muhammad Mukhlis Rifdulloh | 3224012 |
| Luthi Faisal Patah | 3224018 |

## Fitur Utama

1. **Splash Screen** — layar pembuka aplikasi.
2. **Pemilihan Lokasi** — otomatis via GPS/jaringan (dengan dialog 8 kota
   alternatif bila izin ditolak/gagal) atau manual melalui peta interaktif
   Leaflet.js dalam WebView + pencarian wilayah Nominatim.
3. **Beranda (Home)** — jam digital real-time, tanggal Masehi & Hijriah,
   hitung mundur waktu sholat berikutnya, simulasi waktu demo, dan ringkasan
   jadwal hari ini.
4. **Jadwal Sholat** — Subuh, Dzuhur, Ashar, Maghrib, Isya dalam tab
   Harian, Mingguan (7 hari), dan Bulanan.
5. **Arah Kiblat** — kompas digital berbasis sensor accelerometer &
   magnetometer, sudut derajat, arah mata angin, jarak ke Ka'bah
   (rumus Haversine), indikator "MENGHADAP KIBLAT" (toleransi ±5°),
   dan tombol kalibrasi.
6. **Catatan Ibadah (Tracker)** — checklist sholat harian pada kalender
   horizontal bulanan beserta ringkasan pencapaian bulanan.
7. **Tasbih Digital** — penghitung dzikir dengan dropdown 5 bacaan
   (Subhanallah, Alhamdulillah, Allahu Akbar, Astaghfirullah,
   La ilaha illallah) atau teks bebas, target hitungan (bawaan 33),
   progress bar, tombol Reset, dan riwayat sesi.
8. **Pengaturan & Uji Notifikasi** — pengingat 10 menit sebelum sholat,
   notifikasi tepat waktu, suara adzan (`adzan_subuh.m4a` / `adzan_umum.m4a`),
   mode senyap, serta tombol pengujian notifikasi/audio.

## Teknologi

- Bahasa pemrograman **Kotlin** + tata letak antarmuka **XML** (Material 3)
- Android Studio, Android Gradle Plugin 9.4.1
- `minSdk = 24` (Android 7.0), `compileSdk/targetSdk = 37`
- Penyimpanan lokal privat `SharedPreferences` (`sajda_prefs` &
  `sajda_central_db`)
- Peta Leaflet 1.9.4 (WebView) + API Nominatim (membutuhkan internet;
  fitur inti lainnya berjalan offline)

## Cara Menjalankan

1. Clone repository ini:
   ```bash
   git clone https://github.com/lutfianafaisal28-hash/SAJDA-Kelompok4-UAS-Pemrograman-Mobile.git
   ```
2. Buka folder project di **Android Studio**, tunggu proses *Gradle Sync*.
3. Jalankan aplikasi pada emulator/perangkat Android (minimal Android 7.0).
4. Pada penggunaan pertama, izinkan akses **lokasi** dan **notifikasi**
   agar jadwal sholat, kompas kiblat, dan pengingat berfungsi.

> Catatan: berkas `local.properties` (path SDK di komputer masing-masing)
> tidak disertakan dalam repository dan tidak boleh di-commit.

## Dokumentasi

Panduan penggunaan lengkap aplikasi tersedia pada berkas
**Manual Book** (`ManualBook_Kelompok4.pdf`) yang dikumpulkan terpisah
bersama link repository ini.
