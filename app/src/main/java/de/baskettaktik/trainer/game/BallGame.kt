package de.baskettaktik.trainer.game

import kotlin.random.Random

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

    fun generate(rng: Random = Random.Default): BallScenario {
        val names = FIRST_NAMES.shuffled(rng)
        fun randomPos() = Vec2(
            rng.nextFloat() * 0.7f + 0.15f,
            rng.nextFloat() * 0.55f + 0.18f
        )

        val user = Player(names[0], randomPos(), isUser = true, hasBall = true)
        val teammates = listOf(
            Player(names[1], randomPos()),
            Player(names[2], randomPos()),
            Player(names[3], randomPos()),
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
                when {
                    laneFree -> 3
                    else -> 0
                }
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
