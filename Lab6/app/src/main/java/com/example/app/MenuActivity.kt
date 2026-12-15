package com.example.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast

class MenuActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            Toast.makeText(this, R.string.start_toast, Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.btnReport).setOnClickListener { reportProblem() }
        findViewById<Button>(R.id.btnAdmin).setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }
        findViewById<Button>(R.id.btnExit).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        // «Администрирование» видно только администратору
        db(null, { it.getUser(Session.userId) }) { me ->
            findViewById<Button>(R.id.btnAdmin).visibility = if (me?.isAdmin == true) View.VISIBLE else View.GONE
        }
    }

    /** Неявный Intent: почта, а если её нет — звонилка. */
    private fun reportProblem() {
        val mail = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:" + getString(R.string.support_email))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.report_subject))
        }
        try {
            startActivity(mail)
        } catch (e: ActivityNotFoundException) {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse(getString(R.string.support_phone))))
        }
    }
}
