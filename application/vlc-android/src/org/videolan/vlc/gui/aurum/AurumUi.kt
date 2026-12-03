package org.videolan.vlc.gui.aurum

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.TextView

/** Shared AURUM TV shell helpers: immersive fullscreen + visible D-pad focus. */
object AurumUi {
    fun immersive(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            activity.window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    /** Gold frame comes from selector backgrounds; add scale/glow + dark text on gold. */
    fun wireFocus(root: View) {
        if (root.isFocusable) {
            root.setOnFocusChangeListener { v, hasFocus ->
                v.animate().scaleX(if (hasFocus) 1.04f else 1f)
                    .scaleY(if (hasFocus) 1.04f else 1f).setDuration(120).start()
                if (v is TextView && v.background != null) {
                    // Nav items / chips turn gold when focused: keep text readable.
                    val tag = v.tag as? String
                    if (tag == "aurum_gold_focus") {
                        v.setTextColor(if (hasFocus || v.isSelected) Color.parseColor("#08122D") else Color.WHITE)
                    }
                }
            }
        }
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) wireFocus(root.getChildAt(i))
        }
    }
}
