package com.example.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class WelcomeActivity : BaseActivity() {

    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "WelcomeActivity: onCreate")
        setContentView(R.layout.activity_welcome)

        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)

        val btnSignIn = findViewById<Button>(R.id.btnSignIn)
        btnSignIn.setOnClickListener {
            val login = etLogin.text.toString()
            val password = etPassword.text.toString()
            db(btnSignIn, { it.auth(login, password) }) { user ->
                if (user == null) {
                    Toast.makeText(this, R.string.wrong_login, Toast.LENGTH_SHORT).show()
                } else {
                    Session.userId = user.id
                    startActivity(Intent(this, MenuActivity::class.java))
                }
            }
        }
        findViewById<Button>(R.id.btnSignUp).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        findViewById<Button>(R.id.btnExit).setOnClickListener { finishAffinity() }
    }

    // --- сохранение полей при повороте экрана ---
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("login", etLogin.text.toString())
        outState.putString("password", etPassword.text.toString())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        etLogin.setText(savedInstanceState.getString("login"))
        etPassword.setText(savedInstanceState.getString("password"))
    }

    // --- методы жизненного цикла ---
    override fun onStart() { super.onStart(); Log.i(TAG, "WelcomeActivity: onStart") }
    override fun onResume() { super.onResume(); Log.i(TAG, "WelcomeActivity: onResume") }
    override fun onPause() { super.onPause(); Log.i(TAG, "WelcomeActivity: onPause") }
    override fun onStop() { super.onStop(); Log.i(TAG, "WelcomeActivity: onStop") }
    override fun onRestart() { super.onRestart(); Log.i(TAG, "WelcomeActivity: onRestart") }
    override fun onDestroy() { super.onDestroy(); Log.i(TAG, "WelcomeActivity: onDestroy") }

    companion object { const val TAG = "Lifecycle" }
}
