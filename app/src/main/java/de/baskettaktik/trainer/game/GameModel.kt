package de.baskettaktik.trainer.game

import kotlin.math.hypot

data class Vec2(val x: Float, val y: Float) {
    fun distTo(o: Vec2): Float = hypot(x - o.x, y - o.y)
    fun moved(dx: Float, dy: Float) = Vec2(x + dx, y + dy)
    fun clamped() = Vec2(x.coerceIn(0.03f, 0.97f), y.coerceIn(0.03f, 0.97f))
}

data class Player(
    val name: String,
    val pos: Vec2,
    val isUser: Boolean = false,
    val hasBall: Boolean = false,
)

fun pointSegmentDistance(p: Vec2, a: Vec2, b: Vec2): Float {
    val abx = b.x - a.x
    val aby = b.y - a.y
    val lenSq = abx * abx + aby * aby
    if (lenSq == 0f) return p.distTo(a)
    var t = ((p.x - a.x) * abx + (p.y - a.y) * aby) / lenSq
    t = t.coerceIn(0f, 1f)
    return p.distTo(Vec2(a.x + t * abx, a.y + t * aby))
}

val BASKET = Vec2(0.5f, 0.06f)

val FIRST_NAMES = listOf("Lena", "Max", "Emma", "Paul", "Mia", "Jonas", "Sofia", "Ben")

data class Evaluation(
    val stars: Int,
    val title: String,
    val message: String,
)
