package com.techmania.expensetracker.data.parser

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.hilt.work.HiltWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Data
import androidx.work.workDataOf
import com.techmania.expensetracker.data.parser.SmsProcessingWorker

/**
 * Registered in the manifest. Fires on every incoming SMS.
 * We hand off to WorkManager immediately so parsing/DB writes never block
 * the broadcast (Android kills long-running receivers quickly).
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (message in messages) {
            val sender = message.originatingAddress ?: continue
            val body = message.messageBody ?: continue

            val inputData: Data = workDataOf(
                "sender" to sender,
                "body" to body,
                "timestamp" to message.timestampMillis
            )

            val request = OneTimeWorkRequestBuilder<SmsProcessingWorker>()
                .setInputData(inputData)
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
