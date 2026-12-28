# Selis Build Notes

Date: 2026-12-28

## Environment Adaptations
- Build container pins AGP `9.1.1`, Gradle `9.3.1`, Kotlin `2.4.21`, KSP `2.3.14`, Compose BOM `2026.06.01`, `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`.
- `namespace` stays `com.example` (required by template R class structure); `applicationId` is `com.aistudio.selis.kxmpzq` (unique per project).
- All Selis code is organized cleanly inside `com.ziadev.selis.*` packages mirroring the modular architecture (`core.design`, `core.model`, `core.data`, `core.imaging`, `core.ocr`, `core.pdf`, `feature.scan`, `feature.library`, `feature.export`, `feature.settings`, `navigation`).
- Fonts `IBM Plex Sans Arabic` and `Space Grotesk` are bundled locally in `res/font/` via `font-util` (zero Downloadable Fonts network calls).
- Zero `INTERNET` permission, zero broad storage permissions (`READ_MEDIA_IMAGES` / `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE`), zero Firebase/Retrofit/OkHttp dependencies active.
- Image processing (document quad detection, 3x3 homography perspective warp, morphological shadow removal, local contrast enhancement, Gaussian adaptive threshold B&W, finger detector, erase/heal mask layer) runs in pure Kotlin + Android SDK so there are zero JNI ABI crashes or 150MB native bloat.
- PDF export uses `android.graphics.pdf.PdfDocument` and `PdfRenderer`; merge/split/password-protection uses `com.tom-roush:pdfbox-android:2.0.27.0`; DOCX/XLSX export uses pure `java.util.zip.ZipOutputStream`.
- `LinearProgressIndicator` with rounded caps is used where `LinearWavyProgressIndicator` is unavailable in the resolved Material 3 version. Progress percentage is always displayed as adjacent text, never inside the indicator.
