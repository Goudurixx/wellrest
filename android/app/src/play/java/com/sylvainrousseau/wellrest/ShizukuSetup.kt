package com.sylvainrousseau.wellrest

import android.content.Context

/**
 * Google Play build: no Shizuku. The app must not grant itself notification access or a battery
 * exemption there, so users go through Android's own settings screens. Same API as the version in
 * src/github, so the shared code doesn't need to know which build it is in.
 */
object ShizukuSetup {
    const val LICENSE = ""
    fun available(): Boolean = false
    fun setup(ctx: Context, done: (ok: Boolean, message: String) -> Unit) = done(false, "")
    fun rebind(ctx: Context): Boolean = false
}
