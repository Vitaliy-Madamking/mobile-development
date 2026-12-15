package com.example.app

import android.os.Bundle
import android.widget.Switch

class SettingsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val swNight = findViewById<Switch>(R.id.swNight)
        swNight.isChecked = AppSettings.isNight(this)
        swNight.setOnCheckedChangeListener { _, checked ->
            AppSettings.setNight(this, checked)
            recreate() // перерисовать окно в новом стиле
        }

        val swDelay = findViewById<Switch>(R.id.swDelay)
        swDelay.isChecked = AppSettings.isDbDelay(this)
        swDelay.setOnCheckedChangeListener { _, checked -> AppSettings.setDbDelay(this, checked) }
    }
}
