package com.example.app

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Toast

class RegisterActivity : BaseActivity() {

    private val avatars = AVATARS
    private var avatarIndex = 0
    private var photo = ""      // путь к снимку с камеры

    private lateinit var avatar: ImageView
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var etFio: EditText
    private lateinit var etBirth: EditText
    private lateinit var rgGender: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "RegisterActivity: onCreate")
        setContentView(R.layout.activity_register)

        avatar = findViewById(R.id.avatar)
        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)
        etFio = findViewById(R.id.etFio)
        etBirth = findViewById(R.id.etBirth)
        rgGender = findViewById(R.id.rgGender)

        val nextAvatar = {
            avatarIndex = (avatarIndex + 1) % avatars.size
            photo = ""
            avatar.setImageResource(avatars[avatarIndex])
        }
        findViewById<Button>(R.id.btnPhoto).setOnClickListener { Hardware.takePhoto(this) }
        avatar.setOnClickListener { nextAvatar() }
        findViewById<Button>(R.id.btnAvatar).setOnClickListener { nextAvatar() }

        etBirth.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                etBirth.setText("%02d.%02d.%d".format(d, m + 1, y))
            }, 2005, 0, 1).show()
        }

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        btnRegister.setOnClickListener {
            if (etLogin.text.isBlank() || etPassword.text.isBlank()) {
                Toast.makeText(this, R.string.empty_fields, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val newUser = User(
                    login = etLogin.text.toString(),
                    password = etPassword.text.toString(),
                    fio = etFio.text.toString(),
                    birth = etBirth.text.toString(),
                    gender = getString(if (rgGender.checkedRadioButtonId == R.id.rbMale) R.string.male else R.string.female),
                    avatar = avatarIndex,
                    photo = photo
                )
            db(btnRegister, { it.addUser(newUser) }) { user -> when {
                user == null -> Toast.makeText(this, R.string.login_taken, Toast.LENGTH_SHORT).show()
                user.isAdmin -> { Toast.makeText(this, R.string.first_admin, Toast.LENGTH_LONG).show(); finish() }
                else -> { Toast.makeText(this, R.string.registered, Toast.LENGTH_SHORT).show(); finish() }
            } }
        }
    }

    // --- сохранение полей при повороте экрана ---
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("login", etLogin.text.toString())
        outState.putString("password", etPassword.text.toString())
        outState.putString("fio", etFio.text.toString())
        outState.putString("birth", etBirth.text.toString())
        outState.putInt("gender", rgGender.checkedRadioButtonId)
        outState.putInt("avatar", avatarIndex)
        outState.putString("photo", photo)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        etLogin.setText(savedInstanceState.getString("login"))
        etPassword.setText(savedInstanceState.getString("password"))
        etFio.setText(savedInstanceState.getString("fio"))
        etBirth.setText(savedInstanceState.getString("birth"))
        rgGender.check(savedInstanceState.getInt("gender"))
        avatarIndex = savedInstanceState.getInt("avatar")
        photo = savedInstanceState.getString("photo") ?: ""
        Hardware.showAvatar(avatar, photo, avatarIndex)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Hardware.REQUEST_PHOTO && resultCode == RESULT_OK) {
            Hardware.savePhoto(this, data)?.let {
                photo = it
                Hardware.showAvatar(avatar, photo, avatarIndex)
            }
        }
    }

    // --- методы жизненного цикла ---
    override fun onStart() { super.onStart(); Log.i(TAG, "RegisterActivity: onStart") }
    override fun onResume() { super.onResume(); Log.i(TAG, "RegisterActivity: onResume") }
    override fun onPause() { super.onPause(); Log.i(TAG, "RegisterActivity: onPause") }
    override fun onStop() { super.onStop(); Log.i(TAG, "RegisterActivity: onStop") }
    override fun onRestart() { super.onRestart(); Log.i(TAG, "RegisterActivity: onRestart") }
    override fun onDestroy() { super.onDestroy(); Log.i(TAG, "RegisterActivity: onDestroy") }

    companion object {
        const val TAG = "Lifecycle"
        /** Картинки аватаров: в БД хранится номер картинки. */
        val AVATARS = intArrayOf(R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3)
    }
}
