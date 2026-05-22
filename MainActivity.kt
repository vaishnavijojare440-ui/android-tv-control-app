package com.antigravity.os.remote.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.antigravity.os.remote.ui.navigation.AntiGravityNavGraph
import com.antigravity.os.remote.ui.theme.AntiGravityOSTheme
import com.antigravity.os.remote.ui.theme.BlackVoid
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity host for the entire Anti-Gravity OS Remote application.
 *
 * Sets up edge-to-edge rendering, the Material 3 cyberpunk theme via
 * [`AntiGravityOSTheme`](app/src/main/java/com/antigravity/os/remote/ui/theme/Theme.kt:51),
 * and the root [`NavHost`](app/src/main/java/com/antigravity/os/remote/ui/navigation/AntiGravityNavGraph.kt:44)
 * managed by Jetpack Navigation Compose.
 *
 * Reference: [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml:66) `android:name=".ui.MainActivity"`
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AntiGravityOSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BlackVoid
                ) {
                    val navController = rememberNavController()
                    AntiGravityNavGraph(navController = navController)
                }
            }
        }
    }
}