## 1. Activity Recreation Path

- [x] 1.1 Update `MainActivity` to use a single splash/startup path during `onCreate`, without a recreated-instance branch for locale changes.
- [x] 1.2 Verify the language switch flow continues to use only `AppCompatDelegate.setApplicationLocales(...)` and does not add any redundant manual recreation behavior.

## 2. Theme And Background Stability

- [x] 2.1 Align splash theme, post-splash theme, and activity window background resources so locale-triggered recreation never exposes a black frame.
- [x] 2.2 Confirm the root Compose container and surface continue the same visual background as the activity window after recreation.

## 3. Validation

- [x] 3.1 Test changing the language from Settings to verify the selected locale persists and the UI updates correctly.
- [ ] 3.2 Verify on device or emulator that the language change transition no longer flashes black and feels visually stable.
