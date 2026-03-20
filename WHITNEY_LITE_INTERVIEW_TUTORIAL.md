# Android Technical Screen Practice Guide (Notion-Style)

This guide is rewritten for the interview format you shared:
- 5 min intros
- 45 min live coding
- 5-10 min Q&A

It is optimized for:
- **Finishing requirements fast**
- **Frontend-heavy implementation**
- **Minimal setup and architecture overhead**
- **Clear communication while coding**

---

## 0) Interview Reality Check (Read This First)

Your goal in the 45-minute build is not “perfect architecture.”
Your goal is:
1. Clarify requirements quickly
2. Implement the happy path end-to-end
3. Handle at least one error/edge case
4. Keep explaining tradeoffs out loud

Use shortcuts when needed, then say what you would improve in production.

---

## 1) Pre-Interview Setup Checklist (Do Beforehand)

This should be completed before interview day.

### Required

- Project opens and builds successfully
- Emulator/device runs a basic app
- Internet access works on emulator/device
- You can run from IDE without debugging setup issues

### Keep Pre-Written Code Minimal

Allowed: dependency setup, empty folder/package structure, maybe simple theme cleanup.

Avoid prewriting full ViewModel/UI/network/repository solutions.

### Template Constraints You Mentioned

If using Notion template (`Kotlin 1.8.20`, `Gradle JDK 17`):
- Keep dependencies compatible
- Verify sync/build after each dependency change

---

## 2) Recommended Stack for This Screen (Minimal)

Use only what speeds you up.

- UI: Jetpack Compose (if this is your strongest)
- Network: Retrofit + Gson or Moshi
- Image loading: Coil (optional but usually helpful)
- State: `remember` for tiny flows, `ViewModel + StateFlow` for medium flows

For this practice guide, use:
- Retrofit + Gson
- Compose + Material 3
- Navigation Compose (string routes)

Do **not** add DI frameworks (Hilt/Koin) in the 45-minute run unless required.

---

## 3) Package Layout (Fast + Interview-Friendly)

Use simple packages that separate concerns without overengineering:

```text
com.yourapp
├── ui
│   ├── screens
│   └── navigation
├── viewmodel
└── data
    ├── remote
    │   ├── api
    │   └── dto
    ├── mapper
    └── repository
```

### Dependency Direction

- `ui -> viewmodel`
- `viewmodel -> repository interface + domain-ish model`
- `repository impl -> api + dto + mapper`
- `dto` does not leak into UI

---

## 4) 45-Minute Coding Plan (Core Script)

## Minute 0-5: Clarify + Skeleton

Say out loud:
- “I’ll implement happy path first: input -> network -> list render.”
- “Then I’ll add one error state and one edge-case fallback.”

Create skeleton files quickly:
- `MainActivity`
- `CollectionScreen`
- `ArtworkApi`
- `ArtworksViewModel`

## Minute 5-15: Network and DTOs

Implement endpoint and DTOs based on JSON shape.

### Thought Process For API Modeling

1. Mirror response exactly into DTOs (transport layer)
2. Be permissive with nullability
3. Normalize inconsistent fields in mapper

If API fields are inconsistent (like mixed `String/Int` IDs), use custom adapter.

### Example DTOs

```kotlin
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

data class ArtworksResponseDto(
    val data: List<ArtworkDto>
)

data class ArtworkDto(
    @JsonAdapter(StringOrIntAdapter::class)
    val id: String,
    val type: String,
    val attributes: ArtworkAttributesDto
)

data class ArtworkAttributesDto(
    val title: String?,
    @SerializedName("display_artist_text") val displayArtistText: String?,
    @SerializedName("display_date") val displayDate: String?,
    val medium: String?,
    val description: String?,
    val images: List<ArtworkImageDto>?
)

data class ArtworkImageDto(
    val url: String?
)
```

### `@SerializedName` and `@JsonAdapter`

- `@SerializedName("display_artist_text")` maps snake_case JSON to camelCase Kotlin.
- `@JsonAdapter(StringOrIntAdapter::class)` handles mixed JSON types for a field.

### Example Adapter

```kotlin
class StringOrIntAdapter : JsonDeserializer<String> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): String {
        return when {
            json.isJsonPrimitive && json.asJsonPrimitive.isString -> json.asString
            json.isJsonPrimitive && json.asJsonPrimitive.isNumber -> json.asNumber.toString()
            else -> ""
        }
    }
}
```

## Minute 15-25: Repository + ViewModel State

Keep it small.

### UI State

```kotlin
sealed interface CollectionUiState {
    data object Loading : CollectionUiState
    data class Success(val artworks: List<Artwork>) : CollectionUiState
    data class Error(val message: String) : CollectionUiState
}
```

### Required ViewModel API

- `loadInitial()`
- `onSearchQueryChange(text: String)`
- `search()`
- `retry()`

This is enough for interview discussion and implementation speed.

