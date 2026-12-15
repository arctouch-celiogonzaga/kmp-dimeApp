package com.rafaelsoh.dime.data.db

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver

/** Bundled SQLite on iOS. On the Android host, Robolectric's framework SQLite: the bundled library has no host build. */
internal expect fun testSqliteDriver(): SQLiteDriver

/** In-memory builder: Robolectric's application context on Android, no context on iOS. */
internal expect fun inMemoryDimeDatabaseBuilder(): RoomDatabase.Builder<DimeDatabase>

/** File-backed builder in a temporary directory, for close-and-reopen tests. */
internal expect fun fileDimeDatabaseBuilder(fileName: String): RoomDatabase.Builder<DimeDatabase>

/** Base class for tests that need a platform runner (Robolectric on Android). */
expect abstract class PlatformRunnerTest()
