package com.peerless.autoreply

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray

class AutoReplyService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        // শুধু WhatsApp এর মেসেজ ধরবে
        if (sbn.packageName != "com.whatsapp" && sbn.packageName != "com.whatsapp.w4b") return

        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", true)) return

        val notification = sbn.notification
        val extras = notification.extras
        val sender = extras.getString(Notification.EXTRA_TITLE) ?: return
        val message = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return

        // নিজের মেসেজে রিপ্লাই দিবে না, গ্রুপে দিবে না
        if (sender == "WhatsApp" || message.contains("You:")) return
        if (sender.contains(":")) return // গ্রুপ বাদ

        // নিয়ম মিলিয়ে দেখা
        val rules = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        var replyText: String? = null

        for (i in 0 until rules.length()) {
            val obj = rules.getJSONObject(i)
            val keyword = obj.getString("keyword")
            if (message.lowercase().contains(keyword.lowercase())) {
                replyText = obj.getString("reply")
                break
            }
        }

        // কোনো নিয়ম না মিললে ডিফল্ট রিপ্লাই
        if (replyText == null) {
            replyText = "আসসালামু আলাইকুম! PEERLESS এ মেসেজ করার জন্য ধন্যবাদ। দাম জানতে লিখুন: price, hoco, delivery। একটু পরে আমরা রিপ্লাই দিচ্ছি।"
        }

        // রিপ্লাই পাঠানো
        replyToNotification(notification, replyText)
    }

    private fun replyToNotification(notification: Notification, reply: String) {
        try {
            val actions = notification.actions ?: return
            for (action in actions) {
                val remoteInputs = action.remoteInputs ?: continue
                for (remoteInput in remoteInputs) {
                    if (remoteInput.resultKey != null) {
                        val intent = Intent()
                        val bundle = Bundle()
                        bundle.putCharSequence(remoteInput.resultKey, reply)
                        RemoteInput.addResultsToIntent(remoteInputs, intent, bundle)
                        action.actionIntent?.send(this, 0, intent)
                        return
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
