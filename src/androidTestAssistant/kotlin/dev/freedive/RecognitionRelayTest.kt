package dev.freedive

import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class RecognitionRelayTest {
    @Test fun android11FindsTheRecognizerNamedByTheAssistant() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val name = app.resources.getXml(R.xml.assistant).use {
            while (it.name != "voice-interaction-service") it.next()
            it.getAttributeValue("http://schemas.android.com/apk/res/android", "recognitionService")
        }
        val enabled = try {
            app.packageManager.getServiceInfo(ComponentName(app.packageName, name), 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
        assertEquals(Build.VERSION.SDK_INT < 31, enabled)
    }
}
