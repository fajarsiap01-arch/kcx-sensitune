package com.kcx.sensitune

import android.os.SystemClock
import android.view.MotionEvent

/** Injeksi sentuhan via Shizuku shell (uid 2000). */
object TouchInjector {
    private const val INJECT_MODE_ASYNC = 0
    fun injectSwipe(x0: Float, y0: Float, x1: Float, y1: Float, durationMs: Long, steps: Int = 12) {
        val down = SystemClock.uptimeMillis()
        val eventTime = down + durationMs
        val downEvent = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x0, y0, 0)
        downEvent.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
        inject(downEvent)
        downEvent.recycle()
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val x = x0 + (x1 - x0) * t
            val y = y0 + (y1 - y0) * t
            val move = MotionEvent.obtain(down, down + (durationMs * t).toLong(), MotionEvent.ACTION_MOVE, x, y, 0)
            move.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
            inject(move)
            move.recycle()
        }
        val up = MotionEvent.obtain(down, eventTime, MotionEvent.ACTION_UP, x1, y1, 0)
        up.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
        inject(up)
        up.recycle()
    }
    private fun inject(event: MotionEvent) {
        try {
            val inputManagerClass = Class.forName("android.hardware.input.InputManager")
            val inputManager = inputManagerClass.getMethod("getInstance").invoke(null)
            val injectMethod = inputManagerClass.getMethod("injectInputEvent", MotionEvent::class.java, Int::class.javaPrimitiveType)
            injectMethod.invoke(inputManager, event, INJECT_MODE_ASYNC)
        } catch (t: Throwable) {
            // Shizuku binder wrapper seharusnya menangani ini;
            // kalau gagal, cek izin INJECT_EVENTS dan Shizuku running.
        }
    }
}
