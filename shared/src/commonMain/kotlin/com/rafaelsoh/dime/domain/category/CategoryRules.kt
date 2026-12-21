package com.rafaelsoh.dime.domain.category

import com.rafaelsoh.dime.model.Category

/** What the category list shows for a missing emoji or name. */
const val FALLBACK_EMOJI = "😄️"

val Category.displayEmoji: String get() = emoji ?: FALLBACK_EMOJI

val Category.displayName: String get() = name.orEmpty()

/**
 * Checks a name and emoji against [sameKind], the categories of the same kind without the one being edited.
 * Names compare ignoring case (owner decision 3); emojis compare exactly.
 */
fun checkCategory(
    name: String,
    emoji: String,
    sameKind: List<Category>,
): CategoryError? {
    val blankName = name.isBlank()
    return when {
        blankName && emoji.isEmpty() -> {
            CategoryError.Incomplete
        }

        blankName -> {
            CategoryError.MissingName
        }

        emoji.isEmpty() -> {
            CategoryError.MissingEmoji
        }

        else -> {
            val emojiTaken = sameKind.any { it.displayEmoji == emoji }
            val nameTaken = sameKind.any { it.displayName.equals(name, ignoreCase = true) }
            when {
                emojiTaken && nameTaken -> CategoryError.Duplicate
                emojiTaken -> CategoryError.DuplicateEmoji
                nameTaken -> CategoryError.DuplicateName
                else -> null
            }
        }
    }
}

/** The order of a category added after [sameKind]: the last order plus one, or 1 when there are none. */
fun nextOrder(sameKind: List<Category>): Long = (sameKind.maxOfOrNull { it.order } ?: 0) + 1

/**
 * Moves the category at [from] in [sameKind] (sorted by order) to [destination], counted before the removal as
 * in SwiftUI `onMove`, and returns only the categories whose order changed (`CategoryView.swift` `moveItem`).
 */
fun moveCategory(
    sameKind: List<Category>,
    from: Int,
    destination: Int,
): List<Category> {
    val moved = sameKind[from]
    val renumbered =
        when {
            from < destination -> {
                val passed = sameKind.subList(from + 1, destination)
                passed.mapIndexed { offset, category -> category.copy(order = moved.order + offset) } +
                    moved.copy(order = moved.order + passed.size)
            }

            destination < from -> {
                val target = sameKind[destination].order
                sameKind.subList(destination, from).mapIndexed { offset, category ->
                    category.copy(order = target + 1 + offset)
                } + moved.copy(order = target)
            }

            else -> {
                emptyList()
            }
        }
    return renumbered.filter { changed -> sameKind.first { it.id == changed.id }.order != changed.order }
}

/**
 * Spaces and tabs at either end are dropped (not newlines), then each word is capitalised, as iOS saves names
 * with Foundation's `capitalized`. Fixture `name-normalisation` pins the word rule.
 */
fun normaliseName(name: String): String = capitaliseWords(
    name.trim {
        it == '\t' ||
            it.category == CharCategory.SPACE_SEPARATOR
    },
)

private val APOSTROPHES = setOf('\'', '’')

/** A letter starts a word unless it follows a letter, or an apostrophe that follows a letter ("O'neil's"). */
private fun capitaliseWords(text: String): String = buildString {
    var inWord = false
    for (char in text) {
        when {
            char.isLetter() -> append(if (inWord) char.lowercase() else char.titlecase()).also { inWord = true }
            char in APOSTROPHES -> append(char)
            else -> append(char).also { inWord = false }
        }
    }
}
