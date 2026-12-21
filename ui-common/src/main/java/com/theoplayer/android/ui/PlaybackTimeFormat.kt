package com.theoplayer.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.res.stringResource
import com.theoplayer.android.ui.common.R
import kotlin.math.absoluteValue

/** Formats a playback time as a human-readable string. */
@InternalUiApi
fun formatPlaybackTime(
    time: Double,
    guide: Double = 0.0,
    preferNegative: Boolean = false,
): String = playbackTimeValue(time, guide, preferNegative).format()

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
            mutableStateOf(
                Snapshot.withoutReadObservation { state.displayValues(showRemaining, showDuration) }
            )
        }
    LaunchedEffect(display) {
        snapshotFlow { state.displayValues(showRemaining, showDuration) }
            .collect { display.value = it }
    }
    val (timeValue, durationValue) = display.value
    val time = remember(timeValue) { timeValue.format() }
    return if (durationValue != null) {
        val duration = remember(durationValue) { durationValue.format() }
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

private fun PlaybackTimeState.displayValues(
    showRemaining: Boolean,
    showDuration: Boolean,
): Pair<PlaybackTimeValue, PlaybackTimeValue?> {
    val currentTime = currentTime
    val duration = duration
    val time = if (showRemaining) -(duration - currentTime) else currentTime
    val timeValue = playbackTimeValue(time, duration, preferNegative = showRemaining)
    val durationValue = if (showDuration) playbackTimeValue(duration) else null
    return timeValue to durationValue
}

private fun playbackTimeValue(
    time: Double,
    guide: Double = 0.0,
    preferNegative: Boolean = false,
): PlaybackTimeValue {
    val isNegative = time < 0 || (preferNegative && time == 0.0)
    val guideHasHours = (guide / 3600).toInt() > 0
    if (!time.isFinite()) {
        return PlaybackTimeValue(null, isNegative, guideHasHours, false)
    }
    val absoluteTime = time.absoluteValue.toInt()
    val showHours = absoluteTime >= 3600 || guideHasHours
    val padMinutes =
        (absoluteTime / 60) % 60 < 10 && (showHours || ((guide / 60) % 60).toInt() >= 0)
    return PlaybackTimeValue(absoluteTime, isNegative, showHours, padMinutes)
}

private data class PlaybackTimeValue(
    val absoluteTime: Int?,
    val isNegative: Boolean,
    val showHours: Boolean,
    val padMinutes: Boolean,
) {
    fun format(): String = buildString {
        if (isNegative) append('-')
        if (absoluteTime == null) {
            if (showHours) append("--:")
            append("--:--")
        } else {
            if (showHours) {
                append(absoluteTime / 3600)
                append(':')
            }
            val minutes = (absoluteTime / 60) % 60
            if (padMinutes) append('0')
            append(minutes)
            append(':')
            val seconds = absoluteTime % 60
            if (seconds < 10) append('0')
            append(seconds)
        }
    }
}
