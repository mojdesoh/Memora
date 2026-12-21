package com.mojdesoh.memora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mojdesoh.memora.ui.navigation.MemoraNavHost
import com.mojdesoh.memora.ui.theme.MemoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as MemoraApplication).repository
        setContent {
            MemoraTheme {
                MemoraNavHost(repository = repository)
            }
        }
    }
}
