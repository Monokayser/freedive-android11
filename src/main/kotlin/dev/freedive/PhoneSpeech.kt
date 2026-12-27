package dev.freedive

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Build
import android.speech.RecognitionService

// Android 11 has no on-device speech API. Its built-in recognizer can send audio to a server, so ask first.
internal var Context.phoneSpeechAllowed: Boolean
    get() = getSharedPreferences("phone_speech", Context.MODE_PRIVATE).getBoolean("allowed", false)
    set(value) = getSharedPreferences("phone_speech", Context.MODE_PRIVATE).edit().putBoolean("allowed", value).apply()

internal fun Context.needsSpeechConsent() =
    Build.VERSION.SDK_INT < 31 && !phoneSpeechAllowed && systemRecognizer() != null

internal fun LocalVoice.needsConsent(context: Context) = !isAvailable() && context.needsSpeechConsent()

internal fun Activity.askSpeechConsent(allowed: () -> Unit): AlertDialog =
    AlertDialog.Builder(this).setTitle(R.string.phone_speech_title).setMessage(R.string.phone_speech_detail)
        .setNegativeButton(android.R.string.cancel, null)
        .setPositiveButton(R.string.phone_speech_allow) { _, _ ->
            phoneSpeechAllowed = true
            allowed()
        }.show()

// Never send audio to a recognizer that did not ship with the phone.
internal fun Context.systemRecognizer(): ComponentName? =
    packageManager.queryIntentServices(Intent(RecognitionService.SERVICE_INTERFACE), 0).map { it.serviceInfo }.firstOrNull {
        it.packageName != packageName && it.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
    }?.let { ComponentName(it.packageName, it.name) }
