package com.example.app

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView

/** «Администрирование»: список зарегистрированных пользователей из БД. */
class AdminActivity : BaseActivity() {

    private var users: List<User> = emptyList()
    private lateinit var list: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)
        list = findViewById(R.id.textList)

        list.setOnItemClickListener { _, _, position, _ ->
            startActivity(
                Intent(this, ProfileActivity::class.java)
                    .putExtra(ProfileActivity.EXTRA_USER_ID, users[position].id)
            )
        }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        db(null, { it.getAll() }) { all ->
            users = all
            val names = users.map {
                getString(if (it.isAdmin) R.string.admin_mark else R.string.user_item, it.fio, it.login)
            }
            list.adapter = ArrayAdapter(this, R.layout.item, R.id.itemContent, names)
        }
    }
}
