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
import androidx.compose.ui.platform.LocalContext
import de.baskettaktik.trainer.game.ProgressStore
import de.baskettaktik.trainer.ui.BallGameScreen
import de.baskettaktik.trainer.ui.HomeScreen
import de.baskettaktik.trainer.ui.RunGameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val context = LocalContext.current
                var screen by remember { mutableStateOf("home") }
                var stars by remember { mutableIntStateOf(ProgressStore.totalStars(context)) }
                var showPath by remember { mutableStateOf(ProgressStore.showPath(context)) }
                when (screen) {
                    "run" -> RunGameScreen(
                        onStars = { stars += it },
                        showPath = showPath,
                        onBack = { screen = "home" }
                    )
                    "ball" -> BallGameScreen(
                        onStars = { stars += it },
                        showPath = showPath,
                        onBack = { screen = "home" }
                    )
                    else -> HomeScreen(
                        stars = stars,
                        showPath = showPath,
                        onTogglePath = {
                            showPath = it
                            ProgressStore.setShowPath(context, it)
                        },
                        onMode1 = { screen = "run" },
                        onMode2 = { screen = "ball" }
                    )
                }
            }
        }
    }
}
