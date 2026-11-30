# 04 - 20 Loading Animations ⏳

A collection of **20 minimalist, ready-to-use loading animations** for **Web** (zero-dependency CSS + Web Component) and **Android** (Jetpack Compose `Canvas` + `rememberInfiniteTransition`).

---

## 📦 Included Animations

1. `dual-ring` / `DUAL_RING` — Dual Ring
2. `wave-dots` / `WAVE_DOTS` — Wave Dots
3. `hourglass` / `HOURGLASS` — Hourglass
4. `progress-ring` / `PROGRESS_RING` — Progress Ring
5. `striped-bar` / `STRIPED_BAR` — Striped Bar
6. `heartbeat` / `HEARTBEAT` — Heartbeat
7. `square-grid` / `SQUARE_GRID` — Square Grid
8. `newton-cradle` / `NEWTON_CRADLE` — Newton Cradle
9. `clock-spin` / `CLOCK_SPIN` — Clock Spin
10. `twin-squares` / `TWIN_SQUARES` — Twin Squares
11. `stacking-blocks` / `STACKING_BLOCKS` — Stacking Blocks
12. `wifi-signal` / `WIFI_SIGNAL` — Wi-Fi Signal
13. `download-arrow` / `DOWNLOAD_ARROW` — Download Arrow
14. `snake-path` / `SNAKE_PATH` — Snake Path
15. `search-lens` / `SEARCH_LENS` — Search Lens
16. `triangle-trace` / `TRIANGLE_TRACE` — Triangle Trace
17. `ellipsis-text` / `ELLIPSIS_TEXT` — Ellipsis Text
18. `countdown` / `COUNTDOWN` — Countdown
19. `3d-cube` / `CUBE_3D` — 3D Cube
20. `progress-steps` / `PROGRESS_STEPS` — Progress Steps

---

## 🌐 Web Usage

Include `loaders.css` and `loaders.js`, then drop `<playful-loader>` anywhere in your HTML:

```html
<link rel="stylesheet" href="loaders.css" />
<script src="loaders.js"></script>

<playful-loader type="dual-ring" size="64" color="#FFE600" secondary="#FFFFFF"></playful-loader>
<playful-loader type="progress-ring" progress="72"></playful-loader>
<playful-loader type="3d-cube" speed="1.2"></playful-loader>
```

Open `web/index.html` in your browser to view the interactive gallery and copy any snippet with one click.

---

## 📱 Android (Jetpack Compose) Usage

Copy `android/LoadingAnimations.kt` into your Compose project and call `PlayfulLoader(...)` or any individual loader composable:

```kotlin
// Unified API
PlayfulLoader(
    type = LoadingAnimationType.DUAL_RING,
    size = 64.dp,
    primaryColor = Color(0xFFFFE600),
    secondaryColor = Color.White,
)

// Or call an individual component directly
HourglassLoader(size = 56.dp)
ProgressRingLoader(progress = 0.65f)

// Or render all 20 in a grid
LoadingAnimationsGallery()
```
