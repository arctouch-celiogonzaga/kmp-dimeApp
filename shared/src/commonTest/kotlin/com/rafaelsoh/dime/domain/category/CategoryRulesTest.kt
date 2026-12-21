package com.rafaelsoh.dime.domain.category

import com.rafaelsoh.dime.model.Category
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Rules that differ from iOS on purpose, or that the iOS tests cannot reach, so no fixture covers them. */
class CategoryRulesTest {
    private val food = Category(id = "c-food", name = "Food", emoji = "🍔", colour = EXPENSE_PALETTE[0], order = 1)
    private val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠", colour = EXPENSE_PALETTE[1], order = 2)
    private val pets = Category(id = "c-pets", name = "Pets", emoji = "🐕", colour = EXPENSE_PALETTE[2], order = 3)
    private val gifts = Category(id = "c-gifts", name = "Gifts", emoji = "🎁", colour = EXPENSE_PALETTE[3], order = 4)

    @Test
    fun namesDifferingOnlyInCaseAreDuplicates() {
        assertEquals(CategoryError.DuplicateName, checkCategory("fOOD", "🧾", listOf(food)))
        assertEquals(CategoryError.Duplicate, checkCategory("food", "🍔", listOf(food)))
    }

    @Test
    fun aCategoryWithoutEmojiBlocksTheFallbackEmoji() {
        val noEmoji = Category(id = "c-x", name = "Misc")
        assertEquals(CategoryError.DuplicateEmoji, checkCategory("Other", FALLBACK_EMOJI, listOf(noEmoji)))
    }

    @Test
    fun movingDownRenumbersThePassedCategoriesAndPutsTheMovedOneAfterThem() {
        val changed = moveCategory(listOf(food, rent, pets, gifts), from = 0, destination = 3)

        assertEquals(
            listOf(rent.copy(order = 1), pets.copy(order = 2), food.copy(order = 3)),
            changed,
        )
    }

    @Test
    fun movingUpTakesTheTargetsOrderAndShiftsTheRestDown() {
        val changed = moveCategory(listOf(food, rent, pets, gifts), from = 3, destination = 1)

        assertEquals(
            listOf(rent.copy(order = 3), pets.copy(order = 4), gifts.copy(order = 2)),
            changed,
        )
    }

    @Test
    fun droppingACategoryWhereItIsChangesNothing() {
        assertEquals(emptyList(), moveCategory(listOf(food, rent), from = 0, destination = 1))
        assertEquals(emptyList(), moveCategory(listOf(food, rent), from = 1, destination = 1))
    }

    @Test
    fun theEditedCategorysColourIsNotTaken() {
        val taken = takenColours(listOf(food, rent), editing = rent)

        assertEquals(listOf(EXPENSE_PALETTE[0]), taken)
    }

    @Test
    fun editingACategoryWhoseColourIsNotFoundKeepsEveryOtherColourTaken() {
        val custom = Category(id = "c-custom", name = "Custom", emoji = "🎨", colour = "#123456")

        val taken = takenColours(listOf(food, rent), editing = custom)

        assertEquals(listOf(EXPENSE_PALETTE[0], EXPENSE_PALETTE[1]), taken)
    }

    @Test
    fun coloursCanBeReusedOnlyOnceEveryPaletteColourIsTaken() {
        assertFalse(canReuseColours(EXPENSE_PALETTE.drop(1)))
        assertTrue(canReuseColours(EXPENSE_PALETTE + "#123456"))
    }

    @Test
    fun aSuggestionIsHiddenWhenItsNameOrItsEmojiIsTaken() {
        val sameName = Category(id = "c-1", name = "Food", emoji = "🥗")
        val sameEmoji = Category(id = "c-2", name = "Trains", emoji = "🚆")

        val offered = availableSuggestions(income = false, sameKind = listOf(sameName, sameEmoji))

        assertEquals(EXPENSE_SUGGESTIONS.drop(2), offered)
    }

    @Test
    fun aBlankNameWithAnEmojiIsMissingTheName() {
        assertEquals(CategoryError.MissingName, checkCategory("\n ", "🍔", emptyList()))
        assertNull(checkCategory("Coffee", "☕️", emptyList()))
    }
}
