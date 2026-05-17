package com.example.jideguan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.jideguan.data.local.AppDatabase
import com.example.jideguan.ui.JideguanNavHost
import com.example.jideguan.ui.LocalAppDatabase
import com.example.jideguan.ui.theme.JideguanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val database = remember {
                Room.databaseBuilder(
                    applicationContext,
                    AppDatabase::class.java,
                    "jideguan.db",
                ).fallbackToDestructiveMigration()
                    .build()
            }
            JideguanTheme {
                CompositionLocalProvider(LocalAppDatabase provides database) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        JideguanNavHost()
                    }
                }
            }
        }
    }
}
