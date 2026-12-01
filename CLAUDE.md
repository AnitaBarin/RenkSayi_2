# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

RenkSayi_2 is a single-module Android app (`:app`, package `com.example.renksayi_2`) written in Java. It is an early-stage timed grid game for children. Code comments and identifiers are mostly in Turkish (e.g. `Oyunum` = "my game", `langSec` = language select, `zorluk` = difficulty, `bittiMi` = "is it finished", `sayilar` = numbers).

- Migration to Kotlin + Jetpack Compose + MVVM is in progress. New code goes in `domain/` (pure Kotlin, no Android imports), `viewmodel/` and `ui/` under `com.example.renksayi_2`. The legacy Java classes stay in place until the Compose UI replaces them.
- AGP 9.5.1 (built-in Kotlin, so the `org.jetbrains.kotlin.android` plugin is deliberately **not** applied), Compose compiler plugin `org.jetbrains.kotlin.plugin.compose` 2.4.20, Gradle wrapper 9.6.0, Java/JVM target 17.
- compileSdk/targetSdk 34, minSdk 30. AndroidX and Compose versions (Compose BOM 2024.12.01, activity-compose 1.9.x, lifecycle 2.8.x, core-ktx 1.13.x) are pinned to releases that still build against compileSdk 34. Newer ones require compileSdk 35+.
- The only installed JDK is Android Studio's JBR 25 (`C:\Program Files\Android\Android Studio\jbr`), which needs Gradle 9.1 or later. Set `JAVA_HOME` to it before running `gradlew` from a shell. For Claude Code, `.claude/settings.local.json` (gitignored) already sets it and allows `.\gradlew.bat *`.

## Commands

The shell is Windows PowerShell, so use `.\gradlew.bat`. `git` is not on PATH in this environment.

```bash
.\gradlew.bat assembleDebug
```

```bash
.\gradlew.bat installDebug
```

```bash
.\gradlew.bat testDebugUnitTest
```

```bash
.\gradlew.bat testDebugUnitTest --tests "com.example.renksayi_2.ExampleUnitTest"
```

```bash
.\gradlew.bat connectedDebugAndroidTest
```

```bash
.\gradlew.bat lint
```

Domain unit tests live in `app/src/test/java/com/example/renksayi_2/domain/`.

## Architecture

- **Activities** (declared in `AndroidManifest.xml`): `MainActivity` (launcher, a plain `Activity` forced to landscape), `langSec` (language picker, returns its result through `setResult` with a `tipDonus` extra, launched with an `intentTipi` extra), and `Oyunum` (the game screen). The navigation between them through `startActivityForResult` is currently commented out in `MainActivity`.
- **UI is built in code, not XML.** Screens call `setContentView` on a base layout, then add views with `addContentView(...)` and `LayoutParams` sized as fractions of the screen. `dimens` supplies screen width and height. Expect to edit Java, not layout XML, for most UI changes.
- **Game screen (`Oyunum`)**: a `GridView` fed by `updateTipAdapter` (an `ArrayAdapter<String>` that inflates `R.layout.update_gelir_gider` and sizes each cell from the grid dimension `sqrt(items)`). A `java.util.Timer` and a `CountDownTimer` drive the time limit. When time runs out it vibrates, plays `res/raw` sounds through several `MediaPlayer` fields, disables the grid, and shows a `GifImage`. The time limit is computed as `2^(level+2)` seconds.
- **`GifImage`**: a custom `View` that plays GIFs from raw/drawable resources with the deprecated `android.graphics.Movie` API.
- **Fragments** `FirstFragment`/`SecondFragment` and `nav_graph.xml` are leftover Android Studio template code that the app flow does not use.
- **Assets**: `assets/databases/Modpoints.db` (plus a `.zip` copy) is a bundled SQLite DB that `MainActivity` refers to as `DATABASE_NAME`, but nothing copies or opens it yet. `assets/fonts/*.xml` are loaded with `Typeface.createFromAsset`. Note that these are XML font descriptors, not TTF files, so the call is likely to fail at runtime.

## Resource gotchas

- `app/src/main/res/layout/layout/`, `res/layout/drawable/` and `res/drawable/drawable/` are nested folders that Android **ignores**, because resource directories cannot have subfolders. The layouts in them (`activity_zorluk_secim`, `activity_puan_*`, `activity_tutor`, and others) look imported from an older project and are not compiled. To use one, move it to `res/layout/`.
- `app/build/` contains generated output. Don't edit it or search it for source.
