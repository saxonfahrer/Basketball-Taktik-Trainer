package de.baskettaktik.trainer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import de.baskettaktik.trainer.game.BASKET
import de.baskettaktik.trainer.game.Player
import de.baskettaktik.trainer.game.Vec2
import kotlin.math.min

val CourtWood = Color(0xFFD9974F)
val CourtLine = Color(0xFF3A2A1A)
val TeamBlue = Color(0xFF2C6FBB)
val TeamTeal = Color(0xFF00BFA5)
val DefenderRed = Color(0xFFD84315)
val BallOrange = Color(0xFFFF6D00)

@Composable
fun CourtCanvas(
    players: List<Player>,
    userPos: Vec2?,
    modifier: Modifier = Modifier,
    onUserMoved: ((Vec2) -> Unit)? = null,
) {
    val textMeasurer = rememberTextMeasurer()
    val smallStyle = TextStyle(fontSize = 10.sp, color = Color.White)

    Canvas(
        modifier = modifier.pointerInput(onUserMoved) {
            if (onUserMoved == null) return@pointerInput
            detectDragGestures(
                onDragStart = { offset ->
                    onUserMoved(Vec2(offset.x / size.width, offset.y / size.height).clamped())
                },
                onDrag = { change, _ ->
                    change.consume()
                    onUserMoved(Vec2(change.position.x / size.width, change.position.y / size.height).clamped())
                }
            )
        }
    ) {
        val w = size.width
        val h = size.height
        fun px(p: Vec2) = Offset(p.x * w, p.y * h)
        val lineStroke = Stroke(width = w * 0.006f)

        drawRect(CourtWood)

        drawRect(
            color = CourtLine,
            topLeft = Offset(w * 0.02f, h * 0.01f),
            size = Size(w * 0.96f, h * 0.97f),
            style = lineStroke
        )

        drawRect(
            color = CourtLine,
            topLeft = Offset(w * 0.335f, h * 0.01f),
            size = Size(w * 0.33f, h * 0.29f),
            style = lineStroke
        )
        drawCircle(
            color = CourtLine,
            radius = w * 0.06f,
            center = Offset(w * 0.5f, h * 0.30f),
            style = lineStroke
        )

        drawArc(
            color = CourtLine,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.5f - w * 0.44f, h * 0.06f - w * 0.44f),
            size = Size(w * 0.88f, w * 0.88f),
            style = lineStroke
        )
        drawLine(CourtLine, Offset(w * 0.06f, h * 0.01f), Offset(w * 0.06f, h * 0.13f), strokeWidth = lineStroke.width)
        drawLine(CourtLine, Offset(w * 0.94f, h * 0.01f), Offset(w * 0.94f, h * 0.13f), strokeWidth = lineStroke.width)

        drawLine(CourtLine, Offset(w * 0.43f, h * 0.035f), Offset(w * 0.57f, h * 0.035f), strokeWidth = lineStroke.width * 2f)
        drawCircle(
            color = BallOrange,
            radius = w * 0.018f,
            center = px(BASKET),
            style = Stroke(width = lineStroke.width * 1.5f)
        )

        val radius = min(w, h) * 0.045f

        players.forEach { player ->
            val pos = if (player.isUser && userPos != null) userPos else player.pos
            val center = px(pos)
            val fill = when {
                player.isUser -> TeamTeal
                player.name.startsWith("Verteidiger") -> DefenderRed
                else -> TeamBlue
            }
            if (player.hasBall) {
                drawCircle(BallOrange, radius = radius * 0.45f, center = Offset(center.x, center.y - radius * 1.5f))
            }
            drawCircle(fill, radius = radius, center = center)
            if (player.isUser) {
                drawCircle(Color.White, radius = radius * 1.15f, center = center, style = Stroke(width = w * 0.008f))
            }
            val textLayout = textMeasurer.measure(player.name, smallStyle)
            drawText(
                textLayout,
                topLeft = Offset(center.x - textLayout.size.width / 2f, center.y + radius * 1.3f)
            )
        }
    }
}
