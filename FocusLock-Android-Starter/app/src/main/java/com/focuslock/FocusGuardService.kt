
package com.focuslock

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import java.util.Calendar

class FocusGuardService : AccessibilityService() {

    private val p by lazy {
        getSharedPreferences("focuslock", Context.MODE_PRIVATE)
    }

    private val handler = Handler(Looper.getMainLooper())

    private var currentPackage: String? = null
    private var blockedPackage: String? = null

    private val checker = object : Runnable {
        override fun run() {
            checkLimit()
            handler.postDelayed(this, 3000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.removeCallbacks(checker)
        handler.post(checker)
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null) return

        if (e.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = e.packageName?.toString() ?: return

            currentPackage = pkg

            if (pkg != blockedPackage) {
                blockedPackage = null
            }

            checkLimit()
        }
    }

    private fun checkLimit() {
        val pkg = currentPackage ?: return

        val watched = p.getString(
            "packages",
            "com.instagram.android,com.zhiliaoapp.musically,com.google.android.youtube"
        ).orEmpty().split(",").map { it.trim() }

        if (pkg !in watched) return
        if (pkg == blockedPackage) return

        val limit = p.getInt("limit", 60) * 60000L

        if (used(pkg) >= limit) {
            blockedPackage = pkg
            notifyLimit(pkg)
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    private fun used(pkg: String): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val manager =
            getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

        return manager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            calendar.timeInMillis,
            System.currentTimeMillis()
        ).filter {
            it.packageName == pkg
        }.sumOf {
            it.totalTimeInForeground
        }
    }

    private fun notifyLimit(pkg: String) {
        val manager =
            getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    "limits",
                    "FocusLock limits",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val builder =
            if (Build.VERSION.SDK_INT >= 26)
                Notification.Builder(this, "limits")
            else
                Notification.Builder(this)

        manager.notify(
            pkg.hashCode(),
            builder
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("FocusLock: лимит достигнут")
                .setContentText("Пора сделать паузу: $pkg")
                .build()
        )
    }

    override fun onInterrupt() {
        handler.removeCallbacks(checker)
    }

    override fun onDestroy() {
        handler.removeCallbacks(checker)
        super.onDestroy()
    }
}
