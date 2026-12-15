package com.example.app

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView

class UsersActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_users)

        val users = arrayListOf("Иванов Иван", "Петрова Анна", "Сидоров Олег")
        val adapter = ArrayAdapter(this, R.layout.item, R.id.itemContent, users)
        findViewById<ListView>(R.id.textList).adapter = adapter

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            users.add(getString(R.string.user_n, users.size + 1))
            adapter.notifyDataSetChanged()
            Log.i("UsersActivity", "Нажата «Добавить»: в списке ${users.size} записей")
        }
    }
}
