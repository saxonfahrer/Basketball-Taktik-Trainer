package de.baskettaktik.trainer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.baskettaktik.trainer.game.BallAction
import de.baskettaktik.trainer.game.BallGame
import de.baskettaktik.trainer.game.Evaluation
import de.baskettaktik.trainer.game.Player

@Composable
fun BallGameScreen(onStars: (Int) -> Unit, onBack: () -> Unit) {
    var scenario by remember { mutableStateOf(BallGame.generate()) }
    var result by remember { mutableStateOf<Evaluation?>(null) }

    fun next() {
        scenario = BallGame.generate()
        result = null
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Zurück") }
            Spacer(Modifier.width(8.dp))
            Text("Modus 2: Ich habe den Ball!", fontSize = 18.sp)
        }
        Text("Du hast den Ball. Was ist die beste Entscheidung?", fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))

        val players: List<Player> = listOf(scenario.user) + scenario.teammates + scenario.defenders
        CourtCanvas(
            players = players,
            userPos = null,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        Spacer(Modifier.height(12.dp))

        val r = result
        if (r == null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val evaluation = BallGame.evaluate(scenario, BallAction.Pass(0))
                        result = evaluation
                        onStars(evaluation.stars)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Pass zu ${scenario.teammates[0].name}") }
                Button(
                    onClick = {
                        val evaluation = BallGame.evaluate(scenario, BallAction.Pass(1))
                        result = evaluation
                        onStars(evaluation.stars)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Pass zu ${scenario.teammates[1].name}") }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val evaluation = BallGame.evaluate(scenario, BallAction.Pass(2))
                        result = evaluation
                        onStars(evaluation.stars)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Pass zu ${scenario.teammates[2].name}") }
                Button(
                    onClick = {
                        val evaluation = BallGame.evaluate(scenario, BallAction.Drive)
                        result = evaluation
                        onStars(evaluation.stars)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Zum Korb!") }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val evaluation = BallGame.evaluate(scenario, BallAction.Shoot)
                    result = evaluation
                    onStars(evaluation.stars)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("Auf den Korb werfen!", fontSize = 16.sp) }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "⭐".repeat(r.stars) + "☆".repeat((3 - r.stars).coerceAtLeast(0)),
                        fontSize = 22.sp
                    )
                    Text(r.title, fontSize = 18.sp, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(r.message, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { next() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Nächste Situation")
                    }
                }
            }
        }
    }
}
