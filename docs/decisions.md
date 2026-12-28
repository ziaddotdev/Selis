# Selis Architecture Decisions

## 2026-12-28
1. **Export location on API 24–28:** Uses SAF (`ActivityResultContracts.CreateDocument`) instead of `MediaStore` so `WRITE_EXTERNAL_STORAGE` is never required. On API 29+, writes directly to `Documents/Selis/` via `MediaStore`.
2. **Offline-only guarantee:** `INTERNET` permission is omitted and network/Firebase dependencies are commented out.
3. **Pure Kotlin imaging pipeline:** Provides `DocumentDetector`, `PerspectiveWarper`, `ShadowRemover`, `FilterEngine`, `MaskRenderer`, and `FingerDetector` with deterministic memory bounds (`inSampleSize`), zero native leaks, and tiny APK size.
4. **OcrEngine pluggable contract:** `OcrEngine` interface allows dropping in Tesseract4Android or PaddleOCR ONNX without modifying UI screens. Full Arabic normalization (`normalizeArabic`) and Room FTS4 (`unicode61`) indexing work end-to-end with manual editing and local `tessdata` import support.
5. **Single-module package architecture:** Preserves Gradle signing configs and fast incremental container builds while maintaining clean unidirectional package boundaries (`core/*` <- `feature/*` <- `navigation`/`app`).
6. **Non-destructive editing layers:** `original/pNNN.jpg`, `processed/pNNN.jpg`, `mask/pNNN.png`, and `page.json` (annotations + quad + EXIF orientation) remain strictly separated; masks and annotations burn only at export time.
7. **License:** Apache-2.0 compatible open-source dependencies only (no iText AGPL).
