# Amanah Invest

**Amanah Invest** is a simple, offline-first personal investment notebook for Android, built with **Kotlin** and **Jetpack Compose**. Designed for Pakistani users, it helps you track money invested in people, shops, businesses, and companies—along with capital repayments, received profits, losses, and expenses—using Pakistani Rupees (`Rs.`) and instant **English (LTR) / Urdu (اردو RTL)** switching.

---

## What This App Can Do

### 1. Single-Screen Portfolio Dashboard
- **Four Live Summary Cards:**
  - **Total Invested** (`کل سرمایہ کاری`) — Initial capital plus all additional investments.
  - **Capital Returned** (`واپس ملنے والا سرمایہ`) — Total principal returned across all investments.
  - **Remaining Capital** (`باقی سرمایہ`) — Total contributed capital minus capital returned.
  - **Net Profit** (`خالص منافع`) — Received profit minus recorded losses and expenses.
- **Investment List:** View every investment's category, start date, contributed capital, returned capital, remaining capital, and net profit at a glance.

### 2. Add & Manage Investments
- Record investments across **Person**, **Shop**, **Company**, or **Other** categories.
- Store investment name, initial PKR amount, date, optional Pakistani/international phone number (validated), optional expected profit-sharing percentage, and notes.
- Edit investment details anytime or delete an investment with a confirmation prompt.

### 3. Flexible Payment & Transaction Recording
Supports **both** payment workflows without double-counting:
- **Separate Payments:** Record individual entries for:
  - Capital Returned
  - Profit Received
  - Additional Investment
  - Loss
  - Expense
- **Combined Payments:** Record a single lump-sum payment split into a **Capital Returned** portion and a **Profit Received** portion, with automatic total calculation and strict breakdown validation (`Capital + Profit == Total`).
- **Capital Protection:** Prevents capital returned from exceeding remaining capital unless you explicitly enable the override warning checkbox.
- **Full Transaction History:** Tap any investment to inspect its complete breakdown and transaction log, edit any transaction, or delete entries with automatic recalculation.

### 4. Bilingual English & Urdu (RTL) Experience
- Instant top-bar toggle between **English** and **اردو** (Urdu is the default for first-time users, and your choice persists locally).
- Full right-to-left (`RTL`) layout mirroring and bundled `Noto Naskh Arabic` + `Plus Jakarta Sans` fonts for crisp rendering.
- PKR amounts (`Rs. 25,000`) and dates stay readable in left-to-right numeric formatting even in Urdu mode.
- Switching languages never alters, resets, or deletes financial records.

### 5. Offline-First Privacy & Local Backup/Export
- **100% Offline:** All records are stored locally on your device using **Room (SQLite)** and **DataStore**—no login, cloud servers, analytics, or ads.
- **JSON Backup & Restore:** Export a full JSON backup via Android's system file picker and restore from a backup file with a confirmation dialog before replacing data.
- **CSV Spreadsheet Export:** Export UTF-8 CSV history (with Excel-friendly BOM for Urdu text) for spreadsheets.

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM (`ViewModel` + `StateFlow`) + Repository pattern
- **Persistence:** Room Database (SQLite) & Jetpack DataStore Preferences
- **Testing:** JUnit 4 + Robolectric + Compose UI Testing
- **App ID:** `com.amanahinvest.app` | **Min SDK:** 26 (Android 8.0) | **Target SDK:** 37

---

## Build & Run

### Run Unit & Robolectric UI Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Build Signed Release APK & Play App Bundle (AAB)
Generate an upload keystore outside source control (alias `upload`), export your credentials as environment variables, and run the release tasks:

```bash
keytool -genkeypair -v -keystore ~/amanah-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload

export KEYSTORE_PATH="$HOME/amanah-upload-key.jks"
export STORE_PASSWORD="<your-store-password>"
export KEY_PASSWORD="<your-key-password>"

./gradlew :app:assembleRelease :app:bundleRelease
```
Outputs:
- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`
