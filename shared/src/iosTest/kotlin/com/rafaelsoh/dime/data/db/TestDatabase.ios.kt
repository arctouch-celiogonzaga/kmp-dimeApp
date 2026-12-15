package com.rafaelsoh.dime.data.db

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import platform.Foundation.NSTemporaryDirectory

internal actual fun testSqliteDriver(): SQLiteDriver = BundledSQLiteDriver()

internal actual fun inMemoryDimeDatabaseBuilder(): RoomDatabase.Builder<DimeDatabase> =
    Room.inMemoryDatabaseBuilder<DimeDatabase>()

internal actual fun fileDimeDatabaseBuilder(fileName: String): RoomDatabase.Builder<DimeDatabase> =
    Room.databaseBuilder<DimeDatabase>(name = NSTemporaryDirectory() + fileName)

actual abstract class PlatformRunnerTest actual constructor()
