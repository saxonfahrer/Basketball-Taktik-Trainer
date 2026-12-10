package de.baskettaktik.trainer.game

import kotlin.random.Random

enum class BallDrill(val label: String, val instruction: String) {
    RANDOM("Zufall", "Du hast den Ball. Was ist die beste Entscheidung?"),
    DRIVE_AND_KICK("Drive & Kick", "Dein Verteidiger macht den Weg zum Korb zu. Schaue, ob ein Mitspieler frei ist!"),
    OPEN_SHOT("Offener Wurf", "Du bist nah am Korb. Gibt es eine bessere Idee als den Wurf?"),
    OPEN_TEAMMATE("Freier Mitspieler", "Finde den Mitspieler, der ganz frei ist, und passe ihm den Ball!")
}

data class BallScenario(
    val user: Player,
    val teammates: List<Player>,
    val defenders: List<Player>,
)

sealed interface BallAction {
    data class Pass(val teammateIndex: Int) : BallAction
    data object Drive : BallAction
    data object Shoot : BallAction
}

object BallGame {

    const val OPEN_DISTANCE = 0.1f
    const val LANE_DISTANCE = 0.05f
    const val SHOOT_DISTANCE = 0.24f

    fun generate(drill: BallDrill = BallDrill.RANDOM, rng: Random = Random.Default): BallScenario {
        return when (drill) {
            BallDrill.RANDOM -> random(rng)
            BallDrill.DRIVE_AND_KICK -> BallScenario(
                user = Player("Du", Vec2(0.5f, 0.5f), isUser = true, hasBall = true),
                teammates = listOf(
                    Player("Lena", Vec2(0.18f, 0.16f)),
                    Player("Max", Vec2(0.78f, 0.35f)),
                    Player("Mia", Vec2(0.6f, 0.72f))
                ),
                defenders = listOf(
                    Player("Verteidiger 1", Vec2(0.52f, 0.43f)),
                    Player("Verteidiger 2", Vec2(0.1f, 0.33f)),
                    Player("Verteidiger 3", Vec2(0.73f, 0.29f)),
                    Player("Verteidiger 4", Vec2(0.66f, 0.78f))
                )
            )
            BallDrill.OPEN_SHOT -> BallScenario(
                user = Player("Du", Vec2(0.5f, 0.2f), isUser = true, hasBall = true),
                teammates = listOf(
                    Player("Lena", Vec2(0.15f, 0.25f)),
                    Player("Max", Vec2(0.8f, 0.3f)),
                    Player("Mia", Vec2(0.5f, 0.6f))
                ),
                defenders = listOf(
                    Player("Verteidiger 1", Vec2(0.62f, 0.32f)),
                    Player("Verteidiger 2", Vec2(0.2f, 0.18f)),
                    Player("Verteidiger 3", Vec2(0.74f, 0.24f)),
                    Player("Verteidiger 4", Vec2(0.44f, 0.66f))
                )
            )
            BallDrill.OPEN_TEAMMATE -> BallScenario(
                user = Player("Du", Vec2(0.5f, 0.55f), isUser = true, hasBall = true),
                teammates = listOf(
                    Player("Lena", Vec2(0.25f, 0.2f)),
                    Player("Max", Vec2(0.78f, 0.25f)),
                    Player("Mia", Vec2(0.6f, 0.7f))
                ),
                defenders = listOf(
                    Player("Verteidiger 1", Vec2(0.5f, 0.47f)),
                    Player("Verteidiger 2", Vec2(0.18f, 0.3f)),
                    Player("Verteidiger 3", Vec2(0.73f, 0.19f)),
                    Player("Verteidiger 4", Vec2(0.66f, 0.76f))
                )
            )
        }
    }

    private fun random(rng: Random): BallScenario {
        val names = FIRST_NAMES.shuffled(rng)
        fun randomPos() = Vec2(
            rng.nextFloat() * 0.7f + 0.15f,
            rng.nextFloat() * 0.55f + 0.18f
        )

        val user = Player("Du", randomPos(), isUser = true, hasBall = true)
        val teammates = listOf(
            Player(names[0], randomPos()),
            Player(names[1], randomPos()),
            Player(names[2], randomPos()),
        )
        val defenders = listOf(
            Player("Verteidiger 1", user.pos.moved(0f, 0.07f).clamped()),
            Player("Verteidiger 2", teammates[0].pos.moved(0.06f, 0.05f).clamped()),
            Player("Verteidiger 3", teammates[1].pos.moved(-0.06f, 0.05f).clamped()),
            Player("Verteidiger 4", teammates[2].pos.moved(0.05f, -0.05f).clamped()),
        )
        return BallScenario(user, teammates, defenders)
    }

