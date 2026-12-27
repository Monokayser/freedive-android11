package dev.freedive

import android.app.Application
import android.graphics.Insets
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.WindowManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 35])
class Android11Test {
    private val app: Application = RuntimeEnvironment.getApplication()

    @Test fun screenAreaExcludesSystemBars() {
        val area = Rect(0, 0, 720, 1280).apply { shrink(Insets.of(10, 40, 20, 60)) }
        assertEquals(Rect(10, 40, 700, 1220), area)
    }

    @Test fun displayMetricsAreAvailableOutsideAnActivity() {
        val display = app.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
        val bounds = app.overlayContext(display).getSystemService(WindowManager::class.java).maximumWindowMetrics.bounds
        assertTrue("SDK ${Build.VERSION.SDK_INT}", bounds.width() > 0 && bounds.height() > 0)
    }
}
