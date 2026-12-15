package com.rafaelsoh.dime.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Key names match the iOS app-group `UserDefaults` keys, so backups and specs can refer to one name. */
object SettingKeys {
    val firstLaunch = booleanPreferencesKey("firstLaunch")
    val firstWeekday = intPreferencesKey("firstWeekday")
    val haptics = intPreferencesKey("haptics")
    val firstDayOfMonth = intPreferencesKey("firstDayOfMonth")
    val notificationOption = intPreferencesKey("notificationOption")
    val confetti = booleanPreferencesKey("confetti")
    val chromatic = booleanPreferencesKey("chromatic")
    val showCents = booleanPreferencesKey("showCents")
    val animated = booleanPreferencesKey("animated")
    val numberEntryType = intPreferencesKey("numberEntryType")
    val showUpcomingTransactions = booleanPreferencesKey("showUpcomingTransactions")
    val appFont = intPreferencesKey("appFont")
    val incomeTracking = booleanPreferencesKey("incomeTracking")
    val categorySuggestions = booleanPreferencesKey("categorySuggestions")
}

class DimeSettings(
    private val dataStore: DataStore<Preferences>,
) {
    /**
     * Mirrors the launch step in `app/dime/ContentView.swift:134-165`. Returns true on the first launch.
     * The starting currency is not seeded here; it depends on sync and lands with multi-currency (S6).
     */
    suspend fun prepareOnLaunch(): Boolean {
        var isFirstLaunch = false
        dataStore.edit { preferences ->
            if (preferences[SettingKeys.firstDayOfMonth] == null) {
                preferences[SettingKeys.firstDayOfMonth] = 1
            }
            if (preferences[SettingKeys.firstLaunch] ?: true) {
                isFirstLaunch = true
                preferences[SettingKeys.firstLaunch] = false
                preferences[SettingKeys.firstWeekday] = 1
                preferences[SettingKeys.haptics] = 1
                preferences[SettingKeys.firstDayOfMonth] = 1
                preferences[SettingKeys.notificationOption] = 1
                preferences[SettingKeys.confetti] = false
                preferences[SettingKeys.chromatic] = false
                preferences[SettingKeys.showCents] = true
                preferences[SettingKeys.animated] = true
                preferences[SettingKeys.numberEntryType] = 2
                preferences[SettingKeys.showUpcomingTransactions] = true
            }
        }
        return isFirstLaunch
    }

    fun <T> observe(key: Preferences.Key<T>): Flow<T?> = dataStore.data.map { it[key] }

    suspend fun <T> get(key: Preferences.Key<T>): T? = observe(key).first()

    suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        dataStore.edit { it[key] = value }
    }

    /** Unset reads as true on every screen (owner decision 1; the iOS mismatch is ISSUE-03). */
    fun observeShowUpcomingTransactions(): Flow<Boolean> =
        observe(SettingKeys.showUpcomingTransactions).map { it ?: true }

    fun observeAppFont(): Flow<AppFont> = observe(SettingKeys.appFont).map(AppFont::fromRawValue)

    suspend fun setAppFont(font: AppFont) = set(SettingKeys.appFont, font.rawValue)

    /** Unset reads as true, as every iOS `@AppStorage("incomeTracking")` declares (`SettingsView.swift:122-123`). */
    fun observeIncomeTracking(): Flow<Boolean> = observe(SettingKeys.incomeTracking).map { it ?: true }

    /** Unset reads as true (`CategoryView.swift:104`). */
    fun observeCategorySuggestions(): Flow<Boolean> = observe(SettingKeys.categorySuggestions).map { it ?: true }

    suspend fun setCategorySuggestions(shown: Boolean) = set(SettingKeys.categorySuggestions, shown)
}
