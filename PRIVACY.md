# Privasi CalmFocus · Privacy notice

**v1.0.0 · 15 Desember 2026**

## Bahasa Indonesia

- **Aksesibilitas.** Saat layanan aktif, Android memberi CalmFocus akses ke isi jendela aktif. Aplikasi memeriksa nama paket dan, di browser yang didukung, teks bilah alamat untuk mencocokkan aturan secara lokal. Saat akses dicegah, log dapat memuat nama target yang Anda atur, kategori, waktu, dan alasan.
- **Penggunaan.** Aplikasi membaca daftar aplikasi yang bisa dibuka serta, dengan izin, riwayat penggunaan Android untuk menghitung waktu layar, kuota, dan laporan. Android mengelola riwayat aslinya.
- **Penyimpanan.** Room dan preferensi Android menyimpan aturan, catatan aktivitas, pengaturan, informasi profil dan mitra jika diisi, serta waktu akses sementara. PIN baru disimpan dalam bentuk hash dengan salt. Data lokal digunakan bersama oleh sesi pada perangkat yang sama. Android dapat mencadangkan data sesuai pengaturan perangkat. Jangan menganggap basis data terenkripsi oleh aplikasi.
- **Layanan luar.** APK v1.0.0 menggunakan mode tamu. Pada build dengan Firebase, pendaftaran dan login mengirimkan data autentikasi ke [Firebase Authentication](https://firebase.google.com/support/privacy). Aplikasi dapat meminta font dari Google Play Services. Aturan dan log tidak dikirim ke Firebase oleh kode CalmFocus.
- **Pilihan Anda.** Notifikasi dapat terlihat di layar kunci. Ekspor JSON memuat aturan termasuk domain dan nama paket. Lokasi penyimpanan yang Anda pilih bisa tersinkron ke cloud. Berbagi laporan membuka menu berbagi Android. Jika mitra diatur, akses darurat dapat membuka draf email berisi alasan dan durasi. Periksa penerima sebelum mengirim.
- **Penghapusan.** Cabut izin di pengaturan Android. Reset di CalmFocus menghapus aturan, log, PIN dan preferensi lokal. Keluar dari akun mempertahankan data lokal. Reset tidak menghapus akun Firebase, riwayat milik Android, cadangan, ekspor atau pesan yang sudah dikirim.

## English

- **Accessibility.** Enabling the service grants access to active window content. CalmFocus checks the foreground package and inspects address bar text in supported browsers to match rules locally. A block can log the configured target, category, timestamp and reason.
- **Usage.** CalmFocus reads launchable app names and, with usage access, Android usage history to calculate screen time, quotas and reports. Android controls the underlying history.
- **Storage.** Room and Android preferences hold rules, activity logs, settings, optional profile and partner details, and temporary access deadlines. New PINs are salted and hashed. Sessions on the same device share local data. Android backups may include app data depending on device settings. The app does not encrypt the database itself.
- **External services.** The v1.0.0 APK uses guest mode. In Firebase-enabled builds, registration and login send account information to [Firebase Authentication](https://firebase.google.com/support/privacy). The app may request fonts through Google Play Services. CalmFocus does not send rules or logs to Firebase.
- **Your choices.** Notifications may appear on the lock screen. JSON exports include rules with domains and package names. Your selected storage provider may sync them to the cloud. Sharing a report opens the Android share sheet. Emergency access may open an email draft with the reason and duration if a partner is configured. Review the recipient before sending.
- **Deletion.** Revoke permissions in Android settings. Signing out keeps local data. Reset clears local rules, logs, PIN and preferences. It leaves Firebase accounts, Android usage history, backups, exported files and previously sent messages intact.

[Pelaporan keamanan · Security reporting](SECURITY.md)
