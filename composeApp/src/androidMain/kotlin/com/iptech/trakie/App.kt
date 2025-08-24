package com.iptech.trakie

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Light
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.*
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun RedesignedLightToggleApp() {
    var lastToggleSuccess by remember { mutableStateOf(true) }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onBackground)
        ) {
            // Top 2/3rd Placeholder for Logs or Loader
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2f)
                    .background(Color(0xFF8395ED)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 30.dp, start = 25.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Smarty", style = MaterialTheme.typography.titleMedium)
                        Icon(
                            imageVector = Icons.Default.Light,
                            contentDescription = "Light Toggle",
                            tint = Color.Blue,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    if (lastToggleSuccess) {
                        LogGridSection()
                    } else {
                        LoadingAnimation()
                    }
                }
            }

            // Bottom 1/3rd
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp)
            ) {
                LightToggleSection(
                    lastToggleSuccess = lastToggleSuccess,
                    onToggleSuccessChange = { lastToggleSuccess = it }
                )
            }
        }
    }
}

@Composable
fun LightToggleSection(
    lastToggleSuccess: Boolean,
    onToggleSuccessChange: (Boolean) -> Unit
) {
    var isOn by remember { mutableStateOf(false) }
    var useTailscale by remember { mutableStateOf(false) }

    LaunchedEffect(useTailscale) {
        NetworkUtils.useTailscale = useTailscale
    }

    val bulbColor by animateColorAsState(
        targetValue = when {
            !lastToggleSuccess -> Color.Red
            isOn -> Color.Yellow
            else -> Color.Gray
        },
        label = "bulbColor",
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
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
                        onToggleSuccessChange(success)
                    }
                }
        )
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Bottom,
    ) {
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


@Composable
fun LoadingAnimation() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lost_connection)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition,
            progress = progress,
            modifier = Modifier
                .fillMaxWidth(0.8f)  // Responsive scaling (60% of width)
                .aspectRatio(1f)     // Maintains square shape
        )
    }
}

