package com.ofirtal.shabbatalarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ofirtal.shabbatalarm.ui.alarms.AlarmsScreen
import com.ofirtal.shabbatalarm.ui.navigation.AppTab
import com.ofirtal.shabbatalarm.ui.theme.ShabbatAlarmTheme
import com.ofirtal.shabbatalarm.ui.worldclock.WorldClockScreen
import com.ofirtal.shabbatalarm.ui.zmanim.ZmanimScreen

/** The whole app: a bottom navigation bar and the screen of the selected tab. */
@Composable
fun ShabbatAlarmApp() {
    // Which tab is selected. Starts on Alarms.
    // rememberSaveable keeps the value when the screen rotates.
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.ALARMS) }

    // Back on any tab other than Alarms goes to Alarms.
    // On Alarms this is disabled, so Back closes the app as usual.
    BackHandler(enabled = selectedTab != AppTab.ALARMS) {
        selectedTab = AppTab.ALARMS
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = {
                            // The label below already says what the tab is,
                            // so screen readers don't need a separate icon description.
                            Icon(painterResource(tab.iconRes), contentDescription = null)
                        },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        // innerPadding = the space taken by the bottom bar and system bars,
        // so the screen content isn't drawn underneath them.
        val screenModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            AppTab.WORLD_CLOCK -> WorldClockScreen(screenModifier)
            AppTab.ALARMS -> AlarmsScreen(screenModifier)
            AppTab.ZMANIM -> ZmanimScreen(screenModifier)
        }
    }
}

@Preview(name = "English (LTR)", showBackground = true)
@Composable
private fun ShabbatAlarmAppPreview() {
    ShabbatAlarmTheme {
        ShabbatAlarmApp()
    }
}

@Preview(name = "Hebrew (RTL)", locale = "iw", showBackground = true)
@Composable
private fun ShabbatAlarmAppRtlPreview() {
    ShabbatAlarmTheme {
        ShabbatAlarmApp()
    }
}
