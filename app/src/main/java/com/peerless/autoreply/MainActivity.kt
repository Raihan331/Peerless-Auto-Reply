package com.peerless.autoreply

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var listLayout: LinearLayout
    private lateinit var keywordInput: EditText
    private lateinit var replyInput: EditText
    private lateinit var switchOn: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listLayout = findViewById(R.id.listLayout)
        keywordInput = findViewById(R.id.keywordInput)
        replyInput = findViewById(R.id.replyInput)
        switchOn = findViewById(R.id.switchOn)
        val btnAdd: Button = findViewById(R.id.btnAdd)
        val btnPermission: Button = findViewById(R.id.btnPermission)

        // আগের নিয়মগুলা দেখানো
        loadRules()

        // পারমিশন বাটন
        btnPermission.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        // নতুন নিয়ম যোগ করা
        btnAdd.setOnClickListener {
            val keyword = keywordInput.text.toString().trim()
            val reply = replyInput.text.toString().trim()
            if (keyword.isEmpty() || reply.isEmpty()) {
                Toast.makeText(this, "Keyword আর Reply দুইটাই লিখেন", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveRule(keyword, reply)
            keywordInput.text.clear()
            replyInput.text.clear()
            loadRules()
            Toast.makeText(this, "নিয়ম Save হয়ে গেছে!", Toast.LENGTH_SHORT).show()
        }

        // ON / OFF সুইচ
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        switchOn.isChecked = prefs.getBoolean("enabled", true)
        switchOn.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("enabled", isChecked).apply()
            Toast.makeText(this, if (isChecked) "Bot ON" else "Bot OFF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveRule(keyword: String, reply: String) {
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val old = prefs.getString("rules", "[]") ?: "[]"
        val arr = JSONArray(old)
        val obj = JSONObject()
        obj.put("keyword", keyword)
        obj.put("reply", reply)
        arr.put(obj)
        prefs.edit().putString("rules", arr.toString()).apply()
    }

    private fun loadRules() {
        listLayout.removeAllViews()
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val tv = TextView(this)
            tv.text = "🔑 ${obj.getString("keyword")}\n↳ ${obj.getString("reply")}"
            tv.setPadding(20, 20, 20, 20)
            tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 15)
            tv.layoutParams = params
            listLayout.addView(tv)
        }
        if (arr.length() == 0) {
            val tv = TextView(this)
            tv.text = "এখনো কোনো নিয়ম নাই। উপরে লিখে Add করেন।"
            listLayout.addView(tv)
        }
    }
}
