package com.kosmanager.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kosmanager.app.data.ApiConfig
import com.kosmanager.app.ui.Bg
import com.kosmanager.app.ui.Ink
import com.kosmanager.app.ui.KosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiConfig.init(applicationContext)
        setContent {
            KosTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Bg, contentColor = Ink) {
                    AppNav()
                }
            }
        }
    }
}
