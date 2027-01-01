package com.amahmouddm.scene.core.testing.screenshot

import androidx.compose.ui.test.junit4.ComposeContentTestRule

private const val DEFAULT_ANIMATION_FRAME_MILLIS = 750L

// Pause the clock before setting content to capture a predictable animation frame.
fun ComposeContentTestRule.settleAnimation(
    durationMillis: Long = DEFAULT_ANIMATION_FRAME_MILLIS,
) {
    mainClock.advanceTimeByFrame()
    mainClock.advanceTimeBy(durationMillis)
    waitForIdle()
}
