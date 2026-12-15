package com.rafaelsoh.dime.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DimeSettingsTest {
    private fun TestScope.newSettings(): DimeSettings = DimeSettings(newDataStore(backgroundScope))

    private fun newDataStore(scope: CoroutineScope): DataStore<Preferences> {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "dime-settings-${Random.nextLong()}.preferences_pb"
        return PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { path })
    }

    @Test
    fun firstLaunchSeedsTheIosDefaults() = runTest {
        val settings = newSettings()

        assertTrue(settings.prepareOnLaunch())

        assertEquals(1, settings.get(SettingKeys.firstWeekday))
        assertEquals(1, settings.get(SettingKeys.haptics))
        assertEquals(1, settings.get(SettingKeys.firstDayOfMonth))
        assertEquals(1, settings.get(SettingKeys.notificationOption))
        assertEquals(false, settings.get(SettingKeys.confetti))
        assertEquals(false, settings.get(SettingKeys.chromatic))
        assertEquals(true, settings.get(SettingKeys.showCents))
        assertEquals(true, settings.get(SettingKeys.animated))
        assertEquals(2, settings.get(SettingKeys.numberEntryType))
        assertEquals(true, settings.get(SettingKeys.showUpcomingTransactions))
    }

    @Test
    fun secondLaunchKeepsAValueTheUserChanged() = runTest {
        val settings = newSettings()
        settings.prepareOnLaunch()
        settings.set(SettingKeys.firstWeekday, 2)

        assertFalse(settings.prepareOnLaunch())

        assertEquals(2, settings.get(SettingKeys.firstWeekday))
    }

    @Test
    fun laterLaunchRestoresAMissingFirstDayOfMonth() = runTest {
        val settings = newSettings()
        settings.set(SettingKeys.firstLaunch, false)

        assertFalse(settings.prepareOnLaunch())

        assertEquals(1, settings.get(SettingKeys.firstDayOfMonth))
        assertEquals(null, settings.get(SettingKeys.firstWeekday))
    }

    @Test
    fun showUpcomingTransactionsReadsTrueWhenNeverSet() = runTest {
        val settings = newSettings()

        assertTrue(settings.observeShowUpcomingTransactions().first())
    }

    @Test
    fun showUpcomingTransactionsReadsAStoredFalse() = runTest {
        val settings = newSettings()
        settings.set(SettingKeys.showUpcomingTransactions, false)

        assertFalse(settings.observeShowUpcomingTransactions().first())
    }

    @Test
    fun incomeTrackingAndCategorySuggestionsReadTrueUntilTurnedOff() = runTest {
        val settings = newSettings()
        assertTrue(settings.observeIncomeTracking().first())
        assertTrue(settings.observeCategorySuggestions().first())

        settings.set(SettingKeys.incomeTracking, false)
        settings.setCategorySuggestions(false)

        assertFalse(settings.observeIncomeTracking().first())
        assertFalse(settings.observeCategorySuggestions().first())
    }

    @Test
    fun appFontIsStoredByRawValue() = runTest {
        val settings = newSettings()

        settings.setAppFont(AppFont.Fraunces)

        assertEquals(4, settings.get(SettingKeys.appFont))
        assertEquals(AppFont.Fraunces, settings.observeAppFont().first())
    }

    @Test
    fun appFontReadsSfProRoundedWhenUnsetOrUnknown() = runTest {
        val settings = newSettings()
        assertEquals(AppFont.SfProRounded, settings.observeAppFont().first())

        settings.set(SettingKeys.appFont, 99)

        assertEquals(AppFont.SfProRounded, settings.observeAppFont().first())
    }

    @Test
    fun valuesSurviveReopeningTheStore() = runTest {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "dime-settings-${Random.nextLong()}.preferences_pb"
        val firstJob = Job()
        val firstScope = CoroutineScope(StandardTestDispatcher(testScheduler) + firstJob)
        DimeSettings(PreferenceDataStoreFactory.createWithPath(scope = firstScope, produceFile = { path }))
            .set(SettingKeys.numberEntryType, 1)
        firstJob.cancelAndJoin()

        val reopened = DimeSettings(PreferenceDataStoreFactory.createWithPath(scope = backgroundScope, produceFile = { path }))

        assertEquals(1, reopened.get(SettingKeys.numberEntryType))
    }
}
