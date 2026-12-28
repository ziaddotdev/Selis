package com.ziadev.selis

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadev.selis.core.design.theme.SelisTheme
import com.ziadev.selis.core.model.ThemeMode
import com.ziadev.selis.navigation.SelisNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as SelisApp).container
        setContent {
            val themeMode by container.settingsRepository.themeMode.collectAsStateWithLifecycle(ThemeMode.DARK)
            val hideRecents by container.settingsRepository.hideRecentsThumb.collectAsStateWithLifecycle(false)

            LaunchedEffect(hideRecents) {
                if (hideRecents) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            SelisTheme(themeMode = themeMode) {
                SelisNavHost(container = container)
            }
        }
    }
}
