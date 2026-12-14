package com.focuslock
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
class MainActivity: Activity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
  val p=getSharedPreferences("focuslock",Context.MODE_PRIVATE)
  val l=LinearLayout(this).apply { orientation=1; setPadding(32,40,32,20) }
  l.addView(TextView(this).apply { text="FocusLock — лимит экранного времени"; textSize=24f })
  val e=EditText(this).apply { inputType=2; setText(p.getInt("limit",60).toString()); hint="Минут в день" }; l.addView(e)
  val apps=EditText(this).apply { setText(p.getString("packages","com.instagram.android,com.zhiliaoapp.musically,com.google.android.youtube")); hint="Package IDs через запятую" }; l.addView(apps)
  l.addView(Button(this).apply { text="Сохранить"; setOnClickListener { p.edit().putInt("limit",e.text.toString().toIntOrNull()?.coerceIn(5,1440)?:60).putString("packages",apps.text.toString()).apply(); Toast.makeText(this@MainActivity,"Сохранено",0).show() } })
  l.addView(Button(this).apply { text="Usage access"; setOnClickListener { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) } })
  l.addView(Button(this).apply { text="Accessibility blocker"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
  setContentView(l)
 }
}