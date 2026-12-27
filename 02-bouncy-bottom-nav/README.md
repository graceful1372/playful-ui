# 02 - Bouncy Bottom Navigation 🎈

![Bouncy Bottom Navigation Preview](./preview.gif)

A collection of **6 playful bottom navigation bar styles** with spring physics, neon SVG/Canvas morphing, conic spotlights, and liquid glass overshoot — implemented for both **Web** and **Android (Jetpack Compose)**.

---

## ✨ Included Styles

| # | Style | Highlight |
|:-:|:---|:---|
| **6** | **Bounce** | Active icon pops above the bar into a glowing spring bubble, leaving a subtle indicator dot |
| **5** | **Neon Wave** | Glowing neon border smoothly morphs into a wave crest above the active item |
| **4** | **Dark Neon Lens** | Frosted neon circular lens glides inside the bar to illuminate the active tab |
| **3** | **Floating Button** | Solid bright teal orb rises above the top edge with a bouncy spring |
| **2** | **Spotlight** | Top light bar casts a downward conic-gradient spotlight beam onto the active tab |
| **1** | **Liquid Glass** | Frosted glass pill with spring overshoot and velocity-based squash & stretch |

---

## 📁 Files

- **Web:** [web/index.html](./web/index.html) — Standalone HTML/CSS/JS showcase with all 6 interactive navbars and Web Audio API sound effects.
- **Android:** [android/BouncyBottomNav.kt](./android/BouncyBottomNav.kt) — `BouncyBottomNavBar` (reusable per-style composable) and `BouncyBottomNavGallery` (full 6-style showcase with haptic feedback).

---

## 🚀 Android Usage

```kotlin
var selectedTab by remember { mutableIntStateOf(0) }

BouncyBottomNavBar(
    style = BottomNavStyle.LIQUID_GLASS,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it }
)
```
