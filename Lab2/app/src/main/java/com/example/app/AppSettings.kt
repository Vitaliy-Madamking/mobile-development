package com.example.app

/** Настройки приложения (пока в памяти). */
object AppSettings {
    var night = false
}

/** Данные из формы регистрации. */
data class User(
    val login: String,
    val password: String,
    val fio: String,
    val birth: String,
    val gender: String,
    val avatar: Int
)

/** Зарегистрированный пользователь (пока в памяти). */
object UserStore {
    var user: User? = null
}
