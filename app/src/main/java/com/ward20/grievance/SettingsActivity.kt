package com.ward20.grievance

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var etServerUrl: EditText
    private lateinit var btnSave: Button
    private lateinit var tvVersion: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        supportActionBar?.apply {
            title = "సెట్టింగ్స్ / Settings"
            setDisplayHomeAsUpEnabled(true)
        }

        prefs = getSharedPreferences("ward20_prefs", Context.MODE_PRIVATE)

        etServerUrl = findViewById(R.id.et_server_url)
        btnSave     = findViewById(R.id.btn_save_settings)
        tvVersion   = findViewById(R.id.tv_version)

        // Load current value
        etServerUrl.setText(
            prefs.getString("server_url", "http://freedombox.local:5050")
        )
        tvVersion.text = "Version ${BuildConfig.VERSION_NAME}"

        btnSave.setOnClickListener {
            val url = etServerUrl.text.toString().trim().trimEnd('/')
            prefs.edit().putString("server_url", url).apply()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
