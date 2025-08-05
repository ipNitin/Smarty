package com.iptech.trakie

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iptech.trakie.model.LogEntry

@Composable
@Preview
fun LogGridSection() {
    var logs by remember { mutableStateOf<List<LogEntry>>(emptyList()) }


    LaunchedEffect(Unit) {
        while (true) {
            NetworkUtils.fetchLogs { fetchedLogs ->
                logs = fetchedLogs
            }
            kotlinx.coroutines.delay(10_000) // refresh every 10 seconds
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(logs) { log ->
            LogCard(log)
        }
    }
}

@Composable
fun LogCard(log: LogEntry) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3DEEA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Device Name (centered)
            Text(
                text = log.device,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Date (left) and Time (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = log.date, fontSize = 12.sp)
                Text(text = log.time, fontSize = 12.sp)
            }

            // Status (left) and Trigger Source (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = log.status.uppercase(), fontSize = 14.sp, color = if (log.status == "on") Color.Green else Color.Red)
                Text(text = log.source.capitalize(), fontSize = 14.sp)
            }
        }
    }
}
