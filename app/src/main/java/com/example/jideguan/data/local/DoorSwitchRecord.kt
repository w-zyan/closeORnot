package com.example.jideguan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "door_switch_records")
data class DoorSwitchRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** `"door"` 或 `"power"` */
    val type: String,
    /** 写入记录时开关显示名称的快照 */
    val name: String,
    /** `true`=已关/已断，`false`=未关/未断 */
    val status: Boolean,
    val timestamp: Date,
)
