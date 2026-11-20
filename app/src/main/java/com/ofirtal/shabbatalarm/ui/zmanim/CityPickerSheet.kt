package com.ofirtal.shabbatalarm.ui.zmanim

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.location.Cities
import com.ofirtal.shabbatalarm.location.City

/**
 * A panel that slides up from the bottom with all the cities, in two groups:
 * Israel and Abroad. The current city is marked.
 *
 * @param onDismiss Called when the user closes the panel without picking
 * (swipes it down, taps outside it, or presses Back).
 */
@OptIn(ExperimentalMaterial3Api::class) // ModalBottomSheet is still marked "experimental"
@Composable
fun CityPickerSheet(
    selectedCity: City,
    onCitySelected: (City) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(modifier = Modifier.navigationBarsPadding()) {
            item {
                Text(
                    text = stringResource(R.string.city_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
            cityGroup(R.string.city_group_israel, Cities.ISRAEL, selectedCity, onCitySelected)
            cityGroup(R.string.city_group_abroad, Cities.ABROAD, selectedCity, onCitySelected)
        }
    }
}

/** One group: a small heading, then one row per city. */
private fun LazyListScope.cityGroup(
    @StringRes titleRes: Int,
    cities: List<City>,
    selectedCity: City,
    onCitySelected: (City) -> Unit,
) {
    item {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 4.dp),
        )
    }
    items(cities, key = { it.id }) { city ->
        val isSelected = city == selectedCity
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                // selectable + Role.RadioButton: the whole row is tappable,
                // and screen readers announce it as "selected / not selected".
                .selectable(
                    selected = isSelected,
                    onClick = { onCitySelected(city) },
                    role = Role.RadioButton,
                )
                .padding(horizontal = 12.dp),
        ) {
            // onClick = null: the row handles the click, the button only shows the state.
            RadioButton(selected = isSelected, onClick = null, modifier = Modifier.padding(12.dp))
            Text(
                text = stringResource(city.nameRes),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
