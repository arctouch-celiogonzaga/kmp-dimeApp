package com.rafaelsoh.dime.data.db

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

fun dimeDatabaseBuilder(context: Context): RoomDatabase.Builder<DimeDatabase> {
    val appContext = context.applicationContext
    return Room.databaseBuilder<DimeDatabase>(
        context = appContext,
        name = appContext.getDatabasePath("dime.db").absolutePath,
    )
}
