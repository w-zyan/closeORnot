package com.example.jideguan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "door_switches")
data class DoorSwitch(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** `"door"` 或 `"power"` */
    val type: String,
    val name: String,
    val status: Boolean,
    val updatedAt: Date,
) {
    companion object {
        const val TYPE_DOOR = "door"
        const val TYPE_POWER = "power"
    }
}
