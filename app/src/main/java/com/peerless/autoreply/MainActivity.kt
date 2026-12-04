package com.peerless.autoreply

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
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
            if (i != index) {
                newArr.put(arr.getJSONObject(i))
            }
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
        val arr = JSONArray(prefs.getString("rules", "[]") ?: "[]")

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val kw = obj.getString("keyword")
            val rp = obj.getString("reply")

            // প্রতিটি নিয়মের জন্য কার্ড বক্স
            val cardLayout = LinearLayout(this)
            cardLayout.orientation = LinearLayout.VERTICAL
            cardLayout.setPadding(24, 24, 24, 20)
            cardLayout.setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            cardParams.setMargins(0, 0, 0, 18)
            cardLayout.layoutParams = cardParams

            // নিয়মের লেখা
            val tv = TextView(this)
            tv.text = "🔑 $kw\n↳ $rp"
            tv.textSize = 15f
            tv.setTextColor(Color.BLACK)
            cardLayout.addView(tv)

            // Edit এবং Delete বাটনের রো
            val btnRow = LinearLayout(this)
            btnRow.orientation = LinearLayout.HORIZONTAL
            btnRow.gravity = Gravity.END
            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            rowParams.setMargins(0, 16, 0, 0)
            btnRow.layoutParams = rowParams

            // Edit বাটন
            val btnEdit = Button(this)
            btnEdit.text = "✏️ Edit"
            btnEdit.textSize = 12f
            btnEdit.setBackgroundColor(Color.parseColor("#1976D2"))
            btnEdit.setTextColor(Color.WHITE)
            val editParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                95
            )
            editParams.setMargins(0, 0, 16, 0)
            btnEdit.layoutParams = editParams
            btnEdit.setOnClickListener {
                showEditDialog(i, kw, rp)
            }

            // Delete বাটন
            val btnDelete = Button(this)
            btnDelete.text = "🗑️ Delete"
            btnDelete.textSize = 12f
            btnDelete.setBackgroundColor(Color.parseColor("#D32F2F"))
            btnDelete.setTextColor(Color.WHITE)
            val delParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                95
            )
            btnDelete.layoutParams = delParams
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
            listLayout.addView(tv)
        }
    }
}
