package com.theoplayer.android.ui.tv

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.tv.material3.Text
import com.theoplayer.android.api.event.player.DurationChangeEvent
import com.theoplayer.android.api.event.player.PlayerEventTypes
import com.theoplayer.android.api.event.player.TimeUpdateEvent
import com.theoplayer.android.ui.ExperimentalPlayerStateApi
import com.theoplayer.android.ui.rememberLiveButtonState
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalTvUiApi::class, ExperimentalPlayerStateApi::class)
class LiveButtonTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun vodPlaybackUpdatesDoNotRecomposeHiddenButton() {
        val player = TestPlayer()
        val compositions = CompositionCounter()
        composeRule.setContent {
            compositions.Observe()
            LiveButton(state = rememberLiveButtonState(player.player, liveThreshold = 10.0))
        }
        composeRule.onNodeWithText("LIVE").assertDoesNotExist()
        val initialCompositions = composeRule.runOnIdle { compositions.count }

        composeRule.runOnIdle {
            player.currentTime = 51.0
            player.seekableRanges = listOf(0.0 to 101.0)
            player.dispatch(PlayerEventTypes.TIMEUPDATE, mockk<TimeUpdateEvent>())
        }

        composeRule.onNodeWithText("LIVE").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(initialCompositions, compositions.count) }
    }

    @Test
    fun observesPlaybackOnlyWhileLive() {
        val player = TestPlayer()
        composeRule.setContent {
            LiveButton(
                state = rememberLiveButtonState(player.player, liveThreshold = 10.0),
                live = { Text("LIVE EDGE") },
                dvr = { Text("BEHIND LIVE") },
            )
        }

        composeRule.runOnIdle {
            assertFalse(player.eventListeners.hasListeners(PlayerEventTypes.TIMEUPDATE))
            player.duration = Double.POSITIVE_INFINITY
            player.currentTime = 95.0
            player.dispatch(PlayerEventTypes.DURATIONCHANGE, mockk<DurationChangeEvent>())
        }
        composeRule.onNodeWithText("LIVE EDGE").assertExists()

        composeRule.runOnIdle {
            assertTrue(player.eventListeners.hasListeners(PlayerEventTypes.TIMEUPDATE))
            player.currentTime = 80.0
            player.dispatch(PlayerEventTypes.TIMEUPDATE, mockk<TimeUpdateEvent>())
        }
        composeRule.onNodeWithText("BEHIND LIVE").assertExists()

        composeRule.runOnIdle {
            player.duration = 100.0
            player.dispatch(PlayerEventTypes.DURATIONCHANGE, mockk<DurationChangeEvent>())
        }
        composeRule.onNodeWithText("BEHIND LIVE").assertDoesNotExist()
        composeRule.onNodeWithText("LIVE EDGE").assertDoesNotExist()
        composeRule.runOnIdle {
            assertFalse(player.eventListeners.hasListeners(PlayerEventTypes.TIMEUPDATE))
        }
    }
}
