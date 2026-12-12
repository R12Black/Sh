package com.sh.app

import android.content.*

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (c.getSharedPreferences("sh", Context.MODE_PRIVATE).getString("room", "").isNullOrEmpty()) return
        c.startForegroundService(Intent(c, ListenService::class.java))
    }
}
