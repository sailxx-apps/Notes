[English](README.md) · [العربية](README.ar.md) · **简体中文** · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — Android 的最佳笔记和日记应用程序">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="下载Android"></a>&nbsp;;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="什么是新的"></a>

**Okto 笔记是 Android 最好的笔记应用程序。** 笔记，一本包含心情和一天的日志，以及四个视觉主题 - 在一个轻量级应用程序中，没有广告，没有帐户，也没有互联网。的小弟弟 [Okto](https://github.com/sailxx/Okto) 规划师。

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="功能：笔记、日记、编辑、隐私">

<details>
<summary><b>有关功能的更多信息</b></summary>

### 📝 笔记

标题和文字, **7个颜色标签**, 收藏夹（长按卡片）和全文搜索。在丰富多彩的主题中，笔记被布置为两列图块；在 Okto 主题中作为包含上次编辑时间的紧凑列表。

### 📔 杂志

每天 1 次入场, **情绪按 1-5 级评分**, 一个 **连续几天**, 4 周热图和每周情绪图。点击一周条中的某一天即可打开当天的条目；点击一种心情即可立即创建今天的条目。

### ✍️ 编辑

自动保存每个字母 - 没有“保存”按钮。快速插入: `• list`, `☐ task`, 当前时间。单词计数器和上次保存的时间。不小心删除了条目？这 **“撤消”** 按钮持续 4 秒。您可以附上 **照片和文件** 使用“照片”和“文件”按钮查看笔记和日记条目；附件保留在设备上。

### 🔒 隐私

所有内容仅存储在手机的内部存储器中。唯一的权限是 **互联网**, 仅用于通过您的 Google 帐户与 Okto 进行可选的笔记同步。日记从来没有离开过手机。如果您不登录，应用程序不会发送任何内容。

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="主题：多彩、Okto、Okto 灯光和定制">

<details>
<summary><b>主题如何运作</b></summary>

设置打开后主屏幕上会出现齿轮。

- **丰富多彩的** — 主题：柔和的粉彩卡片和 Nunito 字体。
- **Okto** — 石墨的风格 [Okto](https://sailxx-apps.github.io/Okto/): 带有 LCD 数字、凸起按键、Golos Text 和 JetBrains Mono 的显示屏。
- **Okto 光** — Okto 的白色版本：浅色背景上的相同显示屏和按键。
- **风俗** — 从 12 种颜色中选择外观（彩色或 Okto）、浅色或深色模式以及强调色，或使用滑块调整色调和饱和度。整个调色板——背景、卡片、显示和按钮——都是由单一颜色构建的，并且变化会立即显示。

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="按数字：1.8 MB，0个权限，0个广告，4个主题，12个口音">

<details>
<summary><b>安装</b></summary>

1. 下载 [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. 在手机上打开该文件并允许来自未知来源的安装。
3. 完成 — Android 8.0 或更新版本。

</details>

<details>
<summary><b>发展</b></summary>

Kotlin 2.2 + Jetpack Compose（材料 3），无第三方存储依赖：条目在内部存储中保留为 JSON。

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

您需要 JDK 17+ 和 Android SDK（平台 35）。

README 图像以每种语言生成（文本以 `tools/readme/strings.json`) — 不要手动编辑 SVG:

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

Nunito、Golos Text 和 JetBrains Mono 字体均遵循 SIL 开放字体许可证 1.1 。

</details>
