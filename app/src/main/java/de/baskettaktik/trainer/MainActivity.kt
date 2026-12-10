package de.baskettaktik.trainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import de.baskettaktik.trainer.ui.BallGameScreen
import de.baskettaktik.trainer.ui.HomeScreen
import de.baskettaktik.trainer.ui.RunGameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var screen by remember { mutableStateOf("home") }
                var stars by remember { mutableIntStateOf(0) }
                when (screen) {
                    "run" -> RunGameScreen(onStars = { stars += it }, onBack = { screen = "home" })
                    "ball" -> BallGameScreen(onStars = { stars += it }, onBack = { screen = "home" })
                    else -> HomeScreen(
                        stars = stars,
                        onMode1 = { screen = "run" },
                        onMode2 = { screen = "ball" }
                    )
                }
            }
        }
    }
}
