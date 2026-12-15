package com.rafaelsoh.dime.domain.category

import com.rafaelsoh.dime.model.Category

/** Colours offered to expense categories, in order (`Color.swift` `colorArray`). */
val EXPENSE_PALETTE: List<String> =
    listOf(
        "#279AF4",
        "#EC7A58",
        "#A6678A",
        "#C56AF7",
        "#6E7BF1",
        "#F3BF56",
        "#ED80A2",
        "#F6D24A",
        "#E34D63",
        "#61C7FA",
        "#7014F5",
        "#EB7068",
        "#84B4EB",
        "#4088AD",
        "#B8D6FA",
        "#C38D5D",
        "#A0ACF9",
        "#7CB0AA",
        "#F6D489",
        "#88997A",
        "#F1AF8A",
        "#2D4B7B",
        "#5FAF9F",
        "#D46D7F",
    )

/** The one colour new income categories store (owner decision 5); income is always drawn in IncomeGreen. */
const val INCOME_COLOUR = "IncomeGreen"

/** What the list shows for an expense category without a colour. */
const val FALLBACK_COLOUR = "#FFFFFF"

val Category.displayColour: String get() = colour ?: FALLBACK_COLOUR

/** The first palette colour not in [used]; once all are used, they repeat by the number in use. */
fun nextExpenseColour(used: List<String>): String =
    EXPENSE_PALETTE.firstOrNull { it !in used } ?: EXPENSE_PALETTE[used.size % EXPENSE_PALETTE.size]

/**
 * Colours other expense categories use, which the picker dims. The edited category's colour is not counted;
 * only a colour that is found is removed (owner decision 5, ISSUE-05).
 */
fun takenColours(expenseCategories: List<Category>, editing: Category?): List<String> {
    val colours = expenseCategories.map { it.displayColour }.toMutableList()
    editing?.let { colours.remove(it.displayColour) }
    return colours
}

/** With every palette colour taken, the picker stops dimming them. */
fun canReuseColours(taken: List<String>): Boolean = taken.containsAll(EXPENSE_PALETTE)
