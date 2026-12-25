package com.peerless.autoreply

import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var settingsRoot: ScrollView
    private lateinit var settingsCard: LinearLayout
    private lateinit var switchBot: Switch
    private lateinit var switchNight: Switch
    private lateinit var switchGroup: Switch
    private lateinit var tvDelayTitle: TextView
    private lateinit var etDelay: EditText
    private lateinit var tvVersionInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        settingsRoot = findViewById(R.id.settingsRoot)
        settingsCard = findViewById(R.id.settingsCard)
        switchBot = findViewById(R.id.switchBot)
        switchNight = findViewById(R.id.switchNight)
        switchGroup = findViewById(R.id.switchGroup)
        tvDelayTitle = findViewById(R.id.tvDelayTitle)
        etDelay = findViewById(R.id.etDelay)
        tvVersionInfo = findViewById(R.id.tvVersionInfo)

        val btnBack: TextView = findViewById(R.id.btnBack)
        val btnSaveSettings: Button = findViewById(R.id.btnSaveSettings)

        val prefs = getSharedPreferences("bot", MODE_PRIVATE)

        // আগের সেভ করা মান লোড করা
        switchBot.isChecked = prefs.getBoolean("enabled", true)
        switchNight.isChecked = prefs.getBoolean("night_mode", false)
        switchGroup.isChecked = prefs.getBoolean("reply_groups", false)
        etDelay.setText(prefs.getInt("reply_delay", 2).toString())

        val versionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            "1.0"
        }
        tvVersionInfo.text = "App Version: $versionName\nBuild By PEERLESS"

        applyTheme(switchNight.isChecked)

        // সুইচ অন/অফ করার সাথে সাথেই সেভ হবে
        switchBot.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("enabled", isChecked).apply()
            Toast.makeText(this, if (isChecked) "Bot চালু হয়েছে" else "Bot বন্ধ হয়েছে", Toast.LENGTH_SHORT).show()
        }

        switchNight.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("night_mode", isChecked).apply()
            applyTheme(isChecked)
        }

        switchGroup.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("reply_groups", isChecked).apply()
        }

        // Save বাটনে চাপ দিলে Delay-সহ সব সেভ হবে
        btnSaveSettings.setOnClickListener {
            val delayVal = etDelay.text.toString().trim().toIntOrNull() ?: 0
            prefs.edit()
                .putBoolean("enabled", switchBot.isChecked)
                .putBoolean("night_mode", switchNight.isChecked)
                .putBoolean("reply_groups", switchGroup.isChecked)
                .putInt("reply_delay", delayVal)
                .apply()

            Toast.makeText(this, "Settings সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun applyTheme(isNight: Boolean) {
        if (isNight) {
            settingsRoot.setBackgroundColor(Color.parseColor("#121212"))
            settingsCard.setBackgroundColor(Color.parseColor("#1E1E1E"))
            switchBot.setTextColor(Color.WHITE)
            switchNight.setTextColor(Color.WHITE)
            switchGroup.setTextColor(Color.WHITE)
            tvDelayTitle.setTextColor(Color.WHITE)
            etDelay.setTextColor(Color.WHITE)
            etDelay.setHintTextColor(Color.LTGRAY)
            etDelay.setBackgroundColor(Color.parseColor("#2C2C2C"))
            tvVersionInfo.setTextColor(Color.parseColor("#AAAAAA"))
        } else {
            settingsRoot.setBackgroundColor(Color.parseColor("#F5F5F5"))
            settingsCard.setBackgroundColor(Color.WHITE)
            switchBot.setTextColor(Color.BLACK)
            switchNight.setTextColor(Color.BLACK)
            switchGroup.setTextColor(Color.BLACK)
            tvDelayTitle.setTextColor(Color.BLACK)
            etDelay.setTextColor(Color.BLACK)
            etDelay.setHintTextColor(Color.GRAY)
            etDelay.setBackgroundResource(android.R.drawable.edit_text)
            tvVersionInfo.setTextColor(Color.parseColor("#777777"))
        }
    }
}
