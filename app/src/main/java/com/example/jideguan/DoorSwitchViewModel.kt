package com.example.jideguan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.jideguan.data.local.AppDatabase
import com.example.jideguan.data.local.DoorSwitch
import com.example.jideguan.data.local.DoorSwitchDao
import com.example.jideguan.data.local.DoorSwitchRecord
import com.example.jideguan.data.local.DoorSwitchRecordDao
import com.example.jideguan.data.local.Settings
import com.example.jideguan.data.local.SettingsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class DoorSwitchViewModel(
    private val database: AppDatabase,
) : ViewModel() {

    private val doorSwitchDao: DoorSwitchDao = database.doorSwitchDao()
    private val settingsDao: SettingsDao = database.settingsDao()
    private val doorSwitchRecordDao: DoorSwitchRecordDao = database.doorSwitchRecordDao()

    init {
        initializeSwitches()
    }

    private val doorSwitchesFlow = doorSwitchDao
        .getAllDoorSwitches()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val settingsFlow = settingsDao
        .getSettings(Settings.DEFAULT_ID)
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    private val recordsFlow = doorSwitchRecordDao
        .getAllRecords()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    /** 供 Compose 订阅：全部门/电开关列表（随数据库变化更新）。 */
    val doorSwitches: StateFlow<List<DoorSwitch>> = doorSwitchesFlow

    /** 供 Compose 订阅：当前设置（可能为 null，表示尚未写入）。 */
    val settings: StateFlow<Settings?> = settingsFlow

    /** 供 Compose 订阅：操作历史（按时间倒序）。 */
    val records: StateFlow<List<DoorSwitchRecord>> = recordsFlow

    /**
     * 应用冷启动时将所有开关重置为未关/未断；**不写入** [DoorSwitchRecord]。
     */
    fun initializeSwitches() {
        viewModelScope.launch(Dispatchers.IO) {
            doorSwitchDao.resetAllStatusesToFalse(Date())
        }
    }

    /**
     * 更新开关状态。仅当变为 **已关/已断**（`status == true`）时插入历史记录，名称为当前自定义名称。
     */
    fun updateDoorSwitchStatus(id: Long, status: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            updateSingleStatusAndRecord(id, status)
        }
    }

    /** 更新门/电显示名称（不产生历史记录）。 */
    fun updateDoorSwitchName(id: Long, name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            doorSwitchDao.updateDoorSwitchName(id, name.trim(), Date())
        }
    }

    /** 按日期（YYYY-MM-DD）查询历史记录（Flow，订阅后在 IO 线程发射）。 */
    fun getRecordsByDate(date: String): Flow<List<DoorSwitchRecord>> =
        doorSwitchRecordDao.getRecordsByDate(date).flowOn(Dispatchers.IO)

    /**
     * 保存门/电数量及自定义名称：先协调行数，再批量更新名称。
     * [onFinished] 在主线程调用，可在其中执行返回主页等导航。
     */
    fun saveSettingsAndNames(
        doorCount: Int,
        powerCount: Int,
        namesById: Map<Long, String>,
        onFinished: () -> Unit = {},
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val safeDoorCount = doorCount.coerceAtLeast(0)
            val safePowerCount = powerCount.coerceAtLeast(0)
            settingsDao.upsertSettings(
                Settings(
                    id = Settings.DEFAULT_ID,
                    doorCount = safeDoorCount,
                    powerCount = safePowerCount,
                ),
            )
            reconcileDoorSwitches(safeDoorCount, safePowerCount)
            val all = doorSwitchDao.getAllDoorSwitches().first()
            val byId = all.associateBy { it.id }
            namesById.forEach { (id, name) ->
                val existing = byId[id] ?: return@forEach
                val trimmed = name.trim()
                if (trimmed != existing.name) {
                    doorSwitchDao.updateDoorSwitchName(id, trimmed, Date())
                }
            }
            withContext(Dispatchers.Main.immediate) {
                onFinished()
            }
        }
    }

    /**
     * 保存门/电数量，并按新数量增删 [DoorSwitch] 行（多删少补，名称按当前序号生成）。
     */
    fun updateSettings(doorCount: Int, powerCount: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val safeDoorCount = doorCount.coerceAtLeast(0)
            val safePowerCount = powerCount.coerceAtLeast(0)
            settingsDao.upsertSettings(
                Settings(
                    id = Settings.DEFAULT_ID,
                    doorCount = safeDoorCount,
                    powerCount = safePowerCount,
                ),
            )
            reconcileDoorSwitches(safeDoorCount, safePowerCount)
        }
    }

    /** 将所有门的开关状态设为一致（仅变为已关时写入历史）。 */
    fun setAllDoorsStatus(status: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            doorSwitchDao.getAllDoorSwitches().first()
                .filter { it.type == DoorSwitch.TYPE_DOOR }
                .forEach { switch ->
                    updateSingleStatusAndRecord(switch.id, status)
                }
        }
    }

    /** 将所有电开关状态设为一致（仅变为已断时写入历史）。 */
    fun setAllPowersStatus(status: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            doorSwitchDao.getAllDoorSwitches().first()
                .filter { it.type == DoorSwitch.TYPE_POWER }
                .forEach { switch ->
                    updateSingleStatusAndRecord(switch.id, status)
                }
        }
    }

    private suspend fun updateSingleStatusAndRecord(id: Long, status: Boolean) {
        val item = doorSwitchDao.getDoorSwitchById(id) ?: return
        if (item.status == status) return
        val now = Date()
        doorSwitchDao.updateDoorSwitchStatus(id, status, now)
        if (status) {
            doorSwitchRecordDao.insertRecord(
                DoorSwitchRecord(
                    type = item.type,
                    name = item.name,
                    status = true,
                    timestamp = now,
                ),
            )
        }
    }

    private suspend fun reconcileDoorSwitches(desiredDoors: Int, desiredPowers: Int) {
        var all = doorSwitchDao.getAllDoorSwitches().first()
        val doors = all.filter { it.type == DoorSwitch.TYPE_DOOR }.sortedBy { it.id }.toMutableList()
        val powers = all.filter { it.type == DoorSwitch.TYPE_POWER }.sortedBy { it.id }.toMutableList()

        while (doors.size > desiredDoors) {
            doorSwitchDao.deleteDoorSwitch(doors.removeAt(doors.lastIndex))
        }
        while (powers.size > desiredPowers) {
            doorSwitchDao.deleteDoorSwitch(powers.removeAt(powers.lastIndex))
        }

        all = doorSwitchDao.getAllDoorSwitches().first()
        var doorsMutable = all.filter { it.type == DoorSwitch.TYPE_DOOR }.sortedBy { it.id }.toMutableList()
        var powersMutable = all.filter { it.type == DoorSwitch.TYPE_POWER }.sortedBy { it.id }.toMutableList()

        val now = Date()
        while (doorsMutable.size < desiredDoors) {
            val seq = doorsMutable.size + 1
            doorSwitchDao.insertDoorSwitch(
                DoorSwitch(
                    type = DoorSwitch.TYPE_DOOR,
                    name = "门 $seq",
                    status = false,
                    updatedAt = now,
                ),
            )
            all = doorSwitchDao.getAllDoorSwitches().first()
            doorsMutable = all.filter { it.type == DoorSwitch.TYPE_DOOR }.sortedBy { it.id }.toMutableList()
        }
        while (powersMutable.size < desiredPowers) {
            val seq = powersMutable.size + 1
            doorSwitchDao.insertDoorSwitch(
                DoorSwitch(
                    type = DoorSwitch.TYPE_POWER,
                    name = "电 $seq",
                    status = false,
                    updatedAt = now,
                ),
            )
            all = doorSwitchDao.getAllDoorSwitches().first()
            powersMutable = all.filter { it.type == DoorSwitch.TYPE_POWER }.sortedBy { it.id }.toMutableList()
        }
    }

    companion object {
        fun provideFactory(database: AppDatabase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                    if (modelClass.isAssignableFrom(DoorSwitchViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return DoorSwitchViewModel(database) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}
