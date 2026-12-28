# Selis Architecture

Packages under `com.ziadev.selis`:
- `core.design`: Color tokens (`Color.kt`), `SelisTheme`, `SelisShapes`/`PillShape`, `Spacing`, `SelisTypography` (IBM Plex Sans Arabic + Space Grotesk wordmark), `Motion`, and shared components (`LoadersCard`, `LoadersTopBar`, `LoadingIndicator`/`WavyProgress`, `LoadersChip`, `LoadersButtons`, `LoadersListItem`, `EmptyState`).
- `core.model`: Pure Kotlin models (`Document`, `Page`, `Folder`, `Quad`, `PointF2`, `FilterMode`, `OcrStatus`, `Annotation` sealed hierarchy, `AppError`).
- `core.data`: Room `SelisDatabase` (with FTS4 `unicode61`), DAOs, `FileStore`, `SessionStore`, `SettingsRepository` (DataStore), and repositories.
- `core.imaging`: `QuadUtils`, `DocumentDetector`, `PerspectiveWarper`, `ShadowRemover`, `FilterEngine`, `PreviewCache`, `MaskLayer`, `MaskRenderer`, `FingerDetector`.
- `core.ocr`: `OcrEngine`, `ArabicNormalizer`, `TesseractEngine` (local tessdata aware).
- `core.pdf`: `PdfWriter`, `PdfMerger`, `PdfSplitter`, `PdfCompressor`, `PdfProtector`, `PdfPageRenderer`, `PdfImporter`, `AnnotationBurner`, `ZipWriter`, `DocxWriter`, `XlsxWriter`.
- `feature.scan`: CameraX preview & capture, live quad overlay, crop with 2x magnifier, filter comparison slider, erase/heal mask editor, annotation/draw/signature editor, multi-page session review.
- `feature.library`: Home grid with system folders & multi-select, Folder screen, Document page grid with reorder/rotate/duplicate/delete, Trash (30-day soft delete), Search (name + Arabic FTS4 text).
- `feature.export`: ExportSheet (PDF, DOCX, XLSX, TXT, page numbers, password protection, compress), ResultSheet (open/share/print), PDF Tools (merge/split/compress), `ExportWorker` (WorkManager).
- `feature.settings`: Settings root, Storage, Quality & Filter, OCR settings (with local `tessdata` import), Appearance (ThemeMode + FLAG_SECURE), About (offline `NOTICE.md` & license viewer).
