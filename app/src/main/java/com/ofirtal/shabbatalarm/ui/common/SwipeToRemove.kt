package com.ofirtal.shabbatalarm.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ofirtal.shabbatalarm.R

/**
 * Wraps a row so it can be swiped toward the start (left in English, right in Hebrew)
 * to remove it. A red background with a trash can shows while swiping.
 * Used by the World Clock and Alarms lists.
 */
@Composable
fun SwipeToRemove(
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // Plain `remember`, not rememberSwipeToDismissBoxState() (which uses rememberSaveable).
    // The saveable version remembered "this row was swiped away", so when the same item
    // was added back (or restored by Undo) it removed itself again right away.
    val positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold
    val swipeState = remember {
        SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, positionalThreshold)
    }
    val removeLabel = stringResource(R.string.action_remove)

    SwipeToDismissBox(
        state = swipeState,
        // Only "end to start" (right → left in English). Swiping the other way does nothing.
        enableDismissFromStartToEnd = false,
        onDismiss = { onRemove() },
        backgroundContent = {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
        // Screen readers can't swipe, so they get a "Remove" action instead.
        modifier = modifier.semantics {
            customActions = listOf(CustomAccessibilityAction(removeLabel) { onRemove(); true })
        },
    ) {
        // Surface = a plain background, so the red layer only shows where the row moved away.
        Surface { content() }
    }
}
