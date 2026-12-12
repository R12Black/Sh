package com.sh.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ListenService : Service() {
    @Volatile private var running = true
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("bg", "Sh يعمل", NotificationManager.IMPORTANCE_MIN))
        nm.createNotificationChannel(NotificationChannel("msg", "رسايل Sh", NotificationManager.IMPORTANCE_HIGH))
        startForeground(1, Notification.Builder(this, "bg").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Sh شغّال").build())
        val room = getSharedPreferences("sh", Context.MODE_PRIVATE).getString("room", "") ?: ""
        if (room.length >= 4) Thread { loop(room) }.start()
        return START_STICKY
    }

    private fun loop(room: String) {
        var since = "now"
        while (running) {
            try {
                val c = URL("https://ntfy.sh/sh-$room/json?since=$since").openConnection() as HttpURLConnection
                c.readTimeout = 0
                c.inputStream.bufferedReader(Charsets.UTF_8).forEachLine { line ->
                    val j = JSONObject(line)
                    if (j.optString("event") == "message") {
                        since = j.optString("id", since)
                        notify(j.optString("message"))
                    }
                }
            } catch (e: Exception) { }
            Thread.sleep(3000)
        }
    }

    private fun notify(text: String) {
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "msg").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Sh").setContentText(text).setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(pi).setAutoCancel(true).build()
        getSystemService(NotificationManager::class.java).notify(System.currentTimeMillis().toInt(), n)
    }

    override fun onDestroy() { running = false; super.onDestroy() }
}
