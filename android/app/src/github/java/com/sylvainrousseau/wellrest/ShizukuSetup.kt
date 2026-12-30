package com.sylvainrousseau.wellrest

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import rikka.shizuku.Shizuku

/**
 * Optional one-tap setup for people who run Shizuku. With the user's approval in Shizuku,
 * WellRest runs a few shell commands on itself: allow restricted settings, grant notification
 * access, exempt itself from battery optimisation, and rebind its listener when Samsung drops it.
 * GitHub build only: the Google Play build has a no-op version in src/play.
 * Without Shizuku nothing here runs and the normal manual setup is used.
 */
object ShizukuSetup {

    const val LICENSE = "Shizuku API (dev.rikka.shizuku)\nCopyright RikkaW\nApache License 2.0\n\n"

    private const val REQUEST_CODE = 4242
    private val main = Handler(Looper.getMainLooper())

    /** Shizuku is installed and its service is running. */
    fun available(): Boolean = runCatching { Shizuku.pingBinder() && !Shizuku.isPreV11() }.getOrDefault(false)

    fun granted(): Boolean = available() &&
        runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)

    /** Ask Shizuku for permission if needed, then run the full setup. [done] runs on the main thread. */
    fun setup(ctx: Context, done: (ok: Boolean, message: String) -> Unit) {
        if (!available()) { done(false, "Shizuku isn't running"); return }
        if (granted()) { runSetup(ctx.applicationContext, done); return }
        val listener = object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                if (requestCode != REQUEST_CODE) return
                Shizuku.removeRequestPermissionResultListener(this)
                if (grantResult == PackageManager.PERMISSION_GRANTED) runSetup(ctx.applicationContext, done)
                else main.post { done(false, "Shizuku permission denied") }
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        Shizuku.requestPermission(REQUEST_CODE)
    }

    private fun runSetup(app: Context, done: (Boolean, String) -> Unit) = Thread {
        val pkg = app.packageName
        val listener = "$pkg/${WhoopListener::class.java.name}"
        val cmds = buildList {
            if (Build.VERSION.SDK_INT >= 33) add("appops set $pkg ACCESS_RESTRICTED_SETTINGS allow")
            if (Build.VERSION.SDK_INT >= 33) add("pm grant $pkg android.permission.POST_NOTIFICATIONS")
            add("cmd notification allow_listener $listener")
            add("cmd deviceidle whitelist +$pkg")
        }
        val failed = cmds.filterNot { exec(it) }
        failed.forEach { LogStore.add("shizuku failed: $it") }
        val ok = ListenerHealth.hasAccess(app)
        LogStore.add(if (ok) "shizuku setup done" else "shizuku setup incomplete")
        main.post { done(ok, if (ok) "All set: notification access and battery handled by Shizuku" else "Shizuku couldn't grant notification access") }
    }.start()

    /** Drop and re-grant listener access: the most reliable rebind there is. No-op without permission. */
    fun rebind(ctx: Context): Boolean {
        if (!granted()) return false
        val listener = "${ctx.packageName}/${WhoopListener::class.java.name}"
        Thread {
            exec("cmd notification disallow_listener $listener")
            exec("cmd notification allow_listener $listener")
            LogStore.add("rebound listener via Shizuku")
        }.start()
        return true
    }

    /** Runs one shell command as Shizuku's user (shell). newProcess is hidden in API 13, hence reflection. */
    private fun exec(cmd: String): Boolean = runCatching {
        val m = Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
        ).apply { isAccessible = true }
        val p = m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
        p.waitFor() == 0
    }.getOrElse { LogStore.add("shizuku error: ${it.javaClass.simpleName}"); false }
}
