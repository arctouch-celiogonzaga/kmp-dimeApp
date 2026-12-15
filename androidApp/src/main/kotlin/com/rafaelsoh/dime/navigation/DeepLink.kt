package com.rafaelsoh.dime.navigation

import java.net.URI
import java.net.URLDecoder

/** The `dimeapp://` routes handled in `HomeView.open(_:)`, plus the `budget` query of owner decision 6. */
sealed interface DeepLink {
    data object NewExpense : DeepLink

    data object Search : DeepLink

    data object Insights : DeepLink

    data class Budget(
        val name: String?,
    ) : DeepLink

    data object QuickAdd : DeepLink

    companion object {
        const val SCHEME = "dimeapp"

        /** Returns null for another scheme or an unknown host, which iOS ignores. */
        fun parse(url: String): DeepLink? {
            val uri = runCatching { URI(url.replace(" ", "%20")) }.getOrNull() ?: return null
            if (uri.scheme != SCHEME) return null
            return when (uri.host) {
                "newExpense" -> NewExpense
                "search" -> Search
                "insights" -> Insights
                "budget" -> Budget(uri.queryParameter("budget")?.takeIf { it.isNotEmpty() })
                "quickAdd" -> QuickAdd
                else -> null
            }
        }

        private fun URI.queryParameter(name: String): String? = rawQuery
            ?.split("&")
            ?.map { it.split("=", limit = 2) }
            ?.firstOrNull { it.first() == name }
            ?.getOrNull(1)
            ?.let { URLDecoder.decode(it.replace("+", "%2B"), "UTF-8") }
    }
}
