[English](README.md) · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · **한국어** · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">


<br>

<img src="assets/readme/hero-en.svg" width="100%" alt="Okto Notes — Android를 위한 최고의 메모 및 저널 앱">

<a href="https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk"><img src="assets/readme/btn-android-en.svg" height="52" alt="Android용 다운로드"></a>&nbsp; &nbsp;<a href="https://github.com/sailxx/Okto-Notes/releases/latest"><img src="assets/readme/btn-new-en.svg" height="52" alt="새로운 소식"></a>

**Okto Notes는 Android를 위한 최고의 메모 앱입니다.** 기분과 하루의 흐름, 네 가지 시각적 테마가 포함된 일기장인 Notes를 광고, 계정, 인터넷이 없는 하나의 가벼운 앱에 담았습니다. 남동생은 [Okto](https://github.com/sailxx/Okto) 입안자.

<br>

<img src="assets/readme/features-en.svg" width="100%" alt="기능: 메모, 저널, 편집자, 개인 정보 보호">

<details>
<summary><b>기능에 대해 자세히 알아보기</b></summary>

### 📝 메모

제목과 텍스트, **7가지 컬러 라벨**, 즐겨찾기(카드 길게 누르기) 및 전체 텍스트 검색. 다채로운 테마 노트는 2열 타일로 배치되어 있습니다. Okto 테마에 마지막 편집 시간이 포함된 간략한 목록으로 표시됩니다.

### 📔 신문

하루에 한 번 입장, **1~5단계의 기분**, 에이 **연속된 날들**, 4주 히트맵과 주간 기분 차트. 해당 요일의 항목을 열려면 주간 표시줄에서 요일을 탭하세요. 기분을 탭하면 오늘의 항목이 바로 생성됩니다.

### ✍️ 편집자

모든 문자에 자동 저장됩니다. "저장" 버튼이 없습니다. 빠른 삽입: `• list`, `☐ task`, 현재 시간. 단어 카운터와 마지막 저장 시간. 실수로 항목을 삭제하셨나요? 그만큼 **“끄르다”** 버튼이 4초 동안 표시됩니다. 첨부할 수 있습니다 **사진과 파일** 사진 및 파일 버튼을 사용하여 메모 및 업무 일지 항목에 추가 첨부 파일은 장치에 남아 있습니다.

### 🔒 은둔

모든 것은 휴대폰의 내부 저장소에만 저장됩니다. 유일한 허가는 **인터넷**, Google 계정을 통해 Okto와 메모를 선택적으로 동기화하는 데에만 사용됩니다. 일기장은 절대 전화기를 떠나지 않습니다. 로그인하지 않으면 앱에서 아무 것도 보내지 않습니다.

</details>

<br>

<img src="assets/readme/themes-en.svg" width="100%" alt="테마: 다채로운, Okto, Okto 조명 및 사용자 정의">

<details>
<summary><b>테마 작동 방식</b></summary>

메인 화면의 기어로 설정이 열립니다.

- **화려한** — 메인 테마: 부드러운 파스텔 카드와 Nunito 서체.
- **Okto** — 스타일의 흑연 [Okto](https://sailxx-apps.github.io/Okto/): LCD 숫자, 양각 키, Golos Text 및 JetBrains Mono가 있는 디스플레이.
- **Okto 라이트** — Okto의 흰색 버전: 밝은 배경에 동일한 디스플레이와 키가 있습니다.
- **관습** — 룩(컬러풀 또는 Okto ), 밝음 또는 어두움 모드와 12가지 색상의 강조를 선택하거나 슬라이더로 색조와 채도를 조정하세요. 배경, 카드, 디스플레이, 버튼 등 전체 팔레트는 단일 색상으로 구성되며 변경 사항이 즉시 표시됩니다.

</details>

<br>

<img src="assets/readme/numbers-en.svg" width="100%" alt="숫자로 보기: 1.8 MB , 권한 0개, 광고 0개, 테마 4개, 악센트 12개">

<details>
<summary><b>설치하다</b></summary>

1. 다운로드 [`OktoNotes.apk`](https://github.com/sailxx/Okto-Notes/releases/latest/download/OktoNotes.apk).
2. 휴대폰에서 파일을 열고 알 수 없는 소스로부터의 설치를 허용하세요.
3. 완료 — Android 8.0 이상.

</details>

<details>
<summary><b>개발</b></summary>

Kotlin 2.2 + Jetpack Compose(Material 3), 타사 저장소 종속성 없음: 항목은 내부 저장소에 JSON로 유지됩니다.

```bash
./gradlew assembleRelease   # APK in app/build/outputs/apk/release/
```

JDK 17+ 및 Android SDK(플랫폼 35)가 필요합니다.

README 이미지는 모든 언어로 생성됩니다(텍스트는 `tools/readme/strings.json`) — SVG를 직접 편집하지 마세요:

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

Nunito, Golos Text 및 JetBrains Mono 글꼴은 SIL Open Font License 1.1에 따릅니다.

</details>
