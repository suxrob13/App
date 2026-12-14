package com.focuslock
import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import java.util.Calendar
class FocusGuardService: AccessibilityService() {
 private val p by lazy { getSharedPreferences("focuslock",Context.MODE_PRIVATE) }
 override fun onAccessibilityEvent(e:AccessibilityEvent?) {
  val pkg=e?.packageName?.toString()?:return
  val watched=p.getString("packages","com.instagram.android,com.zhiliaoapp.musically,com.google.android.youtube").orEmpty().split(",").map{it.trim()}
  if(pkg !in watched || used(pkg)<p.getInt("limit",60)*60000L) return
  notifyLimit(pkg); performGlobalAction(GLOBAL_ACTION_HOME)
 }
 private fun used(pkg:String):Long {
  val c=Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,0); c.set(Calendar.MINUTE,0); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0)
  val u=getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
  return u.queryUsageStats(UsageStatsManager.INTERVAL_DAILY,c.timeInMillis,System.currentTimeMillis()).filter{it.packageName==pkg}.sumOf{it.totalTimeInForeground}
 }
 private fun notifyLimit(pkg:String) {
  val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager
  if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(NotificationChannel("limits","FocusLock limits",NotificationManager.IMPORTANCE_HIGH))
  val b=if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,"limits") else Notification.Builder(this)
  nm.notify(pkg.hashCode(),b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("FocusLock: лимит достигнут").setContentText("Пора сделать паузу: $pkg").build())
 }
 override fun onInterrupt() {}
}