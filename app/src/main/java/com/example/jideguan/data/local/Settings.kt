package com.example.jideguan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey
    val id: Long = DEFAULT_ID,
    val doorCount: Int,
    val powerCount: Int,
) {
    companion object {
        const val DEFAULT_ID = 1L
    }
}
