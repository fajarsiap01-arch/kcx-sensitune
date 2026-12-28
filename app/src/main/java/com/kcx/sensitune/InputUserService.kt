package com.kcx.sensitune

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent

/** Berjalan di proses shell uid 2000 (via Shizuku UserService). */
class InputUserService : Service() {
    private val binder = object : IInputService.Stub() {
        override fun injectDown(x: Float, y: Float, downTime: Long) {
            val ev = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
            ev.source = InputDevice.SOURCE_TOUCHSCREEN
            inject(ev)
            ev.recycle()
        }
        override fun injectMove(x: Float, y: Float, downTime: Long, eventTime: Long) {
            val ev = MotionEvent.obtain(downTime, eventTime, MotionEvent.ACTION_MOVE, x, y, 0)
            ev.source = InputDevice.SOURCE_TOUCHSCREEN
            inject(ev)
            ev.recycle()
        }
        override fun injectUp(x: Float, y: Float, downTime: Long, eventTime: Long) {
            val ev = MotionEvent.obtain(downTime, eventTime, MotionEvent.ACTION_UP, x, y, 0)
            ev.source = InputDevice.SOURCE_TOUCHSCREEN
            inject(ev)
            ev.recycle()
        }
        override fun injectSwipe(x0: Float, y0: Float, x1: Float, y1: Float, durationMs: Long) {
            val down = SystemClock.uptimeMillis()
            injectDown(x0, y0, down)
            val steps = 12
            for (i in 1..steps) {
                val t = i.toFloat() / steps
                val x = x0 + (x1 - x0) * t
                val y = y0 + (y1 - y0) * t
                injectMove(x, y, down, down + (durationMs * t).toLong())
            }
            injectUp(x1, y1, down, down + durationMs)
        }
        override fun isReady(): Boolean = true
        override fun destroy() { stopSelf() }
    }
    override fun onBind(intent: Intent?): IBinder = binder
    private fun inject(event: MotionEvent) {
        try {
            val inputManagerCls = Class.forName("android.hardware.input.InputManager")
            val instance = inputManagerCls.getMethod("getInstance").invoke(null)
            val method = inputManagerCls.getMethod("injectInputEvent", MotionEvent::class.java, Int::class.javaPrimitiveType)
            method.invoke(instance, event, 0)
        } catch (t: Throwable) {
            // Swallow — kalau shell uid kehilangan INJECT_EVENTS (custom ROM),
            // tidak ada yang bisa dilakukan dari sini.
        }
    }
}
