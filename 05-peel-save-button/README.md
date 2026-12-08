# 05 - Peel-off Save Button 🏷️

A tactile "Save" button covered by a translucent protective film that users must physically peel off from right to left before clicking to save.

<p align="center">
  <img src="./preview.gif" alt="Peel-off Save Button Preview" width="280" />
</p>

---

## 📦 What's Included:
- **`web/`**: HTML5, Tailwind CSS, custom CSS glass/film gradients & shadows, and Vanilla JavaScript pointer-capture drag physics.
- **`android/`**: Jetpack Compose implementation in Kotlin using `Animatable`, `detectHorizontalDragGestures`, `graphicsLayer`, `clipToBounds` / custom `Shape` clipping, and Haptic Feedback.

---

## 🚀 Web Usage
Simply open `web/index.html` in any modern browser.

---

## 📱 Android (Jetpack Compose) Usage
Copy `PeelSaveButton.kt` into your Compose project:
```kotlin
PeelSaveButton(
    onSave = {
        // Handle save action
    }
)
```
