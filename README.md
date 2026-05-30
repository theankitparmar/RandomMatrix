# Random Matrix — Complete Android Implementation

## Project Structure

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/demo/randommatrix/
│   │   ├── data/
│   │   │   ├── model/
│   │   │   │   └── MatrixBox.kt          # Data model + BoxState sealed class + GamePhase enum
│   │   │   └── repository/
│   │   │       └── MatrixRepository.kt   # All game logic (generate, pick, apply, highlight, check)
│   │   └── presentation/
│   │       ├── adapter/
│   │       │   └── MatrixAdapter.kt      # RecyclerView ListAdapter with DiffUtil
│   │       ├── ui/
│   │       │   ├── InputActivity.kt      # Screen 1: size input
│   │       │   └── MatrixActivity.kt     # Screen 2: game grid
│   │       └── viewmodel/
│   │           ├── InputViewModel.kt     # Validates user input
│   │           └── MatrixViewModel.kt    # Game state, phase logic, coroutines
│   └── res/
│       ├── color/
│       │   └── bottom_nav_tint.xml
│       ├── drawable/
│       │   ├── ic_grid.xml
│       │   ├── ic_grid_input.xml
│       │   └── ic_play_matrix.xml
│       ├── layout/
│       │   ├── activity_input.xml        # Screen 1 layout
│       │   ├── activity_matrix.xml       # Screen 2 layout (with BottomNav)
│       │   └── item_matrix_box.xml       # RecyclerView cell
│       ├── menu/
│       │   └── bottom_nav_menu.xml
│       └── values/
│           ├── colors.xml
│           ├── dimens.xml
│           ├── strings.xml
│           └── themes.xml
└── build.gradle
```

## Dependencies (app/build.gradle)

```groovy
// Core + AppCompat
implementation 'androidx.core:core-ktx:1.12.0'
implementation 'androidx.appcompat:appcompat:1.6.1'

// Material Design 3 (CardView, BottomNav, TextInputLayout)
implementation 'com.google.android.material:material:1.11.0'

// ViewModel + repeatOnLifecycle
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.7.0'

// RecyclerView
implementation 'androidx.recyclerview:recyclerview:1.3.2'

// Coroutines
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'

// Activity KTX (by viewModels() delegate)
implementation 'androidx.activity:activity-ktx:1.8.2'
```

## Key Architecture Decisions

### MVVM Flow
```
InputActivity  ──►  InputViewModel  ──►  (just validation, no repo needed)
MatrixActivity ──►  MatrixViewModel ──►  MatrixRepository ──► MatrixBox list
```

### State Management
- `MatrixUiState` sealed class: `Loading | Active(boxes, phase, completed, total)`
- `MatrixEvent` sealed class (SharedFlow): `PhaseComplete | GameComplete`
- `StateFlow` for UI state — collected with `repeatOnLifecycle(STARTED)`
- `SharedFlow` for one-shot events (toasts)

### BoxState Transitions
```
DEFAULT (white) ──Phase1──► GREEN ──Phase2──► BLUE ──Phase3──► YELLOW
                                                               │
                                                         auto-reset all → DEFAULT
```

### Anti-double-click Guard
`isProcessing` boolean in ViewModel prevents rapid re-taps from triggering
multiple phase transitions simultaneously.

### DiffUtil Performance
`MatrixAdapter` extends `ListAdapter<MatrixBox, BoxViewHolder>` — only cells
that actually changed are re-bound, preventing full-list flicker on every step.

## Game Logic (MatrixRepository)

| Method | Purpose |
|---|---|
| `generateMatrix(N)` | Creates N×N list of DEFAULT boxes |
| `pickRandomPendingBox(boxes, phase)` | Finds unfinished boxes for current phase |
| `applyClick(boxes, id, phase)` | Transitions clicked box to completed state |
| `highlightBox(boxes, id)` | Sets one box as highlighted & clickable |
| `isPhaseComplete(boxes, phase)` | Checks if all boxes are converted |
| `resetMatrix(boxes)` | Resets all to DEFAULT for restart |

## Setup Steps

1. Create a new Android project in Android Studio (Empty Views Activity)
2. Set `minSdk = 24`, `compileSdk = 34`
3. Enable `viewBinding = true` in build.gradle buildFeatures
4. Replace `build.gradle` with provided file (adds all dependencies)
5. Copy all `.kt` files to correct packages under `java/com/demo/randommatrix/`
6. Copy all XML files to correct `res/` subdirectories
7. Update `AndroidManifest.xml` — ensure both activities are declared
8. Sync Gradle → Run

## Edge Cases Handled

- Input validation: empty, non-numeric, < 2, > 10 → shows error TextView
- Config change (rotation): ViewModel survives, no re-init needed
- Rapid taps: `isProcessing` guard ignores taps during transition delay
- DiffUtil: only changed cells re-bind (no full-list flicker)
- Non-highlighted tap: adapter & ViewModel both check `isClickable` before processing
