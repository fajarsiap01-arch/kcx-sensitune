package com.kcx.sensitune

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlin.math.max

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var padView: LinearLayout? = null
    private var padParams: WindowManager.LayoutParams? = null
    private var inputService: IInputService? = null
    private var serviceBound = false
    private var scaleX = 1.0f
    private var scaleY = 1.0f
    private var screenW = 1080
    private var screenH = 2400
    private var startTouchX = 0f
    private var startTouchY = 0f
    private var startInjectX = 0f
    private var startInjectY = 0f
    private var lastInjectX = 0f
    private var lastInjectY = 0f
    private var downTime = 0L
    private var dragStartX = 0f
    private var dragStartY = 0f
    private var dragOrigX = 0
    private var dragOrigY = 0
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            inputService = ShizukuBridge.binderToService(binder)
            serviceBound = true
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            inputService = null
            serviceBound = false
        }
    }
    override fun onCreate() {
        super.onCreate()
        startForeground(1001, buildNotification())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val dm = resources.displayMetrics
        screenW = dm.widthPixels
        screenH = dm.heightPixels
        scaleX = SensiPrefs.getScaleX(this)
        scaleY = SensiPrefs.getScaleY(this)
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        ShizukuBridge.bindUserService(this, serviceConnection)
        buildPad()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onDestroy() {
        padView?.let { try { wm.removeView(it) } catch (_: Throwable) {} }
        if (serviceBound) {
            try { ShizukuBridge.unbindUserService(this, serviceConnection) } catch (_: Throwable) {}
        }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
    private fun buildNotification(): Notification {
        val ch = "sensitune_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(ch) == null) {
                nm.createNotificationChannel(NotificationChannel(ch, "SensiTune Pad", NotificationManager.IMPORTANCE_LOW))
            }
        }
        return NotificationCompat.Builder(this, ch)
            .setContentTitle("SensiTune aktif")
            .setContentText("X ${"%.1f".format(scaleX)}x · Y ${"%.1f".format(scaleY)}x")
            .setSmallIcon(android.R.drawable.ic_menu_preferences).setOngoing(true).build()
    }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
    private fun buildPad() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#DD1A1A1A"))
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val handle = TextView(this).apply {
            text = "≡ SENSI PAD"
            setTextColor(Color.parseColor("#FFFF7A00"))
            textSize = 11f
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnTouchListener(dragListener)
        }
        container.addView(handle)
        val touchArea = View(this).apply {
            setBackgroundColor(Color.parseColor("#88000000"))
            layoutParams = LinearLayout.LayoutParams(dp(180), dp(180))
            setOnTouchListener(touchListener)
        }
        container.addView(touchArea)
        val hint = TextView(this).apply {
            text = "Touch area — drag di sini"
            setTextColor(Color.parseColor("#FF8A8A8A"))
            textSize = 9f
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }
        container.addView(hint)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = SensiPrefs.getPadX(this@OverlayService)
            y = SensiPrefs.getPadY(this@OverlayService)
        }
        padView = container
        padParams = params
        wm.addView(container, params)
    }
    private val dragListener = View.OnTouchListener { _, e ->
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragStartX = e.rawX; dragStartY = e.rawY
                dragOrigX = padParams?.x ?: 0; dragOrigY = padParams?.y ?: 0
                true
            }
            MotionEvent.ACTION_MOVE -> {
                padParams?.x = dragOrigX + (e.rawX - dragStartX).toInt()
                padParams?.y = dragOrigY + (e.rawY - dragStartY).toInt()
                padView?.let { wm.updateViewLayout(it, padParams) }
                true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                padParams?.let { SensiPrefs.setPadX(this, it.x); SensiPrefs.setPadY(this, it.y) }
                true
            }
            else -> false
        }
    }
    private val touchListener = View.OnTouchListener { _, e ->
        val svc = inputService
        if (svc == null) return@OnTouchListener true
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                scaleX = SensiPrefs.getScaleX(this); scaleY = SensiPrefs.getScaleY(this)
                startTouchX = e.rawX; startTouchY = e.rawY
                startInjectX = e.rawX.coerceIn(0f, screenW.toFloat())
                startInjectY = e.rawY.coerceIn(0f, screenH.toFloat())
                lastInjectX = startInjectX; lastInjectY = startInjectY
                downTime = SystemClock.uptimeMillis()
                try { svc.injectDown(startInjectX, startInjectY, downTime) } catch (_: Throwable) {}
                true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = e.rawX - startTouchX; val dy = e.rawY - startTouchY
                val nx = (startInjectX + dx * scaleX).coerceIn(0f, screenW.toFloat())
                val ny = (startInjectY + dy * scaleY).coerceIn(0f, screenH.toFloat())
                lastInjectX = nx; lastInjectY = ny
                val now = SystemClock.uptimeMillis()
                try { svc.injectMove(nx, ny, downTime, now) } catch (_: Throwable) {}
                true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val now = SystemClock.uptimeMillis()
                try { svc.injectUp(lastInjectX, lastInjectY, downTime, now) } catch (_: Throwable) {}
                true
            }
            else -> false
        }
    }
}
