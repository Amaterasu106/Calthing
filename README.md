<div align="center">
  <img src="./assets/icon.png" alt="Calthing Icon" width="112" />
  <h1>Calthing — CALC(1)</h1>
  <p><strong>Nothing OS × Material 3 Expressive dot-matrix calculator for Android</strong> — exact BigDecimal math, zero ads, zero tracking, zero permissions.</p>
  <p>
    <a href="https://github.com/Amaterasu106/Calthing/releases/latest">
      <img src="https://img.shields.io/github/v/release/Amaterasu106/Calthing?style=flat-square&color=D71921" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/Package_ID-com.calthing.app-1C1C1C?style=flat-square" alt="Package ID: com.calthing.app" />
    <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26–35)-141414?style=flat-square" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Permissions-None-1C1C1C?style=flat-square" alt="Zero Permissions" />
    <img src="https://img.shields.io/badge/License-MIT-EAEAEA?style=flat-square" alt="MIT License" />
  </p>
  <p>Package ID: <code>com.calthing.app</code></p>
</div>

---

## Features
- **Nothing OS × M3E Design:** Bundled rounded **Doto** dot-matrix typography (`Bold` / `ExtraBold` / `Black`), subtle dot-grid Canvas backdrop, `CALC(1)` brand header with active status indicators (`READY` / `OP +` / `ERR`), and `DOT//MATRIX` readout.
- **Expressive Morphing Keypad:** Borderless flat fills with distinct M3E shapes per key role — soft squircles (26% → 48% spring morph on press) for digits, stadium pills for functions (`AC`, `⌫`, `%`, `±`), inverted 4-lobe clover shapes (+6° press spring) for operators, and an 8-lobe Nothing Red `#D71921` badge (-8° press spring) for `=`.
- **Dual Persistent Theme:** Switch seamlessly between **Pure Black Dark Mode** (`#000000`, default) and **Light Mode** (`#EAEAEA`) via the animated Sun/Moon pill toggle, persisted with DataStore Preferences.
- **Exact `BigDecimal` Engine:** Eliminates floating-point drift (`0.1 + 0.2 = 0.3`), supports chained operations, `%`, `±`, backspace, repeated `=`, live comma grouping, scientific notation fallback (`≥ 1e12` or `< 1e-7`), and graceful `DIV/0` / `ERROR` auto-recovery.
- **Room History Drawer:** Slide-up `ModalBottomSheet` storing up to the latest 100 calculations with timestamps, tap-to-restore into the calculator, empty state, and `CLEAR` with instant `UNDO` snackbar.
- **Tactile & Accessible:** Haptic feedback on every keypress, long-press result to copy to clipboard, edge-to-edge `WindowInsets`, adaptive portrait/landscape/foldable layouts, and full TalkBack `contentDescription` support.
- **100% Offline & Private:** Zero permissions, zero analytics, zero ads.

## Screenshots
<p align="center">
  <img src="./screenshots/Screenshot_20261230-114652.png" alt="Calthing Dark Mode" width="240" />
  <img src="./screenshots/Screenshot_20261230-114658.png" alt="Calthing Light Mode" width="240" />
  <img src="./screenshots/Screenshot_20261230-114735.png" alt="Calthing History Sheet" width="240" />
</p>

## Download
Grab the latest signed release APK from [Releases](https://github.com/Amaterasu106/Calthing/releases/latest) (`Calthing-v1.0.0.apk`, package ID `com.calthing.app`, ~1.4 MB, R8-minified).

## Build From Source
Requires JDK 17+ and Android SDK Platform 35:
```bash
./gradlew testDebugUnitTest assembleDebug
```
To build an R8-shrunk release APK:
```bash
./gradlew assembleRelease
```

## License
MIT © 2026 [Amaterasu106](https://github.com/Amaterasu106)
