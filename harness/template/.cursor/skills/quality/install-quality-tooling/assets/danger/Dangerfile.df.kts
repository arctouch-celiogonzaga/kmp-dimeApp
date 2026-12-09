/*
 * =============================================================================
 * Danger Kotlin - PR hygiene (REFERENCE / opt-in)
 * -----------------------------------------------------------------------------
 * Runs in whatever CI the project uses (see danger-workflow.yml). It complements
 * the quality gates (ktlint/detekt/lint/kover/konsist) with PR-level hygiene:
 * PR size, description, changelog, and screenshots for UI changes.
 *
 * Verify the Danger Kotlin DSL for your installed version before use:
 *   https://danger.systems/kotlin/
 * Adjust the paths/thresholds (UI package, changelog file, size limit) to the project.
 * =============================================================================
 */
@file:DependsOn("systems.danger:danger-kotlin-sdk:<version>") // verify current version

import systems.danger.kotlin.*

danger(args) {
    val changedFiles = git.modifiedFiles + git.createdFiles

    onGitHub {
        val additions = pullRequest.additions ?: 0
        val deletions = pullRequest.deletions ?: 0

        // PR size - large PRs are hard to review.
        if (additions + deletions > 800) {
            warn("Large PR (${additions + deletions} lines changed). Consider splitting it for easier review.")
        }

        // PR must have a description.
        if (pullRequest.body.isNullOrBlank()) {
            warn("This PR has no description.")
        }

        // Screenshots for UI changes (adjust the UI marker to your layout).
        val uiChanged = changedFiles.any { it.contains("/ui/") || it.endsWith("Screen.kt") }
        val hasImage = pullRequest.body?.contains("![") == true
        if (uiChanged && !hasImage) {
            warn("UI changed but the PR description has no screenshot / before-after.")
        }
    }

    // Changelog touch (adjust the file name / drop if the project has no changelog).
    if (changedFiles.none { it.contains("CHANGELOG", ignoreCase = true) }) {
        message("No CHANGELOG entry detected - add one if this change is user-facing.")
    }

    // Optional: surface quality-gate findings by parsing the reports produced by
    // `./gradlew qualityCheck` (build/reports/detekt/*.xml, lint-results-*.xml,
    // build/reports/kover/*.xml). Prefer a Danger plugin for the parsing, e.g.
    // the danger-kotlin detekt/checkstyle plugins, rather than hand-rolled XML reading.
}
