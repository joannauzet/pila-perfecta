package com.pilaperfecta.game

import android.content.Context

class Prefs(ctx: Context) {
    private val p = ctx.getSharedPreferences("pila", Context.MODE_PRIVATE)
    var level: Int
        get() = p.getInt("level", 1)
        set(v) = p.edit().putInt("level", v).apply()
    var sound: Boolean
        get() = p.getBoolean("sound", true)
        set(v) = p.edit().putBoolean("sound", v).apply()
    var vibration: Boolean
        get() = p.getBoolean("vibration", true)
        set(v) = p.edit().putBoolean("vibration", v).apply()
    var checkUpdates: Boolean
        get() = p.getBoolean("check_updates", true)
        set(v) = p.edit().putBoolean("check_updates", v).apply()
    fun best(level: Int): Int = p.getInt("best_$level", 0)
    /** Guarda el mejor resultado (menos movimientos). Devuelve true si es récord. */
    fun saveBest(level: Int, moves: Int): Boolean {
        val b = best(level)
        if (b == 0 || moves < b) { p.edit().putInt("best_$level", moves).apply(); return true }
        return false
    }
}
