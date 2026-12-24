package com.example.mimixchargeanimation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mimixchargeanimation.ui.theme.MixChargeTheme

class ChargingAnimationActivity : ComponentActivity() {

    private val disconnectReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_POWER_DISCONNECTED) {
                // Если кабель вытащили — закрываем анимацию
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Разрешаем Activity показываться поверх экрана блокировки и включаем экран
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
        )
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        enableEdgeToEdge()

        // Слушаем отключение зарядки, чтобы автоматически скрыться
        val filter = IntentFilter(Intent.ACTION_POWER_DISCONNECTED)
        registerReceiver(disconnectReceiver, filter)

        val language = intent.getStringExtra("LANGUAGE") ?: "EN"

        setContent {
            MixChargeTheme {
                ChargeScreen(language = language, onDismiss = {
                    finish() // Закрытие по тапу
                })
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(disconnectReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}