package org.videolan.vlc.gui.aurum

import android.content.ContentUris
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Size
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.videolan.resources.EXTRA_TARGET
import org.videolan.vlc.R
import org.videolan.vlc.gui.MainActivity
import org.videolan.vlc.gui.SearchActivity
import org.videolan.vlc.gui.preferences.PreferencesActivity
import java.util.concurrent.Executors

/**
 * AURUM TV home (Bibliotheque) on top of VLC Android.
 * Real dynamic content from MediaStore; every button opens a real VLC
 * section or the VLC player. Landscape + fullscreen, D-pad focus visible.
 */
class AurumHomeActivity : AppCompatActivity() {

    private data class Item(val uri: Uri, val title: String, val durationMs: Long, val isVideo: Boolean)

    private var featured: Item? = null
    private val io = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aurum_home)
        AurumUi.immersive(this)
        wireNavigation()
        wireFilters()
        findViewById<View>(R.id.aurum_featured).setOnClickListener { featured?.let { play(it) } }
        findViewById<View>(R.id.aurum_featured_resume).setOnClickListener { featured?.let { play(it) } }
        findViewById<View>(R.id.aurum_audio_summary).setOnClickListener { openSection(R.id.nav_audio) }
        AurumUi.wireFocus(findViewById(R.id.aurum_root))
        loadContent(videoOnly = false)
        findViewById<View>(R.id.aurum_nav_videos).isSelected = true
        findViewById<View>(R.id.aurum_nav_videos).requestFocus()
    }

    override fun onResume() {
        super.onResume()
        AurumUi.immersive(this)
    }

    private fun openSection(target: Int) {
        startActivity(Intent(this, MainActivity::class.java).putExtra(EXTRA_TARGET, target))
    }

    private fun wireNavigation() {
        findViewById<View>(R.id.aurum_nav_search).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        findViewById<View>(R.id.aurum_nav_home).setOnClickListener {
            findViewById<View>(R.id.aurum_featured).requestFocus()
        }
        findViewById<View>(R.id.aurum_nav_videos).setOnClickListener { openSection(R.id.nav_video) }
        findViewById<View>(R.id.aurum_nav_audio).setOnClickListener { openSection(R.id.nav_audio) }
        findViewById<View>(R.id.aurum_nav_folders).setOnClickListener { openSection(R.id.nav_directories) }
        findViewById<View>(R.id.aurum_nav_network).setOnClickListener { openSection(R.id.nav_more) }
        findViewById<View>(R.id.aurum_nav_favorites).setOnClickListener {
            startActivity(Intent(this, AurumPlaylistsActivity::class.java))
        }
        findViewById<View>(R.id.aurum_nav_settings).setOnClickListener {
            startActivity(Intent(this, PreferencesActivity::class.java))
        }
        listOf(R.id.aurum_nav_search, R.id.aurum_nav_home, R.id.aurum_nav_videos, R.id.aurum_nav_audio,
            R.id.aurum_nav_folders, R.id.aurum_nav_network, R.id.aurum_nav_favorites, R.id.aurum_nav_settings)
            .forEach { findViewById<TextView>(it).tag = "aurum_gold_focus" }
    }

    private fun wireFilters() {
        val chips = listOf(R.id.aurum_filter_all, R.id.aurum_filter_films, R.id.aurum_filter_series, R.id.aurum_filter_music)
        chips.forEach { id ->
            val chip = findViewById<TextView>(id)
            chip.tag = "aurum_gold_focus"
            chip.setOnClickListener {
                chips.forEach { findViewById<TextView>(it).isSelected = it == id }
                loadContent(videoOnly = id != R.id.aurum_filter_music, musicOnly = id == R.id.aurum_filter_music)
            }
        }
        findViewById<TextView>(R.id.aurum_filter_all).isSelected = true
    }

    private fun play(item: Item) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(item.uri, if (item.isVideo) "video/*" else "audio/*")
            setPackage(packageName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try { startActivity(intent) } catch (e: Exception) { openSection(if (item.isVideo) R.id.nav_video else R.id.nav_audio) }
    }

    private fun queryMedia(video: Boolean, limit: Int): List<Item> {
        val collection = if (video) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.TITLE,
            MediaStore.MediaColumns.DURATION)
        val items = mutableListOf<Item>()
        try {
            contentResolver.query(collection, projection, null, null,
                MediaStore.MediaColumns.DATE_ADDED + " DESC")?.use { c ->
                while (c.moveToNext() && items.size < limit) {
                    val id = c.getLong(0)
                    items.add(Item(ContentUris.withAppendedId(collection, id),
                        c.getString(1) ?: "—", c.getLong(2), video))
                }
            }
        } catch (e: Exception) { /* no permission yet: empty state, VLC onboarding handles it */ }
        return items
    }

    private fun countMedia(video: Boolean): Pair<Int, Int> {
        val collection = if (video) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        var count = 0; val albums = HashSet<String>()
        try {
            val proj = if (video) arrayOf(MediaStore.MediaColumns._ID)
                else arrayOf(MediaStore.MediaColumns._ID, MediaStore.Audio.Media.ALBUM)
            contentResolver.query(collection, proj, null, null, null)?.use { c ->
                count = c.count
                if (!video) while (c.moveToNext()) c.getString(1)?.let { albums.add(it) }
            }
        } catch (e: Exception) { }
        return count to albums.size
    }

    private fun thumbnail(item: Item): Bitmap? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            contentResolver.loadThumbnail(item.uri, Size(640, 360), null)
        else null
    } catch (e: Exception) { null }

    private fun formatDuration(ms: Long): String {
        if (ms <= 0) return ""
        val min = ms / 60000
        return if (min >= 60) "${min / 60}h ${min % 60}min" else "$min min"
    }

    private fun loadContent(videoOnly: Boolean, musicOnly: Boolean = false) {
        io.execute {
            val videos = if (musicOnly) emptyList() else queryMedia(true, 12)
            val audios = if (videoOnly) emptyList() else queryMedia(false, 12)
            val items = if (musicOnly) audios else videos.ifEmpty { audios }
            val (audioCount, albumCount) = countMedia(false)
            val thumbs = items.take(5).associate { it.uri to thumbnail(it) }
            runOnUiThread {
                if (isFinishing) return@runOnUiThread
                featured = items.firstOrNull()
                val title = findViewById<TextView>(R.id.aurum_featured_title)
                val meta = findViewById<TextView>(R.id.aurum_featured_meta)
                val thumb = findViewById<ImageView>(R.id.aurum_featured_thumb)
                if (featured == null) {
                    title.text = getString(R.string.aurum_empty)
                    title.textSize = 18f
                    meta.text = ""
                    thumb.setImageResource(R.drawable.aurum_logo)
                } else {
                    title.text = featured!!.title
                    title.textSize = 26f
                    meta.text = formatDuration(featured!!.durationMs)
                    thumbs[featured!!.uri]?.let { thumb.setImageBitmap(it) }
                        ?: thumb.setImageResource(R.drawable.aurum_logo)
                }
                val row = findViewById<LinearLayout>(R.id.aurum_recent_row)
                row.removeAllViews()
                items.drop(1).take(4).forEach { item -> row.addView(card(item, thumbs[item.uri])) }
                findViewById<TextView>(R.id.aurum_audio_summary).text =
                    "♪  $albumCount albums • $audioCount pistes"
                AurumUi.wireFocus(findViewById(R.id.aurum_root))
            }
        }
    }

    private fun card(item: Item, thumb: Bitmap?): View {
        val density = resources.displayMetrics.density
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.aurum_card)
            isFocusable = true; isClickable = true
            setPadding((10 * density).toInt(), (10 * density).toInt(), (10 * density).toInt(), (10 * density).toInt())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = (12 * density).toInt()
            }
            minimumHeight = (48 * density).toInt()
            setOnClickListener { play(item) }
        }
        card.addView(ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (110 * density).toInt())
            scaleType = ImageView.ScaleType.CENTER_CROP
            if (thumb != null) setImageBitmap(thumb) else setImageResource(R.drawable.aurum_logo)
        })
        card.addView(TextView(this).apply {
            text = item.title; setTextColor(Color.WHITE); textSize = 16f
            gravity = Gravity.CENTER; maxLines = 2
        })
        card.addView(TextView(this).apply {
            text = formatDuration(item.durationMs); setTextColor(Color.parseColor("#C7CEE6"))
            textSize = 14f; gravity = Gravity.CENTER
        })
        return card
    }
}
