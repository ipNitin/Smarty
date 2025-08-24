package com.iptech.trakie

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.*
import com.airbnb.lottie.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Disable the Android 12+ default splash exit animation
            splashScreen.setOnExitAnimationListener { it.remove() }
        }
        super.onCreate(savedInstanceState)

        setContent {
//            App()
//            LightToggleApp()
//            RedesignedLightToggleApp()
            var showSplash by remember { mutableStateOf(true) }

            if (showSplash) {
                SplashScreen(onAnimationFinished = { showSplash = false })
            } else {
                RedesignedLightToggleApp()
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
//    App()
//    LightToggleApp()
    RedesignedLightToggleApp()
}