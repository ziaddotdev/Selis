package com.ziadev.selis.core.design.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object Motion {
    const val FAST_MS = 160
    const val STANDARD_MS = 240
    const val EMPHASIZED_MS = 320

    val fast = tween<Float>(FAST_MS)
    val standard = tween<Float>(STANDARD_MS)
    val emphasized = tween<Float>(EMPHASIZED_MS)

    fun duration(baseMs: Int, reduced: Boolean): Int = if (reduced) 0 else baseMs
}

fun isReduceMotionEnabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReduceMotionEnabled(context) }
}
