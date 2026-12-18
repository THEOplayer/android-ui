package com.theoplayer.android.ui.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DemoBaselineProfile {
    @get:Rule val profile = BaselineProfileRule()

    @Test
    fun startup() =
        profile.collect(DEMO_PACKAGE, includeInStartupProfile = true) {
            DemoJourney(this, tv = false).launch()
            DemoJourney(this, tv = true).launch()
        }

    @Test fun mobilePlayback() = playback(tv = false)

    @Test fun tvPlayback() = playback(tv = true)

    private fun playback(tv: Boolean) =
        profile.collect(DEMO_PACKAGE) {
            DemoJourney(this, tv).apply {
                launch()
                startVod()
                toggleChrome()
                prepareScrub()
                scrub()
                openMenu()
                scrollMenu()
            }
        }
}
