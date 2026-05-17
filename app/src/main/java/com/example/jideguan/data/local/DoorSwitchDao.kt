package com.example.jideguan.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface DoorSwitchDao {
    @Query("SELECT * FROM door_switches ORDER BY updatedAt DESC")
    fun getAllDoorSwitches(): Flow<List<DoorSwitch>>

    @Query("SELECT * FROM door_switches WHERE id = :id LIMIT 1")
    suspend fun getDoorSwitchById(id: Long): DoorSwitch?

    @Insert
    suspend fun insertDoorSwitch(doorSwitch: DoorSwitch): Long

    @Query(
        "UPDATE door_switches SET status = :status, updatedAt = :updatedAt WHERE id = :id",
    )
    suspend fun updateDoorSwitchStatus(id: Long, status: Boolean, updatedAt: Date): Int

    @Query(
        "UPDATE door_switches SET name = :name, updatedAt = :updatedAt WHERE id = :id",
    )
    suspend fun updateDoorSwitchName(id: Long, name: String, updatedAt: Date): Int

    /** 全部重置为未关/未断（`false`），不产生历史记录时由业务层单独调用。 */
    @Query("UPDATE door_switches SET status = 0, updatedAt = :updatedAt")
    suspend fun resetAllStatusesToFalse(updatedAt: Date): Int

    @Update
    suspend fun updateDoorSwitch(doorSwitch: DoorSwitch): Int

    @Delete
    suspend fun deleteDoorSwitch(doorSwitch: DoorSwitch): Int
}
