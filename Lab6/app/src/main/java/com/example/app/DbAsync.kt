package com.example.app

import android.os.Handler
import android.os.Looper

/**
 * Запросы к БД в отдельном потоке.
 * work() выполняется в фоновом Thread, результат через Handler
 * главного потока (Looper.getMainLooper()) попадает в done() — там можно менять UI.
 */
object DbAsync {
    private val handler = Handler(Looper.getMainLooper())

    fun <T> run(work: () -> T, done: (T) -> Unit) {
        Thread {
            val result = work()
            handler.post { done(result) }
        }.start()
    }
}
