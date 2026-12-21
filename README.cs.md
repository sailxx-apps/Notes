[English](README.md) · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · **Čeština** · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — nejlepší aplikace pro poznámky a deník pro Android">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="Stáhnout pro Android"></a>&nbsp; &nbsp;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="Co je nového"></a>

**Okto Notes je nejlepší aplikace pro poznámky pro Android.** Poznámky, deník s náladami a denními pruhy a čtyři vizuální témata – v jedné lehké aplikaci bez reklam, bez účtů a bez internetu. Malý bratr z [Okto](https://github.com/sailxx/Okto) plánovač.

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="Funkce: poznámky, deník, editor, soukromí">

<details>
<summary><b>Více o funkcích</b></summary>

### 📝 Poznámky

Název a text, **7 barevných štítků**, oblíbené (dlouhé stisknutí karty) a fulltextové vyhledávání. V barevném tématu jsou poznámky rozloženy jako dvousloupcové dlaždice; v motivu Okto jako kompaktní seznam s časem poslední úpravy.

### 📔 Časopis

Jeden vstup za den, **nálada na stupnici 1–5**, A **řada dní v řadě**, 4týdenní tepelnou mapu a týdenní graf nálady. Klepnutím na den v pruhu týdne otevřete záznam pro daný den; klepněte na náladu a ihned vytvořte dnešní záznam.

### ✍️ Editor

Automatické ukládání na každé písmeno — neexistuje žádné tlačítko „Uložit“. Rychlé vložky: `• list`, `☐ task`, aktuální čas. Počítadlo slov a čas posledního uložení. Smazali jste omylem záznam? The **“Vrátit zpět”** tlačítko je tam 4 sekundy. Můžete připojit **fotografie a soubory** do poznámek a deníkových záznamů pomocí tlačítek Fotografie a Soubor; přílohy zůstanou na zařízení.

### 🔒 Soukromí

Vše je uloženo pouze v interní paměti telefonu. Jediné povolení je **Internet**, slouží výhradně k volitelné synchronizaci poznámek se Okto prostřednictvím vašeho účtu Google. Deník nikdy neopouští telefon. Pokud se nepřihlásíte, aplikace nic neodesílá.

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="Témata: Barevné, Okto , Okto Light a Custom">

<details>
<summary><b>Jak fungují témata</b></summary>

Nastavení otevřete pomocí ozubeného kola na hlavní obrazovce.

- **Barvitý** — hlavní téma: jemné pastelové karty a písmo Nunito.
- **Okto** — grafit ve stylu [Okto](https://sailxx-apps.github.io/Okto/): displej s číslicemi LCD, vyvýšenými tlačítky, Golos Text a JetBrains Mono .
- **Světlo Okto** — bílá verze Okto: stejný displej a tlačítka na světlém pozadí.
- **Zvyk** — vyberte si vzhled (Colorful nebo Okto ), světlý nebo tmavý režim a akcent z 12 barev nebo dolaďte odstín a sytost pomocí posuvníků. Celá paleta – pozadí, karty, displej a tlačítka – je vytvořena z jedné barvy a změny se projeví okamžitě.

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="Podle čísel: 1.8 MB , 0 oprávnění, 0 reklam, 4 motivy, 12 akcentů">

<details>
<summary><b>Instalovat</b></summary>

1. Stáhnout [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. Otevřete soubor v telefonu a povolte instalace z neznámých zdrojů.
3. Hotovo — Android 8.0 nebo novější.

</details>

<details>
<summary><b>Rozvoj</b></summary>

Kotlin 2.2 + Jetpack Compose (materiál 3), žádné závislosti na úložišti třetích stran: položky jsou v interním úložišti uchovávány jako JSON.

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

Potřebujete JDK 17+ a Android SDK (platforma 35).

Obrázky README jsou generovány v každém jazyce (texty jsou živé `tools/readme/strings.json`) — neupravujte SVG ručně:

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

Písma Nunito, Golos Text a JetBrains Mono jsou pod licencí SIL Open Font License 1.1.

</details>
