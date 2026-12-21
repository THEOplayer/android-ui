package com.theoplayer.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.theoplayer.android.api.event.ads.AdsEventTypes
import com.theoplayer.android.api.event.player.PlayerEventTypes
import com.theoplayer.android.api.player.Player
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * State holder for a "live" button, such as [LiveButton].
 *
 * Create an instance with [rememberLiveButtonState].
 */
@ExperimentalPlayerStateApi
class LiveButtonState
internal constructor(
    private val player: Player?,
    private val liveThreshold: Double,
) {
    /** Whether the button should be shown. Only live and DVR streams have a live point. */
    val visible: Boolean
        get() = duration.isInfinite()

    /** Whether the player is currently playing at the live point. */
    val isLive: Boolean
        get() = visible && !paused && ((seekable.lastEnd ?: 0.0) - currentTime) <= liveThreshold

    /** Whether the button can be clicked. Disabled while an ad is playing. */
    val enabled: Boolean
        get() = !playingAd

    private var paused by mutableStateOf(true)
    private var playingAd by mutableStateOf(false)
    private var currentTime by mutableStateOf(0.0)
    private var seekable by mutableStateOf(TimeRanges.empty())
    private var duration by mutableStateOf(Double.NaN)

    private fun update(): Boolean {
        val mediaDuration = player?.duration ?: Double.NaN
        val live = mediaDuration.isInfinite()
        if (live) {
            currentTime = player?.currentTime ?: 0.0
            seekable = player?.seekable?.let { TimeRanges.fromTHEOplayer(it) } ?: TimeRanges.empty()
            paused = player?.isPaused ?: true
        }
        playingAd = player?.ads?.isPlaying ?: false
        duration = mediaDuration
        return live
    }

    init {
        update()
    }

    internal suspend fun observe() {
        val player = player ?: return
        coroutineScope {
            var playbackObservation: Job? = null

            fun refresh() {
                if (update()) {
                    if (playbackObservation == null) {
                        playbackObservation =
                            launch(start = CoroutineStart.UNDISPATCHED) {
                                observePlayback(player, ::refresh)
                            }
                    }
                } else {
                    playbackObservation?.cancel()
                    playbackObservation = null
                }
            }

            refresh()
            player.ads?.let { ads ->
                launch(start = CoroutineStart.UNDISPATCHED) {
                    ads.listen(
                        AdsEventTypes.AD_BREAK_BEGIN,
                        AdsEventTypes.AD_SKIP,
                        AdsEventTypes.AD_BREAK_END,
                    ) {
                        refresh()
                    }
                }
            }
            player.listen(
                PlayerEventTypes.READYSTATECHANGE,
                PlayerEventTypes.DURATIONCHANGE,
                PlayerEventTypes.SOURCECHANGE,
                PlayerEventTypes.ERROR,
            ) {
                refresh()
            }
        }
    }

    private suspend fun observePlayback(player: Player, onEvent: () -> Unit): Nothing =
        player.listen(
            PlayerEventTypes.TIMEUPDATE,
            PlayerEventTypes.PLAY,
            PlayerEventTypes.PAUSE,
            PlayerEventTypes.ENDED,
            PlayerEventTypes.SEEKING,
            PlayerEventTypes.SEEKED,
        ) {
            onEvent()
        }

    /** Seeks to the live point and resumes playback, unless the button is disabled. */
    fun onClick() {
        if (!enabled) return
        player?.let {
            it.currentTime = Double.POSITIVE_INFINITY
            it.play()
        }
    }
}

/**
 * Creates a [LiveButtonState] that's remembered across compositions.
 *
 * @param liveThreshold the maximum distance (in seconds) from the live point that the player's
 *   current time can be for it to still be considered "at the live point"
 */
@ExperimentalPlayerStateApi
@Composable
fun rememberLiveButtonState(player: Player?, liveThreshold: Double): LiveButtonState {
    val state = remember(player, liveThreshold) { LiveButtonState(player, liveThreshold) }
    LaunchedEffect(state) { state.observe() }
    return state
}
