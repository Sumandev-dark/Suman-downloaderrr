package com.darkk.edge

import android.app.Application
import android.util.Log
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.darkk.edge.ui.theme.ThemeSettings

class VideoDownloaderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Theme Settings for persistent customization
        ThemeSettings.init(this)
        
        try {
            if (!Python.isStarted()) {
                Python.start(AndroidPlatform(this))
            }
            Log.d("Python", "Python yt-dlp backend initialized.")
        } catch (e: Exception) {
            Log.e("Python", "Failed to initialize Python", e)
        }
    }
}

