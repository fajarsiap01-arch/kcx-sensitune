package com.kcx.sensitune

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import rikka.shizuku.Shizuku

object ShizukuBridge {
    const val REQ_CODE = 1001
    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
        true
    } catch (_: PackageManager.NameNotFoundException) { false }
    fun isRunning(): Boolean = try { Shizuku.pingBinder() } catch (_: Throwable) { false }
    fun hasPermission(): Boolean = try {
        isRunning() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) { false }
    fun requestPermission() {
        if (isRunning() && !hasPermission()) {
            try { Shizuku.requestPermission(REQ_CODE) } catch (_: Throwable) {}
        }
    }
    fun userServiceArgs(context: Context): Shizuku.UserServiceArgs {
        return Shizuku.UserServiceArgs(ComponentName(context.packageName, InputUserService::class.java.name))
            .daemon(false).processNameSuffix("input").debuggable(false).version(BuildConfig.VERSION_CODE)
    }
    fun bindUserService(context: Context, conn: ServiceConnection): Boolean {
        return try {
            if (!isRunning() || !hasPermission()) return false
            Shizuku.bindUserService(userServiceArgs(context), conn)
            true
        } catch (_: Throwable) { false }
    }
    fun unbindUserService(context: Context, conn: ServiceConnection) {
        try { Shizuku.unbindUserService(userServiceArgs(context), conn, true) } catch (_: Throwable) {}
    }
    fun binderToService(binder: IBinder?): IInputService? {
        if (binder == null) return null
        return try { IInputService.Stub.asInterface(binder) } catch (_: Throwable) { null }
    }
}
