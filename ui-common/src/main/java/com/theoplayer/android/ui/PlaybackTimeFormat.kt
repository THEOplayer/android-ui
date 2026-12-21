package com.theoplayer.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.res.stringResource
import com.theoplayer.android.ui.common.R
import kotlin.math.absoluteValue

/** Formats a playback time as a human-readable string. */
@InternalUiApi
fun formatPlaybackTime(
    time: Double,
    guide: Double = 0.0,
    preferNegative: Boolean = false,
): String {
    val isNegative = time < 0 || (preferNegative && time == 0.0)
    val absoluteTime = time.absoluteValue.toInt()

    val guideMinutes = ((guide / 60) % 60).toInt()
    val guideHours = (guide / 3600).toInt()

    val result = StringBuilder()
    if (isNegative) {
        result.append('-')
    }
    if (time.isNaN() || time.isInfinite()) {
        if (guideHours > 0) {
            result.append("--:")
        }
        result.append("--:--")
    } else {
        val seconds = absoluteTime % 60
        val minutes = (absoluteTime / 60) % 60
        val hours = absoluteTime / 3600
        // Check if we need to show hours.
        val showHours = hours > 0 || guideHours > 0
        if (showHours) {
            result.append(hours)
            result.append(':')
        }
        // If hours are showing, we may need to add a leading zero to minutes.
        // Always show at least one digit of minutes.
        val showMinutesLeadingZero = (showHours || guideMinutes >= 0)
        if (showMinutesLeadingZero) {
            result.append(minutes.toString().padStart(2, '0'))
        } else {
            result.append(minutes)
        }
        result.append(':')
        result.append(seconds.toString().padStart(2, '0'))
    }
    return result.toString()
}

/** Returns the localized current time, updating only when a displayed value changes. */
@InternalUiApi
@ExperimentalPlayerStateApi
@Composable
fun rememberCurrentTimeDisplayText(
    state: PlaybackTimeState,
    showRemaining: Boolean,
    showDuration: Boolean,
): String {
    val display =
        remember(state, showRemaining, showDuration) {
            derivedStateOf(structuralEqualityPolicy()) {
                val currentTime = state.currentTime
                val duration = state.duration
                val time = if (showRemaining) -(duration - currentTime) else currentTime
                val formattedTime =
                    formatPlaybackTime(time, duration, preferNegative = showRemaining)
                val formattedDuration = if (showDuration) formatPlaybackTime(duration) else null
                formattedTime to formattedDuration
            }
        }
    val (time, duration) = display.value
    return if (duration != null) {
        stringResource(
            if (showRemaining) R.string.theoplayer_ui_current_time_remaining_with_duration
            else R.string.theoplayer_ui_current_time_with_duration,
            time,
            duration,
        )
    } else {
        stringResource(
            if (showRemaining) R.string.theoplayer_ui_current_time_remaining
            else R.string.theoplayer_ui_current_time,
            time,
        )
    }
}
