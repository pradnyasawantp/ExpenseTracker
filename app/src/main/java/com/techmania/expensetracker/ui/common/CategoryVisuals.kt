package com.techmania.expensetracker.ui.common

import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import com.techmania.expensetracker.R
import com.techmania.expensetracker.data.parser.Categorizer

/**
 * Single source of truth for "what does this category look like" - icon + color.
 * The color list mirrors values/arrays.xml#category_colors by index, so update
 * both together if you add a new default category.
 */
object CategoryVisuals {

    private val ICONS: Map<String, Int> = mapOf(
        "Food" to R.drawable.ic_category_food,
        "Transport" to R.drawable.ic_category_transport,
        "Shopping" to R.drawable.ic_category_shopping,
        "Entertainment" to R.drawable.ic_category_entertainment,
        "Travel" to R.drawable.ic_category_travel,
        "Utilities" to R.drawable.ic_category_utilities,
        "Housing" to R.drawable.ic_category_housing,
        "Health" to R.drawable.ic_category_health,
        Categorizer.UNCATEGORIZED to R.drawable.ic_category_uncategorized
    )

    private val COLORS: Map<String, String> = mapOf(
        "Food" to "#FF7043",
        "Transport" to "#42A5F5",
        "Shopping" to "#AB47BC",
        "Entertainment" to "#EC407A",
        "Travel" to "#26A69A",
        "Utilities" to "#FFCA28",
        "Housing" to "#8D6E63",
        "Health" to "#66BB6A",
        Categorizer.UNCATEGORIZED to "#9E9E9E"
    )

    @DrawableRes
    fun iconFor(category: String): Int =
        ICONS[category] ?: R.drawable.ic_category_uncategorized

    @ColorInt
    fun colorFor(category: String): Int =
        android.graphics.Color.parseColor(COLORS[category] ?: "#9E9E9E")
}
