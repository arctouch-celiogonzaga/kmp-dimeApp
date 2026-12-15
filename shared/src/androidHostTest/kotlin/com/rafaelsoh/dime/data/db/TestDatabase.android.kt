package com.rafaelsoh.dime.data.db

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

internal actual fun testSqliteDriver(): SQLiteDriver = AndroidSQLiteDriver()

internal actual fun inMemoryDimeDatabaseBuilder(): RoomDatabase.Builder<DimeDatabase> =
    Room.inMemoryDatabaseBuilder<DimeDatabase>(ApplicationProvider.getApplicationContext<android.content.Context>())

internal actual fun fileDimeDatabaseBuilder(fileName: String): RoomDatabase.Builder<DimeDatabase> {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    return Room.databaseBuilder<DimeDatabase>(context, context.getDatabasePath(fileName).absolutePath)
}

@RunWith(RobolectricTestRunner::class)
actual abstract class PlatformRunnerTest actual constructor()
