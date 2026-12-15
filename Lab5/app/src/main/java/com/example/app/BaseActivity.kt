package com.example.app

import android.app.Activity
import android.os.Bundle

/** Все окна наследуются от неё: применяет стиль День/Ночь. */
open class BaseActivity : Activity() {
    private var appliedNight = false

    override fun onCreate(savedInstanceState: Bundle?) {
        appliedNight = AppSettings.isNight(this)
        setTheme(
            if (appliedNight) android.R.style.Theme_Material
            else android.R.style.Theme_Material_Light_DarkActionBar
        )
        super.onCreate(savedInstanceState)
        // фон окна берём из выбранной темы (иначе остаётся фон из манифеста)
        val attrs = obtainStyledAttributes(intArrayOf(android.R.attr.colorBackground))
        window.decorView.setBackgroundColor(attrs.getColor(0, 0))
        attrs.recycle()
    }

    override fun onResume() {
        super.onResume()
        if (appliedNight != AppSettings.isNight(this)) recreate() // стиль сменили в другом окне
    }
}
