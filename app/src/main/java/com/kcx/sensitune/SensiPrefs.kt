package com.kcx.sensitune

import android.content.Context

object SensiPrefs {
    private const val FILE = "sensi"
    private const val K_X = "scaleX"
    private const val K_Y = "scaleY"
    private const val K_PAD_X = "padX"
    private const val K_PAD_Y = "padY"
    fun getScaleX(ctx: Context): Float = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getFloat(K_X, 1.0f)
    fun setScaleX(ctx: Context, v: Float) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putFloat(K_X, v.coerceIn(1f, 20f)).apply()
    fun getScaleY(ctx: Context): Float = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getFloat(K_Y, 1.0f)
    fun setScaleY(ctx: Context, v: Float) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putFloat(K_Y, v.coerceIn(1f, 20f)).apply()
    fun getPadX(ctx: Context): Int = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(K_PAD_X, 200)
    fun setPadX(ctx: Context, v: Int) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(K_PAD_X, v).apply()
    fun getPadY(ctx: Context): Int = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(K_PAD_Y, 400)
    fun setPadY(ctx: Context, v: Int) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(K_PAD_Y, v).apply()
}
