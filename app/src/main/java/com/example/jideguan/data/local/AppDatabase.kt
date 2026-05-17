package com.example.jideguan.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [DoorSwitch::class, Settings::class, DoorSwitchRecord::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun doorSwitchDao(): DoorSwitchDao
    abstract fun settingsDao(): SettingsDao
    abstract fun doorSwitchRecordDao(): DoorSwitchRecordDao
}
