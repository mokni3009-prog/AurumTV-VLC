package org.videolan.vlc.gui.aurum

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.videolan.resources.EXTRA_TARGET
import org.videolan.vlc.R
import org.videolan.vlc.gui.InfoActivity
import org.videolan.vlc.gui.MainActivity
import org.videolan.vlc.gui.SearchActivity
import org.videolan.vlc.gui.preferences.PreferencesActivity
import java.util.concurrent.Executors

/**
 * AURUM TV Listes de lecture screen: real counts from MediaStore, real
 * navigation to VLC sections/settings, persisted playback toggles.
 */
class AurumPlaylistsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aurum_playlists)
        AurumUi.immersive(this)
        val prefs = getSharedPreferences("aurum_tv", MODE_PRIVATE)
        fun toggle(id: Int, key: String, def: Boolean) {
            val sw = findViewById<Switch>(id)
            sw.isChecked = prefs.getBoolean(key, def)
            sw.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        }
        toggle(R.id.aurum_toggle_shuffle, "shuffle", true)
        toggle(R.id.aurum_toggle_repeat, "repeat", false)
        toggle(R.id.aurum_toggle_autoplay, "autoplay", true)

        fun openSection(target: Int) =
            startActivity(Intent(this, MainActivity::class.java).putExtra(EXTRA_TARGET, target))
        fun openSettings() = startActivity(Intent(this, PreferencesActivity::class.java))

        findViewById<View>(R.id.aurum_pl_search).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java)) }
        findViewById<View>(R.id.aurum_pl_settings_top).setOnClickListener { openSettings() }
        findViewById<View>(R.id.aurum_pl_nav_playlists).setOnClickListener { openSection(R.id.nav_playlists) }
        findViewById<View>(R.id.aurum_pl_nav_settings).setOnClickListener { openSettings() }
        findViewById<View>(R.id.aurum_pl_nav_playback).setOnClickListener { openSection(R.id.nav_video) }
        findViewById<View>(R.id.aurum_pl_nav_network).setOnClickListener { openSection(R.id.nav_more) }
        findViewById<View>(R.id.aurum_pl_nav_subtitles).setOnClickListener { openSettings() }
        findViewById<View>(R.id.aurum_pl_nav_theme).setOnClickListener { openSettings() }
        findViewById<View>(R.id.aurum_pl_nav_about).setOnClickListener {
            startActivity(Intent(this, InfoActivity::class.java)) }
        findViewById<View>(R.id.aurum_pl_featured).setOnClickListener { openSection(R.id.nav_playlists) }
        findViewById<View>(R.id.aurum_pl_series).setOnClickListener { openSection(R.id.nav_video) }
        findViewById<View>(R.id.aurum_pl_music).setOnClickListener { openSection(R.id.nav_audio) }
        listOf(R.id.aurum_pl_nav_playlists, R.id.aurum_pl_nav_settings, R.id.aurum_pl_nav_playback,
            R.id.aurum_pl_nav_network, R.id.aurum_pl_nav_subtitles, R.id.aurum_pl_nav_theme,
            R.id.aurum_pl_nav_about).forEach { findViewById<TextView>(it).tag = "aurum_gold_focus" }
        findViewById<View>(R.id.aurum_pl_nav_playlists).isSelected = true
        AurumUi.wireFocus(findViewById(R.id.aurum_root))
        loadCounts()
    }

    override fun onResume() {
        super.onResume()
        AurumUi.immersive(this)
    }

    private fun count(uri: android.net.Uri): Int = try {
        contentResolver.query(uri, arrayOf(MediaStore.MediaColumns._ID), null, null, null)?.use { it.count } ?: 0
    } catch (e: Exception) { 0 }

    private fun loadCounts() {
        Executors.newSingleThreadExecutor().execute {
            val videos = count(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            val audios = count(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
            val playlists = count(MediaStore.Audio.Playlists.EXTERNAL_CONTENT_URI)
            runOnUiThread {
                if (isFinishing) return@runOnUiThread
                findViewById<TextView>(R.id.aurum_pl_counts).text =
                    "$playlists listes disponibles • ${videos + audios} médias au total"
                findViewById<TextView>(R.id.aurum_pl_featured_meta).text = "$videos films"
                findViewById<TextView>(R.id.aurum_pl_series_meta).text = "$videos vidéos"
                findViewById<TextView>(R.id.aurum_pl_music_meta).text = "$audios pistes"
            }
        }
    }
}
