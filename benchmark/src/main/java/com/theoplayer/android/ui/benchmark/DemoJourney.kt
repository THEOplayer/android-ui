package com.theoplayer.android.ui.benchmark

import android.content.Intent
import android.graphics.Rect
import android.view.KeyEvent
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Condition
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

internal const val DEMO_PACKAGE = "com.theoplayer.android.ui.demo"
private const val VOD = "Big Buck Bunny (HLS)"
private const val TV_HOME = "Open Video UI for Android TV"
private const val UI_TIMEOUT = 5_000L
private const val MEDIA_TIMEOUT = 30_000L

internal class DemoJourney(private val scope: MacrobenchmarkScope, private val tv: Boolean) {
    private val device = scope.device
    private val settings = By.desc("Settings")
    private val seekBar
        get() = By.clazz("android.widget.SeekBar").enabled(true)

    private val progress =
        By.text(java.util.regex.Pattern.compile("(?!0+:00(?= / |$))[0-9]+:[0-9:]+(?: / [0-9:]+)?"))

    fun launch() {
        scope.startActivityAndWait(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(
                    DEMO_PACKAGE,
                    "$DEMO_PACKAGE.${if (tv) "tv.TvActivity" else "MainActivity"}",
                )
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        waitForObject(By.text(if (tv) TV_HOME else "Demo"))
    }

    fun startVod() {
        if (tv) {
            navigateCarousel()
            check(device.pressDPadCenter())
        } else {
            waitForObject(By.desc("Stream")).click()
            waitForObject(By.text(VOD)).click()
            waitForObject(By.desc("Play")).click()
        }
        awaitProgress()
    }

    fun navigateCarousel() {
        waitForObject(By.text("Bip Bop (HLS)"))
        check(device.pressDPadRight())
        waitForObject(By.text(VOD))
    }

    fun awaitProgress() {
        if (!device.hasObject(settings)) showChrome()
        check(device.wait(Until.hasObject(progress), MEDIA_TIMEOUT)) {
            "VOD did not advance. Verify the stream is reachable and covered by the demo license."
        }
    }

    fun toggleChrome() {
        if (device.hasObject(settings)) {
            toggleControls(false)
        }
        showChrome()
        toggleControls(false)
    }

    fun prepareScrub() {
        showChrome()
        waitForObject(seekBar)
    }

    fun scrub() {
        if (tv) {
            waitForObject(seekBar.focused(true))
            device.executeShellCommand("input keyevent --longpress ${KeyEvent.KEYCODE_DPAD_RIGHT}")
        } else {
            val bounds =
                checkNotNull(
                    device.wait(
                        Condition<UiDevice, Rect?> {
                            try {
                                it.findObject(seekBar)?.visibleBounds
                            } catch (_: StaleObjectException) {
                                null
                            }
                        },
                        UI_TIMEOUT,
                    )
                ) {
                    "Player seek bar did not expose stable bounds"
                }
            check(
                device.swipe(
                    bounds.left + bounds.width() / 20,
                    bounds.centerY(),
                    bounds.left + bounds.width() / 3,
                    bounds.centerY(),
                    30,
                )
            )
        }
        awaitProgress()
    }

    fun openMenu() {
        showChrome()
        if (tv) {
            val focusedSettings = By.focused(true).hasDescendant(settings)
            if (!device.hasObject(focusedSettings)) {
                if (device.hasObject(seekBar.focused(true))) check(device.pressDPadDown())
                repeat(2) { if (!device.hasObject(focusedSettings)) check(device.pressDPadRight()) }
            }
            waitForObject(focusedSettings)
            check(device.pressDPadCenter())
            waitForObject(By.focused(true).hasDescendant(By.text("Quality")))
            check(device.pressDPadDown())
            waitForObject(By.focused(true).hasDescendant(By.text("Playback speed")))
            check(device.pressDPadCenter())
            waitForObject(By.focused(true).hasDescendant(By.text("Normal")))
        } else {
            waitForObject(settings).click()
            waitForObject(By.text("Normal").hasAncestor(By.clickable(true))).click()
        }
        waitForObject(By.text("1.25x"))
    }

    fun scrollMenu() {
        if (tv) {
            for (rate in listOf("1.25x", "1.5x", "2x")) {
                check(device.pressDPadDown())
                waitForObject(By.focused(true).hasDescendant(By.text(rate)))
            }
        } else {
            if (!device.hasObject(By.text("2x"))) {
                waitForObject(By.scrollable(true))
                    .scrollUntil(Direction.DOWN, Until.findObject(By.text("2x")))
            }
            waitForObject(By.text("2x")).click()
            waitForObject(By.text("Playback speed"))
        }
    }

    private fun showChrome() {
        if (!device.hasObject(settings)) toggleControls(true)
    }

    private fun toggleControls(show: Boolean) {
        if (tv) {
            check(if (show) device.pressDPadRight() else device.pressBack())
        } else {
            check(device.click(device.displayWidth / 10, device.displayHeight / 2))
        }
        check(
            device.wait(if (show) Until.hasObject(settings) else Until.gone(settings), UI_TIMEOUT)
        ) {
            "Player controls did not become ${if (show) "visible" else "hidden"}"
        }
    }

    private fun waitForObject(selector: BySelector): UiObject2 =
        checkNotNull(device.wait(Until.findObject(selector), UI_TIMEOUT)) {
            val playbackError = device.findObject(By.text("An error occurred")) != null
            if (playbackError) "Demo playback failed while waiting for $selector"
            else "Demo UI did not expose $selector"
        }
}
