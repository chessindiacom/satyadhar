package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Reboot Safety Receiver:
 * On BOOT_COMPLETED / MY_PACKAGE_REPLACED, cleanly preserves pre-reboot todaySteps
 * in rebootCarryOffset and resets dailyBaselineSteps so hardware TYPE_STEP_COUNTER
 * never loses or negatively overflows today's steps after a phone restart.
 *
 * Intentionally does NOT start a restricted foreground service from boot (Android 15+ compliant).
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            StepStorageBridge.handleDeviceReboot(context)
            SleepTrackingManager.resubscribeIfEnabled(context)
        }
    }
}
