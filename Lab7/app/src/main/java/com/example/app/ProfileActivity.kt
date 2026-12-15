package com.example.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

/** Профиль: свой (из меню) или выбранного пользователя (из «Администрирования»). */
class ProfileActivity : BaseActivity() {

    private var userId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        userId = intent.getLongExtra(EXTRA_USER_ID, Session.userId)

        val btnMakeAdmin = findViewById<Button>(R.id.btnMakeAdmin)
        btnMakeAdmin.setOnClickListener {
            db(btnMakeAdmin, { it.makeAdmin(userId) }) {
                Toast.makeText(this, R.string.made_admin, Toast.LENGTH_SHORT).show()
                show()
            }
        }
        findViewById<Button>(R.id.btnPhoto).setOnClickListener { Hardware.takePhoto(this) }
        show()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Hardware.REQUEST_PHOTO && resultCode == RESULT_OK) {
            val path = Hardware.savePhoto(this, data) ?: return
            db(null, { it.setPhoto(userId, path) }) { show() }
        }
    }

    private fun show() {
        db(null, { Pair(it.getUser(userId), it.getUser(Session.userId)) }) { (user, me) ->
            if (user != null) bind(user, me)
        }
    }

    private fun bind(user: User, me: User?) {
        Hardware.showAvatar(findViewById(R.id.avatar), user.photo, user.avatar)
        findViewById<TextView>(R.id.tvInfo).text =
            getString(R.string.profile_text, user.login, user.fio, user.birth, user.gender)
        findViewById<TextView>(R.id.tvAdmin).setText(if (user.isAdmin) R.string.admin_yes else R.string.admin_no)

        // Пункт виден только администратору и только для обычного пользователя
        findViewById<Button>(R.id.btnMakeAdmin).visibility =
            if (me?.isAdmin == true && !user.isAdmin) View.VISIBLE else View.GONE
    }

    companion object { const val EXTRA_USER_ID = "user_id" }
}
