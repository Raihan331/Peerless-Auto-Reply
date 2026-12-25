package com.peerless.autoreply

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var mainRoot: ScrollView
    private lateinit var listLayout: LinearLayout
    private lateinit var keywordInput: EditText
    private lateinit var replyInput: EditText
    private lateinit var tvRulesTitle: TextView
    private lateinit var tvFooter: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mainRoot = findViewById(R.id.mainRoot)
        listLayout = findViewById(R.id.listLayout)
        keywordInput = findViewById(R.id.keywordInput)
        replyInput = findViewById(R.id.replyInput)
        tvRulesTitle = findViewById(R.id.tvRulesTitle)
        tvFooter = findViewById(R.id.tvFooter)

        val btnThreeDot: TextView = findViewById(R.id.btnThreeDot)
        val btnAdd: Button = findViewById(R.id.btnAdd)
        val btnPermission: Button = findViewById(R.id.btnPermission)

        // ৩-ডট মেনুতে ক্লিক করলে Settings অপশন দেখাবে
        btnThreeDot.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add(0, 1, 0, "Settings")
            popup.setOnMenuItemClickListener { item ->
                if (item.itemId == 1) {
                    showSettingsDialog()
                    true
                } else false
            }
            popup.show()
        }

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

        applyTheme()
        loadRules()
    }

    private fun showSettingsDialog() {
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val isNight = prefs.getBoolean("night_mode", false)

        val dialogLayout = LinearLayout(this)
        dialogLayout.orientation = LinearLayout.VERTICAL
        dialogLayout.setPadding(50, 35, 50, 20)

        // ১. Bot ON / OFF সুইচ
        val switchBot = Switch(this)
        switchBot.text = "Bot ON / OFF"
        switchBot.isChecked = prefs.getBoolean("enabled", true)
        switchBot.textSize = 16f
        switchBot.setPadding(0, 10, 0, 20)

        // ২. Night Mode ON / OFF সুইচ
        val switchNight = Switch(this)
        switchNight.text = "নাইট মোড (Dark Mode)"
        switchNight.isChecked = isNight
        switchNight.textSize = 16f
        switchNight.setPadding(0, 10, 0, 20)

        // ৩. Group Message Reply ON / OFF সুইচ
        val switchGroup = Switch(this)
        switchGroup.text = "গ্রুপ মেসেজে রিপ্লাই দিবে"
        switchGroup.isChecked = prefs.getBoolean("reply_groups", false)
        switchGroup.textSize = 16f
        switchGroup.setPadding(0, 10, 0, 20)

        // ৪. রিপ্লাই ডিলে (কত সেকেন্ড পরে রিপ্লাই দিবে)
        val tvDelayLabel = TextView(this)
        tvDelayLabel.text = "রিপ্লাই ডিলে (সেকেন্ড):"
        tvDelayLabel.textSize = 15f
        tvDelayLabel.setPadding(0, 10, 0, 6)

        val etDelay = EditText(this)
        etDelay.inputType = InputType.TYPE_CLASS_NUMBER
        etDelay.setText(prefs.getInt("reply_delay", 2).toString())
        etDelay.hint = "যেমন: 0, 2, 5"

        // ৫. অ্যাপের ভার্সন দেখানো
        val versionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            "1.0"
        }
        val tvVersion = TextView(this)
        tvVersion.text = "\nApp Version: $versionName\nBuild By PEERLESS"
        tvVersion.gravity = Gravity.CENTER
        tvVersion.setTextColor(Color.GRAY)
        tvVersion.textSize = 13f

        dialogLayout.addView(switchBot)
        dialogLayout.addView(switchNight)
        dialogLayout.addView(switchGroup)
        dialogLayout.addView(tvDelayLabel)
        dialogLayout.addView(etDelay)
        dialogLayout.addView(tvVersion)

        AlertDialog.Builder(this)
            .setTitle("Settings")
            .setView(dialogLayout)
            .setPositiveButton("Save") { _, _ ->
                val delayVal = etDelay.text.toString().trim().toIntOrNull() ?: 0
                prefs.edit()
                    .putBoolean("enabled", switchBot.isChecked)
                    .putBoolean("night_mode", switchNight.isChecked)
                    .putBoolean("reply_groups", switchGroup.isChecked)
                    .putInt("reply_delay", delayVal)
                    .apply()

                applyTheme()
                loadRules()
                Toast.makeText(this, "Settings সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun applyTheme() {
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val isNight = prefs.getBoolean("night_mode", false)

        if (isNight) {
            mainRoot.setBackgroundColor(Color.parseColor("#121212"))
            tvRulesTitle.setTextColor(Color.WHITE)
            tvFooter.setTextColor(Color.parseColor("#AAAAAA"))
            keywordInput.setTextColor(Color.WHITE)
            keywordInput.setHintTextColor(Color.LTGRAY)
            keywordInput.setBackgroundColor(Color.parseColor("#1E1E1E"))
            replyInput.setTextColor(Color.WHITE)
            replyInput.setHintTextColor(Color.LTGRAY)
            replyInput.setBackgroundColor(Color.parseColor("#1E1E1E"))
        } else {
            mainRoot.setBackgroundColor(Color.parseColor("#F5F5F5"))
            tvRulesTitle.setTextColor(Color.BLACK)
            tvFooter.setTextColor(Color.parseColor("#777777"))
            keywordInput.setTextColor(Color.BLACK)
            keywordInput.setHintTextColor(Color.GRAY)
            keywordInput.setBackgroundResource(android.R.drawable.edit_text)
            replyInput.setTextColor(Color.BLACK)
            replyInput.setHintTextColor(Color.GRAY)
            replyInput.setBackgroundResource(android.R.drawable.edit_text)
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

    private fun updateRule(index: Int, newKeyword: String, newReply: String) {
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        if (index in 0 until arr.length()) {
            val obj = JSONObject()
            obj.put("keyword", newKeyword)
            obj.put("reply", newReply)
            arr.put(index, obj)
            prefs.edit().putString("rules", arr.toString()).apply()
            loadRules()
            Toast.makeText(this, "নিয়ম আপডেট হয়েছে!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteRule(index: Int) {
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        val newArr = JSONArray()
        for (i in 0 until arr.length()) {
            if (i != index) newArr.put(arr.getJSONObject(i))
        }
        prefs.edit().putString("rules", newArr.toString()).apply()
        loadRules()
        Toast.makeText(this, "নিয়ম ডিলিট করা হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    private fun showEditDialog(index: Int, currentKeyword: String, currentReply: String) {
        val dialogLayout = LinearLayout(this)
        dialogLayout.orientation = LinearLayout.VERTICAL
        dialogLayout.setPadding(40, 30, 40, 10)

        val editKeyword = EditText(this)
        editKeyword.hint = "Keyword"
        editKeyword.setText(currentKeyword)

        val editReply = EditText(this)
        editReply.hint = "Reply"
        editReply.setText(currentReply)
        editReply.minLines = 3

        dialogLayout.addView(editKeyword)
        dialogLayout.addView(editReply)

        AlertDialog.Builder(this)
            .setTitle("নিয়ম Edit করুন")
            .setView(dialogLayout)
            .setPositiveButton("Update") { _, _ ->
                val updatedK = editKeyword.text.toString().trim()
                val updatedR = editReply.text.toString().trim()
                if (updatedK.isNotEmpty() && updatedR.isNotEmpty()) {
                    updateRule(index, updatedK, updatedR)
                } else {
                    Toast.makeText(this, "খালি রাখা যাবে না", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadRules() {
        listLayout.removeAllViews()
        val prefs = getSharedPreferences("bot", MODE_PRIVATE)
        val isNight = prefs.getBoolean("night_mode", false)
        val arr = JSONArray(prefs.getString("rules", "[]") ?: "[]")

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val kw = obj.getString("keyword")
            val rp = obj.getString("reply")

            val cardLayout = LinearLayout(this)
            cardLayout.orientation = LinearLayout.VERTICAL
            cardLayout.setPadding(24, 24, 24, 20)
            cardLayout.setBackgroundColor(if (isNight) Color.parseColor("#1E1E1E") else Color.WHITE)
            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            cardParams.setMargins(0, 0, 0, 18)
            cardLayout.layoutParams = cardParams

            val tv = TextView(this)
            tv.text = "🔑 $kw\n↳ $rp"
            tv.textSize = 15f
            tv.setTextColor(if (isNight) Color.WHITE else Color.BLACK)
            cardLayout.addView(tv)

            val btnRow = LinearLayout(this)
            btnRow.orientation = LinearLayout.HORIZONTAL
            btnRow.gravity = Gravity.END
            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            rowParams.setMargins(0, 16, 0, 0)
            btnRow.layoutParams = rowParams

            val btnEdit = Button(this)
            btnEdit.text = "✏️ Edit"
            btnEdit.textSize = 12f
            btnEdit.setBackgroundColor(Color.parseColor("#1976D2"))
            btnEdit.setTextColor(Color.WHITE)
            val editParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 95)
            editParams.setMargins(0, 0, 16, 0)
            btnEdit.layoutParams = editParams
            btnEdit.setOnClickListener { showEditDialog(i, kw, rp) }

            val btnDelete = Button(this)
            btnDelete.text = "🗑️ Delete"
            btnDelete.textSize = 12f
            btnDelete.setBackgroundColor(Color.parseColor("#D32F2F"))
            btnDelete.setTextColor(Color.WHITE)
            btnDelete.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 95)
            btnDelete.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("নিয়ম ডিলিট")
                    .setMessage("আপনি কি '$kw' নিয়মটি ডিলিট করতে চান?")
                    .setPositiveButton("হ্যাঁ") { _, _ -> deleteRule(i) }
                    .setNegativeButton("না", null)
                    .show()
            }

            btnRow.addView(btnEdit)
            btnRow.addView(btnDelete)
            cardLayout.addView(btnRow)
            listLayout.addView(cardLayout)
        }

        if (arr.length() == 0) {
            val tv = TextView(this)
            tv.text = "এখনো কোনো নিয়ম নাই। উপরে লিখে Add করেন।"
            tv.setTextColor(if (isNight) Color.LTGRAY else Color.DKGRAY)
            listLayout.addView(tv)
        }
    }
}
