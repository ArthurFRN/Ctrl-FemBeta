package com.example.ctrlfem.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Ctrl+Fem"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Tienes un nuevo recordatorio."
        val id = intent.getIntExtra(EXTRA_ID, 1001)

        NotificationHelper.showNotification(context, title, message, id)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_ID = "extra_id"
    }
}
