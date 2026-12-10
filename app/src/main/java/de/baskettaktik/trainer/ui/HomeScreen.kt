package de.baskettaktik.trainer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    stars: Int,
    showPath: Boolean,
    onTogglePath: (Boolean) -> Unit,
    onMode1: () -> Unit,
    onMode2: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🏀", fontSize = 72.sp)
        Text(
            "Basketball Taktik Trainer",
            fontSize = 28.sp,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text("Übe Laufwege und kluge Entscheidungen mit dem Ball – 4 gegen 4!", textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text("⭐ $stars Sterne gesammelt", fontSize = 18.sp)
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Pfeil zeigen, wohin du läufst")
            Spacer(Modifier.width(12.dp))
            Switch(checked = showPath, onCheckedChange = onTogglePath)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onMode1,
            modifier = Modifier.fillMaxWidth().height(72.dp)
        ) {
            Text("Modus 1: Wohin laufe ich?", fontSize = 18.sp)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onMode2,
            modifier = Modifier.fillMaxWidth().height(72.dp)
        ) {
            Text("Modus 2: Ich habe den Ball!", fontSize = 18.sp)
        }
    }
}
