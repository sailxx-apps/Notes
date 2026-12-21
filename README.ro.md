[English](README.md) · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · **Română** · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — cea mai bună aplicație de note și jurnal pentru Android">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="Descărcați pentru Android"></a>&nbsp; &nbsp;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="Ce este nou"></a>

**Okto Notes este cea mai bună aplicație de note pentru Android.** Note, un jurnal cu stări de spirit și semne de zi și patru teme vizuale — într-o singură aplicație ușoară, fără reclame, fără conturi și fără internet. Fratele mai mic al [Okto](https://github.com/sailxx/Okto) planificator.

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="Caracteristici: note, jurnal, editor, confidențialitate">

<details>
<summary><b>Mai multe despre caracteristici</b></summary>

### 📝 Note

Un titlu și un text, **7 etichete colorate**, favorite (apăsați lung pe un card) și căutare full-text. În tema colorată, notele sunt așezate ca plăci cu două coloane; în tema Okto ca o listă compactă cu ora ultimei editări.

### 📔 Jurnal

O intrare pe zi, **starea de spirit pe o scară de la 1 la 5**, o **serie de zile la rând**, o hartă termică de 4 săptămâni și o diagramă săptămânală a stării de spirit. Atingeți o zi din banda săptămânii pentru a deschide intrarea pentru ziua respectivă; atingeți o dispoziție pentru a crea imediat intrarea de astăzi.

### ✍️ Editor

Salvare automată pentru fiecare literă - nu există niciun buton „Salvare”. Inserții rapide: `• list`, `☐ task`, ora curentă. Un numărător de cuvinte și ora ultimei salvări. Ați șters o intrare accidental? The **“Anula”** butonul este acolo timp de 4 secunde. Puteți atașa **fotografii și fișiere** la note și înregistrări de jurnal cu butoanele Foto și Fișier; atașamentele rămân pe dispozitiv.

### 🔒 Confidențialitate

Totul este stocat doar în memoria internă a telefonului. Singura permisiune este **Internet**, utilizat exclusiv pentru sincronizarea opțională a notelor cu Okto prin contul dvs. Google. Jurnalul nu părăsește niciodată telefonul. Dacă nu vă conectați, aplicația nu trimite nimic.

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="Teme: colorat, Okto, Okto Lumină și personalizat">

<details>
<summary><b>Cum funcționează temele</b></summary>

Setările se deschid cu roata de pe ecranul principal.

- **Colorat** — tema principală: cărți pastelate moi și caracterul Nunito.
- **Okto** — grafit în stilul de [Okto](https://sailxx-apps.github.io/Okto/): un afișaj cu cifre LCD, taste ridicate, Golos Text și JetBrains Mono .
- **Okto Lumină** — versiunea albă a Okto: același afișaj și taste pe un fundal deschis.
- **Personalizat** — alegeți aspectul (colorat sau Okto), modul deschis sau întunecat și un accent din 12 culori sau reglați nuanța și saturația cu glisoare. Întreaga paletă - fundal, carduri, afișaj și butoane - este construită dintr-o singură culoare, iar modificările apar instantaneu.

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="După numere: 1.8 MB , 0 permisiuni, 0 reclame, 4 teme, 12 accente">

<details>
<summary><b>Instala</b></summary>

1. Descărcați [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. Deschideți fișierul pe telefon și permiteți instalările din surse necunoscute.
3. Terminat — Android 8.0 sau mai nou.

</details>

<details>
<summary><b>Dezvoltare</b></summary>

Kotlin 2.2 + Jetpack Compose (Material 3), fără dependențe de stocare terță parte: intrările sunt păstrate ca JSON în stocarea internă.

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

Aveți nevoie de JDK 17+ și Android SDK (platforma 35).

Imaginile README sunt generate în fiecare limbă (textele trăiesc în `tools/readme/strings.json`) — nu editați SVG-urile manual:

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

Fonturile Nunito, Golos Text și JetBrains Mono se află sub Licența pentru fonturi deschise SIL 1.1 .

</details>
