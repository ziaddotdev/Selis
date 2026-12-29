package com.ziadev.selis.core.design.component

import android.content.Context
import com.ziadev.selis.R
import com.ziadev.selis.core.model.AppError

fun AppError.toMessage(context: Context): String = when (this) {
    AppError.CameraBusy -> context.getString(R.string.error_camera_busy)
    AppError.OutOfSpace -> context.getString(R.string.error_out_of_space)
    AppError.FileCorrupt -> context.getString(R.string.error_file_corrupt)
    AppError.PermissionDenied -> context.getString(R.string.error_permission_denied)
    AppError.PermissionDeniedForever -> context.getString(R.string.error_permission_denied_forever)
    AppError.WarpFailed -> context.getString(R.string.error_warp_failed)
    AppError.ExportFailed -> context.getString(R.string.error_export_failed)
    AppError.PdfUnsupported -> context.getString(R.string.error_pdf_unsupported)
    AppError.OcrFailed -> context.getString(R.string.error_ocr_failed)
    AppError.OcrDataMissing -> context.getString(R.string.error_ocr_data_missing)
}