## Minute 25-40: UI + Input + Rendering

Build one screen first:
- Search input + button
- Loading indicator
- Error with retry button
- List of rows/cards

Then add detail navigation.

### Shortcut Rule

If time is tight:
- Show text-only list first
- Add images only after list works
- Use string routes (`"detail/{id}"`) and cached selected item for detail

## Minute 40-45: Polish + Demo Script

Do a quick pass:
- Empty search input behavior
- Error retry behavior
- Item click behavior

Then prep 30-second tradeoff summary:
- “I prioritized end-to-end user flow.”
- “Given more time: typed navigation, better caching, tests.”

---

## 5) “Finish First” Implementation Defaults

Use these defaults during interview unless requirements say otherwise:

1. Single activity
2. String-based navigation routes
3. No DI framework
4. One ViewModel for main screen
5. DTO + mapper + simple repository (or direct repository if very short)
6. One error state shown in UI
7. No pagination unless asked

---

## 6) How To Talk Through Tradeoffs (What Interviewers Want)

Use this pattern:

1. **Choice**: “I used X”
2. **Why now**: “Fastest to deliver requirement in 45 min”
3. **Future improvement**: “In production I’d switch to Y for Z reason”

Example:
- “I used route strings because they’re fastest to type today. In production I’d use typed destinations for safer refactors.”

---

## 7) Managing API Response Shape Under Time Pressure

When you first see JSON:

1. Identify only fields needed for UI
2. Create nullable DTOs for those fields
3. Add mapper defaults (`orEmpty`, `== true`, etc.)
4. Keep raw JSON weirdness out of UI layer

### Fast Rule

Be permissive at network boundary, strict in UI/domain boundary.

---

## 8) Minimum Viable Code Skeleton

### Retrofit API

```kotlin
interface ArtworkApi {
    @GET("artworks")
    suspend fun fetchArtworks(
        @Query("page") page: Int = 1
    ): ArtworksResponseDto

    @GET("artworks")
    suspend fun searchArtworks(
        @Query("q[title_cont]") query: String,
        @Query("page") page: Int = 1
    ): ArtworksResponseDto
}
```

### Repository Interface

```kotlin
interface ArtworkRepository {
    suspend fun getArtworks(page: Int = 1): List<Artwork>
    suspend fun searchArtworks(query: String, page: Int = 1): List<Artwork>
}
```

### Mapper Example

```kotlin
fun ArtworkDto.toDomain(): Artwork {
    return Artwork(
        id = id,
        title = attributes.title.orEmpty(),
        artist = attributes.displayArtistText.orEmpty(),
        date = attributes.displayDate.orEmpty(),
        medium = attributes.medium,
        description = attributes.description,
        imageUrl = attributes.images?.firstOrNull()?.url
    )
}
```

---

## 9) What If You Get Stuck Mid-Interview

Say this explicitly:

1. “I’m going to simplify and move forward with a text-only list first.”
2. “I’ll stub this function so I can finish the main flow.”
3. “I’ll come back for polish if time remains.”

This shows prioritization and collaboration.

---

## 10) Optional Testing (If Time Remains)

Not required for many screens, but if you have 3-5 minutes:
- Add one ViewModel unit test for success or error transition

If no time:
- Verbally explain test strategy (fake repo, coroutine test dispatcher)

---

## 11) Practice Session Template (Use Repeatedly)

Run this 3-5 times before interview:

1. Start timer (45 min)
2. Build same app from empty template
3. Record blockers/time sinks
4. Reduce one friction point each run

Targets by attempt:
- Attempt 1: finish happy path
- Attempt 2: add error state + cleaner state handling
- Attempt 3: improve communication + tradeoff explanations

---

## 12) Final 60-Second Wrap-Up Script

“I implemented the full user flow: input, network request, list rendering, item detail, and error retry. I chose lightweight architecture to optimize for delivery in a 45-minute interview. I isolated API DTOs from UI models so network inconsistencies stay contained. With more time, I’d add typed navigation, stronger caching, and expanded tests.”

---

## Official References

- Android Studio releases: <https://developer.android.com/studio/releases>
- Compose docs: <https://developer.android.com/compose>
- Compose state: <https://developer.android.com/develop/ui/compose/state>
- Navigation Compose: <https://developer.android.com/develop/ui/compose/navigation>
- Architecture recommendations: <https://developer.android.com/topic/architecture/recommendations>
- Retrofit docs: <https://square.github.io/retrofit/>
- Gson `@SerializedName`: <https://javadoc.io/static/com.google.code.gson/gson/2.10/com.google.gson/com/google/gson/annotations/SerializedName.html>
- Gson guide: <https://google.github.io/gson/UserGuide.html>
- Coroutines test: <https://developer.android.com/kotlin/coroutines/test>

As of March 2026, this guide is intentionally optimized for a live coding environment where completion and communication matter more than exhaustive architecture.
