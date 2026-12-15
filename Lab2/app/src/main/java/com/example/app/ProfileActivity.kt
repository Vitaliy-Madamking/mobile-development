package com.example.app

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView

class ProfileActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvInfo = findViewById<TextView>(R.id.tvInfo)
        val user = UserStore.user
        if (user == null) {
            tvInfo.setText(R.string.no_profile)
        } else {
            findViewById<ImageView>(R.id.avatar).setImageResource(user.avatar)
            tvInfo.text = getString(R.string.profile_text, user.login, user.fio, user.birth, user.gender)
        }
    }
}
