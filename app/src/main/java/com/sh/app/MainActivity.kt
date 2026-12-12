package com.sh.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        val prefs = getSharedPreferences("sh", Context.MODE_PRIVATE)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad); gravity = Gravity.CENTER_HORIZONTAL }
        root.addView(ImageView(this).apply { setImageResource(R.drawable.logo); layoutParams = LinearLayout.LayoutParams(pad * 12, pad * 12) })
        val room = EditText(this).apply { hint = "كود المجموعة (سرّي، نفسه عند الكل)"; setText(prefs.getString("room", "")); setSingleLine() }
        val msg = EditText(this).apply { hint = "اكتب كلمة دعم..."; minLines = 2 }
        val status = TextView(this)
        val listen = Button(this).apply { text = "ابدأ الاستقبال" }
        val send = Button(this).apply { text = "ابعت للكل" }
        listen.setOnClickListener {
            val r = room.text.toString().trim()
            if (r.length < 4) { status.text = "الكود لازم 4 حروف على الأقل"; return@setOnClickListener }
            prefs.edit().putString("room", r).apply()
            startForegroundService(Intent(this, ListenService::class.java))
            status.text = "شغّال، هتوصلك الرسايل فوراً"
        }
        send.setOnClickListener {
            val r = room.text.toString().trim(); val m = msg.text.toString().trim()
            if (r.length < 4 || m.isEmpty()) { status.text = "اكتب الكود والرسالة"; return@setOnClickListener }
            prefs.edit().putString("room", r).apply()
            Thread {
                val ok = try {
                    val c = URL("https://ntfy.sh/sh-$r").openConnection() as HttpURLConnection
                    c.requestMethod = "POST"; c.doOutput = true
                    c.setRequestProperty("Title", "Sh")
                    c.outputStream.use { it.write(m.toByteArray(Charsets.UTF_8)) }
                    c.responseCode == 200
                } catch (e: Exception) { false }
                runOnUiThread { status.text = if (ok) "اتبعتت للكل" else "فشل الإرسال، اتأكد من النت"; if (ok) msg.setText("") }
            }.start()
        }
        listOf(room, msg, listen, send, status).forEach { root.addView(it, LinearLayout.LayoutParams(-1, -2)) }
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
