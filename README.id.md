[English](README.md) · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · **Bahasa Indonesia** · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — aplikasi catatan dan jurnal terbaik untuk Android">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="Unduh untuk Android"></a>&nbsp; & nbsp;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="Apa yang baru"></a>

**Okto Notes adalah aplikasi catatan terbaik untuk Android.** Catatan, jurnal dengan suasana hati dan rutinitas harian, serta empat tema visual — dalam satu aplikasi ringan tanpa iklan, tanpa akun, dan tanpa internet. Adik laki-laki dari [Okto](https://github.com/sailxx/Okto) perencana.

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="Fitur: catatan, jurnal, editor, privasi">

<details>
<summary><b>Lebih lanjut tentang fiturnya</b></summary>

### 📝 Catatan

Judul dan teks, **7 label warna**, favorit (tekan lama kartu) dan pencarian teks lengkap. Dalam tema warna-warni, catatan ditata sebagai ubin dua kolom; dalam tema Okto sebagai daftar ringkas dengan waktu pengeditan terakhir.

### 📔 Jurnal

Satu entri per hari, **suasana hati pada skala 1–5**, A **rentetan hari berturut-turut**, peta panas 4 minggu dan grafik suasana hati mingguan. Ketuk satu hari dalam satu minggu untuk membuka entri hari itu; ketuk suasana hati untuk segera membuat entri hari ini.

### ✍️ Editor

Simpan otomatis pada setiap huruf — tidak ada tombol “Simpan”. Sisipan cepat: `• list`, `☐ task`, waktu saat ini. Penghitung kata dan waktu penyimpanan terakhir. Menghapus entri secara tidak sengaja? Itu **“Membuka”** tombol ada di sana selama 4 detik. Anda dapat melampirkan **foto dan file** ke catatan dan entri jurnal dengan tombol Foto dan File; lampiran tetap ada di perangkat.

### 🔒 Pribadi

Semuanya hanya tersimpan di penyimpanan internal ponsel. Satu-satunya izin adalah **Internet**, digunakan hanya untuk sinkronisasi opsional catatan dengan Okto melalui akun Google Anda. Buku harian itu tidak pernah lepas dari telepon. Jika Anda tidak masuk, aplikasi tidak mengirimkan apa pun.

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="Tema: Berwarna-warni, Okto, Okto Ringan dan Kustom">

<details>
<summary><b>Cara kerja tema</b></summary>

Pengaturan terbuka dengan roda gigi di layar utama.

- **Berwarna-warni** — tema utama: kartu pastel lembut dan jenis huruf Nunito.
- **Okto** — grafit dalam gaya [Okto](https://sailxx-apps.github.io/Okto/): tampilan dengan angka LCD, tombol timbul, Golos Text dan JetBrains Mono .
- **Okto Cahaya** — versi putih Okto : tampilan dan tombol yang sama dengan latar belakang terang.
- **Kebiasaan** — pilih tampilan (Warna-warni atau Okto ), mode terang atau gelap dan aksen dari 12 warna, atau sesuaikan rona dan saturasi dengan penggeser. Seluruh palet — latar belakang, kartu, tampilan, dan tombol — dibuat dari satu warna, dan perubahan langsung terlihat.

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="Berdasarkan angka: 1.8 MB, 0 izin, 0 iklan, 4 tema, 12 aksen">

<details>
<summary><b>Memasang</b></summary>

1. Unduh [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. Buka file di ponsel Anda dan izinkan penginstalan dari sumber yang tidak dikenal.
3. Selesai — Android 8.0 atau lebih baru.

</details>

<details>
<summary><b>Perkembangan</b></summary>

Kotlin 2.2 + Jetpack Compose (Materi 3), tidak ada ketergantungan penyimpanan pihak ketiga: entri disimpan sebagai JSON di penyimpanan internal.

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

Anda memerlukan JDK 17+ dan Android SDK (platform 35).

Gambar README dihasilkan dalam setiap bahasa (teks ada dalam bahasa tersebut `tools/readme/strings.json`) — jangan mengedit SVG dengan tangan:

```bash
cd tools/readme && npm install && node build.mjs
```

```
app/src/main/java/com/okto/notes/
├── MainActivity.kt        — entry point, applies the theme
├── OktoViewModel.kt       — state, autosave, day streak
├── data/                  — entry model, JSON storage, theme settings
└── ui/                    — theme and palettes, components, screens
```

Font Nunito, Golos Text dan JetBrains Mono berada di bawah Lisensi Font Terbuka SIL 1.1.

</details>
