package com.example.app

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar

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

    /** Запрос к БД в фоне: на время запроса показываем ProgressBar и блокируем кнопку. */
    protected fun <T> db(button: View? = null, work: (DbHelper) -> T, done: (T) -> Unit) {
        val progress = findViewById<ProgressBar?>(R.id.progress)
        progress?.visibility = View.VISIBLE
        button?.isEnabled = false
        val helper = DbHelper(this)
        DbAsync.run({ work(helper) }) { result ->
            progress?.visibility = View.GONE
            button?.isEnabled = true
            done(result)
        }
    }
}
