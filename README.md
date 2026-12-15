# CalmFocus

[English](README.en.md) · [Panduan penggunaan](#mulai-menggunakan) · [Privasi](PRIVACY.md) · [Keamanan](SECURITY.md) · [Kontribusi](CONTRIBUTING.md)

**Android 7.0+** · [Unduh APK v1.0.0](https://github.com/RyuusantaraProjects/CalmFocus-Fix/releases/tag/v1.0.0) · [Lisensi MIT](LICENSE)

APK ini menggunakan **mode tamu**. Login dan tab Laporan memerlukan build dengan konfigurasi Firebase. Jika Anda sudah memasang APK debug, tanda tangannya berbeda. Menghapus instalasi lama dapat menghilangkan data lokal.

## Mengapa saya membuat CalmFocus

Pernah membuka ponsel untuk membalas satu pesan sebelum tidur? Setelah itu, Anda menonton satu video, lalu satu lagi. Saat akhirnya melihat jam, ternyata sudah lewat satu jam dari waktu tidur yang Anda rencanakan.

Saya mengembangkan **CalmFocus** sendiri sebagai proyek pribadi untuk membantu orang yang merasa kecanduan ponsel atau kesulitan mengendalikan waktu layar. Saya juga ingin memberi Anda cara untuk membatasi akses ke situs yang kontennya Anda rasa berdampak buruk bagi diri Anda.

Saya ingin agar keputusan yang Anda buat saat pikiran sedang tenang tetap bisa membantu ketika dorongan untuk terus menggulir layar muncul. Misalnya, Anda bisa membatasi aplikasi video hingga 30 menit sehari dan memblokir situs tertentu menjelang tidur. Saat batas tercapai, CalmFocus menawarkan jeda napas satu menit.

Harapan saya, jeda singkat itu memberi Anda waktu untuk bertanya, *“Tadi saya membuka ponsel untuk apa?”* Kalau pesannya sudah terbalas, mungkin sudah waktunya meletakkan ponsel dan beristirahat.

## Tampilan aplikasi

Gambar berikut diambil dari antarmuka Android dengan Robolectric, menggunakan data contoh dan izin yang belum aktif.

<p>
  <img src="docs/screenshots/welcome.png" width="31%" alt="Layar pembuka / Welcome">
  <img src="docs/screenshots/home.png" width="31%" alt="Beranda / Dashboard">
  <img src="docs/screenshots/rules.png" width="31%" alt="Aturan situs / Website rules">
</p>

## Ikut mencoba

Coba tambahkan aturan untuk `example.org` dan lihat apakah jeda muncul di browser Anda. [Bagikan hasilnya di GitHub](https://github.com/RyuusantaraProjects/CalmFocus-Fix/issues/new?template=feedback.yml). Cerita tentang apa yang membantu atau membingungkan memudahkan saya menentukan perbaikan berikutnya. Jangan sertakan riwayat pribadi atau PIN.

## Mulai menggunakan

1. Pasang APK di Android 7.0 (API 24) atau lebih baru.
2. Pilih **Lanjutkan sebagai Tamu** untuk menggunakan fungsi lokal. Jika Firebase sudah dikonfigurasi, Anda juga bisa mendaftar, membuka tautan verifikasi email, lalu masuk. Tab **Laporan** memerlukan akun terverifikasi.
3. Buka setiap pengaturan izin yang diperlukan. Kembali ke CalmFocus untuk memeriksa statusnya.
4. Buat PIN enam digit dan ulangi untuk konfirmasi. Simpan PIN dengan aman. Setelah tiga kesalahan berturut-turut, verifikasi ditunda selama 15 menit.
5. Aktifkan **Mode Fokus** di Beranda. Gunakan **Blokir** untuk situs dan **Batas App** untuk aplikasi yang terpasang.

| Izin | Kegunaan |
| --- | --- |
| Aksesibilitas | Mengenali aplikasi di layar dan membaca bilah alamat browser yang didukung untuk mencocokkan aturan. |
| Tampil di atas aplikasi lain | Membantu menampilkan layar jeda saat Android membatasi pembukaan layar dari latar belakang. |
| Akses data penggunaan | Menghitung waktu layar dan kuota harian. Tanpa izin ini, statistik tidak tersedia dan kuota tidak dapat ditegakkan. |
| Notifikasi | Menampilkan pengingat yang dipilih di Pengaturan. Android 13 ke atas meminta persetujuan saat mengaktifkannya. |

Jika izin dilewati, buka pengaturan Android untuk mengaktifkannya. Periksa hasilnya di **Pengaturan → Status Sistem & Offline**. Android dan beberapa produsen perangkat membatasi aksesibilitas untuk APK yang dipasang di luar toko aplikasi. Pastikan sumber APK tepercaya sebelum memberikan akses.

## Cara kerja aturan

- Masukkan domain atau URL, misalnya `https://www.example.org/berita`. Aturan berlaku untuk `example.org` dan subdomainnya. Pencocokan bergantung pada bilah alamat yang tersedia melalui aksesibilitas. Browser dengan bilah tersembunyi dan tampilan web di dalam aplikasi dapat luput.
- Situs permanen diblokir sepanjang hari selama Mode Fokus aktif. Untuk situs terjadwal, gunakan jam lokal dalam format `HH:mm`. Jadwal dimulai Senin sampai Jumat, termasuk jam mulai dan berakhir tepat pada jam selesai. Misalnya, Jumat pukul 22.00 hingga 06.00 berakhir Sabtu pagi.
- Rutinitas di **Jadwal Jam** menambahkan waktu blokir untuk semua situs terjadwal. Rutinitas tidak mengubah aturan permanen atau kuota aplikasi.
- Pilih aplikasi terpasang atau masukkan nama paketnya. Kuota menggunakan pemakaian sejak tengah malam, termasuk waktu sebelum aturan dibuat. Pembaruan dapat tertunda beberapa detik. Riwayat 7 dan 30 hari bergantung pada data yang masih disediakan Android.
- Akses darurat memerlukan jeda 15 menit. Konfirmasi membuka target selama 15, 30, atau 60 menit. Jika mitra diatur, tinjau dan kirim pesan di aplikasi email. CalmFocus tidak mengirim email secara otomatis.
- Pengingat dua jam dan laporan Minggu sore mengikuti penjadwalan Android. Penghemat baterai dapat menunda notifikasi.

## Menjalankan dari kode sumber

Saya membangun CalmFocus untuk Android dengan Kotlin dan Jetpack Compose. Aplikasi menyimpan aturan, pengaturan, dan catatan aktivitas di perangkat menggunakan Room dan preferensi Android.

Gunakan JDK 21, Android SDK Platform **36.1**, Build Tools **36.0.0**, dan Platform Tools. Gradle Wrapper sudah disertakan. Atur `ANDROID_HOME` atau buat `local.properties` berisi `sdk.dir=/lokasi/Android/Sdk`. Koneksi internet diperlukan untuk unduhan dependensi pertama.

```sh
git clone https://github.com/RyuusantaraProjects/CalmFocus-Fix.git
cd CalmFocus-Fix
./gradlew assembleDebug
# Dengan perangkat USB yang mengizinkan debugging
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Di Windows gunakan `gradlew.bat`. Android Studio juga bisa membuka direktori proyek dan menjalankan modul `app`. APK debug memakai kunci debug lokal. Pembaruan instalasi memerlukan tanda tangan yang sama.

### Firebase Authentication

1. Daftarkan aplikasi Android dengan ID `com.aistudio.calmfocus.fuwyzy` di Firebase Console.
2. Aktifkan **Authentication → Sign-in method → Email/Password**.
3. Simpan konfigurasi proyek di `app/google-services.json`, lalu bangun ulang APK.

Tanpa konfigurasi tersebut, build debug tetap dapat digunakan sebagai tamu. Peringatan Google Services saat build dapat diabaikan untuk mode ini. Login, pendaftaran, dan verifikasi email memerlukan koneksi ke Firebase. Hindari memasukkan berkas konfigurasi dan kunci penandatanganan ke Git.

### Pengujian dan rilis

```sh
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew connectedDebugAndroidTest
```

Dua perintah pertama dapat dijalankan tanpa perangkat. Perintah ketiga memerlukan emulator atau perangkat Android. Laporan tes lokal ada di `app/build/reports/tests/testDebugUnitTest/index.html`.

Sebelum distribusi, uji pada ponsel sasaran. Coba buka situs yang diblokir dan domain lain yang mirip, habiskan kuota aplikasi, periksa pergantian hari, cabut dan aktifkan lagi izin, lalu uji login serta notifikasi. Periksa juga bahwa pengaturan tetap tersimpan setelah aplikasi dibuka ulang.

Untuk APK rilis gunakan keystore milik pengelola aplikasi dengan alias `upload`. Tetapkan variabel lingkungan `KEYSTORE_PATH`, `STORE_PASSWORD`, dan `KEY_PASSWORD`, kemudian jalankan `./gradlew assembleRelease`. Simpan keystore dan kata sandi di tempat aman.

## Data dan privasi

Aturan dan riwayat lokal digunakan bersama oleh sesi di perangkat yang sama. Keluar dari akun mempertahankan data lokal. Ekspor JSON menyimpan aturan ke lokasi pilihan Anda tanpa PIN atau kredensial. Reset menghapus aturan, log, PIN, dan pengaturan CalmFocus. Akun Firebase, statistik milik Android, serta berkas yang sudah diekspor tetap ada.
