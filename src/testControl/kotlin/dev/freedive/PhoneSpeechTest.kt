package dev.freedive

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.ServiceInfo
import android.speech.RecognitionService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSpeechRecognizer

@RunWith(RobolectricTestRunner::class)
class PhoneSpeechTest {
    private val app: Application = RuntimeEnvironment.getApplication()

    private fun recognizer(pkg: String, system: Boolean): ComponentName {
        val name = ComponentName(pkg, "$pkg.Speech")
        val packages = shadowOf(app.packageManager)
        packages.addOrUpdateService(ServiceInfo().apply {
            packageName = pkg
            this.name = name.className
            applicationInfo = ApplicationInfo().apply {
                packageName = pkg
                flags = if (system) ApplicationInfo.FLAG_SYSTEM else 0
            }
        })
        packages.addIntentFilterForService(name, IntentFilter(RecognitionService.SERVICE_INTERFACE))
        return name
    }

    @Config(sdk = [30])
    @Test fun android11WaitsForConsentBeforeUsingThePhoneRecognizer() {
        val phone = recognizer("com.example.phone", true)
        assertEquals(phone, app.systemRecognizer())
        assertTrue(app.needsSpeechConsent())
        assertFalse(LocalVoice(app).isAvailable())
        app.phoneSpeechAllowed = true
        assertFalse(app.needsSpeechConsent())
        assertTrue(LocalVoice(app).isAvailable())
    }

    @Config(sdk = [30])
    @Test fun aDownloadedRecognizerNeverReceivesAudio() {
        recognizer("com.example.download", false)
        assertNull(app.systemRecognizer())
        app.phoneSpeechAllowed = true
        assertFalse(LocalVoice(app).isAvailable())
    }

    @Config(sdk = [35])
    @Test fun newerAndroidNeverFallsBackToThePhoneRecognizer() {
        recognizer("com.example.phone", true)
        ShadowSpeechRecognizer.setIsOnDeviceRecognitionAvailable(false)
        app.phoneSpeechAllowed = true
        assertFalse(app.needsSpeechConsent())
        assertFalse(LocalVoice(app).isAvailable())
    }
}
