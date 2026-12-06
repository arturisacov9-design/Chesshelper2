package com.chesshelper.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView

    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            val i = Intent(this, ScreenCaptureService::class.java)
            i.putExtra("resultCode", result.resultCode)
            i.putExtra("data", data)
            startForegroundService(i)
            status.text = "Снимаю экран..."
        } else {
            status.text = "Разрешение не дано"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 96, 48, 48)

        val title = TextView(this)
        title.text = "Chess Helper"
        title.textSize = 24f

        val button = Button(this)
        button.text = "Сделать снимок экрана"
        button.setOnClickListener {
            val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            launcher.launch(mpm.createScreenCaptureIntent())
        }

        val fen = EditText(this)
        fen.hint = "Позиция в формате FEN (пока вручную)"

        status = TextView(this)
        status.text = "Готов"

        layout.addView(title)
        layout.addView(button)
        layout.addView(fen)
        layout.addView(status)
        setContentView(layout)
    }
}