    private fun teammateOpen(scenario: BallScenario, index: Int): Pair<Boolean, Boolean> {
        val mate = scenario.teammates[index]
        val nearest = scenario.defenders.minOfOrNull { it.pos.distTo(mate.pos) } ?: 1f
        val laneBlocked = scenario.defenders.any {
            pointSegmentDistance(it.pos, scenario.user.pos, mate.pos) < LANE_DISTANCE
        }
        return nearest > OPEN_DISTANCE to !laneBlocked
    }

    private fun nearestDefenderDistance(pos: Vec2, defenders: List<Player>) =
        defenders.minOfOrNull { it.pos.distTo(pos) } ?: 1f

    fun rating(scenario: BallScenario, action: BallAction): Int {
        return when (action) {
            is BallAction.Pass -> {
                val (open, laneFree) = teammateOpen(scenario, action.teammateIndex)
                val mate = scenario.teammates[action.teammateIndex]
                when {
                    !open -> 0
                    !laneFree -> 1
                    mate.pos.distTo(BASKET) < scenario.user.pos.distTo(BASKET) - 0.02f -> 3
                    else -> 2
                }
            }
            BallAction.Drive -> {
                val laneFree = scenario.defenders.none {
                    it.pos.y < scenario.user.pos.y &&
                        pointSegmentDistance(it.pos, scenario.user.pos, Vec2(scenario.user.pos.x, BASKET.y + 0.08f)) < LANE_DISTANCE + 0.03f
                }
                if (laneFree) 3 else 0
            }
            BallAction.Shoot -> {
                val dist = scenario.user.pos.distTo(BASKET)
                val nearest = nearestDefenderDistance(scenario.user.pos, scenario.defenders)
                when {
                    dist < SHOOT_DISTANCE && nearest > OPEN_DISTANCE * 0.9f -> 3
                    dist < SHOOT_DISTANCE * 1.25f && nearest > OPEN_DISTANCE * 1.4f -> 2
                    else -> 0
                }
            }
        }
    }

    fun actionLabel(scenario: BallScenario, action: BallAction): String = when (action) {
        is BallAction.Pass -> "Pass zu ${scenario.teammates[action.teammateIndex].name}"
        BallAction.Drive -> "Zum Korb dribbeln"
        BallAction.Shoot -> "Auf den Korb werfen"
    }

    fun reason(scenario: BallScenario, action: BallAction): String = when (action) {
        is BallAction.Pass -> {
            val (open, laneFree) = teammateOpen(scenario, action.teammateIndex)
            val mate = scenario.teammates[action.teammateIndex]
            when {
                !open -> "${mate.name} hat einen Verteidiger direkt am Leib – der Pass kommt nicht durch."
                !laneFree -> "${mate.name} ist zwar frei, aber ein Verteidiger steht im Passweg."
                else -> "${mate.name} ist frei, der Passweg ist offen – und ${mate.name} ist dem Korb näher als du!"
            }
        }
        BallAction.Drive -> "Der Weg zum Korb ist frei – mit dem Ball zum Korb ist immer stark!"
        BallAction.Shoot -> {
            val dist = scenario.user.pos.distTo(BASKET)
            val nearest = nearestDefenderDistance(scenario.user.pos, scenario.defenders)
            when {
                dist < SHOOT_DISTANCE && nearest > OPEN_DISTANCE * 0.9f ->
                    "Du bist nah am Korb und niemand stört dich – das ist ein guter Wurf!"
                else -> "Du bist zu weit weg oder ein Verteidiger stört dich – der Wurf wäre zu schwer."
            }
        }
    }

    fun evaluate(scenario: BallScenario, action: BallAction): Evaluation {
        val chosen = rating(scenario, action)
        val all = scenario.teammates.indices.map { BallAction.Pass(it) } +
            listOf(BallAction.Drive, BallAction.Shoot)
        val best = all.maxBy { rating(scenario, it) }
        val bestRating = rating(scenario, best)

        return if (chosen >= bestRating && chosen > 0) {
            Evaluation(
                stars = 3,
                title = "Richtig! ⭐⭐⭐",
                message = reason(scenario, action)
            )
        } else {
            Evaluation(
                stars = 0,
                title = "Hmm, probiere es nochmal!",
                message = "${reason(scenario, action)} Besser wäre: ${actionLabel(scenario, best)}. ${reason(scenario, best)}"
            )
        }
    }
}
