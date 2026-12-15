package com.example.app

import android.content.Context

/** Настройки приложения — хранятся в SharedPreferences. */
object AppSettings {
    private const val PREFS = "settings"
    private const val KEY_NIGHT = "night"

    fun isNight(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_NIGHT, false)

    fun setNight(context: Context, value: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_NIGHT, value).apply()
    }
}

/** Пользователь — строка таблицы users. */
data class User(
    val id: Long = 0,
    val login: String,
    val password: String,
    val fio: String,
    val birth: String,
    val gender: String,
    val avatar: Int,
    val isAdmin: Boolean = false
)

/** Кто сейчас вошёл в приложение. */
object Session {
    var userId: Long = -1
}
