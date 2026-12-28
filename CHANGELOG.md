# Changelog

## 1.0.0 — 2026-12-28
### Added
- Complete offline Selis design system (Signal Yellow `#FFD400` / AppBlack `#101010` dark, Ochre `#A87C00` / `#F7F7F5` light, IBM Plex Sans Arabic, Space Grotesk wordmark, RTL-first, 0dp elevation, 1dp hairline borders, Pill shapes).
- Room database with FTS4 (`unicode61`) Arabic search, 30-day Trash soft-delete, folders, multi-select, and DataStore settings/session persistence.
- CameraX scanner with live edge detection overlay, multi-page session capture & review, book mode split, ID card mode (two sides on one page), and auto-capture stability toggle.
- Crop screen with 2x circular magnifier, auto quad fix, 90° rotation, and full-resolution perspective warp.
- Four processing filters (Original, Enhanced Color, Grayscale, B&W) with 3-level shadow removal and interactive before/after slider.
- Non-destructive Erase & Heal mask editor with brush sizes, undo stack, and edge finger detection.
- Non-destructive Text, Draw, and reusable Signature annotations burned only at export time.
- Full offline PDF toolkit: A4/Letter/Image export, Arabic/Latin page numbers, FileProvider share, system Print, Merge, Split, Compress, 256-bit AES Password Protect, and PDF import via `PdfRenderer`.
- Office text exports: `.txt`, `.docx` (RTL `<w:bidi/>`/`<w:rtl/>`), and `.xlsx` (`inlineStr` with A..Z..AA column naming) using pure `ZipOutputStream`.
- WorkManager background export with foreground notification progress.
- Zero-permission Photo Picker import and SAF PDF import.
- Offline Settings (Storage, Quality, OCR, Appearance with `FLAG_SECURE`, About with bundled `NOTICE.md` and licenses).
