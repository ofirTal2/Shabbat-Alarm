package com.ofirtal.shabbatalarm.ui.zmanim

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.ofirtal.shabbatalarm.R

/** The Zmanim tab. For now it only shows a placeholder message. */
@Composable
fun ZmanimScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = stringResource(R.string.placeholder_zmanim))
    }
}
