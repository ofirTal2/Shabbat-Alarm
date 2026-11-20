package com.ofirtal.shabbatalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ofirtal.shabbatalarm.ui.ShabbatAlarmApp
import com.ofirtal.shabbatalarm.ui.theme.ShabbatAlarmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShabbatAlarmTheme {
                ShabbatAlarmApp()
            }
        }
    }
}
