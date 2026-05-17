package com.example.jideguan.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.jideguan.DoorSwitchViewModel
import com.example.jideguan.data.local.DoorSwitch
import com.example.jideguan.data.local.DoorSwitchRecord
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavHostController) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val database = LocalAppDatabase.current
    val viewModel: DoorSwitchViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = DoorSwitchViewModel.provideFactory(database),
    )

    val records by viewModel.records.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("历史记录") },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("返回")
                    }
                },
            )
        },
    ) { innerPadding ->
        if (records.isEmpty()) {
            Text(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                text = "暂无操作记录",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = records,
                    key = { it.id },
                ) { record ->
                    HistoryRecordRow(record = record)
                }
            }
        }
    }
}

private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun HistoryRecordRow(record: DoorSwitchRecord) {
    val zone = ZoneId.systemDefault()
    val zdt = Instant.ofEpochMilli(record.timestamp.time).atZone(zone)
    val dateStr = zdt.format(dateFormatter)
    val timeStr = zdt.format(timeFormatter)

    val typeLabel = when (record.type) {
        DoorSwitch.TYPE_DOOR -> "门"
        DoorSwitch.TYPE_POWER -> "电"
        else -> record.type
    }
    val statusLabel = when (record.type) {
        DoorSwitch.TYPE_DOOR -> "已关"
        DoorSwitch.TYPE_POWER -> "已断"
        else -> if (record.status) "已关/已断" else "未关/未断"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "$dateStr  $timeStr",
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = "$typeLabel · ${record.name} · $statusLabel",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
