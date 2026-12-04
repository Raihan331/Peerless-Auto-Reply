package com.peerless.autoreply

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray

class AutoReplyService : NotificationListenerService() {

    // শেষ কখন কাকে রিপ্লাই দেওয়া হয়েছে তা মনে রাখার জন্য
    private val lastReplyTime = HashMap<String, Long>()
    private val lastRepliedMessage = HashMap<String, String>()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        // ১. সামারি নোটিফিকেশন বাদ দেওয়া (এটিই লুপের প্রধান কারণ)
        if ((sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        // শুধু WhatsApp ও WhatsApp Business ধরবে
        if (sbn.packageName != "com.whatsapp" && sbn.packageName != "com.whatsapp.w4b") return

        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", true)) return

        val notification = sbn.notification
        val extras = notification.extras

        // ২. নিজের পাঠানো রিপ্লাই হিস্ট্রি ইগনোর করা
        if (extras.getCharSequenceArray(Notification.EXTRA_REMOTE_INPUT_HISTORY) != null) return

        val sender = extras.getString(Notification.EXTRA_TITLE)?.trim() ?: return
        val message = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim() ?: return

        // ৩. অপ্রয়োজনীয় নোটিফিকেশন, গ্রুপ এবং নিজের মেসেজ ফিল্টার করা
        if (sender.equals("WhatsApp", ignoreCase = true) ||
            sender.equals("WhatsApp Business", ignoreCase = true) ||
            sender.equals("You", ignoreCase = true) ||
            message.startsWith("You:") ||
            message.contains("new messages") ||
            message.contains("unread messages") ||
            sender.contains(":")) {
            return
        }

        // ৪. বটের নিজের ডিফল্ট মেসেজ বা সেভ করা রিপ্লাইয়ের টেক্সট হলে রিপ্লাই দিবে না
        val defaultReply = "আসসালামু আলাইকুম! PEERLESS এ মেসেজ করার জন্য ধন্যবাদ। দাম জানতে লিখুন: price, hoco, delivery। একটু পরে আমরা রিপ্লাই দিচ্ছি।"
        if (message == defaultReply) return

        val rules = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        var replyText: String? = null

        for (i in 0 until rules.length()) {
            val obj = rules.getJSONObject(i)
            val keyword = obj.getString("keyword").trim()
            val savedReply = obj.getString("reply").trim()

            // ইনকামিং মেসেজটি যদি বটের নিজের উত্তর হয়, তবে বাদ দিবে
            if (message == savedReply) return

            if (keyword.isNotEmpty() && message.lowercase().contains(keyword.lowercase())) {
                replyText = savedReply
                break
            }
        }

        if (replyText == null) {
            replyText = defaultReply
        }

        // ৫. একই ইউজারকে একই মেসেজের রিপ্লাই বা ৫ সেকেন্ডের মধ্যে ডাবল রিপ্লাই বন্ধ করা
        val now = System.currentTimeMillis()
        val lastTime = lastReplyTime[sender] ?: 0L
        if (now - lastTime < 5000 && lastRepliedMessage[sender] == message) {
            return
        }

        // রিপ্লাই পাঠানো
        if (replyToNotification(notification, replyText)) {
            lastReplyTime[sender] = now
            lastRepliedMessage[sender] = message
        }
    }

    private fun replyToNotification(notification: Notification, reply: String): Boolean {
        try {
            val actions = notification.actions ?: return false
            for (action in actions) {
                val remoteInputs = action.remoteInputs ?: continue
                for (remoteInput in remoteInputs) {
                    if (remoteInput.resultKey != null) {
                        val intent = Intent()
                        val bundle = Bundle()
                        bundle.putCharSequence(remoteInput.resultKey, reply)
                        RemoteInput.addResultsToIntent(remoteInputs, intent, bundle)
                        action.actionIntent?.send(this, 0, intent)
                        return true
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
}
