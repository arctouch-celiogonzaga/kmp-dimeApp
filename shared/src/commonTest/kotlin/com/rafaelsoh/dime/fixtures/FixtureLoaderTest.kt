package com.rafaelsoh.dime.fixtures

import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class FixtureLoaderTest {
    @Test
    fun sampleFixtureLoadsWithItsPinnedContext() {
        val fixtures = FixtureLoader.load("harness")

        val (name, fixture) = fixtures.single()
        assertEquals("sample-case.json", name)
        assertEquals(
            "America/Sao_Paulo",
            fixture.context
                .getValue("timeZone")
                .jsonPrimitive.content,
        )
        assertEquals(
            1,
            fixture.context
                .getValue("firstWeekday")
                .jsonPrimitive.int,
        )
    }

    @Test
    fun rawMoneyValuesCompareBitForBit() {
        val fixture = FixtureLoader.load("harness").single().second
        val amounts =
            fixture.input.jsonObject
                .getValue("amounts")
                .jsonArray
                .map { it.jsonPrimitive.double }

        val sum = amounts.fold(0.0) { total, amount -> total + amount }

        assertEquals(
            fixture.expected.jsonObject
                .getValue("raw")
                .jsonPrimitive.content,
            sum.toRawHex(),
        )
    }
}

private fun Double.toRawHex(): String = "0x" + toRawBits().toULong().toString(16).padStart(16, '0')
