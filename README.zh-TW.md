[English](README.md) · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · **繁體中文** · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — Android 的最佳筆記和日記應用程式">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="下載Android"></a>&nbsp;;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="什麼是新的"></a>

**Okto 筆記是 Android 最好的筆記應用程式。** 筆記，一本包含心情和一天的日誌，以及四個視覺主題 - 在一個輕量級應用程式中，沒有廣告，沒有帳戶，也沒有網路。的小弟弟 [Okto](https://github.com/sailxx/Okto) 規劃師。

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="功能：筆記、日記、編輯、隱私">

<details>
<summary><b>有關功能的更多信息</b></summary>

### 📝 筆記

標題和文字, **7個顏色標籤**, 收藏夾（長按卡片）和全文搜尋。在豐富多彩的主題中，筆記被佈置為兩列圖塊；在 Okto 主題中作為包含上次編輯時間的緊湊列表。

### 📔 雜誌

每天 1 次入場, **情緒以 1-5 級評分**, 一個 **連續幾天**, 4 週熱圖和每週情緒圖。點擊一周條中的某一天即可開啟當天的條目；點擊一種心情即可立即建立今天的條目。

### ✍️ 編輯

自動儲存每個字母 - 沒有「儲存」按鈕。快速插入: `• list`, `☐ task`, 當前時間。單字計數器和上次儲存的時間。不小心刪除了條目？這 **“撤銷”** 按鈕持續 4 秒。您可以附上 **照片和文件** 使用“照片”和“文件”按鈕查看筆記和日記條目；附件保留在設備上。

### 🔒 隱私

所有內容僅儲存在手機的內部記憶體中。唯一的權限是 **網際網路**, 僅用於透過您的 Google 帳戶與 Okto 進行可選的筆記同步。日記從來沒有離開過手機。如果您不登錄，應用程式不會發送任何內容。

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="主題：多彩、Okto、Okto 燈光和定制">

<details>
<summary><b>主題如何運作</b></summary>

設定開啟後主畫面會出現齒輪。

- **豐富多彩的** — 主題：柔和的粉彩卡片和 Nunito 字體。
- **Okto** — 石墨的風格 [Okto](https://sailxx-apps.github.io/Okto/): 帶有 LCD 數字、凸起按鍵、Golos Text 和 JetBrains Mono 的顯示器。
- **Okto 光** — Okto 的白色版本：淺色背景上的相同顯示器和按鍵。
- **風俗** — 從 12 種顏色中選擇外觀（彩色或 Okto）、淺色或深色模式以及強調色，或使用滑桿調整色調和飽和度。整個調色板——背景、卡片、顯示和按鈕——都是由單一顏色構建的，並且變化會立即顯示。

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="按數字：1.8 MB，0個權限，0個廣告，4個主題，12個口音">

<details>
<summary><b>安裝</b></summary>

1. 下載 [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. 在手機上開啟該檔案並允許來自未知來源的安裝。
3. 完成 — Android 8.0 或更新版本。

</details>

<details>
<summary><b>發展</b></summary>

Kotlin 2.2 + Jetpack Compose（材料 3），無第三方儲存依賴：條目在內部儲存中保留為 JSON。

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

您需要 JDK 17+ 和 Android SDK（平台 35）。

README 圖像以每種語言產生（文字以 `tools/readme/strings.json`) — 不要手動編輯 SVG:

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

Nunito、Golos Text 和 JetBrains Mono 字體均遵循 SIL 開放字體授權 1.1 。

</details>
