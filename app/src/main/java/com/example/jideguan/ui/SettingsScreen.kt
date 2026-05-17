package com.example.jideguan.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.jideguan.DoorSwitchViewModel
import com.example.jideguan.data.local.DoorSwitch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val database = LocalAppDatabase.current
    val viewModel: DoorSwitchViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = DoorSwitchViewModel.provideFactory(database),
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val doorSwitches by viewModel.doorSwitches.collectAsStateWithLifecycle()

    var doorText by remember { mutableStateOf("") }
    var powerText by remember { mutableStateOf("") }
    var nameOverrides by remember { mutableStateOf(mapOf<Long, String>()) }
    var seededCountsFromSwitches by remember { mutableStateOf(false) }

    val sortedIds = remember(doorSwitches) {
        doorSwitches.map { it.id }.sorted()
    }

    LaunchedEffect(settings?.doorCount, settings?.powerCount) {
        settings?.let {
            doorText = it.doorCount.toString()
            powerText = it.powerCount.toString()
            seededCountsFromSwitches = true
        }
    }

    LaunchedEffect(doorSwitches, settings) {
        if (settings == null && !seededCountsFromSwitches && doorSwitches.isNotEmpty()) {
            doorText = doorSwitches.count { it.type == DoorSwitch.TYPE_DOOR }.toString()
            powerText = doorSwitches.count { it.type == DoorSwitch.TYPE_POWER }.toString()
            seededCountsFromSwitches = true
        }
    }

    LaunchedEffect(sortedIds) {
        nameOverrides = doorSwitches.associate { it.id to it.name }
    }

    val doors = remember(doorSwitches) {
        doorSwitches.filter { it.type == DoorSwitch.TYPE_DOOR }.sortedBy { it.id }
    }
    val powers = remember(doorSwitches) {
        doorSwitches.filter { it.type == DoorSwitch.TYPE_POWER }.sortedBy { it.id }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("返回")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = doorText,
                onValueChange = { doorText = it.filter { ch -> ch.isDigit() } },
                label = { Text("门数量") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = powerText,
                onValueChange = { powerText = it.filter { ch -> ch.isDigit() } },
                label = { Text("电开关数量") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text("门名称", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            doors.forEachIndexed { index, door ->
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    value = nameOverrides[door.id] ?: door.name,
                    onValueChange = { value ->
                        nameOverrides = nameOverrides + (door.id to value)
                    },
                    label = { Text("门 #${index + 1}") },
                    singleLine = true,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("电开关名称", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            powers.forEachIndexed { index, power ->
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    value = nameOverrides[power.id] ?: power.name,
                    onValueChange = { value ->
                        nameOverrides = nameOverrides + (power.id to value)
                    },
                    label = { Text("电 #${index + 1}") },
                    singleLine = true,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val doorCount = doorText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val powerCount = powerText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    viewModel.saveSettingsAndNames(doorCount, powerCount, nameOverrides) {
                        navController.popBackStack()
                    }
                },
            ) {
                Text("保存")
            }
        }
    }
}
