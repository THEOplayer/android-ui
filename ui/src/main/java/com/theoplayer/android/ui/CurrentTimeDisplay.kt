package com.theoplayer.android.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A text display that shows the player's current time.
 *
 * @param modifier the [Modifier] to be applied to this text
 * @param showRemaining if set, shows the remaining time of the stream as a negative value (e.g.
 *   "-01:23")
 * @param showDuration if set, also shows the duration of the stream (e.g. "01:23 / 10:00")
 */
@Composable
fun CurrentTimeDisplay(
    modifier: Modifier = Modifier,
    showRemaining: Boolean = false,
    showDuration: Boolean = false,
) {
    CurrentTimeDisplay(
        state = rememberPlaybackTimeState(LocalTHEOplayerView.current?.player),
        modifier = modifier,
        showRemaining = showRemaining,
        showDuration = showDuration,
    )
}

/**
 * A text display that shows the player's current time.
 *
 * @param state the [PlaybackTimeState] to read
 * @param modifier the [Modifier] to be applied to this text
 * @param showRemaining if set, shows the remaining time of the stream as a negative value (e.g.
 *   "-01:23")
 * @param showDuration if set, also shows the duration of the stream (e.g. "01:23 / 10:00")
 */
@ExperimentalPlayerStateApi
@Composable
fun CurrentTimeDisplay(
    state: PlaybackTimeState,
    modifier: Modifier = Modifier,
    showRemaining: Boolean = false,
    showDuration: Boolean = false,
) {
    Text(
        modifier = modifier,
        text = rememberCurrentTimeDisplayText(state, showRemaining, showDuration),
    )
}
