# Shen Media

Aplikasi Android yang menampilkan dock shortcut (YouTube, Netflix, radio, dst) full-screen di layar head unit mobil lewat Android Auto, hanya aktif saat mobil terparkir. MVP ini fokus ke engine inti: proyeksi dock ke layar mobil, WebView dengan dukungan EME/Widevine L3 untuk Netflix dkk, ad-block dasar, dan radio bawaan lewat ExoPlayer.

Output tahap ini adalah **APK untuk sideload** (dipasang langsung, bukan dari Play Store) — belum ada alur rilis resmi/Play Console.

## Menjalankan

1. Buka folder ini di Android Studio. Saat sync pertama kali, Android Studio akan membuat Gradle wrapper (`gradlew` / `gradlew.bat`) secara otomatis jika belum ada — environment yang dipakai untuk membuat proyek ini tidak punya JDK/Gradle untuk membuatnya langsung.
2. Jalankan modul `app` di ponsel Android (API 26+) seperti aplikasi biasa dulu untuk mengatur dock, login, dan coba toggle "Anggap sedang parkir".
3. Di ponsel, aktifkan **Android Auto → Pengaturan → tentang → ketuk versi beberapa kali → menu developer → Unknown sources**.
4. Hubungkan ke head unit asli, atau pakai [Android Auto Desktop Head Unit (DHU)](https://developer.android.com/training/cars/testing) untuk simulasi di komputer.
5. Dari layar mobil/DHU, buka ikon "Shen Media" — ini otomatis mengarah ke tampilan dock mobil (`CarDisplayActivity`), bukan layar pengaturan ponsel.
6. Tampilan dock terkunci ("Parkir dulu untuk menonton") sampai mobil benar-benar diam cukup lama, atau toggle manual di ponsel diaktifkan untuk keperluan uji coba.
7. Untuk APK yang bisa dipasang langsung di ponsel lain: `Build > Generate Signed Bundle / APK` di Android Studio, atau `gradlew assembleDebug` setelah wrapper tersedia.

## Struktur

- `content/` — model shortcut & katalog (default dari `assets/shortcuts_default.json`, disimpan ulang di SharedPreferences setelah diedit)
- `engine/` — `WebShortcutEngine`, cache kecil WebView per shortcut supaya switch antar shortcut cepat
- `block/` — ad-block berbasis daftar host (`assets/adblock_hosts.txt`)
- `parked/` — `ParkedStateMonitor`, deteksi parkir dari kecepatan GPS + override manual
- `car/` — `CarDisplayActivity` (dock di layar mobil) & `CarDisplayDetector` (deteksi mode mobil)
- `radio/` — `RadioPlayerService`, pemutaran stream radio via ExoPlayer sebagai foreground service
- `ui/phone/` — `MainActivity` (pengaturan dock & login dari ponsel)

## Di luar cakupan MVP ini (v2)

Lirik tersinkron, mode "Motion" di samping Maps, modul TV, tema ambience, payment/licensing, dan katalog shortcut via remote config.

## Catatan kompatibilitas

Hasil bisa berbeda di tiap kombinasi ponsel + head unit, terutama untuk Netflix/HBO/Prime (kualitas terbatas ke SD karena Widevine L3) dan untuk deteksi "parkir" di head unit yang tidak melaporkan kecepatan secara akurat. Coba dulu di mobil sungguhan sebelum dipakai rutin.
