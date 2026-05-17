package com.example.jideguan.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.jideguan.data.local.AppDatabase

val LocalAppDatabase = staticCompositionLocalOf<AppDatabase> {
    error("LocalAppDatabase not provided")
}
