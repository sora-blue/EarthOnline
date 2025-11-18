package com.earthonline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.earthonline.app.EarthOnlineApp
import com.earthonline.platform.AndroidCoverImporter
import com.earthonline.platform.initPlatformStorage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initPlatformStorage(applicationContext)
        setContent {
            AndroidCoverImporter {
                EarthOnlineApp()
            }
        }
    }
}

