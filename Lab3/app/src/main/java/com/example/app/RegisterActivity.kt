package com.example.app

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup

class RegisterActivity : Activity() {

    private val avatars = intArrayOf(R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3)
    private var avatarIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val avatar = findViewById<ImageView>(R.id.avatar)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etFio = findViewById<EditText>(R.id.etFio)
        val etBirth = findViewById<EditText>(R.id.etBirth)
        val rgGender = findViewById<RadioGroup>(R.id.rgGender)

        // Выбор аватара: по кнопке или по клику на картинку — следующий рисунок
        val nextAvatar = {
            avatarIndex = (avatarIndex + 1) % avatars.size
            avatar.setImageResource(avatars[avatarIndex])
            Log.i(TAG, "Выбран аватар №${avatarIndex + 1}")
        }
        avatar.setOnClickListener { nextAvatar() }
        findViewById<Button>(R.id.btnAvatar).setOnClickListener { nextAvatar() }

        // Дата рождения через стандартный диалог
        etBirth.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                etBirth.setText("%02d.%02d.%d".format(d, m + 1, y))
                Log.i(TAG, "Выбрана дата рождения ${etBirth.text}")
            }, 2005, 0, 1).show()
        }

        rgGender.setOnCheckedChangeListener { _, id ->
            Log.i(TAG, "Выбран пол: " + if (id == R.id.rbMale) "М" else "Ж")
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            Log.i(TAG, "Нажата «Зарегистрироваться»: логин=${etLogin.text}, ФИО=${etFio.text}")
        }
    }

    companion object { const val TAG = "RegisterActivity" }
}
