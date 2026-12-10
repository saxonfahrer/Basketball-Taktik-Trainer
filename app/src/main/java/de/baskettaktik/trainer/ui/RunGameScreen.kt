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
import de.baskettaktik.trainer.game.Evaluation
import de.baskettaktik.trainer.game.Player
import de.baskettaktik.trainer.game.ProgressStore
import de.baskettaktik.trainer.game.RunDrill
import de.baskettaktik.trainer.game.RunGame

@Composable
fun RunGameScreen(onStars: (Int) -> Unit, showPath: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    var drill by remember { mutableStateOf(RunDrill.RANDOM) }
    var scenario by remember { mutableStateOf(RunGame.generate()) }
    var userPos by remember { mutableStateOf(scenario.user.pos) }
    var result by remember { mutableStateOf<Evaluation?>(null) }

    fun newScenario(d: RunDrill) {
        drill = d
        scenario = RunGame.generate(d)
        userPos = scenario.user.pos
        result = null
    }

    fun next() = newScenario(drill)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Zurück") }
            Spacer(Modifier.width(8.dp))
            Text("Modus 1: Wohin laufe ich?", fontSize = 18.sp)
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RunDrill.entries.forEach { d ->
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

        val players: List<Player> =
            listOf(scenario.ballHandler, scenario.user) + scenario.teammates + scenario.defenders
        CourtCanvas(
            players = players,
            userPos = userPos,
            modifier = Modifier.fillMaxWidth().weight(1f),
            onUserMoved = { if (result == null) userPos = it },
            userStart = scenario.user.pos,
            showPath = showPath
        )

        Spacer(Modifier.height(12.dp))

        val r = result
        if (r == null) {
            Button(
                onClick = {
                    val evaluation = RunGame.evaluate(scenario, userPos)
                    result = evaluation
                    onStars(evaluation.stars)
                    ProgressStore.addStars(context, "run", drill.name, evaluation.stars)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Fertig – bin ich frei?", fontSize = 18.sp)
            }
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
