package com.theoplayer.android.ui.benchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DemoBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    @Test fun mobileColdStartup() = startup(tv = false, compilation = CompilationMode.None())

    @Test
    fun mobileColdStartupWithProfile() =
        startup(tv = false, compilation = CompilationMode.Partial(BaselineProfileMode.Require))

    @Test fun tvColdStartup() = startup(tv = true, compilation = CompilationMode.None())

    @Test
    fun tvColdStartupWithProfile() =
        startup(tv = true, compilation = CompilationMode.Partial(BaselineProfileMode.Require))

    @Test fun mobileVodPlayback() = frames(tv = false) { startVod() }

    @Test fun tvVodPlayback() = frames(tv = true) { startVod() }

    @Test fun tvCarousel() = frames(tv = true) { navigateCarousel() }

    @Test fun mobileChrome() = frames(tv = false, setup = DemoJourney::startVod) { toggleChrome() }

    @Test fun tvChrome() = frames(tv = true, setup = DemoJourney::startVod) { toggleChrome() }

    @Test
    fun mobileScrub() =
        frames(tv = false, setup = DemoJourney::startVod) {
            prepareScrub()
            scrub()
        }

    @Test
    fun tvScrub() =
        frames(tv = true, setup = DemoJourney::startVod) {
            prepareScrub()
            scrub()
        }

    @Test
    fun mobileMenuScroll() =
        frames(
            tv = false,
            setup = {
                startVod()
                openMenu()
            },
        ) {
            scrollMenu()
        }

    @Test
    fun tvMenuScroll() =
        frames(
            tv = true,
            setup = {
                startVod()
                openMenu()
            },
        ) {
            scrollMenu()
        }

    private fun startup(tv: Boolean, compilation: CompilationMode) =
        benchmark.measureRepeated(
            packageName = DEMO_PACKAGE,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = compilation,
            startupMode = StartupMode.COLD,
            iterations = 10,
            setupBlock = MacrobenchmarkScope::pressHomeForStartup,
        ) {
            DemoJourney(this, tv).launch()
        }

    private fun frames(
        tv: Boolean,
        setup: DemoJourney.() -> Unit = {},
        measure: DemoJourney.() -> Unit,
    ) =
        benchmark.measureRepeated(
            packageName = DEMO_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            compilationMode = CompilationMode.Partial(BaselineProfileMode.Require),
            iterations = 10,
            setupBlock = {
                DemoJourney(this, tv).apply {
                    launch()
                    setup()
                }
            },
            measureBlock = { DemoJourney(this, tv).measure() },
        )
}

private fun MacrobenchmarkScope.pressHomeForStartup() {
    pressHome()
}
