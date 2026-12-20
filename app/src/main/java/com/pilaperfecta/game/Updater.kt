package com.pilaperfecta.game

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/** Comprueba la última Release de GitHub y permite descargar e instalar el APK. */
class Updater(private val act: Activity) {
    private val ui = Handler(Looper.getMainLooper())

    fun check(silent: Boolean) {
        thread {
            try {
                val conn = URL("https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest")
                    .openConnection() as HttpURLConnection
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.connectTimeout = 8000; conn.readTimeout = 8000
                if (conn.responseCode != 200) throw RuntimeException("HTTP ${conn.responseCode}")
                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                val tag = json.getString("tag_name")
                val notes = json.optString("body", "")
                val assets = json.getJSONArray("assets")
                var apkUrl: String? = null
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    if (a.getString("name").endsWith(".apk")) { apkUrl = a.getString("browser_download_url"); break }
                }
                if (apkUrl != null && isNewer(tag, BuildConfig.VERSION_NAME)) {
                    ui.post { askUpdate(tag, notes, apkUrl) }
                } else if (!silent) {
                    ui.post { Toast.makeText(act, "Ya tienes la última versión (${BuildConfig.VERSION_NAME})", Toast.LENGTH_LONG).show() }
                }
            } catch (e: Exception) {
                if (!silent) ui.post { Toast.makeText(act, "No se pudo comprobar actualizaciones: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }

    private fun askUpdate(tag: String, notes: String, url: String) {
        if (act.isFinishing) return
        AlertDialog.Builder(act)
            .setTitle("Nueva versión $tag")
            .setMessage("Tienes la ${BuildConfig.VERSION_NAME}. ¿Descargar e instalar ahora?\n\n$notes")
            .setPositiveButton("Actualizar") { _, _ -> download(url) }
            .setNegativeButton("Más tarde", null)
            .show()
    }

    private fun download(url: String) {
        if (Build.VERSION.SDK_INT >= 26 && !act.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(act, "Permite instalar apps desde Pila Perfecta y vuelve a pulsar Actualizar", Toast.LENGTH_LONG).show()
            act.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${act.packageName}")))
            return
        }
        val dlg = AlertDialog.Builder(act).setTitle("Descargando…").setMessage("0 %").setCancelable(false).show()
        thread {
            try {
                val dir = File(act.cacheDir, "updates").apply { mkdirs() }
                val out = File(dir, "update.apk")
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = true
                conn.connectTimeout = 15000; conn.readTimeout = 30000
                val total = conn.contentLengthLong
                conn.inputStream.use { inp ->
                    out.outputStream().use { o ->
                        val buf = ByteArray(32 * 1024); var done = 0L; var last = -1
                        while (true) {
                            val r = inp.read(buf); if (r < 0) break
                            o.write(buf, 0, r); done += r
                            if (total > 0) {
                                val pct = (done * 100 / total).toInt()
                                if (pct != last) { last = pct; ui.post { dlg.setMessage("$pct %") } }
                            }
                        }
                    }
                }
                ui.post { dlg.dismiss(); install(out) }
            } catch (e: Exception) {
                ui.post { dlg.dismiss(); Toast.makeText(act, "Error al descargar: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }

    private fun install(apk: File) {
        val uri = FileProvider.getUriForFile(act, "${act.packageName}.fileprovider", apk)
        val i = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        act.startActivity(i)
    }

    companion object {
        fun isNewer(remote: String, local: String): Boolean {
            fun parts(s: String) = s.trim().removePrefix("v").split('.', '-').map { it.toIntOrNull() ?: 0 }
            val a = parts(remote); val b = parts(local)
            for (i in 0 until maxOf(a.size, b.size)) {
                val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }
                if (x != y) return x > y
            }
            return false
        }
    }
}
