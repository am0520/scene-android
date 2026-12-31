package com.amahmouddm.scene.core.navigation

import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RobolectricConfigurationTest {
    @Test
    fun `default Robolectric configuration uses the regular phone`() {
        // Arrange
        val configuration = Resources.getSystem().configuration

        // Assert
        assertEquals(37, Build.VERSION.SDK_INT)
        assertEquals(411, configuration.screenWidthDp)
        assertEquals(891, configuration.screenHeightDp)
        assertEquals(480, configuration.densityDpi)
        assertEquals(1f, configuration.fontScale, 0f)
        assertEquals(Locale.US, configuration.locales[0])
        assertEquals(Configuration.ORIENTATION_PORTRAIT, configuration.orientation)
        assertEquals(
            Configuration.UI_MODE_NIGHT_NO,
            configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK,
        )
    }
}
