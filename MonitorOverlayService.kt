package com.example.aimonitor

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.BatteryManager
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import java.io.RandomAccessFile
import java.util.Locale
import kotlin.math.max

class MonitorOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var stats: TextView? = null
    private var lastRx = 0L
    private var lastTx = 0L
    private var lastTime = 0L
    private val handler = android.os.Handler()
    private val updateTask = object : Runnable {
        override fun run() {
            stats?.text = buildStats()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification = Notification.Builder(this, CHANNEL)
            .setContentTitle("AiMonitor กำลังทำงาน")
            .setContentText("หน้าต่างตรวจสอบประสิทธิภาพกำลังแสดงอยู่")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .build()
        startForeground(1, notification)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
        handler.post(updateTask)
    }

    private fun showOverlay() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.argb(232, 24, 29, 35))
        }
        val header = TextView(this).apply {
            text = "AiMonitor  ⋮"
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 8)
        }
        stats = TextView(this).apply {
            text = "กำลังอ่านข้อมูล..."
            textSize = 12f
            setTextColor(Color.rgb(215, 224, 232))
            setLineSpacing(3f, 1f)
        }
        val close = TextView(this).apply {
            text = "ปิดหน้าต่าง  ×"
            textSize = 11f
            gravity = Gravity.END
            setTextColor(Color.rgb(120, 205, 170))
            setPadding(0, 8, 0, 0)
            setOnClickListener { stopSelf() }
        }
        root.addView(header)
        root.addView(stats)
        root.addView(close)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 18
            y = 120
        }

        var downX = 0
        var downY = 0
        var touchX = 0f
        var touchY = 0f
        header.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = params.x; downY = params.y
                    touchX = event.rawX; touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = downX + (event.rawX - touchX).toInt()
                    params.y = downY + (event.rawY - touchY).toInt()
                    wm.updateViewLayout(root, params)
                    true
                }
                else -> true
            }
        }
        panel = root
        wm.addView(root, params)
    }

    private fun buildStats(): String {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.refreshRate ?: resources.displayMetrics.refreshRate
        } else {
            @Suppress("DEPRECATION")
            (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.refreshRate
        }
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)
        val usedRam = (mem.totalMem - mem.availMem) / 1024.0 / 1024 / 1024
        val totalRam = mem.totalMem / 1024.0 / 1024 / 1024

        val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = (battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1

        val rx = android.net.TrafficStats.getTotalRxBytes()
        val tx = android.net.TrafficStats.getTotalTxBytes()
        val now = System.currentTimeMillis()
        val elapsed = if (lastTime == 0L) 1000L else max(1L, now - lastTime)
        val down = if (lastRx == 0L || rx < 0) 0.0 else (rx - lastRx) * 1000.0 / elapsed / 1024
        val up = if (lastTx == 0L || tx < 0) 0.0 else (tx - lastTx) * 1000.0 / elapsed / 1024
        lastRx = rx; lastTx = tx; lastTime = now

        return String.format(Locale.US,
            "FPS เกม: อ่านไม่ได้¹\nRefresh: %.0f Hz\nRAM: %.2f / %.2f GB\nแบตเตอรี่: %d%%  •  %.1f°C\nเครือข่าย ↓ %.0f KB/s  ↑ %.0f KB/s\n¹ ต้องใช้ API/สิทธิ์เพิ่มเติมเพื่อวัด FPS เกมอื่น",
            display, usedRam, totalRam, level, temp, down, up)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL, "AiMonitor", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateTask)
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object { private const val CHANNEL = "aimonitor_service" }
}
