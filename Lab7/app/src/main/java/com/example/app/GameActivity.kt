package com.example.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

/** Мини-игра «Угадай число». Неверный ответ — короткая вибрация, победа — длинная. */
class GameActivity : BaseActivity() {

    private var secret = 0
    private var attempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val etGuess = findViewById<EditText>(R.id.etGuess)
        val tvHint = findViewById<TextView>(R.id.tvHint)
        val btnCheck = findViewById<Button>(R.id.btnCheck)

        fun newGame() {
            secret = (1..100).random()
            attempts = 0
            tvHint.text = ""
            etGuess.text.clear()
            btnCheck.isEnabled = true
        }

        btnCheck.setOnClickListener {
            val guess = etGuess.text.toString().toIntOrNull()
            if (guess == null || guess !in 1..100) {
                tvHint.setText(R.string.enter_number)
                Hardware.vibrate(this, 100)          // неверное действие
                etGuess.text.clear()
                return@setOnClickListener
            }
            attempts++
            when {
                guess < secret -> { tvHint.text = getString(R.string.more, attempts); Hardware.vibrate(this, 200) }
                guess > secret -> { tvHint.text = getString(R.string.less, attempts); Hardware.vibrate(this, 200) }
                else -> {
                    tvHint.text = getString(R.string.win, attempts)
                    Hardware.vibrate(this, 800)       // победа
                    btnCheck.isEnabled = false
                }
            }
            etGuess.text.clear()
        }
        findViewById<Button>(R.id.btnNew).setOnClickListener { newGame() }

        newGame()
    }
}
