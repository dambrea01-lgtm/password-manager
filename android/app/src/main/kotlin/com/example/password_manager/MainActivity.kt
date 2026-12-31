package com.example.password_manager

import android.os.Bundle
import android.view.WindowManager
import io.flutter.embedding.android.FlutterActivity

/**
 * Android entry point for Felink.
 *
 * Sets [WindowManager.LayoutParams.FLAG_SECURE] on the application window to
 * block screenshots, screen recording, and sensitive previews in the Android
 * recent-apps switcher.
 */
class MainActivity : FlutterActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}
