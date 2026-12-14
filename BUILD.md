# Building Noir Casebook

This guide covers building **Noir Casebook** locally and automating debug APK builds (plus optional signed release preparation) with GitHub Actions.

---

## 1. Discovered Project Toolchain & Configuration

| Setting | Value |
| --- | --- |
| Application Module | `:app` |
| Application ID | `com.aistudio.noircasebook.vrmkqx` |
| Build Variants | `debug`, `release` |
| Gradle Wrapper | `9.3.1` (`gradle-9.3.1-bin.zip`) |
| Android Gradle Plugin | `9.1.1` |
| Kotlin | `2.4.21` (with KSP `2.3.14`) |
| Java Bytecode Target | `JavaVersion.VERSION_11` |
| JDK Required to Run Gradle | JDK 21 (Temurin 21 recommended) |
| Android `compileSdk` / `targetSdk` | `36` (`minorApiLevel = 1`) / `36` |
| Android `minSdk` | `24` |

---

## 2. Required Local Tools

- **JDK 21** (e.g., Eclipse Temurin 21) on `PATH` / `JAVA_HOME`
- **Android SDK** with:
  - Android SDK Platform 36
  - Android SDK Build-Tools 36.x
  - Platform-Tools
- **Gradle Wrapper** (`./gradlew` included in the repository; no global Gradle install required)

---

## 3. Local Android Build Instructions

1. Ensure `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) points to your Android SDK directory.
   - Do **not** commit a `local.properties` file.
2. Ensure `debug.keystore` is present in the repository root (the `debug` build variant uses `debugConfig` at `${rootDir}/debug.keystore`). If missing locally on a fresh clone:
   ```bash
   # Decode from debug.keystore.base64 if present, or generate a local debug keystore:
   base64 -d debug.keystore.base64 > debug.keystore
   ```
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
5. Locate the generated APK:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
6. Install onto a connected landscape device or emulator (optional):
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 4. GitHub Repository Setup

1. Initialize and push the project to GitHub on the `main` branch:
   ```bash
   git init
   git branch -M main
   git add .
   git commit -m "Initial Noir Casebook landscape build"
   git remote add origin <YOUR_GITHUB_REPO_URL>
   git push -u origin main
   ```
2. Verify that **Actions** are enabled under **Repository Settings → Actions → General**.
3. Ensure no secrets, `.env` files, or keystores (`*.jks`, `*.keystore`, `debug.keystore`) are tracked in Git (already excluded in `.gitignore`).

---

## 5. GitHub Actions Workflow Explained

The CI pipeline lives at `.github/workflows/android.yml` and triggers on:
- Every `push` to `main`
- Every `pull_request` targeting `main`
- Manual runs via **workflow_dispatch** (**Actions → Android CI → Run workflow**)

Pipeline steps:
1. Checks out the repository (`actions/checkout@v4`) with minimal `contents: read` permissions.
2. Validates the Gradle wrapper checksum (`gradle/actions/wrapper-validation@v4`).
3. Configures Temurin **JDK 21** (`actions/setup-java@v4`).
4. Installs and configures the **Android SDK** (`android-actions/setup-android@v3`).
5. Enables **Gradle dependency & build caching** (`gradle/actions/setup-gradle@v4`).
6. Provisions `debug.keystore` cleanly on the runner (decoding `debug.keystore.base64` or generating a standard Android debug keystore) without modifying `app/build.gradle.kts`.
7. Runs `./gradlew :app:testDebugUnitTest`.
8. Builds `./gradlew :app:assembleDebug`.
9. Uploads `app/build/outputs/apk/debug/app-debug.apk` as an artifact named `noir-casebook-debug-apk`.

---

## 6. Downloading Generated APK Artifacts from GitHub

1. Open your repository on GitHub and click the **Actions** tab.
2. Click the latest completed **Android CI** workflow run (green checkmark).
3. Scroll down to the **Artifacts** section at the bottom of the run summary.
4. Click **`noir-casebook-debug-apk`** to download the ZIP containing `app-debug.apk`.
5. Extract `app-debug.apk` and install it on an Android device (API 24+).

---

## 7. Configuring Secure Release Signing (Future Release Builds)

Debug builds work without any signing secrets. For future signed release builds (`:app:assembleRelease` or `:app:bundleRelease`), `app/build.gradle.kts` reads release signing configuration from environment variables:

- `KEYSTORE_PATH` (defaults to `${rootDir}/my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`
- Key alias: `upload`

### Generating an Upload Keystore (Locally Only — Never Commit)

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

### Storing Credentials in GitHub Secrets

1. Base64-encode your keystore locally:
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
2. In GitHub, open **Settings → Secrets and variables → Actions → New repository secret** and add:
   - `RELEASE_KEYSTORE_BASE64`: the base64 string of `my-upload-key.jks`
   - `RELEASE_STORE_PASSWORD`: your keystore password
   - `RELEASE_KEY_PASSWORD`: your `upload` key password
3. In a release workflow (or manual release step), decode the keystore to a temporary runner path, pass `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` via `env:`, run `./gradlew :app:assembleRelease` (or `:app:bundleRelease`), and delete the temporary keystore file when finished.

---

## 8. Troubleshooting Common Gradle Build Errors

- **`debug.keystore not found` during `assembleDebug`**:
  Ensure `debug.keystore` exists in the project root (`base64 -d debug.keystore.base64 > debug.keystore`), or run the `keytool` command from Section 3.
- **Unsupported class file major version / Java version mismatch**:
  Ensure `JAVA_HOME` points to **JDK 21** (required to execute Gradle 9.3.1 + AGP 9.1.1). Bytecode compatibility remains Java 11.
- **`SDK location not found`**:
  Set `ANDROID_SDK_ROOT` in your shell environment rather than creating a tracked `local.properties` file.
- **KSP / Room compilation errors after moving files**:
  Run `./gradlew :app:kspDebugKotlin --rerun-tasks` to regenerate Room and Moshi adapters.
- **Out-of-memory during Gradle build**:
  `gradle.properties` configures `-Xmx4g`. If running on a constrained machine, reduce `org.gradle.workers.max` or close background processes.
