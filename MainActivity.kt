package com.example.aimonitor

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 22, 27)
        window.navigationBarColor = Color.rgb(18, 22, 27)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 42, 28, 28)
            setBackgroundColor(Color.rgb(18, 22, 27))
        }
        val title = TextView(this).apply {
            text = "AiMonitor"
            textSize = 28f
            setTextColor(Color.WHITE)
        }
        val subtitle = TextView(this).apply {
            text = "Floating performance monitor"
            textSize = 14f
            setTextColor(Color.rgb(160, 172, 184))
            setPadding(0, 6, 0, 24)
        }
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(190, 201, 211))
            text = "พร้อมเริ่มต้น"
            setPadding(0, 8, 0, 22)
        }
        val start = Button(this).apply {
            text = "เปิดหน้าต่างลอย"
            setOnClickListener { startMonitor() }
        }
        val stop = Button(this).apply {
            text = "ปิดหน้าต่างลอย"
            setOnClickListener {
                stopService(Intent(this@MainActivity, MonitorOverlayService::class.java))
                status.text = "ปิดหน้าต่างลอยแล้ว"
            }
        }
        val note = TextView(this).apply {
            text = "\nหมายเหตุ FPS:\nAndroid ไม่เปิดให้แอปทั่วไปอ่าน FPS จริงของเกมอื่นได้โดยตรงทุกเครื่อง แอปนี้จะแสดง Refresh Rate แยกต่างหาก และจะแจ้งว่า FPS เกมอื่นอ่านไม่ได้ แทนการสร้างตัวเลขปลอม"
            textSize = 13f
            setTextColor(Color.rgb(145, 157, 169))
            setPadding(0, 20, 0, 0)
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        layout.addView(note)
        setContentView(layout)
    }

    private fun startMonitor() {
        if (!Settings.canDrawOverlays(this)) {
            status.text = "กรุณาอนุญาตให้แสดงทับแอปอื่น"
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"))
            startActivity(intent)
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        val intent = Intent(this, MonitorOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
        status.text = "กำลังแสดงหน้าต่างลอย"
    }
}
