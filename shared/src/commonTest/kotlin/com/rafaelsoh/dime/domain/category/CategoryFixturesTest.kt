package com.rafaelsoh.dime.domain.category

import com.rafaelsoh.dime.fixtures.Fixture
import com.rafaelsoh.dime.fixtures.FixtureLoader
import com.rafaelsoh.dime.model.Category
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Replays the cases exported by `app/dimeTests/CategoryCharacterizationTests.swift`. */
class CategoryFixturesTest {
    private val fixtures = FixtureLoader.load("categories")

    private fun casesStartingWith(prefix: String): List<Pair<String, Fixture>> = fixtures.filter { (name, _) -> name.startsWith(prefix) }.also { assertTrue(it.isNotEmpty(), "no $prefix fixtures") }

    private fun JsonElement.field(name: String) = jsonObject.getValue(name)

    private fun JsonElement.string(name: String) = field(name).jsonPrimitive.content

    private fun JsonElement.strings(name: String) = field(name).jsonArray.map { it.jsonPrimitive.content }

    @Test
    fun everyCategoryFixtureIsReplayed() {
        val replayed = listOf("add-", "colour-", "delete-", "name-normalisation", "suggestions")
        val unknown = fixtures.map { it.first }.filter { name -> replayed.none { name.startsWith(it) } }
        assertEquals(emptyList(), unknown)
    }

    @Test
    fun addChecksMatchIos() {
        casesStartingWith("add-").forEach { (file, fixture) ->
            val input = fixture.input
            val income = input.field("income").jsonPrimitive.boolean
            val sameKind =
                input
                    .field("existing")
                    .jsonArray
                    .mapIndexed { index, row ->
                        Category(
                            id = "c-$index",
                            name = row.string("name"),
                            emoji = row.string("emoji"),
                            income = row.field("income").jsonPrimitive.boolean,
                            order = row.field("order").jsonPrimitive.long,
                        )
                    }.filter { it.income == income }

            val error = checkCategory(input.string("name"), input.string("emoji"), sameKind)

            val errorName = error?.name?.replaceFirstChar { it.lowercase() } ?: "none"
            assertEquals(fixture.expected.string("error"), errorName, file)
            val order = if (error == null) nextOrder(sameKind) else 0
            assertEquals(
                fixture.expected
                    .field("order")
                    .jsonPrimitive.long,
                order,
                file,
            )
        }
    }

    @Test
    fun nextExpenseColourMatchesIos() {
        casesStartingWith("colour-").forEach { (file, fixture) ->
            assertEquals(fixture.input.strings("palette"), EXPENSE_PALETTE, file)
            assertEquals(fixture.expected.string("colour"), nextExpenseColour(fixture.input.strings("used")), file)
        }
    }

    @Test
    fun savedNamesAreNormalisedAsOnIos() {
        val fixture = casesStartingWith("name-normalisation").single().second
        assertEquals(fixture.expected.strings("names"), fixture.input.strings("names").map(::normaliseName))
    }

    @Test
    fun suggestionsMatchIosInOrder() {
        val expected = casesStartingWith("suggestions").single().second.expected

        fun suggestions(name: String) = expected.field(name).jsonArray.map { SuggestedCategory(it.string("name"), it.string("emoji")) }
        assertEquals(suggestions("expenses"), EXPENSE_SUGGESTIONS)
        assertEquals(suggestions("incomes"), INCOME_SUGGESTIONS)
    }
}
