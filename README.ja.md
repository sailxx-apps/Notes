[English](README.md) · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · **日本語** · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — Android に最適なメモおよび日記アプリ">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="Android用ダウンロード"></a>&nbsp;&nbsp;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="新着情報"></a>

**Okto Notes は、Android に最適なメモアプリです。** メモ、気分や一日の記録を記録した日記、および 4 つのビジュアル テーマが、広告なし、アカウントなし、インターネットなしの 1 つの軽量アプリに組み込まれています。の弟 [Okto](https://github.com/sailxx/Okto) プランナー。

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="機能: メモ、ジャーナル、エディター、プライバシー">

<details>
<summary><b>機能の詳細</b></summary>

### 📝 注意事項

タイトルと本文, **7色のラベル**, お気に入り (カードの長押し) と全文検索。カラフルなテーマでは、メモが 2 列のタイルとしてレイアウトされます。 Okto テーマでは、最終編集時刻を含むコンパクトなリストとして表示されます。

### 📔 ジャーナル

エントリーは1日1回まで, **1 ～ 5 スケールの気分**, ある **数日連続**, 4 週間のヒート マップと週間のムード チャート。曜日ストリップをタップして、その日のエントリを開きます。気分をタップして、今日のエントリーをすぐに作成します。

### ✍️ エディタ

すべての文字が自動保存されます。「保存」ボタンはありません。クイックインサート: `• list`, `☐ task`, 現在の時刻。ワードカウンターと最後に保存した時刻。エントリを誤って削除してしまいましたか?の **“元に戻す”** ボタンは4秒間押し続けます。添付できます **写真とファイル** [写真] ボタンと [ファイル] ボタンを使用してメモや日記のエントリを作成します。添付ファイルはデバイス上に残ります。

### 🔒 プライバシー

すべては携帯電話の内部ストレージにのみ保存されます。唯一の許可は、 **インターネット**, Google アカウントを介してメモを Okto とオプションで同期するためにのみ使用されます。日記は決して携帯電話から離れることはありません。サインインしない場合、アプリは何も送信しません。

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="テーマ：カラフル、Okto、Oktoライト、カスタム">

<details>
<summary><b>テーマの仕組み</b></summary>

メイン画面の歯車で設定が開きます。

- **カラフル** — メインテーマはソフトパステルのカードとNunito書体です。
- **Okto** — のスタイルのグラファイト [Okto](https://sailxx-apps.github.io/Okto/): LCD の数字、盛り上がったキー、Golos Text および JetBrains Mono を備えたディスプレイ。
- **Oktoライト** — Okto の白バージョン: 明るい背景に同じディスプレイとキー。
- **カスタム** — 外観 (カラフルまたは Okto )、ライトモードまたはダークモード、12 色からのアクセントを選択するか、スライダーで色相と彩度を調整します。パレット全体 (背景、カード、ディスプレイ、ボタン) は単一の色で構築されており、変更は即座に反映されます。

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="数字で見ると: 1.8 MB 、権限 0、広告 0、テーマ 4、アクセント 12">

<details>
<summary><b>インストール</b></summary>

1. ダウンロード [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. 携帯電話でファイルを開き、不明なソースからのインストールを許可します。
3. 完了 — Android 8.0 以降。

</details>

<details>
<summary><b>発達</b></summary>

Kotlin 2.2 + Jetpack Compose (マテリアル 3)、サードパーティ ストレージの依存関係なし: エントリは内部ストレージに JSON として保持されます。

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

JDK 17+ および Android SDK (プラットフォーム 35) が必要です。

README の画像はあらゆる言語で生成されます (テキストは `tools/readme/strings.json`) — SVG を手動で編集しないでください:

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

Nunito、Golos Text、および JetBrains Mono フォントは、SIL オープン フォント ライセンス 1.1 の下にあります。

</details>
