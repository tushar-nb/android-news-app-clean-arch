# LatestNews

An Android news reader app built with **Jetpack Compose** and **Clean Architecture**. Users sign up, log in, and browse the latest headlines fetched from the [newsdata.io](https://newsdata.io) API.

---

## Screenshots

<!-- Add your screenshots below. Replace the placeholder paths with the actual image file paths or URLs. -->

| Splash | Sign Up | Login |
|--------|---------|-------|
| ![Splash](screenshots/splash.png) | ![Sign Up](screenshots/signup.png) | ![Login](screenshots/login.png) |

| Home | Article Detail |
|------|----------------|
| ![Home](screenshots/home_screen.png) | ![Article Detail](screenshots/article_detail.png) |

---

## Features

- **Auth flow** — Sign up and log in with credentials stored locally in a Room database
- **Password hashing** — Passwords are hashed with **SHA-256** (via `java.security.MessageDigest`) before being stored — the plain-text password is never persisted
- **Forgot Password** — A dialog on the Login screen that guides the user to clear app data manually from Android Settings
- **News list** — Browse the latest headlines with article image, categories, source, and publication time
- **Article detail** — Tap any article to read the full description
- **Pull to refresh** — Swipe down on the Home screen to force-fetch fresh headlines
- **Room-persisted cache** — Articles are stored in a local Room database and survive app restarts; the API is only called when the cache is missing or expired
- **15-minute cache expiry** — Headlines older than 15 minutes are automatically re-fetched on the next Home visit
- **IST date formatting** — All publication times are converted from UTC to Indian Standard Time

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 2.1.20 |
| UI | Jetpack Compose + Material3 |
| Architecture | Clean Architecture (Data / Domain / Presentation) |
| DI | Koin 4.0.2 |
| Networking | Retrofit 2.11.0 + OkHttp 4.12.0 + Gson |
| Local DB | Room 2.8.4 |
| Image Loading | Coil 3.1.0 |
| Async | Kotlin Coroutines + StateFlow |
| Navigation | Navigation Compose 2.8.9 |
| Build | Gradle with Kotlin DSL + Version Catalogs |
| Min SDK | 24 (Android 7.0) |

---

## Project Structure

```
app/src/main/java/com/example/latestnews/
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt          # Room database singleton (v2)
│   │   ├── dao/
│   │   │   ├── UserDao.kt          # User CRUD operations
│   │   │   └── ArticleDao.kt       # Article CRUD + cache expiry query
│   │   └── entity/
│   │       ├── UserEntity.kt       # Room entity for users
│   │       └── ArticleEntity.kt    # Room entity for cached articles
│   ├── remote/
│   │   ├── api/NewsApiService.kt   # Retrofit interface (newsdata.io)
│   │   └── dto/NewsResponseDto.kt  # API response data classes
│   └── repository/
│       ├── AuthRepositoryImpl.kt   # Auth logic + SHA-256 password hashing
│       └── NewsRepositoryImpl.kt   # News fetch + Room cache
│
├── domain/
│   ├── model/
│   │   ├── ArticleData.kt          # Domain model for a news article
│   │   └── User.kt                 # Domain model for a user
│   ├── repository/
│   │   ├── AuthRepository.kt       # Auth repository interface
│   │   └── NewsRepository.kt       # News repository interface
│   └── usecase/
│       ├── auth/
│       │   ├── CheckUserExistsUseCase.kt
│       │   ├── LoginUseCase.kt
│       │   └── SignUpUseCase.kt
│       └── news/
│           ├── GetTopHeadlinesUseCase.kt
│           └── GetArticleByIdUseCase.kt
│
├── di/
│   ├── DatabaseModule.kt           # Koin: Room DB + DAOs
│   ├── NetworkModule.kt            # Koin: Retrofit + OkHttp
│   └── RepositoryModule.kt         # Koin: Repos + UseCases + ViewModels
│
├── presentation/
│   ├── navigation/
│   │   ├── Screen.kt               # Sealed class route definitions
│   │   └── NavGraph.kt             # NavHost with all composable destinations
│   ├── splash/
│   │   ├── SplashScreen.kt
│   │   └── SplashViewModel.kt
│   ├── auth/
│   │   ├── login/
│   │   │   ├── LoginScreen.kt      # Login form + Forgot Password dialog
│   │   │   └── LoginViewModel.kt
│   │   └── signup/
│   │       ├── SignUpScreen.kt
│   │       └── SignUpViewModel.kt
│   ├── home/
│   │   ├── HomeScreen.kt           # Article list + pull-to-refresh
│   │   └── HomeViewModel.kt        # Loads headlines, manages refresh state
│   └── detail/
│       ├── DetailScreen.kt         # Full article view
│       └── DetailViewModel.kt      # Room-first article lookup
│
└── LatestNewsApplication.kt        # startKoin entry point
```

---

## Architecture

The app follows **Clean Architecture** with three distinct layers:

```
Presentation  ──▶  Domain  ──▶  Data
(UI/ViewModel)    (UseCases)   (API/Room/Cache)
```

- **Presentation** knows only about Domain use cases — never touches data sources directly
- **Domain** is pure Kotlin — no Android or framework dependencies
- **Data** implements the domain interfaces and handles all I/O

---

## App Flow

```
Launch
  │
  ▼
Splash ──▶ checks Room DB for any registered user
  │
  ├── User exists ──▶ Login
  │                      │
  │                      └── Valid credentials ──▶ Home
  │
  └── No user ──▶ Sign Up ──▶ Login ──▶ Home
                                            │
                                            └── Tap article ──▶ Detail
```

---

## Caching Strategy

Articles are persisted in a Room `articles` table. There are two separate caches:

| Cache | Scope | Expiry | Cleared by |
|-------|-------|--------|------------|
| Headlines list | All articles from `/latest` | **15 minutes** | Expiry or pull-to-refresh |
| Article detail | Single article by ID | Never (session) | App uninstall / Clear Data |

### How the 15-minute window works

Every article row stores a `fetchedAt` epoch timestamp (milliseconds). On each Home visit:

```kotlin
val lastFetch = articleDao.getLatestFetchTime() // SELECT MAX(fetchedAt) FROM articles
val cacheValid = System.currentTimeMillis() - lastFetch < 15 * 60 * 1000L
```

- If the difference is **under 15 minutes** → serve from Room, no network call
- If **over 15 minutes** → clear the table, fetch fresh from API, store new rows

### Article detail lookup

```
Tap "Read more..." on article X
       │
       ▼
ArticleDao.getById(X)  ──▶  found → show immediately (Room hit)
       │
       └── not found → GET /latest?id=X → save to Room → show
```

### Pull-to-refresh

Passing `forceRefresh = true` skips the expiry check entirely — always hits the API and replaces all rows in Room.

---

## Setup

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 36
- A free API key from [newsdata.io](https://newsdata.io)

### Steps

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd LatestNews
   ```

2. **Add your API key**

   Open (or create) `local.properties` in the project root and add:
   ```
   NEWS_DATA_IO_API_KEY=your_api_key_here
   ```
   > `local.properties` is in `.gitignore` — your key will never be committed.

3. **Sync and run**

   Open the project in Android Studio, let Gradle sync, then run on a device or emulator (API 24+).

---

## Security

### Password Hashing
Passwords are never stored in plain text. Before sign-up or login, the password is hashed using **SHA-256** (available in the Java standard library — no extra dependency needed):

```kotlin
// AuthRepositoryImpl.kt
private fun String.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val hashBytes = digest.digest(this.toByteArray(Charsets.UTF_8))
    return hashBytes.joinToString("") { "%02x".format(it) }
}
```

- On **sign up**: the hash is computed and stored in Room
- On **login**: the entered password is hashed and compared against the stored hash — the raw password never touches the database

### Forgot Password
Tapping **Forgot Password?** on the Login screen shows a dialog explaining how to reset the account manually:

> Settings → Apps → LatestNews → Storage → Clear Data

An **Open Settings** button takes the user directly to the app's Android settings page. The app itself never clears data programmatically.

---

## API

The app uses the **newsdata.io** REST API.

| Endpoint | Usage |
|----------|-------|
| `GET /api/1/latest?apikey=...&language=en` | Fetch latest headlines (Home screen) |
| `GET /api/1/latest?apikey=...&id=article_id` | Fetch a single article by ID (Detail screen) |

The API key is read from `BuildConfig.NEWS_DATA_IO_API_KEY` at runtime, injected via `app/build.gradle.kts`.
# android-news-app-clean-arch
