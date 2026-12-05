package com.ehab.clocklockscreen

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LockScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B0E14"))
            setPadding(48, 48, 48, 48)
        }

        val dateText = TextView(this).apply {
            val sdf = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
            text = sdf.format(Date())
            setTextColor(Color.parseColor("#B0BEC5"))
            textSize = 20f
            gravity = Gravity.CENTER
        }

        val clockView = AnalogClockLockView(this).apply {
            layoutParams = LinearLayout.LayoutParams(680, 680).apply {
                topMargin = 32
                bottomMargin = 48
            }
        }

        val serviceButton = Button(this).apply {
            text = "تشغيل خدمة القفل"
            setOnClickListener {
                startLockServiceSafely()
            }
        }

        val unlockButton = Button(this).apply {
            text = "فتح القفل"
            setOnClickListener {
                finish()
            }
        }

        rootLayout.addView(dateText)
        rootLayout.addView(clockView)
        rootLayout.addView(serviceButton)
        rootLayout.addView(unlockButton)

        setContentView(rootLayout)
        startLockServiceSafely()
    }

    private fun startLockServiceSafely() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        val serviceIntent = Intent(this, LockService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}
