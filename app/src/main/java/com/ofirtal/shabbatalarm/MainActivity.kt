package com.ofirtal.shabbatalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ofirtal.shabbatalarm.data.SettingsRepository
import com.ofirtal.shabbatalarm.data.settingsDataStore
import com.ofirtal.shabbatalarm.ui.ShabbatAlarmApp
import com.ofirtal.shabbatalarm.ui.common.LocalUse24Hour
import com.ofirtal.shabbatalarm.ui.theme.ShabbatAlarmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = SettingsRepository(settingsDataStore)
        setContent {
            // The 12h/24h choice applies to every tab.
            val use24Hour by settings.use24Hour.collectAsStateWithLifecycle(initialValue = null)
            CompositionLocalProvider(LocalUse24Hour provides use24Hour) {
                ShabbatAlarmTheme {
                    ShabbatAlarmApp()
                }
            }
        }
    }
}
