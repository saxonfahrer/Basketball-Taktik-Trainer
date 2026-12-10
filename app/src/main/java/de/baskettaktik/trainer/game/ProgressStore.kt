package de.baskettaktik.trainer.game

import android.content.Context
import kotlin.math.max

object ProgressStore {
    private const val PREFS = "progress"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun totalStars(context: Context): Int = prefs(context).getInt("total_stars", 0)

    fun addStars(context: Context, mode: String, drill: String, stars: Int) {
        val p = prefs(context)
        p.edit()
            .putInt("total_stars", p.getInt("total_stars", 0) + stars)
            .putInt("best_${mode}_$drill", max(p.getInt("best_${mode}_$drill", 0), stars))
            .apply()
    }

    fun bestStars(context: Context, mode: String, drill: String): Int =
        prefs(context).getInt("best_${mode}_$drill", 0)

    fun showPath(context: Context): Boolean = prefs(context).getBoolean("show_path", true)

    fun setShowPath(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean("show_path", value).apply()
    }
}
