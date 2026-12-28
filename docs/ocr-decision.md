# OCR Engine Decision

Date: 2026-12-28

- Interface: `com.ziadev.selis.core.ocr.OcrEngine` allows swapping engines without touching UI screens.
- Normalization: `normalizeArabic` unifies Alef variants (`أ إ آ ٱ -> ا`), Ya (`ى -> ي`), Ta Marbuta (`ة -> ه`), removes tashkeel (`U+064B..U+0652`) and tatweel (`U+0640`), and collapses whitespace identically at index time and query time.
- Search Index: SQLite FTS4 (`page_text_fts`) using `TOKENIZER_UNICODE61`.
- Offline Data Strategy: Never downloads models at runtime. If `ara.traineddata` / `eng.traineddata` are bundled in `assets/tessdata/` or imported locally by the user via SAF in OCR Settings, they are stored in `filesDir/tessdata/` with version tracking in DataStore.
- Manual text entry & editing is always available in the OCR Sheet and participates directly in Arabic FTS4 search and TXT/DOCX/XLSX exports.
