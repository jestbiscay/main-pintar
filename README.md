# MainPintar — Aplikasi Pendamping Keluarga Cerdas

**Slogan:** *Kerja Tuntas, Main Puas.*

Aplikasi pendamping keluarga (*Parent App* & *Child App*) untuk mengatur waktu layar, memantau aplikasi, memfilter konten, melacak lokasi/zona aman, serta membuka kunci atau menambah durasi waktu layar setelah anak menuntaskan tugas rumah (PR), kuis pembelajaran sesuai jenjang, atau menggunakan PIN orang tua—dirancang *offline-first* dan hemat daya untuk kebutuhan sehari-hari.

---

## 🎯 Konsep Utama

Alih-alih memblokir secara kaku, MainPintar menggunakan **ekonomi token**:
- Anak **menghasilkan token** dengan menggunakan aplikasi "penghasil" (pendidikan, membaca, dll.)
- Token **dibelanjakan** untuk aplikasi hiburan
- Token bisa **ditukar** dengan waktu layar tambahan setelah menyelesaikan tugas/PR/kuis
- Health Connect (langkah/aktivitas) → bonus token
- Multi-child shared tablet dengan PIN/biometric switching

---

## 🏗 Arsitektur

`
app/                    # Compose UI, Hilt DI, Navigation
core/
  domain/               # 59+ model data, enum, Room entities
  data/                 # Room DAOs, Repositories, SyncManager, WorkManager
  engine/               # RulesEngine, EnforcementManager, HealthEarnEngine, SpendSafetyMonitor, ChildModeManager, PairingManager, KeywordBlockMonitor
  integrity/            # TamperDetector, PlayIntegrityChecker, IntegrityEvaluator (fail-closed)
  dpc/                  # DeviceOwnerManager, ProvisioningHelper (blokir uninstall, kiosk mode)
backend/
  functions/            # Firebase Cloud Functions (Node.js 20)
  firestore.rules       # Aturan keamanan per-keluarga
  storage.rules         # Avatar & receipt storage
`

---

## 🛡 Keamanan (vs. Aplikasi Referensi)

| Fitur | Referensi | MainPintar |
|---------|-----------|------------|
| Deteksi root | ❌ | ✅ su binaries, Magisk, test-keys, which su |
| Deteksi emulator | ❌ | ✅ Build props, hardware, fingerprint |
| Deteksi Frida | ❌ | ✅ Port 27042, /proc, maps, named pipes |
| Deteksi Xposed | ❌ | ✅ Class & jar checks |
| Verifikasi signature | ❌ | ✅ SHA-256 pinned at build time |
| Play Integrity | ✅ (fail-open) | ✅ **Fail-closed** (no token = no earning) |
| App Check | ✅ (fail-open) | ✅ Ditenegakan, no placeholder tokens |
| Device Owner (DPC) | ❌ | ✅ Blokir uninstall, kiosk, safe-boot disable |
| Certificate pinning | ❌ | ✅ OkHttp pinned ke Firebase |
| Obfuskasi kode | R8 default | ✅ Full R8 + ProGuard rules |

---

## 💰 Monetisasi — Tidak Ada (Gratis Sepenuhnya)

MainPintar **tidak memproses pembayaran**. Semua fitur berjalan di free-tier:

| Layanan | Free Tier |
|---------|-----------|
| Firebase Auth | Unlimited |
| Firestore | 50K reads / 20K writes / 20K deletes per hari |
| Cloud Functions | 2M invocations / bulan |
| FCM | Unlimited |
| Play Integrity | 10K requests / hari |
| Health Connect | Gratis (on-device) |

**Tidak ada Stripe, RevenueCat, atau SDK billing proprietary.**

---

## 🚀 Memulai

### Prasyarat
- Android Studio Koala+ (JDK 17)
- Firebase project (free tier)
- Google Play Console (untuk Play Integrity)

### 1. Clone & Konfigurasi
`ash
git clone <repo-url>
cd mainpintar
`

### 2. Firebase Setup
`ash
npm install -g firebase-tools
firebase login
firebase init  # Pilih: Functions, Firestore, Storage, Emulators
`

Salin google-services.json ke pp/.

### 3. Play Integrity
- Aktifkan Play Integrity API di Google Cloud Console
- Link ke Firebase project
- Tambahkan cloud project number ke PlayIntegrityChecker

### 4. Build & Jalankan
`ash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
`

### 5. Device Owner Provisioning (perlindungan uninstall)
`ash
# Factory reset device dulu (wajib)
adb shell dpm set-device-owner com.mainpintar/.core.dpc.MainPintarDeviceAdminReceiver
`

Atau scan QR code dari Pengaturan Orang Tua → Device Owner Setup.

---

## 📱 Alur Utama

### Setup Orang Tua
1. Masuk (Email/Google) → Buat keluarga
3. Tambah anak (nama, avatar, tanggal lahir)
4. Pasangkan perangkat anak (QR code)
5. Konfigurasi aturan aplikasi (penghasil/pengeluaran/diblokir)
6. Set batas harian, diminishing returns
7. Aktifkan Health Connect (opsional)
8. Provision Device Owner di HP anak

### Pengalaman Anak
1. Buka app → Lihat saldo token
2. Pakai aplikasi penghasil → Token terkumpul
3. Mau main game? Belanjakan token
4. Selesaikan tugas/PR/kuis → Dapat token bonus / unlock waktu
5. Health Connect (langkah/aktivitas) → Bonus token

### Shared Tablet
1. Orang tua setup tablet (PIN + daftar anak)
2. Anak pilih avatar → masuk PIN/biometric
3. Token & aturan mengikuti anak yang dipilih
4. Ganti anak kapan saja (butuh PIN)

### Child Mode (Pinjam HP Orang Tua)
1. Orang tua pilih "Mode Anak" → pilih anak → set durasi (5-180 menit)
2. Opsional: budget token, daftar aplikasi diizinkan/diblokir, PIN keluar
3. HP masuk mode anak → countdown timer terlihat
4. Otomatis keluar saat waktu habis atau budget token habis
4. Orang tua bisa keluar lebih awal dengan PIN

### QR Code Pairing
1. **Perangkat anak** (tanpa akun): Buka app → "Tambah Perangkat Anak" → generate QR
2. **Perangkat orang tua**: "Tambah Perangkat Anak" → scan QR kamera
3. Validasi QR milik orang tua → tandai SCANNED
4. Orang tua masukkan nama anak → pairing selesai → perangkat terhubung ke keluarga

---

## 🧪 Testing

`ash
# Unit tests
./gradlew test

# Instrumented tests (emulator)
./gradlew connectedAndroidTest

# Lint
./gradlew lint

# Security scan
./gradlew dependencyCheckAnalyze
`

---

## 📦 Checklist Rilis

- [ ] KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD di CI secrets
- [ ] google-services.json untuk Firebase project production
- [ ] Play Integrity ter-link ke production Play Console app
- [ ] ProGuard mapping di-upload ke Play Console
- [ ] Firebase Crashlytics aktif
- [ ] App signing by Google Play aktif
- [ ] Privacy policy URL di Play Console
- [ ] Data safety form lengkap

---

## 📄 Lisensi

MIT License — bebas untuk penggunaan pribadi dan komersial.

---

## 🙏 Penghargaan

- Android Jetpack, Compose, Hilt, Room, WorkManager teams
- Firebase, Health Connect untuk free-tier backends
- Komunitas open-source untuk inspirasi
