package com.theoplayer.android.ui.tv

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.tv.material3.Text
import com.theoplayer.android.api.event.player.PlayerEventTypes
import com.theoplayer.android.api.event.player.TimeUpdateEvent
import com.theoplayer.android.ui.PlaybackTimeState
import com.theoplayer.android.ui.rememberCurrentTimeDisplayText
import com.theoplayer.android.ui.rememberPlaybackTimeState
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CurrentTimeDisplayTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun recomposesOnlyWhenDisplayedTimeChanges() {
        val player = TestPlayer(currentTime = 10.1, seekableRanges = listOf(0.0 to 100.25))
        var compositions = 0
        val onComposition: () -> Unit = { compositions++ }
        composeRule.setContent {
            TimeTextProbe(rememberPlaybackTimeState(player.player), onComposition)
        }
        composeRule.onNodeWithText("-01:30 / 01:40").assertExists()
        val initialCompositions = composeRule.runOnIdle { compositions }

        composeRule.runOnIdle {
            player.currentTime = 10.2
            player.seekableRanges = listOf(0.0 to 100.3)
            player.dispatch(PlayerEventTypes.TIMEUPDATE, mockk<TimeUpdateEvent>())
        }
        composeRule.onNodeWithText("-01:30 / 01:40").assertExists()
        composeRule.runOnIdle { assertEquals(initialCompositions, compositions) }

        composeRule.runOnIdle {
            player.currentTime = 10.5
            player.dispatch(PlayerEventTypes.TIMEUPDATE, mockk<TimeUpdateEvent>())
        }
        composeRule.onNodeWithText("-01:29 / 01:40").assertExists()
        composeRule.runOnIdle { assertEquals(initialCompositions + 1, compositions) }
    }

    @Composable
    private fun TimeTextProbe(state: PlaybackTimeState, onComposition: () -> Unit) {
        Text(
            text = rememberCurrentTimeDisplayText(state, showRemaining = true, showDuration = true)
        )
        SideEffect(onComposition)
    }
}
