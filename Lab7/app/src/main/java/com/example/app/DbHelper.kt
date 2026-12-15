package com.example.app

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Работа с БД SQLite: таблица пользователей. */
class DbHelper(private val context: Context) : SQLiteOpenHelper(context, "Users.db", null, 2) {

    /** Имитация долгого запроса (включается в «Настройках»). */
    private fun delay() {
        if (AppSettings.isDbDelay(context)) Thread.sleep(2000)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "login TEXT UNIQUE," +
                "password TEXT," +
                "fio TEXT," +
                "birth TEXT," +
                "gender TEXT," +
                "avatar INTEGER," +
                "is_admin INTEGER," +
                "photo TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    /** Регистрация. Первый пользователь становится администратором. Вернёт null, если логин занят. */
    fun addUser(user: User): User? {
        delay()
        if (findByLogin(user.login) != null) return null
        val isFirst = count() == 0
        val values = ContentValues().apply {
            put("login", user.login)
            put("password", user.password)
            put("fio", user.fio)
            put("birth", user.birth)
            put("gender", user.gender)
            put("avatar", user.avatar)
            put("is_admin", if (isFirst) 1 else 0)
            put("photo", user.photo)
        }
        val id = writableDatabase.insert("users", null, values)
        return user.copy(id = id, isAdmin = isFirst)
    }

    /** Авторизация: пользователь с таким логином и паролем или null. */
    fun auth(login: String, password: String): User? {
        delay()
        return query("login = ? AND password = ?", arrayOf(login, password)).firstOrNull()
    }

    fun findByLogin(login: String): User? = query("login = ?", arrayOf(login)).firstOrNull()

    fun getUser(id: Long): User? {
        delay()
        return query("id = ?", arrayOf(id.toString())).firstOrNull()
    }

    fun getAll(): List<User> {
        delay()
        return query(null, null)
    }

    fun makeAdmin(id: Long) {
        delay()
        val values = ContentValues().apply { put("is_admin", 1) }
        writableDatabase.update("users", values, "id = ?", arrayOf(id.toString()))
    }

    fun setPhoto(id: Long, path: String) {
        delay()
        val values = ContentValues().apply { put("photo", path) }
        writableDatabase.update("users", values, "id = ?", arrayOf(id.toString()))
    }

    fun count(): Int = readableDatabase.rawQuery("SELECT COUNT(*) FROM users", null).use {
        it.moveToFirst(); it.getInt(0)
    }

    private fun query(where: String?, args: Array<String>?): List<User> {
        val list = ArrayList<User>()
        readableDatabase.query("users", null, where, args, null, null, "id").use { c ->
            while (c.moveToNext()) list.add(c.toUser())
        }
        return list
    }

    private fun Cursor.toUser() = User(
        id = getLong(getColumnIndexOrThrow("id")),
        login = getString(getColumnIndexOrThrow("login")),
        password = getString(getColumnIndexOrThrow("password")),
        fio = getString(getColumnIndexOrThrow("fio")),
        birth = getString(getColumnIndexOrThrow("birth")),
        gender = getString(getColumnIndexOrThrow("gender")),
        avatar = getInt(getColumnIndexOrThrow("avatar")),
        isAdmin = getInt(getColumnIndexOrThrow("is_admin")) == 1,
        photo = getString(getColumnIndexOrThrow("photo")) ?: ""
    )
}
