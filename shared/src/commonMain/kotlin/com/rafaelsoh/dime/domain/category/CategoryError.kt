package com.rafaelsoh.dime.domain.category

/** Why a category cannot be saved, in the order the checks run (`docs/specs/categories.md` rule 7). */
enum class CategoryError {
    Incomplete,
    MissingName,
    MissingEmoji,
    Duplicate,
    DuplicateEmoji,
    DuplicateName,
}
