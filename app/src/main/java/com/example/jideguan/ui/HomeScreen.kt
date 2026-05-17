package com.example.jideguan.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.jideguan.DoorSwitchViewModel
import com.example.jideguan.data.local.DoorSwitch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val database = LocalAppDatabase.current
    val viewModel: DoorSwitchViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = DoorSwitchViewModel.provideFactory(database),
    )

    val doorSwitches by viewModel.doorSwitches.collectAsStateWithLifecycle()
    val sortedSwitches = remember(doorSwitches) {
        doorSwitches.sortedWith(
            compareBy<DoorSwitch>(
                { if (it.type == DoorSwitch.TYPE_DOOR) 0 else 1 },
                { it.id },
            ),
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("关门断电") },
                actions = {
                    Button(
                        onClick = { navController.navigate("history") },
                        modifier = Modifier.padding(end = 4.dp),
                    ) {
                        Text("历史记录")
                    }
                    TextButton(onClick = { navController.navigate(JideguanDestinations.SETTINGS) }) {
                        Text("设置")
                    }
                },
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setAllDoorsStatus(true) },
                ) {
                    Text("全部关门")
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setAllPowersStatus(true) },
                ) {
                    Text("全部断电")
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            items(
                items = sortedSwitches,
                key = { it.id },
            ) { item ->
                SwitchRow(
                    doorSwitch = item,
                    onStatusChange = { checked ->
                        viewModel.updateDoorSwitchStatus(item.id, checked)
                    },
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    doorSwitch: DoorSwitch,
    onStatusChange: (Boolean) -> Unit,
) {
    val (background, contentColor) = when (doorSwitch.type) {
        DoorSwitch.TYPE_DOOR -> if (doorSwitch.status) {
            Color(0xFF2E7D32) to Color.White
        } else {
            Color(0xFFC62828) to Color.White
        }

        DoorSwitch.TYPE_POWER -> if (doorSwitch.status) {
            Color(0xFFF9A825) to Color.Black
        } else {
            Color(0xFF616161) to Color.White
        }

        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        color = background,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = doorSwitch.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Switch(
                checked = doorSwitch.status,
                onCheckedChange = onStatusChange,
            )
        }
    }
}
