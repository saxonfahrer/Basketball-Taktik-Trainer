package de.baskettaktik.trainer.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.baskettaktik.trainer.game.BallAction
import de.baskettaktik.trainer.game.BallDrill
import de.baskettaktik.trainer.game.BallGame
import de.baskettaktik.trainer.game.Evaluation
import de.baskettaktik.trainer.game.Player
import de.baskettaktik.trainer.game.ProgressStore

@Composable
fun BallGameScreen(onStars: (Int) -> Unit, showPath: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    var drill by remember { mutableStateOf(BallDrill.RANDOM) }
    var scenario by remember { mutableStateOf(BallGame.generate()) }
    var result by remember { mutableStateOf<Evaluation?>(null) }

    fun newScenario(d: BallDrill) {
        drill = d
        scenario = BallGame.generate(d)
        result = null
    }

    fun next() = newScenario(drill)

    fun choose(action: BallAction) {
        val evaluation = BallGame.evaluate(scenario, action)
        result = evaluation
        onStars(evaluation.stars)
        ProgressStore.addStars(context, "ball", drill.name, evaluation.stars)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Zurück") }
            Spacer(Modifier.width(8.dp))
            Text("Modus 2: Ich habe den Ball!", fontSize = 18.sp)
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BallDrill.entries.forEach { d ->
                FilterChip(
                    selected = drill == d,
                    onClick = { newScenario(d) },
                    label = { Text(d.label) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(drill.instruction, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))

        val players: List<Player> = listOf(scenario.user) + scenario.teammates + scenario.defenders
        CourtCanvas(
            players = players,
            userPos = null,
            modifier = Modifier.fillMaxWidth().weight(1f),
            showPath = showPath
        )

        Spacer(Modifier.height(12.dp))

        val r = result
        if (r == null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { choose(BallAction.Pass(0)) },
                    modifier = Modifier.weight(1f)
                ) { Text("Pass zu ${scenario.teammates[0].name}") }
                Button(
                    onClick = { choose(BallAction.Pass(1)) },
                    modifier = Modifier.weight(1f)
                ) { Text("Pass zu ${scenario.teammates[1].name}") }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { choose(BallAction.Pass(2)) },
                    modifier = Modifier.weight(1f)
                ) { Text("Pass zu ${scenario.teammates[2].name}") }
                Button(
                    onClick = { choose(BallAction.Drive) },
                    modifier = Modifier.weight(1f)
                ) { Text("Zum Korb!") }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { choose(BallAction.Shoot) },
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
