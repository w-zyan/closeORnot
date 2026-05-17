package com.example.jideguan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DoorSwitchRecordDao {
    @Insert
    suspend fun insertRecord(record: DoorSwitchRecord): Long

    @Query("SELECT * FROM door_switch_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<DoorSwitchRecord>>

    @Query(
        """
        SELECT * FROM door_switch_records
        WHERE strftime('%Y-%m-%d', datetime(timestamp / 1000, 'unixepoch', 'localtime')) = :date
        ORDER BY timestamp DESC
        """,
    )
    fun getRecordsByDate(date: String): Flow<List<DoorSwitchRecord>>
}
