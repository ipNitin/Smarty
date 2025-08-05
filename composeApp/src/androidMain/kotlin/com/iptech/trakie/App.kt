package com.iptech.trakie

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun LightToggleApp() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onBackground)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LightToggle()
            }
        }
    }
}

@Composable
fun LightToggle() {
    var isOn by remember { mutableStateOf(false) }
    var useTailscale by remember { mutableStateOf(false) }

    // Sync NetworkUtils with current toggle
    LaunchedEffect(useTailscale) {
        NetworkUtils.useTailscale = useTailscale
    }

    val height by animateDpAsState(
        targetValue = if (isOn) 100.dp else 100.dp,
        animationSpec = spring()
    )
    val color by remember(isOn) {
        derivedStateOf { if (isOn) Color(0xFF4CAF50) else Color(0xFFF44336) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Mode Toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Text("Local", color = if (!useTailscale) Color.Blue else Color.Gray)
            Switch(
                checked = useTailscale,
                onCheckedChange = { useTailscale = it },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Text("Internet", color = if (useTailscale) Color.Blue else Color.Gray)
        }

        // Light Toggle Box
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(height)
                .background(color, RoundedCornerShape(24.dp))
                .clickable {
                    isOn = !isOn
                    NetworkUtils.sendToggleRequest(isOn)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isOn) "ON" else "OFF",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}
