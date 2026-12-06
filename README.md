<div align="center">

# MeteoSnap

### Know the weather. Capture the view.

MeteoSnap pairs live weather details with a camera-first weather journal. Search for a city, understand its current conditions, photograph what the weather actually looks like, add a note, and keep the complete moment on your device.

**Android 7.0+ · Kotlin · Jetpack Compose · Material 3**

</div>

## Watch the complete flow

<div align="center">
  <a href="docs/media/meteo-flow.mp4">
    <img src="docs/media/meteo-home.jpeg" width="240" alt="Watch the MeteoSnap app flow">
  </a>
  <br>
  <strong>▶ <a href="docs/media/meteo-flow.mp4">Watch the 36-second MeteoSnap screen recording</a></strong>
</div>

The walkthrough covers city search, live weather, condition-matched scenery, camera capture, image compression, notes, and the saved weather journal.

## The experience

| Home | City suggestions | Current weather |
|:---:|:---:|:---:|
| <img src="docs/media/meteo-home.jpeg" width="230" alt="MeteoSnap home screen"> | <img src="docs/media/meteo-search-suggestions.jpeg" width="230" alt="City search suggestions"> | <img src="docs/media/meteo-weather-detail.jpeg" width="230" alt="Current weather details for Shimla"> |

| Create a report | Add your photo and note | Saved weather journal |
|:---:|:---:|:---:|
| <img src="docs/media/meteo-create-report.jpeg" width="230" alt="Create weather report screen"> | <img src="docs/media/meteo-created-report.jpeg" width="230" alt="Captured weather photo with notes"> | <img src="docs/media/meteo-saved-reports.jpeg" width="230" alt="Saved weather reports"> |

## What MeteoSnap does

1. **Find the current weather** — search any city with debounced autocomplete powered by Open-Meteo.
2. **See the conditions at a glance** — temperature, condition, humidity, wind, and pressure appear over scenery selected for rain, clouds, snow, heat, or mild weather.
3. **Capture the real scene** — use the full-screen CameraX camera without leaving the app.
4. **Add context** — MeteoSnap corrects photo orientation, compresses the image, shows the size reduction, and lets you attach a note.
5. **Keep a local weather journal** — saved reports combine the photograph, weather snapshot, note, time, and metrics in one photo-led timeline.

## Highlights

- **Current conditions, not a forecast** — MeteoSnap focuses on what the weather is like right now.
- **Condition-responsive design** — five bundled landscape scenes make the weather itself the visual interface.
- **Camera evidence** — each report connects weather data to a photograph taken in that moment.
- **Efficient images** — captures are rotated from EXIF data and compressed to a maximum dimension of 1080 px.
- **Reliable drafts** — the report draft is stored as soon as the image is ready and survives rotation or process recreation.
- **Private by default** — reports and images remain on the device; weather lookup is the only network operation.
- **No API key required** — city search and current conditions use the free Open-Meteo APIs.

## Built with

Kotlin · Jetpack Compose · Material 3 · MVVM · ViewModel · StateFlow · Coroutines · Hilt · Navigation Compose · Retrofit · Gson · OkHttp · Room · CameraX · Coil

## Architecture

```text
app/
├── data/
│   ├── image/          Camera image compression and EXIF rotation
│   ├── local/          Room database, DAO, entities, and mappers
│   ├── remote/         Open-Meteo APIs, DTOs, and WMO mapping
│   └── repository/     Weather and report repositories
├── domain/model/       City, Weather, and Report models
├── di/                 Hilt network and database modules
├── navigation/         Compose navigation graph and routes
└── ui/
    ├── weather/        City search and current conditions
    ├── camera/         Full-screen CameraX capture
    ├── report/         Photo, compression, notes, and draft state
    ├── savedreports/   Local weather journal
    └── theme/          MeteoSnap colors and typography
```

Each screen exposes a `StateFlow<UiState>` from its ViewModel and collects it with `collectAsStateWithLifecycle`. Repositories keep network, persistence, and UI concerns separate.

## Run the app

1. Open the project in Android Studio Ladybug or newer.
2. Let Gradle sync and select a device running Android 7.0 (API 24) or later.
3. Run the `app` configuration.
4. Grant camera permission when creating your first report.

No API key or additional configuration is required.

## Weather data

MeteoSnap uses [Open-Meteo](https://open-meteo.com/) for city geocoding and current weather conditions.
