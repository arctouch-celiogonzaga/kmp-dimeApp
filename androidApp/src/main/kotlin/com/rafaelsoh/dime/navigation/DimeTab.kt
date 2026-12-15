package com.rafaelsoh.dime.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.rafaelsoh.dime.R

/** The tabs of `CustomTabBar.swift`, in bar order; the add button sits between Insights and Budget. */
enum class DimeTab(
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
) {
    Log(R.string.tab_log, R.drawable.ic_tab_log),
    Insights(R.string.insights, R.drawable.ic_tab_insights),
    Budget(R.string.budget, R.drawable.ic_tab_budget),
    Settings(R.string.settings, R.drawable.ic_tab_settings),
}
