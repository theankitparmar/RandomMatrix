# Random Matrix - Android Project

## Project Overview
Random Matrix is an Android application that features a grid-based game. Users input a matrix size (N), and the app generates an N×N grid of boxes. The game proceeds in phases where a random box is highlighted, and the user must click it to transition its color state.

### Key Features
- **Dynamic Grid Generation:** Supports N×N grids (validated for 2-10).
- **Multi-Phase Transitions:** Boxes transition through White -> Green -> Blue -> Yellow.
- **MVVM Architecture:** Clean separation of concerns using ViewModels and Repositories.
- **Responsive UI:** Uses Material Design 3 and responsive dimension libraries (`sdp`, `ssp`).
- **Reactive State:** Uses `StateFlow` for UI state and `SharedFlow` for one-shot events.

## Tech Stack
- **Language:** Kotlin
- **Minimum SDK:** 24
- **Target SDK:** 34
- **Architecture:** MVVM
- **Libraries:**
  - `androidx.core-ktx`: Kotlin extensions for Android.
  - `androidx.lifecycle`: ViewModel and Flow collection with `repeatOnLifecycle`.
  - `com.google.android.material`: Material 3 components.
  - `androidx.recyclerview`: For the grid implementation.
  - `org.jetbrains.kotlinx-coroutines`: Async game logic.
  - `viewBinding`: Safe access to XML layouts.
  - `io.coil-kt:coil`: Image loading for the API demo.
  - `com.intuit.sdp/ssp`: Scalable dimensions for various screen sizes.

## Project Structure
- `app/src/main/java/com/demo/randommatrix/`
  - `data/`
    - `model/`: `MatrixBox.kt` (Core data models and enums).
    - `repository/`: `MatrixRepository.kt` (Game logic and state transitions).
  - `presentation/`
    - `ui/`: `InputActivity.kt` (Size input), `MatrixActivity.kt` (Game grid).
    - `viewmodel/`: `InputViewModel.kt`, `MatrixViewModel.kt`.
    - `adapter/`: `MatrixAdapter.kt` (RecyclerView adapter using `ListAdapter`).
  - `simpleMatrixDemo/`: Alternative demo implementation.
  - **API Calling Demo Components**:
    - `data/model/Photo.kt`
    - `apiCalling/network/ApiService.kt` & `RetrofitClient.kt`
    - `presentation/adapter/PhotoAdapter.kt`
    - `presentation/ui/PhotoListActivity.kt`

## Building and Running
- **Build APK:** `./gradlew assembleDebug`
- **Clean Project:** `./gradlew clean`
- **Run on Device:** `./gradlew installDebug` (Requires an active ADB connection)
- **Static Analysis:** `./gradlew lint`

## API Calling Demo (Interview Assessment)
This module demonstrates a standard "Activity + Adapter" approach for fetching data from a REST API. It is designed to be simple, clean, and interview-friendly.

### Key Components:
- **Retrofit:** Used for network requests.
- **GSON:** Used for JSON parsing.
- **Coil:** Used for asynchronous image loading.
- **RecyclerView:** Displays the list of photos with thumbnails.
- **Loading/Error States:** Managed via View visibility in the Activity.

### Interview Discussion: API Flow
**Question:** "What happens when the API is called in this demo?"
**Answer:**
1. **Trigger:** The user clicks the "API Calling Demo" button on the Home screen.
2. **Request:** Retrofit sends an asynchronous GET request to `jsonplaceholder.typicode.com/photos` via `ApiService.getPhotos().enqueue()`.
3. **Wait:** The UI shows a `ProgressBar` while the network call is in progress.
4. **Response:** The server returns a JSON array of photo objects.
5. **Parsing:** Gson automatically converts the JSON response into a Kotlin `List<Photo>`.
6. **UI Update:**
   - On **Success**: The list is passed to `PhotoAdapter`. For each item, **Coil** loads the `thumbnailUrl` into the `ImageView` asynchronously.
   - On **Failure**: A user-friendly error message is shown.

### Common Interview Questions
- **What is Retrofit?** A type-safe HTTP client for Android. It simplifies networking by using interfaces and annotations.
- **Why RecyclerView instead of ListView?** It's more efficient due to the ViewHolder pattern and offers more flexibility with LayoutManagers.
- **What is a ViewHolder?** Stores references to views in an item's layout to avoid expensive `findViewById()` calls during scrolling.
- **How do you load images in Android?** Using libraries like Coil, Glide, or Picasso. In this demo, we use **Coil** because it's modern, Kotlin-first, and lightweight.
- **Difference between GET and POST?** GET is used to retrieve data from a server, while POST is used to send data to a server to create/update a resource.

## Development Conventions
- **View Binding:** Always use `viewBinding` to interact with layouts.
- **State Collection:** Collect `StateFlow` from the UI within `lifecycleScope.launch` using `repeatOnLifecycle(Lifecycle.State.STARTED)`.
- **Game Logic:** Keep core game rules and state transitions within the `MatrixRepository`.
- **Anti-double-click:** The `isProcessing` flag in `MatrixViewModel` prevents concurrent state transitions.
- **Performance:** `MatrixAdapter` uses `DiffUtil` to ensure only modified boxes are re-rendered.

## Game Logic (Phase Transitions)
The game follows a sequential phase logic:
1. **Phase 1:** All boxes are White (`DEFAULT`) -> Turn Green.
2. **Phase 2:** All boxes are Green -> Turn Blue.
3. **Phase 3:** All boxes are Blue -> Turn Yellow.
4. **Reset:** Once all are Yellow, the grid resets to White.
