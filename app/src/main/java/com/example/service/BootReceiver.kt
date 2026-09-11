package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.CalmFocusApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("CalmFocusBoot", "Device boot completed, restoring CalmFocus protections")
            val app = context.applicationContext as? CalmFocusApplication ?: return
            CoroutineScope(Dispatchers.IO).launch {
                val repository = app.repository
                repository.logAccess(
                    target = "Sistem Dimulai Ulang (Boot)",
                    category = "Sistem",
                    wasBlocked = false,
                    savedMinutes = 0,
                    note = "Proteksi offline otomatis dipulihkan"
                )
            }
        }
    }
}
