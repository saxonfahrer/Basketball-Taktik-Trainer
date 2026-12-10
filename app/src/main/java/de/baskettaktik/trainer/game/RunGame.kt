package de.baskettaktik.trainer.game

import kotlin.random.Random

enum class RunDrill(val label: String, val instruction: String) {
    RANDOM("Zufall", "Ziehe deinen türkisen Spieler dorthin, wo du frei angespielt werden kannst!"),
    GIVE_AND_GO("Pass & Geh", "Du hast gerade den Ball gepasst. Jetzt heißt es: zum Korb laufen! Dort bist du frei."),
    BACKDOOR_CUT("Backdoor-Cut", "Dein Verteidiger steht zwischen dir und dem Ball. Laufe hinter ihm Richtung Korb!"),
    CORNER_FILL("Ecke besetzen", "Laufe in die freie Ecke – dort hast du viel Platz und einen guten Passwinkel!")
}

data class RunScenario(
    val ballHandler: Player,
    val teammates: List<Player>,
    val user: Player,
    val defenders: List<Player>,
    val userPos: Vec2 = user.pos,
)

object RunGame {

    const val OPEN_DISTANCE = 0.09f
    const val LANE_DISTANCE = 0.05f

    fun generate(drill: RunDrill = RunDrill.RANDOM, rng: Random = Random.Default): RunScenario {
        return when (drill) {
            RunDrill.RANDOM -> random(rng)
            RunDrill.GIVE_AND_GO -> RunScenario(
                ballHandler = Player("Lena", Vec2(0.5f, 0.55f), hasBall = true),
                teammates = listOf(
                    Player("Max", Vec2(0.18f, 0.25f)),
                    Player("Emma", Vec2(0.82f, 0.25f))
                ),
                user = Player("Du", Vec2(0.58f, 0.62f), isUser = true),
                defenders = listOf(
                    Player("Verteidiger 1", Vec2(0.44f, 0.52f)),
                    Player("Verteidiger 2", Vec2(0.65f, 0.7f)),
                    Player("Verteidiger 3", Vec2(0.22f, 0.18f)),
                    Player("Verteidiger 4", Vec2(0.86f, 0.3f))
                )
            )
            RunDrill.BACKDOOR_CUT -> RunScenario(
                ballHandler = Player("Lena", Vec2(0.5f, 0.5f), hasBall = true),
                teammates = listOf(
                    Player("Max", Vec2(0.18f, 0.22f)),
                    Player("Emma", Vec2(0.85f, 0.22f))
                ),
                user = Player("Du", Vec2(0.72f, 0.38f), isUser = true),
                defenders = listOf(
                    Player("Verteidiger 1", Vec2(0.46f, 0.44f)),
                    Player("Verteidiger 2", Vec2(0.64f, 0.42f)),
                    Player("Verteidiger 3", Vec2(0.24f, 0.15f)),
                    Player("Verteidiger 4", Vec2(0.79f, 0.15f))
                )
            )
            RunDrill.CORNER_FILL -> RunScenario(
                ballHandler = Player("Lena", Vec2(0.5f, 0.55f), hasBall = true),
                teammates = listOf(
                    Player("Max", Vec2(0.18f, 0.3f)),
                    Player("Emma", Vec2(0.82f, 0.3f))
                ),
                user = Player("Du", Vec2(0.5f, 0.62f), isUser = true),
                defenders = listOf(
                    Player("Verteidiger 1", Vec2(0.44f, 0.5f)),
                    Player("Verteidiger 2", Vec2(0.44f, 0.62f)),
                    Player("Verteidiger 3", Vec2(0.24f, 0.22f)),
                    Player("Verteidiger 4", Vec2(0.88f, 0.38f))
                )
            )
        }
    }

    private fun random(rng: Random): RunScenario {
        val names = FIRST_NAMES.shuffled(rng)
        fun randomOffense() = Vec2(
            rng.nextFloat() * 0.7f + 0.15f,
            rng.nextFloat() * 0.6f + 0.22f
        )

        val ballHandler = Player(names[0], randomOffense(), hasBall = true)
        val user = Player("Du", randomOffense(), isUser = true)
        val teammates = listOf(
            Player(names[1], randomOffense()),
            Player(names[2], randomOffense()),
        )

        val offense = listOf(ballHandler, user) + teammates
        val defenders = offense.mapIndexed { i, man ->
            val offsetX = if (rng.nextBoolean()) 1f else -1f
            val offset = Vec2(
                offsetX * (rng.nextFloat() * 0.03f + 0.045f),
                rng.nextFloat() * 0.03f + 0.045f
            )
            Player("Verteidiger ${i + 1}", man.pos.moved(offset.x, offset.y).clamped())
        }
        return RunScenario(ballHandler, teammates, user, defenders)
    }

    fun evaluate(scenario: RunScenario, userSpot: Vec2): Evaluation {
        val nearestDefender = scenario.defenders.minByOrNull { it.pos.distTo(userSpot) }
        val nearestDist = nearestDefender?.pos?.distTo(userSpot) ?: 1f

        val open = nearestDist > OPEN_DISTANCE
        val laneBlocked = scenario.defenders.any {
            pointSegmentDistance(it.pos, scenario.ballHandler.pos, userSpot) < LANE_DISTANCE
        }
        val closerToBasket = userSpot.y < scenario.user.pos.y - 0.02f

        return when {
            !open -> Evaluation(
                stars = 0,
                title = "Da steht ein Verteidiger!",
                message = "Ein Verteidiger ist zu nah bei dir. Laufe dorthin, wo niemand ist – dann bist du frei!"
            )
            laneBlocked -> Evaluation(
                stars = 1,
                title = "Fast! Der Passweg ist zu.",
                message = "Du bist frei, aber ein Verteidiger steht zwischen dir und dem Ball. Dein Mitspieler kann dir nicht zuspielen. Probiere eine andere Stelle!"
            )
            closerToBasket && nearestDist > OPEN_DISTANCE * 1.6f -> Evaluation(
                stars = 3,
                title = "Super gemacht! ⭐⭐⭐",
                message = "Du bist frei, der Passweg ist offen UND du bist dem Korb näher gekommen. So spielt man Basketball!"
            )
            else -> Evaluation(
                stars = 2,
                title = "Gut gemacht! ⭐⭐",
                message = "Du bist frei und dein Mitspieler kann dir den Ball zuspielen. Versuche beim nächsten Mal noch in Richtung Korb zu laufen!"
            )
        }
    }
}
