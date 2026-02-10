<p align="center">
  <img src="logo-android/playstore-icon.png" alt="Whitney Explorer" width="80" />
</p>

<h1 align="center">Whitney Explorer</h1>

<p align="center">
  An Android app for browsing the Whitney Museum of American Art's collection,<br>
  built with Jetpack Compose following Google's recommended app architecture.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/API-28%2B-brightgreen" alt="API" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-blue" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-purple" alt="Compose" />
</p>

<p align="center">
  <img src="app-demo.gif" alt="App demo" width="300" />
</p>

## Features

- **Browse** the full Whitney Museum collection in a responsive 2-column grid
- **Search** artworks by title
- **Sort** by title, date, or random order
- **Paginate** through thousands of works with intuitive page controls
- **Detail view** with full-bleed images, metadata, descriptions, and visual accessibility text

## UI/UX Design

The app's visual identity is modeled directly after the [whitney.org](https://whitney.org/collection/works) website, translating its distinctive design language into a native Android experience.

### Design Language

- **Typography-forward layout** — Bold, uppercase "COLLECTION" header and tight letter-spacing mirror the Whitney's editorial web aesthetic. The museum's signature typographic hierarchy (heavy sans-serif headings, italic titles, light gray metadata) is carried throughout both screens.
- **Black & white palette** — Minimal color usage lets the artwork take center stage. UI chrome is monochrome: black text, light gray dividers, black pagination highlights on white. The only color comes from the art itself.
- **Full-bleed imagery** — Detail screen images scale to fill the full viewport width, matching how the Whitney website presents individual works without visual padding or borders.
- **Grid-first browsing** — A 2-column masonry-style grid echoes the website's collection page, with each cell showing the image, artist name, title (italicized), and date in the same visual order.
- **Search bar with "GO" button** — Directly inspired by the website's search UI: a minimal text field with an inline action button, no floating search icons or material search bars.
- **Inline sort menu** — An uppercase "SORT" trigger with dropdown mirrors the website's sort controls, placed alongside a work count label.
- **Museum metadata layout** — The detail screen uses uppercase small-caps labels (MEDIUM, DIMENSIONS, CLASSIFICATION) with regular-weight values underneath, replicating the museum's catalog-card style.

### Custom App Icon

The app uses the Whitney Museum's signature zigzag "W" logo as its launcher icon, implemented as an Android adaptive icon with density-specific assets for crisp rendering across all devices.

## Architecture

The app follows **Google's official architecture guidelines** with clear layer separation and unidirectional data flow (UDF).

```
┌──────────────────────────────────────────────────┐
│                    UI LAYER                       │
│                                                   │
│  CollectionScreen  ◄──  ArtworksViewModel         │
│  ArtworkDetailScreen     (StateFlow<UiState>)     │
│                                                   │
│  Events flow DOWN  ·  State flows UP              │
├───────────────────────────────────────────────────┤
│                   DATA LAYER                      │
│                                                   │
│  ArtworkRepository (interface)                    │
│       │                                           │
│  DefaultArtworkRepository (implementation)        │
│       │                                           │
│  ArtworkApi (Retrofit) ──► Whitney Museum API     │
└───────────────────────────────────────────────────┘
```

### Key Architectural Decisions

| Decision | Rationale | Google Priority |
|---|---|---|
| Repository between ViewModel and API | UI layer never interacts with data sources directly | **Strongly recommended** |
| Repository defined as an interface | Enables `FakeArtworkRepository` for testing; fakes over mocks | **Strongly recommended** |
| Single `StateFlow<CollectionUiState>` | One observable state per screen prevents impossible states | **Recommended** |
| Sealed interface for UI state | Loading, Success, and Error are mutually exclusive | **Recommended** |
| `collectAsStateWithLifecycle()` | Lifecycle-aware collection; stops observing in background | **Strongly recommended** |
| ViewModel has zero Android dependencies | No Context, Activity, or Resources references | **Strongly recommended** |
| ViewModel at screen level only | Reusable components receive data via parameters, not ViewModels | **Strongly recommended** |
| Constructor injection | `ArtworksViewModel(repository)` — testable without DI framework | **Strongly recommended** |
| Single Activity | All screens are composables managed by Navigation Compose | **Recommended** |

## Project Structure

```
app/src/main/java/com/tobiasfu/whiteneyexplorer/
├── MainActivity.kt                          # Single activity entry point
│
├── data/
│   ├── model/
│   │   ├── Artwork.kt                       # Domain models
│   │   └── ArtworkResponse.kt               # API response wrapper
│   ├── remote/
│   │   ├── ArtworkApi.kt                    # Retrofit API interface
│   │   ├── ArtworkSort.kt                   # Sort option enum
│   │   └── RetrofitInstance.kt              # Retrofit singleton
│   └── repository/
│       ├── ArtworkRepository.kt             # Repository interface
│       ├── DefaultArtworkRepository.kt      # Production implementation
│       └── ArtworkStore.kt                  # In-memory cache for navigation
│
├── ui/
│   ├── navigation/
│   │   └── AppNavigation.kt                 # NavHost with routes
│   ├── screens/
│   │   ├── CollectionScreen.kt              # Main grid screen
│   │   ├── CollectionUiState.kt             # Sealed UI state
│   │   └── ArtworkDetailScreen.kt           # Artwork detail screen
│   ├── components/
│   │   ├── ArtworkGridItem.kt               # Grid cell composable
│   │   ├── SearchBar.kt                     # Search input + GO button
│   │   └── PaginationControls.kt            # Page navigation controls
│   └── theme/                               # Material 3 theming
│
└── viewmodel/
    └── ArtworksViewModel.kt                 # Screen-level ViewModel
```

## Tech Stack

| Library | Version | Purpose |
|---|---|---|
| Jetpack Compose + Material 3 | BOM | Declarative UI toolkit |
| Retrofit | 2.9.0 | Type-safe HTTP client |
| Gson | 2.9.0 | JSON serialization with snake_case mapping |
| Coil | 2.5.0 | Image loading with Compose integration |
| Navigation Compose | 2.7.7 | Route-based screen navigation |
| Lifecycle ViewModel Compose | 2.7.0 | ViewModel + Compose integration |
| Lifecycle Runtime Compose | 2.7.0 | `collectAsStateWithLifecycle()` |
| Coroutines Test | 1.7.3 | ViewModel unit testing |

## Testing

Unit tests verify ViewModel behavior using a `FakeArtworkRepository` — no network calls, no flakiness.

```
app/src/test/java/com/tobiasfu/whiteneyexplorer/
├── data/repository/
│   └── FakeArtworkRepository.kt             # Test double
└── viewmodel/
    └── ArtworksViewModelTest.kt             # ViewModel tests
```

**Test cases:**
- `loadInitial` emits `Success` with artworks on successful fetch
- `loadInitial` emits `Error` with message on network failure
- `search` updates state with filtered results

Run tests:
```bash
./gradlew test
```

## API

The app consumes the [Whitney Museum public API](https://whitney.org/api/artworks) with the following endpoints:

| Endpoint | Parameters | Description |
|---|---|---|
| `GET /artworks` | `page`, `q[s]` | Browse all artworks with optional sort |
| `GET /artworks` | `q[title_cont]`, `page`, `q[s]` | Search artworks by title |

## Getting Started

1. Clone the repository
2. Open in Android Studio (Arctic Fox or later)
3. Sync Gradle dependencies
4. Run on an emulator or device (API 28+)

No API keys or additional configuration required.

## Requirements

- Android Studio with Kotlin 2.0+ support
- Minimum SDK: API 28 (Android 9.0)
- Target SDK: API 36 (Android 15)