package com.peerless.autoreply

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray

class AutoReplyService : NotificationListenerService() {

    private val lastReplyTime = HashMap<String, Long>()
    private val lastRepliedMessage = HashMap<String, String>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        // ১. সামারি নোটিফিকেশন বাদ দেওয়া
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

        // ৩. অপ্রয়োজনীয় নোটিফিকেশন ও নিজের মেসেজ ফিল্টার করা
        if (sender.equals("WhatsApp", ignoreCase = true) ||
            sender.equals("WhatsApp Business", ignoreCase = true) ||
            sender.equals("You", ignoreCase = true) ||
            message.startsWith("You:") ||
            message.contains("new messages") ||
            message.contains("unread messages")) {
            return
        }

        // ৪. গ্রুপ মেসেজ ফিল্টার (Settings অনুযায়ী)
        val isGroup = sender.contains(":")
        val replyGroups = prefs.getBoolean("reply_groups", false)
        if (isGroup && !replyGroups) return

        // মেসেজ পরিষ্কার করা
        val cleanMessage = message.lowercase().replace(Regex("[?!.,;:\\-_]"), " ")

        val rules = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        var replyText: String? = null

        for (i in 0 until rules.length()) {
            val obj = rules.getJSONObject(i)
            val rawKeywords = obj.getString("keyword").trim()
            val savedReply = obj.getString("reply").trim()

            if (message == savedReply) return

            val keywordList = rawKeywords.split(",")
            for (k in keywordList) {
                val cleanKeyword = k.trim().lowercase()
                if (cleanKeyword.isNotEmpty() && cleanMessage.contains(cleanKeyword)) {
                    replyText = savedReply
                    break
                }
            }
            if (replyText != null) break
        }

        // কোনো Keyword না মিললে রিপ্লাই দিবে না
        if (replyText == null) return

        // ৫. ডাবল রিপ্লাই বন্ধ করা
        val now = System.currentTimeMillis()
        val lastTime = lastReplyTime[sender] ?: 0L
        if (now - lastTime < 5000 && lastRepliedMessage[sender] == message) {
            return
        }

        lastReplyTime[sender] = now
        lastRepliedMessage[sender] = message

        // ৬. Settings অনুযায়ী নির্দিষ্ট সময় (Delay) পর রিপ্লাই পাঠানো
        val delaySeconds = prefs.getInt("reply_delay", 2)
        val delayMillis = (delaySeconds * 1000L).coerceAtLeast(0L)
        val finalReply = replyText

        handler.postDelayed({
            replyToNotification(notification, finalReply)
        }, delayMillis)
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
