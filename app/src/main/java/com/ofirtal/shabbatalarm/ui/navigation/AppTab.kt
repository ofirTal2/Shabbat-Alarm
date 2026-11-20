package com.ofirtal.shabbatalarm.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.ofirtal.shabbatalarm.R

/**
 * The tabs in the bottom navigation bar.
 *
 * The order of the entries here is the order in the bar (left to right in English;
 * in RTL languages like Hebrew, Compose mirrors it automatically).
 */
enum class AppTab(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    WORLD_CLOCK(R.string.tab_world_clock, R.drawable.ic_tab_world_clock),
    ALARMS(R.string.tab_alarms, R.drawable.ic_tab_alarms),
    ZMANIM(R.string.tab_zmanim, R.drawable.ic_tab_zmanim),
}
