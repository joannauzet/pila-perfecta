package com.pilaperfecta.game

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var view: GameView
    private lateinit var info: TextView
    private lateinit var game: Game
    private var tone: ToneGenerator? = null

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        prefs = Prefs(this)
        tone = try { ToneGenerator(AudioManager.STREAM_MUSIC, 60) } catch (e: Exception) { null }

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFF2B1F4A.toInt()) }
        info = TextView(this).apply {
            setTextColor(Color.WHITE); textSize = 18f; gravity = Gravity.CENTER; setPadding(0, 24, 0, 24)
        }
        view = GameView(this)
        view.onMove = { moved -> onMoved(moved) }
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun btn(label: String, action: () -> Unit) = Button(this).apply {
            text = label; textSize = 12f; setOnClickListener { action() }
        }.also { bar.addView(it, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)) }
        btn("Deshacer") { if (game.undo()) { refresh(); view.invalidate() } }
        btn("Reiniciar") { start(game.level) }
        btn("Ranking") { showRanking() }
        btn("Ajustes") { showSettings() }

        root.addView(info, LinearLayout.LayoutParams(-1, -2))
        root.addView(view, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bar, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)

        start(prefs.level)
        if (prefs.checkUpdates) Updater(this).check(silent = true)
    }

    private fun start(level: Int) {
        game = Game(level)
        view.game = game
        refresh()
    }

    private fun refresh() {
        val best = prefs.best(game.level)
        info.text = "Nivel ${game.level}   ·   Movimientos ${game.moves}" + if (best > 0) "   ·   Mejor $best" else ""
    }

    private fun onMoved(moved: Boolean) {
        if (moved) {
            beep(ToneGenerator.TONE_PROP_BEEP); buzz(20)
            refresh()
            if (game.isSolved()) win()
        } else beep(ToneGenerator.TONE_PROP_NACK)
    }

    private fun win() {
        val record = prefs.saveBest(game.level, game.moves)
        beep(ToneGenerator.TONE_PROP_ACK); buzz(120)
        val next = game.level + 1
        prefs.level = next
        AlertDialog.Builder(this)
            .setTitle("¡Nivel ${game.level} completado!")
            .setMessage("Movimientos: ${game.moves}" + if (record) "\n¡Nuevo récord!" else "")
            .setCancelable(false)
            .setPositiveButton("Siguiente nivel") { _, _ -> start(next) }
            .show()
    }

    private fun showRanking() {
        val sb = StringBuilder()
        val upTo = prefs.level
        for (l in 1..upTo) { val b = prefs.best(l); if (b > 0) sb.append("Nivel $l: $b movimientos\n") }
        AlertDialog.Builder(this).setTitle("Tus mejores marcas")
            .setMessage(if (sb.isEmpty()) "Aún no has completado ningún nivel." else sb.toString())
            .setPositiveButton("Cerrar", null).show()
    }

    private fun showSettings() {
        val items = arrayOf("Sonido", "Vibración", "Buscar actualizaciones al iniciar")
        val checked = booleanArrayOf(prefs.sound, prefs.vibration, prefs.checkUpdates)
        AlertDialog.Builder(this).setTitle("Ajustes (v${BuildConfig.VERSION_NAME})")
            .setMultiChoiceItems(items, checked) { _, i, v ->
                when (i) { 0 -> prefs.sound = v; 1 -> prefs.vibration = v; 2 -> prefs.checkUpdates = v }
            }
            .setPositiveButton("Listo", null)
            .setNeutralButton("Buscar ahora") { _, _ -> Updater(this).check(silent = false) }
            .show()
    }

    private fun beep(t: Int) { if (prefs.sound) tone?.startTone(t, 120) }

    @Suppress("DEPRECATION")
    private fun buzz(ms: Long) {
        if (!prefs.vibration) return
        val v = getSystemService(VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        else v.vibrate(ms)
    }

    override fun onDestroy() { tone?.release(); super.onDestroy() }
}
