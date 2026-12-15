package com.example.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import java.io.File

/** Работа с «железом»: вибрация и камера. */
object Hardware {

    /** Вибросигнал длиной ms миллисекунд. */
    fun vibrate(context: Context, ms: Long) {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
        Log.i("Hardware", "Вибрация $ms мс")
    }

    const val REQUEST_PHOTO = 1

    /** Открыть камеру. Результат придёт в onActivityResult. */
    @Suppress("DEPRECATION")
    fun takePhoto(activity: Activity) {
        try {
            activity.startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), REQUEST_PHOTO)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(activity, R.string.no_camera, Toast.LENGTH_SHORT).show()
        }
    }

    /** Достать снимок из результата камеры и сохранить в файл. Вернёт путь или null. */
    fun savePhoto(context: Context, data: Intent?): String? {
        @Suppress("DEPRECATION")
        val bitmap = data?.extras?.get("data") as? Bitmap ?: return null
        val file = File(context.filesDir, "photo_${System.currentTimeMillis()}.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.absolutePath
    }

    /** Показать аватар: фото с камеры, если есть, иначе картинку по номеру. */
    fun showAvatar(view: ImageView, photo: String, avatarIndex: Int) {
        if (photo.isNotEmpty() && File(photo).exists()) {
            view.setImageBitmap(BitmapFactory.decodeFile(photo))
        } else {
            view.setImageResource(RegisterActivity.AVATARS[avatarIndex])
        }
    }
}
