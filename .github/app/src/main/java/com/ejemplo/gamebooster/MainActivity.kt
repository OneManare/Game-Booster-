package com.ejemplo.gamebooster

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var boosterManager: GameBoosterManager
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        boosterManager = GameBoosterManager(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "GAME BOOSTER"
            textSize = 28f
            setTextColor(Color.parseColor("#00FF88"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        statusText = TextView(this).apply {
            text = "RAM libre: ${boosterManager.getAvailableRamMB()} MB"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        val btnBoost = Button(this).apply {
            text = "🚀 ACTIVAR MODO JUEGO"
            setBackgroundColor(Color.parseColor("#00FF88"))
            setTextColor(Color.BLACK)
            setOnClickListener { activateBoost() }
        }

        val btnStop = Button(this).apply {
            text = "🛑 DESACTIVAR TODO"
            setOnClickListener { deactivateBoost() }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(btnBoost)
        layout.addView(btnStop)
        setContentView(layout)
    }

    private fun activateBoost() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Activa el permiso para mostrar FPS sobre otras apps", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            return
        }

        val dndOk = boosterManager.toggleDoNotDisturb(true)
        if (!dndOk) {
            Toast.makeText(this, "Activa el permiso de No Molestar para silenciar notificaciones", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            return
        }

        val killed = boosterManager.boostMemoryAndKillApps()
        val ramFree = boosterManager.getAvailableRamMB()
        statusText.text = "¡Optimizado! $killed apps cerradas\nRAM libre: $ramFree MB"

        startService(Intent(this, FpsOverlayService::class.java))
        Toast.makeText(this, "Modo Juego Activado", Toast.LENGTH_SHORT).show()
    }

    private fun deactivateBoost() {
        boosterManager.toggleDoNotDisturb(false)
        stopService(Intent(this, FpsOverlayService::class.java))
        statusText.text = "Modo Juego Desactivado\nRAM libre: ${boosterManager.getAvailableRamMB()} MB"
    }
}
