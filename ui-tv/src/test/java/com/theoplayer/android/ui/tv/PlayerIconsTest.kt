package com.theoplayer.android.ui.tv

import androidx.activity.ComponentActivity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.theoplayer.android.ui.PlayerIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayerIconsTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun loadsLibraryIconsAndPreservesAutoMirroring() {
        lateinit var icons: Map<String, ImageVector>
        composeRule.setContent {
            val vectors =
                mapOf(
                    "ArrowBack" to PlayerIcons.ArrowBack,
                    "Audiotrack" to PlayerIcons.Audiotrack,
                    "Cast" to PlayerIcons.Cast,
                    "CastConnected" to PlayerIcons.CastConnected,
                    "Check" to PlayerIcons.Check,
                    "ChevronRight" to PlayerIcons.ChevronRight,
                    "Circle" to PlayerIcons.Circle,
                    "Close" to PlayerIcons.Close,
                    "ClosedCaption" to PlayerIcons.ClosedCaption,
                    "Error" to PlayerIcons.Error,
                    "FormatSize" to PlayerIcons.FormatSize,
                    "Fullscreen" to PlayerIcons.Fullscreen,
                    "FullscreenExit" to PlayerIcons.FullscreenExit,
                    "HighQuality" to PlayerIcons.HighQuality,
                    "PictureInPictureAlt" to PlayerIcons.PictureInPictureAlt,
                    "Replay" to PlayerIcons.Replay,
                    "Settings" to PlayerIcons.Settings,
                    "Speed" to PlayerIcons.Speed,
                    "VolumeOff" to PlayerIcons.VolumeOff,
                    "VolumeUp" to PlayerIcons.VolumeUp,
                )
            SideEffect { icons = vectors }
        }
        composeRule.runOnIdle {
            assertTrue(icons.values.all { it.root.size > 0 })
            assertEquals(icons.size, icons.values.toSet().size)
            assertEquals(
                setOf("ArrowBack", "VolumeOff", "VolumeUp"),
                icons.filterValues { it.autoMirror }.keys,
            )
        }
    }
}
