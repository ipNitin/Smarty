package com.iptech.trakie

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun RedesignedLightToggleApp() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onBackground)
        ) {
            // Top 2/3rd Placeholder for Logs
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2f)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Text("Formatted Logs (Placeholder)", fontSize = 18.sp, color = Color.DarkGray)
            }

            // Bottom 1/3rd Toggle and Network UI
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                LightToggleSection()
            }
        }
    }
}

@Composable
fun LightToggleSection() {
    var isOn by remember { mutableStateOf(false) }
    var useTailscale by remember { mutableStateOf(false) }
    var lastToggleSuccess by remember { mutableStateOf(true) }

    LaunchedEffect(useTailscale) {
        NetworkUtils.useTailscale = useTailscale
    }

    val bulbColor by animateColorAsState(
        targetValue = when {
            !lastToggleSuccess -> Color.Red
            isOn -> Color.Yellow
            else -> Color.Gray
        },
        label = "bulbColor"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Light Toggle Icon
        Icon(
            imageVector = Icons.Default.LightMode,
            contentDescription = "Light Toggle",
            tint = bulbColor,
            modifier = Modifier
                .size(150.dp)
                .clickable {
                    val newState = !isOn
                    NetworkUtils.sendToggleRequest(newState) { success ->
                        isOn = newState
                        lastToggleSuccess = success
                    }
                }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Bottom,
    ) {
        // Network Mode Icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Icon(
                imageVector = Icons.Default.Lan,
                contentDescription = "Local Network",
                tint = if (!useTailscale) Color.Blue else Color.Gray,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { useTailscale = false }
            )

            Spacer(modifier = Modifier.width(40.dp))

            Icon(
                imageVector = Icons.Default.Public,
                contentDescription = "Secure Internet (Tailscale)",
                tint = if (useTailscale) Color.Blue else Color.Gray,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { useTailscale = true }
            )
        }
    }
}
