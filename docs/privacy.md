# Selis Privacy Guarantees

1. **No INTERNET permission:** Absent from `AndroidManifest.xml` and all active dependencies.
2. **No broad storage permissions:** Imports use Android Photo Picker (`PickMultipleVisualMedia`) and `OpenDocument`. Exports use `MediaStore` (API 29+) or SAF `CreateDocument` (API 24–28).
3. **No cloud backup:** `android:allowBackup="false"` and `android:fullBackupContent="false"`.
4. **Private app storage:** All scanned pages, masks, OCR text, signatures, and Room database reside inside internal app files directory.
5. **Temporary exports cleanup:** `files/exports/` entries older than 24 hours are purged automatically on app start.
6. **True hard delete:** Permanent deletion removes Room rows (`pages`, `page_text`, `documents`) in one transaction AND recursively deletes disk files.
7. **No password storage:** PDF passwords live only in transient export memory and are never logged or persisted.
8. **Optional Recents hiding:** Users can toggle `FLAG_SECURE` in Appearance settings to hide thumbnails from the Recents switcher.
