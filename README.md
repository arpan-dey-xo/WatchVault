# WatchVault – Anime Discovery & Watchlist Manager

WatchVault is a beginner-friendly Android application built in **Kotlin** using **Jetpack Compose** and **Material 3** for discovering anime and tracking personal watching progress offline on a single device.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose & Material 3 (dark navy theme with violet & cyan accents)
- **Networking:** Retrofit + OkHttp + Kotlin Serialization
- **API:** [Tenrai API v1](https://api.tenrai.org/documentation) (`https://api.tenrai.org/v1/`)
- **Image Loading:** Coil (`coil-compose`)
- **Navigation:** Navigation Compose (`NavHost`, `NavController`, Bottom Navigation Bar)
- **State Management:** `AndroidViewModel` + `StateFlow`
- **Local Persistence:** JSON file (`watchlist.json`) in internal app storage via `kotlinx.serialization.json`
- **Testing:** JUnit 4

## Project Structure

```text
app/src/main/java/com/example/watchvault/
├── MainActivity.kt
├── data/
│   ├── model/
│   │   ├── AnimeModels.kt           # Tenrai API DTOs
│   │   ├── WatchlistModels.kt       # WatchStatus, LibraryFilter, WatchlistItem, WatchlistStats
│   │   └── WatchlistOperations.kt   # Pure watchlist rules, duplicate guard, episode clamping, stats
│   ├── remote/
│   │   ├── TenraiApiService.kt      # Retrofit endpoints (/top/anime, /seasons/now, /anime, /anime/{id})
│   │   └── RetrofitClient.kt        # Retrofit + Kotlin Serialization setup
│   └── local/
│       └── WatchlistStorage.kt      # Reads/writes watchlist.json in Context.filesDir
├── viewmodel/
│   └── WatchVaultViewModel.kt       # Manages API requests, UI StateFlows, and local JSON persistence
└── ui/
    ├── components/
    │   └── AnimeComponents.kt       # Poster cards, list cards, status badges, picker dialog, error/empty states
    ├── navigation/
    │   └── WatchVaultNav.kt         # Routes, NavHost, and Bottom Navigation Bar
    ├── screens/
    │   ├── HomeScreen.kt            # Branding, search bar, watchlist summary, Popular & Seasonal LazyRows
    │   ├── ExploreScreen.kt         # Title search, quick search chips, results list, empty/error states
    │   ├── AnimeDetailsScreen.kt    # Poster, score, metadata, genres, synopsis, watchlist add/update, Share intent
    │   ├── LibraryScreen.kt         # Category filter chips, status editing, episode +/- controls, removal
    │   └── ProfileScreen.kt         # Local watchlist statistics & breakdown
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Setup & Running

1. Open `E:\WatchVault` in **Android Studio**.
2. Allow Gradle sync to complete (AGP 9.4.1, Kotlin 2.2.10, Compile SDK 37, Min SDK 24).
3. Run the `app` configuration on an Android emulator or physical Android device with internet access.
4. Run unit tests via `./gradlew test` (or right-click `app/src/test/java` in Android Studio).

## Permissions

Only `android.permission.INTERNET` is declared in `AndroidManifest.xml`. Local persistence uses the app's private internal storage (`filesDir`), so no storage runtime permissions are required.
